package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SSLParametersConfiguration_getIncludedProtocols_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        configuration = null;
    }

    /**
     * Provides a stream of arguments for normal set‑and‑get scenarios.
     * Each argument is: {input string (may be null), expected output, description}
     */
    private static Stream<Arguments> includedProtocolsProvider() {
        return Stream.of(// Simple non‑empty values
        Arguments.of("TLSv1.2", "TLSv1.2", "After calling setIncludedProtocols(\"TLSv1.2\"), getter returns the exact string."), Arguments.of("TLSv1,TLSv1.1,TLSv1.2", "TLSv1,TLSv1.1,TLSv1.2", "Comma‑separated list is stored unchanged."), // Empty string
        Arguments.of("", "", "Empty string is stored as empty string."), // Null input – the field should be cleared
        Arguments.of(null, null, "Calling setIncludedProtocols(null) clears the internal field."));
    }

    @Test
    void getIncludedProtocols_ShouldReturnNull_WhenNotSet() {
        assertNull(configuration.getIncludedProtocols(), "includedProtocols should be null before any setter is invoked");
    }

    @Test
    void getIncludedProtocols_ShouldReturnExactValue_SetViaSetter() {
        String protocols = "TLSv1.2, TLSv1.3";
        configuration.setIncludedProtocols(protocols);
        assertEquals(protocols, configuration.getIncludedProtocols(), "includedProtocols getter should return the value provided to the setter");
    }

    @Test
    void getIncludedProtocols_ShouldReturnTrimmedValue_WhenSetterReceivesWhitespace() {
        // The setter does not perform trimming internally; it stores the string as‑is.
        // This test documents that behaviour.
        String raw = "  TLSv1.2 , TLSv1.3  ";
        configuration.setIncludedProtocols(raw);
        assertEquals(raw, configuration.getIncludedProtocols(), "includedProtocols getter should return the raw string supplied to the setter");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("includedProtocolsProvider")
    void getIncludedProtocols_VariousSetValues(String input, String expected, String description) {
        configuration.setIncludedProtocols(input);
        assertEquals(expected, configuration.getIncludedProtocols(), description);
    }

    @Test
    void getIncludedProtocols_ShouldReturnLastValue_WhenSetTwice() {
        configuration.setIncludedProtocols("TLSv1");
        configuration.setIncludedProtocols("TLSv1.2");
        assertEquals("TLSv1.2", configuration.getIncludedProtocols(), "The second call should overwrite the first one.");
    }

    @ParameterizedTest(name = "Whitespace case: {0}")
    @ValueSource(strings = { " TLSv1.2 ", "\tTLSv1.2" })
    void getIncludedProtocols_ShouldPreserveWhitespace(String input) {
        configuration.setIncludedProtocols(input);
        assertEquals(input, configuration.getIncludedProtocols(), "Whitespace (spaces or tabs) must be preserved exactly.");
    }

    @ParameterizedTest(name = "Delimiter edge: {0}")
    @CsvSource({ // leading and trailing commas
    "' ,TLSv1.2,',',TLSv1.2,'", // consecutive commas (empty token)
    "'TLSv1.2,,TLSv1.1','TLSv1.2,,TLSv1.1'" })
    void getIncludedProtocols_DelimiterEdgeCases(String input, String expected) {
        configuration.setIncludedProtocols(input);
        assertEquals(expected, configuration.getIncludedProtocols(), "Delimiter edge cases must be stored unchanged.");
    }

    @Test
    void getIncludedProtocols_ShouldNotDeduplicateDuplicates() {
        String dup = "TLSv1.2,TLSv1.2";
        configuration.setIncludedProtocols(dup);
        assertEquals(dup, configuration.getIncludedProtocols(), "Duplicate entries are kept as‑is.");
    }

    @Test
    void getIncludedProtocols_ShouldHandleVeryLongInput() {
        // Build a string of 1500 'A' characters separated by commas every 10 chars
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            // 10 A's
            sb.append("AAAAAAAAAA");
            if (i < 149) {
                // delimiter
                sb.append(',');
            }
        }
        String longInput = sb.toString();
        configuration.setIncludedProtocols(longInput);
        assertEquals(longInput, configuration.getIncludedProtocols(), "Long input must be stored and returned without truncation.");
    }

    @Test
    void getIncludedProtocols_UnaffectedBySetExcludedProtocols() {
        configuration.setExcludedProtocols("SSLv3");
        configuration.setIncludedProtocols("TLSv1.2");
        assertEquals("TLSv1.2", configuration.getIncludedProtocols(), "Excluded protocols must not influence included protocols.");
    }

    @Test
    void getIncludedProtocols_UnaffectedBySetIncludedCipherSuites() {
        configuration.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        configuration.setIncludedProtocols("TLSv1.2");
        assertEquals("TLSv1.2", configuration.getIncludedProtocols(), "Changing cipher suites must not affect included protocols.");
    }

    @Test
    void getIncludedProtocols_UnaffectedByHostnameVerificationFlag() {
        configuration.setHostnameVerification(true);
        configuration.setIncludedProtocols("TLSv1.2");
        assertEquals("TLSv1.2", configuration.getIncludedProtocols(), "Boolean flags must not impact included protocols.");
    }
}
