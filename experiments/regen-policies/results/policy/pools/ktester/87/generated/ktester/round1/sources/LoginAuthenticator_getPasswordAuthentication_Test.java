package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LoginAuthenticator_getPasswordAuthentication_Test {

    private static final String USERNAME = "testUser";

    private static final String PASSWORD = "testPass";

    private LoginAuthenticator authenticator;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with known credentials.
        authenticator = new LoginAuthenticator(USERNAME, PASSWORD);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection.
        authenticator = null;
    }

    /**
     * Supplies the test data for {@link #getPasswordAuthentication_variousInputs(String, String, String)}.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>username</li>
     *   <li>password</li>
     *   <li>human‑readable description (used only for the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideCredentials() {
        return Stream.of(// Standard case: both non‑null, non‑empty
        Arguments.of("alice", "s3cr3t", "Standard case – non‑null, non‑empty strings"), // Username null, password valid
        Arguments.of(null, "anyPass", "Username null, password non‑null"), // Password null, username valid
        Arguments.of("bob", null, "Password null, username non‑null"), // Both null
        Arguments.of(null, null, "Both username and password are null"), // Both empty strings
        Arguments.of("", "", "Both username and password are empty strings"));
    }

    @Test
    void getPasswordAuthentication_returnsPasswordAuthenticationWithCorrectCredentials() {
        // given – the authenticator is already created in @BeforeEach
        // when
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();
        // then
        assertNotNull(pa, "PasswordAuthentication should not be null");
        assertEquals(USERNAME, pa.getUserName(), "Username should match the one provided to the constructor");
        assertEquals(PASSWORD, pa.getPassword(), "Password should match the one provided to the constructor");
    }

    /**
     * Parameterised test that validates the handling of various combinations of
     * {@code username} and {@code password} values, including {@code null} and empty strings.
     */
    @ParameterizedTest(name = "[{index}] username=''{0}'', password=''{1}'' → {2}")
    @MethodSource("provideCredentials")
    void getPasswordAuthentication_variousInputs(String username, String password, String description) {
        // Arrange – create a fresh authenticator with the supplied parameters
        LoginAuthenticator localAuth = new LoginAuthenticator(username, password);
        // Act
        PasswordAuthentication pa = localAuth.getPasswordAuthentication();
        // Assert – the returned object must contain exactly the same values
        assertNotNull(pa, "PasswordAuthentication must never be null");
        assertEquals(username, pa.getUserName(), "Username should be forwarded unchanged");
        assertEquals(password, pa.getPassword(), "Password should be forwarded unchanged");
    }

    /**
     * Verifies that each invocation of {@link LoginAuthenticator#getPasswordAuthentication()}
     * returns a *new* {@link PasswordAuthentication} instance (i.e. no caching/reuse).
     */
    @Test
    void getPasswordAuthentication_returnsDistinctInstancesOnSuccessiveCalls() {
        // Arrange – use a known, non‑null credential pair
        LoginAuthenticator localAuth = new LoginAuthenticator("charlie", "pwd1");
        // Act – invoke twice
        PasswordAuthentication first = localAuth.getPasswordAuthentication();
        PasswordAuthentication second = localAuth.getPasswordAuthentication();
        // Assert – both objects contain the expected values
        assertNotNull(first);
        assertNotNull(second);
        assertEquals("charlie", first.getUserName());
        assertEquals("pwd1", first.getPassword());
        assertEquals("charlie", second.getUserName());
        assertEquals("pwd1", second.getPassword());
        // Crucial check – they must be different objects (different references)
        assertNotSame(first, second, "Each call should produce a distinct PasswordAuthentication instance");
    }
}