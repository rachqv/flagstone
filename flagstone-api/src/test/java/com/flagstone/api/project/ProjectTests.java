package com.flagstone.api.project;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.flagstone.api.TestcontainersConfiguration;
import com.flagstone.api.user.UserAccount;
import com.flagstone.api.user.UserAccountRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProjectTests {

	private static final String ADA = "ada@example.com";

	private static final String BOB = "bob@example.com";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountRepository users;

	@BeforeEach
	void createUsers() {
		users.deleteAll();
		users.saveAll(List.of(new UserAccount(ADA, "unused"), new UserAccount(BOB, "unused")));
	}

	@Test
	void createsAndListsProjectsByName() throws Exception {
		createProject(ADA, "Shop");
		createProject(ADA, " Blog ");

		send(ADA, get("/api/projects")).andExpect(status().isOk())
			.andExpect(jsonPath("$[0].name").value("Blog"))
			.andExpect(jsonPath("$[1].name").value("Shop"));
	}

	@Test
	void createsFlagSwitchedOffAndTogglesIt() throws Exception {
		String flags = createProject(ADA, "Shop") + "/flags";
		String flag = flags + "/" + createFlag(ADA, flags, "new-checkout");
		send(ADA, get(flags)).andExpect(jsonPath("$[0].name").value("new-checkout"))
			.andExpect(jsonPath("$[0].enabled").value(false));

		send(ADA, patch(flag), "{\"enabled\": true}").andExpect(status().isOk())
			.andExpect(jsonPath("$.enabled").value(true));
		send(ADA, get(flags)).andExpect(jsonPath("$[0].enabled").value(true));

		send(ADA, patch(flag), "{\"enabled\": false}").andExpect(status().isOk());
		send(ADA, get(flags)).andExpect(jsonPath("$[0].enabled").value(false));
	}

	@Test
	void hidesProjectsAndFlagsFromOtherUsers() throws Exception {
		String project = createProject(ADA, "Shop");
		String flags = project + "/flags";
		String flag = flags + "/" + createFlag(ADA, flags, "new-checkout");

		send(BOB, get("/api/projects")).andExpect(jsonPath("$").isEmpty());
		send(BOB, get(project)).andExpect(status().isNotFound());
		send(BOB, get(flags)).andExpect(status().isNotFound());
		send(BOB, post(flags), "{\"name\": \"sneaky\"}").andExpect(status().isNotFound());
		send(BOB, patch(flag), "{\"enabled\": true}").andExpect(status().isNotFound());

		send(ADA, get(flags)).andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].enabled").value(false));
	}

	@Test
	void cannotReachAFlagThroughAnotherProject() throws Exception {
		String adasFlags = createProject(ADA, "Shop") + "/flags";
		int flagId = createFlag(ADA, adasFlags, "new-checkout");
		String bobsProject = createProject(BOB, "Shop");

		send(BOB, patch(bobsProject + "/flags/" + flagId), "{\"enabled\": true}").andExpect(status().isNotFound());
		send(ADA, get(adasFlags)).andExpect(jsonPath("$[0].enabled").value(false));
	}

	@Test
	void rejectsDuplicateNames() throws Exception {
		String flags = createProject(ADA, "Shop") + "/flags";
		createFlag(ADA, flags, "new-checkout");

		send(ADA, post("/api/projects"), "{\"name\": \"Shop\"}").andExpect(status().isConflict())
			.andExpect(jsonPath("$.detail").value("That name is already taken"));
		send(ADA, post(flags), "{\"name\": \"new-checkout\"}").andExpect(status().isConflict());
	}

	@Test
	void rejectsInvalidRequests() throws Exception {
		String flags = createProject(ADA, "Shop") + "/flags";
		String flag = flags + "/" + createFlag(ADA, flags, "new-checkout");

		send(ADA, post("/api/projects"), "{\"name\": \" \"}").andExpect(status().isBadRequest());
		send(ADA, post(flags), "{\"name\": \"New Checkout\"}").andExpect(status().isBadRequest());
		send(ADA, patch(flag), "{}").andExpect(status().isBadRequest());
	}

	@Test
	void requiresLogin() throws Exception {
		mockMvc.perform(get("/api/projects")).andExpect(status().isUnauthorized());
	}

	private String createProject(String email, String name) throws Exception {
		return "/api/projects/" + createdId(email, "/api/projects", name);
	}

	private int createFlag(String email, String flagsUrl, String name) throws Exception {
		return createdId(email, flagsUrl, name);
	}

	private int createdId(String email, String url, String name) throws Exception {
		String response = send(email, post(url), "{\"name\": \"%s\"}".formatted(name)).andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();
		return JsonPath.read(response, "$.id");
	}

	private ResultActions send(String email, MockHttpServletRequestBuilder request, String json) throws Exception {
		return send(email, request.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private ResultActions send(String email, MockHttpServletRequestBuilder request) throws Exception {
		var login = UsernamePasswordAuthenticationToken.authenticated(email, null, List.of());
		return mockMvc.perform(request.sessionAttr(SPRING_SECURITY_CONTEXT_KEY, new SecurityContextImpl(login))
			.cookie(new Cookie("XSRF-TOKEN", "token"))
			.header("X-XSRF-TOKEN", "token"));
	}

}
