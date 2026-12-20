package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getIncludedProtocols_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // The configuration class extends ContextAwareBase and expects a context.
        configuration.setContext(new ContextBase());
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSimpleProtocolValues() {
        return Stream.of(// Explicitly set to null
        arguments("Explicitly set to null should return null", null, null), // Explicitly set to empty string
        arguments("Explicitly set to empty string should return empty string", "", ""), // Single protocol value
        arguments("Single protocol value should be returned unchanged", "TLSv1.2", "TLSv1.2"), // Multiple comma‑separated protocols
        arguments("Multiple comma‑separated protocols should be returned unchanged", "TLSv1.1,TLSv1.2,SSLv3", "TLSv1.1,TLSv1.2,SSLv3"), // Whitespace handling
        arguments("Leading/trailing whitespace must be preserved", " TLSv1.2 , TLSv1.3 ", " TLSv1.2 , TLSv1.3 "), // Non‑comma delimiter handling – semicolon
        arguments("Semicolon‑separated list must be stored unchanged", "TLSv1.2;TLSv1.3", "TLSv1.2;TLSv1.3"), // Non‑comma delimiter handling – pipe
        arguments("Pipe‑separated list must be stored unchanged", "TLSv1.2|TLSv1.3|SSLv3", "TLSv1.2|TLSv1.3|SSLv3"), // Long string handling (short example from spec)
        arguments("Trailing comma should be preserved", "TLSv1.2,", "TLSv1.2,"), // Unicode characters – check‑mark
        arguments("Unicode check‑mark must be preserved", "TLS✓", "TLS✓"), // Unicode characters – emojis
        arguments("Emoji characters must be preserved", "TLS🚀,TLS🔒", "TLS🚀,TLS🔒"), // Duplicate entries
        arguments("Duplicate protocol entries must be preserved", "TLSv1.2,TLSv1.2,SSLv3", "TLSv1.2,TLSv1.2,SSLv3"));
    }

    @Test
    void getIncludedProtocols_returnsNullWhenNotSet() {
        // Given: a freshly created configuration (setUp already performed)
        // When
        String result = configuration.getIncludedProtocols();
        // Then
        assertNull(result, "includedProtocols should be null before any setter is invoked");
    }

    @Test
    void getIncludedProtocols_returnsValueSetBySetter() {
        // Given
        String protocols = "TLSv1.2, TLSv1.3";
        // When
        configuration.setIncludedProtocols(protocols);
        String result = configuration.getIncludedProtocols();
        // Then
        assertEquals(protocols, result, "includedProtocols getter should return the exact value supplied to the setter");
    }

    @Test
    void getIncludedProtocols_isIndependentFromOtherSetters() {
        // Given
        configuration.setExcludedProtocols("SSLv3");
        configuration.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_256_CBC_SHA");
        // When
        String resultBefore = configuration.getIncludedProtocols();
        configuration.setIncludedProtocols("TLSv1.2");
        String resultAfter = configuration.getIncludedProtocols();
        // Then
        assertNull(resultBefore, "Getter should be null before the setter is called");
        assertEquals("TLSv1.2", resultAfter, "Getter should reflect the value set by setIncludedProtocols");
    }

    /**
     * Covers:
     * - Explicitly set to null
     * - Explicitly set to empty string
     * - Single protocol value
     * - Multiple comma‑separated protocols
     * - Whitespace handling
     * - Non‑comma delimiter handling (semicolon, pipe)
     * - Long string handling (short example from spec)
     * - Unicode characters (check‑mark, emojis)
     * - Duplicate entries
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("provideSimpleProtocolValues")
    void getIncludedProtocols_variousSimpleScenarios(String description, String valueToSet, String expectedResult) {
        // When
        configuration.setIncludedProtocols(valueToSet);
        String actual = configuration.getIncludedProtocols();
        // Then
        assertEquals(expectedResult, actual, description);
    }

    @Test
    void getIncludedProtocols_overwritesPreviousValue() {
        // First set
        configuration.setIncludedProtocols("TLSv1.1");
        // Overwrite with a new value
        configuration.setIncludedProtocols("TLSv1.2");
        String actual = configuration.getIncludedProtocols();
        assertEquals("TLSv1.2", actual, "The last call to setIncludedProtocols should overwrite the previous value");
    }

    @Test
    void getIncludedProtocols_unaffectedByExcludedCipherSuites() {
        // Set the included protocols first
        configuration.setIncludedProtocols("TLSv1.2");
        // Invoke an unrelated setter
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        String actual = configuration.getIncludedProtocols();
        assertEquals("TLSv1.2", actual, "Calling setExcludedCipherSuites must not change the stored includedProtocols value");
    }

    @Test
    void getIncludedProtocols_unaffectedByHostnameVerification() {
        // Set the included protocols first
        configuration.setIncludedProtocols("TLSv1.2");
        // Change an unrelated property
        configuration.setHostnameVerification(true);
        String actual = configuration.getIncludedProtocols();
        assertEquals("TLSv1.2", actual, "Changing hostname verification must not affect the stored includedProtocols value");
    }
}
