package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;
import org.mockito.junit.jupiter.MockitoExtension;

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
        // No per‑test cleanup required
        factoryBean = null;
    }

    /**
     * Supplies the arguments for {@link #getPassword_variousScenarios}.
     *
     * Each {@code Arguments} entry contains:
     * <ol>
     *   <li>List of values to feed into {@code setPassword} (null is represented by a Java null).</li>
     *   <li>Expected result from {@code getPassword()} – either a literal string or the placeholder
     *       {@code "SSL.DEFAULT_KEYSTORE_PASSWORD"} which is resolved at runtime.</li>
     *   <li>Human‑readable description (used as the display name of the parameterized test).</li>
     * </ol>
     */
    private static Stream<Arguments> provideGetPasswordCases() {
        // Helper to create a List<String> from varargs (allows null values)
        java.util.function.Function<String[], List<String>> listOf = arr -> Arrays.asList(arr);
        return Stream.of(// Empty string case
        Arguments.of(listOf.apply(new String[] { "" }), "", "Password set to an empty string should be returned unchanged."), // Reset to null after having a value
        Arguments.of(listOf.apply(new String[] { null }), "SSL.DEFAULT_KEYSTORE_PASSWORD", "Password reset to null should fall back to the default keystore password."), // Whitespace-only password
        Arguments.of(listOf.apply(new String[] { "   " }), "   ", "Password consisting only of whitespace characters must be returned as‑is."), // Very long password (256 characters)
        Arguments.of(listOf.apply(new String[] { generateLongString(256) }), generateLongString(256), "Very long password (256 chars) must be returned unchanged."), // Special characters
        Arguments.of(listOf.apply(new String[] { "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~" }), "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "Password containing a mixture of special characters should be returned unchanged."), // Unicode characters (including emoji)
        Arguments.of(listOf.apply(new String[] { "pässwörd🔑" }), "pässwörd🔑", "Password with Unicode characters and an emoji must be preserved."), // Multiple successive non‑null sets – last one wins
        Arguments.of(listOf.apply(new String[] { "firstPass", "secondPass" }), "secondPass", "When setPassword is called twice with non‑null values, the last value should be returned."), // Empty string followed by null – should fall back to default
        Arguments.of(listOf.apply(new String[] { "", null }), "SSL.DEFAULT_KEYSTORE_PASSWORD", "Empty string then null should result in the default password."));
    }

    /**
     * Utility method to generate a string consisting of {@code length} repetitions of the character 'a'.
     *
     * @param length desired length of the generated string
     * @return a string of the specified length
     */
    private static String generateLongString(int length) {
        char[] chars = new char[length];
        Arrays.fill(chars, 'a');
        return new String(chars);
    }

    @Test
    void getPassword_returnsDefaultWhenPasswordIsNull() {
        // Given: a newly created factory bean (password is null by default)
        // When
        String password = factoryBean.getPassword();
        // Then
        assertNotNull(password, "Password should never be null");
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, password, "When password is not set, the default keystore password must be returned");
    }

    @Test
    void getPassword_returnsExplicitlySetValue() {
        // Given
        String explicitPassword = "mySecretPassphrase";
        factoryBean.setPassword(explicitPassword);
        // When
        String password = factoryBean.getPassword();
        // Then
        assertEquals(explicitPassword, password, "When a password is set, getPassword() must return the exact value that was set");
    }

    /**
     * Parameterized test that iterates over a comprehensive set of scenarios
     * derived from the JSON test case description.
     *
     * @param setValues   ordered list of values passed to {@code setPassword}
     * @param expected    the expected result from {@code getPassword()}
     * @param description textual description used as the test display name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideGetPasswordCases")
    void getPassword_variousScenarios(List<String> setValues, String expected, String description) {
        // Apply each setPassword call in the order defined by the test case
        for (String value : setValues) {
            factoryBean.setPassword(value);
        }
        // Retrieve the password
        String actual = factoryBean.getPassword();
        // Determine the expected value – if the test expects the default constant,
        // replace the placeholder with the real constant for comparison.
        String expectedValue = expected.equals("SSL.DEFAULT_KEYSTORE_PASSWORD") ? SSL.DEFAULT_KEYSTORE_PASSWORD : expected;
        assertEquals(expectedValue, actual, "Failed scenario: " + description);
    }
}