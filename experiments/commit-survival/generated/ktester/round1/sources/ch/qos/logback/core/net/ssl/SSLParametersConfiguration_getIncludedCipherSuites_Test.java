package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getIncludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    /* --------------------------------------------------------------------- *
     *  Helper class to make the parameterised test signature tidy            *
     * --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String input;

        final String expected;

        // true when we actually called the setter
        final boolean inputProvided;

        ArgumentsHolder(String input, String expected) {
            this.input = input;
            this.expected = expected;
            // If the JSON case is "newly created and no value set", we treat it as not calling the setter.
            this.inputProvided = !(input == null && expected == null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        configuration = new SSLParametersConfiguration();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance – not strictly required but makes the intent clear.
        configuration = null;
    }

    /**
     * Provides a stream of arguments: each element contains the value to pass
     * to {@code setIncludedCipherSuites} and the expected result from the getter.
     * The {@code description} field from the JSON is kept as a comment for
     * readability.
     */
    private static Stream<ArgumentsHolder> includedCipherSuitesProvider() {
        return Stream.of(// When the SSLParametersConfiguration instance is newly created and no value has been set,
        // getIncludedCipherSuites() should return null.
        new ArgumentsHolder(null, null), // After calling setIncludedCipherSuites() with a non‑empty cipher suite string,
        // getIncludedCipherSuites() should return the exact same string.
        new ArgumentsHolder("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"), // When an empty string is set via setIncludedCipherSuites(),
        // getIncludedCipherSuites() should return an empty string (not null).
        new ArgumentsHolder("", ""), // If setIncludedCipherSuites() is called with null,
        // the internal field should be cleared and getIncludedCipherSuites() must return null.
        new ArgumentsHolder(null, null));
    }

    @Test
    void shouldReturnNullWhenIncludedCipherSuitesNotSet() {
        // Given: a freshly created configuration (no call to setIncludedCipherSuites)
        // When:
        String result = configuration.getIncludedCipherSuites();
        // Then:
        assertNull(result, "includedCipherSuites should be null when not configured");
    }

    @Test
    void shouldReturnExactValueAfterSettingIncludedCipherSuites() {
        // Given:
        String expected = "TLS_AES_128_GCM_SHA256, TLS_AES_256_GCM_SHA384";
        configuration.setIncludedCipherSuites(expected);
        // When:
        String actual = configuration.getIncludedCipherSuites();
        // Then:
        assertEquals(expected, actual, "getIncludedCipherSuites should return the exact string that was set via setIncludedCipherSuites");
    }

    @Test
    void shouldPreserveWhitespaceAndCommasExactly() {
        // Given a string that contains irregular whitespace and commas
        String expected = "  A ,B,   C , D  ";
        configuration.setIncludedCipherSuites(expected);
        // When:
        String actual = configuration.getIncludedCipherSuites();
        // Then:
        assertEquals(expected, actual, "The getter must return the raw value without any trimming or modification");
    }

    @ParameterizedTest
    @MethodSource("includedCipherSuitesProvider")
    void shouldHandleVariousSetValues(ArgumentsHolder holder) {
        // Given: optional pre‑condition – if the test case wants to simulate the
        // "not set at all" situation we simply skip the setter.
        if (holder.inputProvided) {
            configuration.setIncludedCipherSuites(holder.input);
        }
        // When:
        String result = configuration.getIncludedCipherSuites();
        // Then:
        assertEquals(holder.expected, result, () -> String.format("For input [%s] expected [%s] but got [%s]", holder.input, holder.expected, result));
    }

    /**
     * Verifies that invoking the getter on a *null* reference throws
     * {@link NullPointerException}. This mirrors the JSON case
     * {@code getIncludedCipherSuites_NullInstance}.
     */
    @Test
    void shouldThrowNPEWhenInstanceIsNull() {
        SSLParametersConfiguration nullConfig = null;
        // Use a lambda so the NPE is thrown when the lambda is executed,
        // not when the method reference is created.
        assertThrows(NullPointerException.class, () -> nullConfig.getIncludedCipherSuites(), "Calling getIncludedCipherSuites() on a null reference must throw NPE");
    }
}
