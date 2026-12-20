package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are needed but keep the annotation as in the template
@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getPassword_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance – not strictly required but clarifies intent
        factoryBean = null;
    }

    /**
     * Supplies the test data for {@link #getPassword_behaviour(String, String, String)}.
     *
     * @return a stream of arguments: description, password to set (or null), expected result
     */
    private static Stream<Arguments> passwordScenarios() {
        return Stream.of(// Case 1: password field is never set (null) → default password
        Arguments.of("When the password field has never been set (null), getPassword() should return the default keystore password", null, SSL.DEFAULT_KEYSTORE_PASSWORD), // Case 2: a concrete non‑null password is set
        Arguments.of("After setting a non‑null password via setPassword(\"mySecretPass\"), getPassword() must return the exact value", "mySecretPass", "mySecretPass"), // Case 3: password is explicitly set to the empty string
        Arguments.of("When the password is explicitly set to an empty string, getPassword() should return the empty string", "", ""));
    }

    /**
     * When no password has been set, {@code getPassword()} should return the
     * default password defined in {@link SSL#DEFAULT_KEYSTORE_PASSWORD}.
     */
    @Test
    void getPassword_returnsDefaultWhenPasswordIsNull() {
        // given: a newly created factory bean with no password set (default state)
        // when
        String actual = factoryBean.getPassword();
        // then
        assertNotNull(actual, "Password should never be null");
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, actual, "When password is not set, the default password must be returned");
    }

    /**
     * When a password is explicitly set via {@code setPassword()}, {@code getPassword()}
     * must return exactly that value.
     */
    @Test
    void getPassword_returnsExplicitlySetValue() {
        // given
        String expected = "mySecretPassphrase123!";
        factoryBean.setPassword(expected);
        // when
        String actual = factoryBean.getPassword();
        // then
        assertEquals(expected, actual, "The password returned by getPassword() should match the value set via setPassword()");
    }

    /**
     * Parameterized test covering all password‑retrieval scenarios.
     *
     * @param description human‑readable description of the scenario (used only for readability)
     * @param passwordToSet value passed to {@code setPassword}; {@code null} means "do not call setPassword"
     * @param expected      the value that {@code getPassword()} should return
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("passwordScenarios")
    void getPassword_behaviour(String description, String passwordToSet, String expected) {
        // given: optionally set a password according to the test case
        if (passwordToSet != null) {
            factoryBean.setPassword(passwordToSet);
        }
        // when: retrieve the password
        String actual = factoryBean.getPassword();
        // then: verify the result matches the expectation
        assertNotNull(actual, "Password should never be null");
        assertEquals(expected, actual, () -> "Unexpected password for scenario: " + description);
    }
}