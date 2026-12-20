package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getExcludedCipherSuites_Test {

    /**
     * Instance of the class under test.
     */
    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // The configuration class extends ContextAwareBase, which requires a context.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        configuration = null;
    }

    /**
     * Provides a stream of arguments: (valueToSet, expectedResult, description).
     */
    private static Stream<Arguments> provideExcludedCipherSuitesValues() {
        return Stream.of(// Default behavior – already covered by a dedicated test, but kept for completeness
        Arguments.of(null, null, "Default behavior – no value set, expect null"), // Single cipher suite
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA", "Single cipher suite"), // Multiple cipher suites
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "Multiple cipher suites"), // Empty string
        Arguments.of("", "", "Empty string should be returned as‑is"), // Whitespace string
        Arguments.of("   ", "   ", "Whitespace‑only string should be returned unchanged"), // Null after explicit set
        Arguments.of(null, null, "Explicit null should reset the field to null"));
    }

    @Test
    @DisplayName("Getter returns null when no value has been set")
    void getExcludedCipherSuites_returnsNullByDefault() {
        // Given – no call to setExcludedCipherSuites()
        // When
        String result = configuration.getExcludedCipherSuites();
        // Then
        assertNull(result, "Expected excludedCipherSuites to be null before any setter invocation");
    }

    @Test
    @DisplayName("Getter returns the exact value supplied to the setter")
    void getExcludedCipherSuites_returnsValueSetBySetter() {
        // Given
        String expected = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        configuration.setExcludedCipherSuites(expected);
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, "The getter should return the same string that was provided to the setter");
    }

    @Test
    @DisplayName("Getter returns an empty string when an empty string is set")
    void getExcludedCipherSuites_returnsEmptyStringWhenSetEmpty() {
        // Given
        String expected = "";
        configuration.setExcludedCipherSuites(expected);
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, "The getter should correctly return an empty string when that is what was set");
    }

    @Test
    @DisplayName("Getter is unaffected by other configuration settings")
    void getExcludedCipherSuites_isIndependentFromOtherSetters() {
        // Given – set several unrelated properties
        configuration.setIncludedCipherSuites("A,B");
        configuration.setIncludedProtocols("TLSv1.2,TLSv1.3");
        configuration.setHostnameVerification(true);
        configuration.setNeedClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(Boolean.FALSE);
        // Also set excludedCipherSuites
        String expected = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
        configuration.setExcludedCipherSuites(expected);
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, "The getter should return the value set for excludedCipherSuites regardless of other properties");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExcludedCipherSuitesValues")
    void getExcludedCipherSuites_variousInputs(String toSet, String expected, String description) {
        // Given – optionally set a value (null means we skip the setter)
        if (toSet != null) {
            configuration.setExcludedCipherSuites(toSet);
        } else {
            // Explicitly reset to null to mimic setExcludedCipherSuites(null)
            configuration.setExcludedCipherSuites(null);
        }
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, () -> "Getter should return expected value for case: " + description);
    }

    @Test
    @DisplayName("Getter reflects the most recent assignment (override)")
    void getExcludedCipherSuites_overrideValue() {
        // First assignment
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        // Override with a different value
        String expected = "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384";
        configuration.setExcludedCipherSuites(expected);
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, "Getter must reflect the latest value set via the setter");
    }
}