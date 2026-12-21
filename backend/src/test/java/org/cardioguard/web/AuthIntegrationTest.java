package org.cardioguard.web;

import org.cardioguard.model.AppUser;
import org.cardioguard.model.Role;
import org.cardioguard.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:cardioguard-auth;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "demo.seed-enabled=false"
})
class AuthIntegrationTest {
    private static final String TEST_JWT_SECRET = createTestJwtSecret();

    @DynamicPropertySource
    static void testJwtSecret(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.secret", () -> TEST_JWT_SECRET);
    }

    private static String createTestJwtSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    @LocalServerPort int port;
    @Autowired TestRestTemplate http;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwordEncoder;

    private String url(String path) { return "http://localhost:" + port + path; }

    @BeforeEach
    void clearUsers() { users.deleteAll(); }

    @Test
    void patientRegistrationPersistsPhoneAndBcryptPasswordAndReturnsUsableJwt() {
        Map<String, Object> input = Map.of(
            "name", "Avery Patient", "email", "avery@example.test", "phone", "+1 555 010 2222",
            "password", "long-demo-password", "role", "PATIENT");
        ResponseEntity<Map> response = http.postForEntity(url("/api/auth/register"), input, Map.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertInstanceOf(String.class, body.get("token"));
        Map<?, ?> returnedUser = (Map<?, ?>) body.get("user");
        assertEquals("PATIENT", returnedUser.get("role"));
        assertEquals("+1 555 010 2222", returnedUser.get("phone"));

        AppUser stored = users.findByEmailIgnoreCase("avery@example.test").orElseThrow();
        assertEquals("+1 555 010 2222", stored.getPhone());
        assertNotEquals("long-demo-password", stored.getPassword());
        assertTrue(passwordEncoder.matches("long-demo-password", stored.getPassword()));

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth((String) body.get("token"));
        ResponseEntity<Map> me = http.exchange(url("/api/me"), HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        assertEquals(HttpStatus.OK, me.getStatusCode());
        assertEquals("avery@example.test", me.getBody().get("email"));
    }

    @Test
    void allThreeRolesCanRegisterLoginAndUseOnlyTheirAuthorizedApis() {
        String[] roles = {"PATIENT", "CARDIOLOGIST", "ADMIN"};
        String[] emails = {"registered-patient@example.test", "registered-doctor@example.test", "registered-admin@example.test"};
        String password = "registration-test-password";
        String[] tokens = new String[roles.length];

        for (int i = 0; i < roles.length; i++) {
            Map<String, Object> input = Map.of(
                "name", "Registered " + roles[i],
                "email", emails[i],
                "phone", "+1555010010" + i,
                "password", password,
                "role", roles[i]);
            ResponseEntity<Map> response = http.postForEntity(url("/api/auth/register"), input, Map.class);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertInstanceOf(String.class, response.getBody().get("token"));
            Map<?, ?> returnedUser = (Map<?, ?>) response.getBody().get("user");
            assertEquals(roles[i], returnedUser.get("role"));

            AppUser stored = users.findByEmailIgnoreCase(emails[i]).orElseThrow();
            assertEquals(Role.valueOf(roles[i]), stored.getRole());
            assertTrue(passwordEncoder.matches(password, stored.getPassword()));
            tokens[i] = login(emails[i], password, roles[i]);
        }

        assertEquals(HttpStatus.FORBIDDEN.value(), getStatusWithToken("/api/doctor/patients", tokens[0]));
        assertEquals(HttpStatus.FORBIDDEN.value(), getStatusWithToken("/api/admin/users", tokens[0]));
        assertEquals(HttpStatus.OK.value(), getStatusWithToken("/api/doctor/patients", tokens[1]));
        assertEquals(HttpStatus.FORBIDDEN.value(), getStatusWithToken("/api/admin/users", tokens[1]));
        assertEquals(HttpStatus.FORBIDDEN.value(), getStatusWithToken("/api/doctor/patients", tokens[2]));
        assertEquals(HttpStatus.OK.value(), getStatusWithToken("/api/admin/users", tokens[2]));
    }

    @Test
    void allRolesCanLoginAndBackendEnforcesRolePermissions() {
        users.save(new AppUser("Patient", "patient@test.example", "+15550100001", passwordEncoder.encode("patient-password"), Role.PATIENT));
        users.save(new AppUser("Cardiologist", "doctor@test.example", "+15550100002", passwordEncoder.encode("doctor-password"), Role.CARDIOLOGIST));
        users.save(new AppUser("Admin", "admin@test.example", "+15550100003", passwordEncoder.encode("admin-password"), Role.ADMIN));

        String patientToken = login("patient@test.example", "patient-password", "PATIENT");
        String doctorToken = login("doctor@test.example", "doctor-password", "CARDIOLOGIST");
        String adminToken = login("admin@test.example", "admin-password", "ADMIN");

        assertEquals(HttpStatus.FORBIDDEN.value(), getStatusWithToken("/api/admin/users", doctorToken));
        assertEquals(HttpStatus.OK.value(), getStatusWithToken("/api/admin/users", adminToken));
        assertEquals(HttpStatus.FORBIDDEN.value(), getStatusWithToken("/api/doctor/patients", patientToken));
        assertEquals(HttpStatus.OK.value(), getStatusWithToken("/api/doctor/patients", doctorToken));
    }

    @Test
    void registrationRejectsInvalidPhoneAndUnknownRole() {
        Map<String, Object> invalidPhone = Map.of("name", "Avery", "email", "avery2@example.test", "phone", "bad",
            "password", "long-demo-password", "role", "PATIENT");
        ResponseEntity<String> phoneResponse = http.postForEntity(url("/api/auth/register"), invalidPhone, String.class);
        assertEquals(HttpStatus.BAD_REQUEST, phoneResponse.getStatusCode());

        Map<String, Object> unknownRole = Map.of("name", "Avery", "email", "avery3@example.test", "phone", "+15550100004",
            "password", "long-demo-password", "role", "OWNER");
        ResponseEntity<String> roleResponse = http.postForEntity(url("/api/auth/register"), unknownRole, String.class);
        assertEquals(HttpStatus.BAD_REQUEST, roleResponse.getStatusCode());
    }

    private String login(String email, String password, String role) {
        ResponseEntity<Map> response = http.postForEntity(url("/api/auth/login"), Map.of("email", email, "password", password), Map.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(role, ((Map<?, ?>) response.getBody().get("user")).get("role"));
        return (String) response.getBody().get("token");
    }

    private int getStatusWithToken(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(token);
        return http.exchange(url(path), HttpMethod.GET, new HttpEntity<>(headers), String.class).getStatusCode().value();
    }
}
