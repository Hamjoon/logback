package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LoginAuthenticator_getPasswordAuthentication_Test {

    // ---------------------------------------------------------------------
    private static final String USERNAME = "testUser";

    private static final String PASSWORD = "testPass";

    // ---------------------------------------------------------------------
    private LoginAuthenticator authenticator;

    // ---------------------------------------------------------------------
    private static final String DEFAULT_USERNAME = "defaultUser";

    private static final String DEFAULT_PASSWORD = "defaultPass";

    @BeforeEach
    void setupBeforeEach() {
        // The LoginAuthenticator class does not have a no‑arg constructor.
        // Use the required (String username, String password) constructor.
        authenticator = new LoginAuthenticator(DEFAULT_USERNAME, DEFAULT_PASSWORD);
        // Initialise with deterministic values; each test case will overwrite
        // them with the values it needs.
        authenticator.username = DEFAULT_USERNAME;
        authenticator.password = DEFAULT_PASSWORD;
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        authenticator = null;
    }

    /**
     * Supplies all credential combinations defined in the JSON test cases.
     *
     * @return a stream of arguments for the parameterized test.
     */
    private static Stream<Arguments> provideCredentials() {
        return Stream.of(// Typical non‑empty credentials.
        Arguments.of("john.doe", "s3cr3t!", "john.doe", "s3cr3t!"), // Both username and password are empty strings.
        Arguments.of("", "", "", ""), // Both fields are null.
        Arguments.of(null, null, null, null), // Username non‑null, password null.
        Arguments.of("admin", null, "admin", null), // Username null, password non‑null.
        Arguments.of(null, "p@$$w0rd", null, "p@$$w0rd"), // Unicode characters.
        Arguments.of("用户", "密码", "用户", "密码"), // Extremely long strings.
        Arguments.of("aVeryLongUsernameThatExceedsTypicalLengths..........................................", "aVeryLongPasswordThatExceedsTypicalLengths..........................................", "aVeryLongUsernameThatExceedsTypicalLengths..........................................", "aVeryLongPasswordThatExceedsTypicalLengths.........................................."));
    }

    // ---------------------------------------------------------------------
    @Test
    void getPasswordAuthentication_returnsPasswordAuthenticationWithProvidedCredentials() {
        // Set the fields to the values expected by the assertions.
        authenticator.username = USERNAME;
        authenticator.password = PASSWORD;
        // When
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();
        // Then
        assertNotNull(pa, "PasswordAuthentication should not be null");
        assertEquals(USERNAME, pa.getUserName(), "Username returned by PasswordAuthentication should match the one supplied to the authenticator");
        assertEquals(PASSWORD, pa.getPassword(), "Password returned by PasswordAuthentication should match the one supplied to the authenticator");
    }

    /**
     * Executes the {@code getPasswordAuthentication()} method with a variety of
     * username / password combinations, including nulls, empty strings,
     * Unicode characters and very long strings.
     *
     * @param username          value to assign to {@code authenticator.username}
     * @param password          value to assign to {@code authenticator.password}
     * @param expectedUserName  the expected result of {@code PasswordAuthentication#getUserName()}
     * @param expectedPassword  the expected result of {@code PasswordAuthentication#getPassword()}
     */
    @ParameterizedTest(name = "[{index}] username={0}, password={1}")
    @MethodSource("provideCredentials")
    void getPasswordAuthentication_variousInputs(String username, String password, String expectedUserName, String expectedPassword) {
        // -------------------------------------------------
        // Given – set the fields on the authenticator.
        // -------------------------------------------------
        authenticator.username = username;
        authenticator.password = password;
        // -------------------------------------------------
        // When – invoke the method under test.
        // -------------------------------------------------
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();
        // -------------------------------------------------
        // Then – verify that the returned object mirrors the inputs.
        // -------------------------------------------------
        assertNotNull(pa, "PasswordAuthentication should never be null");
        assertEquals(expectedUserName, pa.getUserName(), "Returned username should match the one supplied to the authenticator");
        assertEquals(expectedPassword, pa.getPassword(), "Returned password should match the one supplied to the authenticator");
    }
}
