package com.flagstone.api.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.flagstone.api.TestcontainersConfiguration;
import com.flagstone.api.user.UserAccount;
import com.flagstone.api.user.UserAccountRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthFlowTests {

	private static final String EMAIL = "ada@example.com";

	private static final String PASSWORD = "correct-horse";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountRepository users;

	private MockHttpSession session;

	@BeforeEach
	void reset() {
		users.deleteAll();
		session = new MockHttpSession();
	}

	@Test
	void signUpLogInAndLogOut() throws Exception {
		signUp(EMAIL, PASSWORD).andExpect(status().isCreated())
			.andExpect(jsonPath("$.email").value(EMAIL))
			.andExpect(jsonPath("$.passwordHash").doesNotExist());
		me().andExpect(status().isUnauthorized());

		logIn(EMAIL, PASSWORD).andExpect(status().isNoContent());
		me().andExpect(status().isOk()).andExpect(jsonPath("$.email").value(EMAIL));

		send(post("/api/auth/logout")).andExpect(status().isNoContent());
		assertThat(session.isInvalid()).isTrue();
		session = new MockHttpSession();
		me().andExpect(status().isUnauthorized());
	}

	@Test
	void storesPasswordAsBcryptHash() throws Exception {
		signUp(EMAIL, PASSWORD).andExpect(status().isCreated());

		UserAccount user = users.findByEmail(EMAIL).orElseThrow();
		assertThat(user.getPasswordHash()).startsWith("{bcrypt}").doesNotContain(PASSWORD);
	}

	@Test
	void rejectsWrongPasswordAndUnknownEmailTheSameWay() throws Exception {
		signUp(EMAIL, PASSWORD).andExpect(status().isCreated());

		logIn(EMAIL, "wrong-password").andExpect(status().isUnauthorized());
		logIn("nobody@example.com", PASSWORD).andExpect(status().isUnauthorized());
		me().andExpect(status().isUnauthorized());
	}

	@Test
	void treatsEmailsAsCaseInsensitive() throws Exception {
		signUp("Ada@Example.com", PASSWORD).andExpect(status().isCreated())
			.andExpect(jsonPath("$.email").value(EMAIL));

		signUp(EMAIL, PASSWORD).andExpect(status().isConflict())
			.andExpect(jsonPath("$.detail").value("That email is already registered"));
		logIn("ADA@example.com", PASSWORD).andExpect(status().isNoContent());
		assertThat(users.count()).isEqualTo(1);
	}

	@Test
	void rejectsInvalidSignUps() throws Exception {
		signUp("not-an-email", PASSWORD).andExpect(status().isBadRequest());
		signUp(EMAIL, "short").andExpect(status().isBadRequest());
		signUp(EMAIL, "a".repeat(73)).andExpect(status().isBadRequest());
		signUp(EMAIL, "é".repeat(37)).andExpect(status().isBadRequest());
		assertThat(users.count()).isZero();
	}

	@Test
	void rejectsPostsWithoutCsrfToken() throws Exception {
		mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content(json(EMAIL, PASSWORD)))
			.andExpect(status().isForbidden());
		assertThat(users.count()).isZero();
	}

	@Test
	void requiresLoginForOtherEndpoints() throws Exception {
		mockMvc.perform(get("/api/anything-else")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	private ResultActions signUp(String email, String password) throws Exception {
		return send(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content(json(email, password)));
	}

	private ResultActions logIn(String email, String password) throws Exception {
		return send(post("/api/auth/login").param("email", email).param("password", password));
	}

	private ResultActions me() throws Exception {
		return mockMvc.perform(get("/api/auth/me").session(session));
	}

	private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
		Cookie csrf = me().andReturn().getResponse().getCookie("XSRF-TOKEN");
		assertThat(csrf).isNotNull();
		return mockMvc.perform(request.session(session).cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue()));
	}

	private static String json(String email, String password) {
		return """
				{"email": "%s", "password": "%s"}""".formatted(email, password);
	}

}
