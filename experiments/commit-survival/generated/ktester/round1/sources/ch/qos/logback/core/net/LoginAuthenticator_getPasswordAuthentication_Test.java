package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LoginAuthenticator_getPasswordAuthentication_Test {

    private static final String USERNAME = "testUser";

    private static final String PASSWORD = "testPass";

    private LoginAuthenticator authenticator;

    @BeforeEach
    void setupBeforeEach() {
        // The LoginAuthenticator class does not have a no‑arg constructor.
        // Use the available two‑argument constructor (username, password) with
        // placeholder values; the actual values will be injected via reflection
        // in each test case.
        authenticator = new LoginAuthenticator("", "");
    }

    @AfterEach
    void teardownAfterEach() {
        authenticator = null;
    }

    /**
     * Helper that uses reflection to set a (package‑private) field on the target object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Supplies the different credential combinations required by the test suite.
     *
     * @return a stream of arguments: username, password, description
     */
    private static Stream<Arguments> provideCredentials() {
        String longUser = "a".repeat(500);
        String longPass = "b".repeat(500);
        return Stream.of(// Standard case: both username and password are non‑empty regular strings.
        Arguments.of("alice", "secret", "Standard case: non‑empty regular strings"), // Empty strings: verifies that the method forwards empty credentials without alteration.
        Arguments.of("", "", "Empty strings"), // Null values: ensures that the method can handle null fields (PasswordAuthentication permits null).
        Arguments.of(null, null, "Null values"), // Special characters: checks that symbols and punctuation are preserved.
        Arguments.of("user!@#$", "p@$$w0rd!", "Special characters"), // Very long strings: validates that large inputs are passed through unchanged.
        Arguments.of(longUser, longPass, "Very long strings (500 chars each)"));
    }

    /**
     * Utility wrapper that swallows reflection exceptions for the simple
     * constant‑based test above – failures will surface as test failures.
     */
    private static void setFieldQuietly(Object target, String fieldName, Object value) {
        try {
            setField(target, fieldName, value);
        } catch (Exception e) {
            fail("Failed to set field via reflection: " + e.getMessage());
        }
    }

    @Test
    void getPasswordAuthentication_returnsPasswordAuthenticationWithProvidedCredentials() {
        // GIVEN: set known credentials via reflection
        setFieldQuietly(authenticator, "username", USERNAME);
        setFieldQuietly(authenticator, "password", PASSWORD);
        // WHEN: the password authentication is requested
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();
        // THEN: the returned object contains the same username and password
        assertNotNull(pa, "PasswordAuthentication should not be null");
        assertEquals(USERNAME, pa.getUserName(), "Username should match the one supplied to the authenticator");
        assertEquals(PASSWORD, pa.getPassword(), "Password should match the one supplied to the authenticator");
    }

    /**
     * Parameterized test that verifies {@link LoginAuthenticator#getPasswordAuthentication()}
     * returns a {@link PasswordAuthentication} containing exactly the username and password
     * that were set on the authenticator.
     *
     * @param username   the username to set (may be null or empty)
     * @param password   the password to set (may be null or empty)
     * @param description a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideCredentials")
    void getPasswordAuthentication_variousInputs(String username, String password, String description) throws Exception {
        // ------------------------------------------------------------
        // Arrange: inject the supplied credentials into the authenticator
        // ------------------------------------------------------------
        setField(authenticator, "username", username);
        setField(authenticator, "password", password);
        // ------------------------------------------------------------
        // Act: request the PasswordAuthentication object
        // ------------------------------------------------------------
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();
        // ------------------------------------------------------------
        // Assert: the returned object mirrors the injected values
        // ------------------------------------------------------------
        assertNotNull(pa, "PasswordAuthentication should never be null");
        assertEquals(username, pa.getUserName(), "Returned username should match the one set on the authenticator");
        assertEquals(password, pa.getPassword(), "Returned password should match the one set on the authenticator");
    }
}
