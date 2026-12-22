package com.flagstone.api.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import com.flagstone.api.TestcontainersConfiguration;
import com.flagstone.api.user.UserAccount;
import com.flagstone.api.user.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

// Uses a real server because MockMvc doesn't create real session cookies.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class SessionCookieTests {

	@LocalServerPort
	private int port;

	@Autowired
	private UserAccountRepository users;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private final HttpClient client = HttpClient.newHttpClient();

	@BeforeEach
	void createUser() {
		users.deleteAll();
		users.save(new UserAccount("ada@example.com", passwordEncoder.encode("correct-horse")));
	}

	@Test
	void loginReplacesAnExistingSession() throws Exception {
		String firstSession = value(logIn(""));
		assertThat(me(firstSession).statusCode()).isEqualTo(200);

		String secondSession = value(logIn(firstSession));

		assertThat(me(secondSession).statusCode()).isEqualTo(200);
		assertThat(me(firstSession).statusCode()).isEqualTo(401);
	}

	@Test
	void sessionCookieIsProtected() throws Exception {
		assertThat(logIn("")).contains("HttpOnly", "Secure", "SameSite=Lax");
	}

	private String logIn(String session) throws Exception {
		String csrf = value(cookie(me(session), "XSRF-TOKEN"));
		HttpRequest request = request("/api/auth/login", session + "; " + csrf)
			.header("Content-Type", "application/x-www-form-urlencoded")
			.header("X-XSRF-TOKEN", csrf.split("=")[1])
			.POST(BodyPublishers.ofString("email=ada@example.com&password=correct-horse"))
			.build();
		return cookie(client.send(request, BodyHandlers.ofString()), "JSESSIONID");
	}

	private HttpResponse<String> me(String session) throws Exception {
		return client.send(request("/api/auth/me", session).build(), BodyHandlers.ofString());
	}

	private HttpRequest.Builder request(String path, String cookies) {
		return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).header("Cookie", cookies);
	}

	private static String cookie(HttpResponse<?> response, String name) {
		return response.headers()
			.allValues("Set-Cookie")
			.stream()
			.filter((cookie) -> cookie.startsWith(name))
			.findFirst()
			.orElseThrow();
	}

	private static String value(String cookie) {
		return cookie.split(";")[0];
	}

}
