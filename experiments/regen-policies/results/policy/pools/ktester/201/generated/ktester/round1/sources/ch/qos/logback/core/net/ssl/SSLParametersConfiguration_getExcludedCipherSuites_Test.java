package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getExcludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // SSLParametersConfiguration extends ContextAwareBase and requires a context.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test resources to clean up.
        configuration = null;
    }

    /**
     * Supplies arguments for the parameterised test above.
     */
    private static Stream<Arguments> excludedCipherSuitesProvider() {
        return Stream.of(// null input should result in null output
        Arguments.of(null, null), // empty string should be returned as empty string
        Arguments.of("", ""), // regular list should be returned unchanged
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA"));
    }

    @Test
    void getExcludedCipherSuites_returnsNullWhenNotSet() {
        // Given: a freshly created configuration (no excluded cipher suites set)
        // When:
        String result = configuration.getExcludedCipherSuites();
        // Then:
        assertNull(result, "Expected null when excluded cipher suites have not been configured");
    }

    @Test
    void getExcludedCipherSuites_returnsValueSetViaSetter() {
        // Given:
        String expected = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        configuration.setExcludedCipherSuites(expected);
        // When:
        String actual = configuration.getExcludedCipherSuites();
        // Then:
        assertEquals(expected, actual, "The getter should return the exact value supplied to the setter");
    }

    @Test
    void getExcludedCipherSuites_handlesEmptyString() {
        // Given:
        String expected = "";
        configuration.setExcludedCipherSuites(expected);
        // When:
        String actual = configuration.getExcludedCipherSuites();
        // Then:
        assertEquals(expected, actual, "The getter should correctly return an empty string if set");
    }

    @Test
    void getExcludedCipherSuites_allowsWhitespacePreservation() {
        // Given:
        String expected = "  TLS_RSA_WITH_AES_128_GCM_SHA256 , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384  ";
        configuration.setExcludedCipherSuites(expected);
        // When:
        String actual = configuration.getExcludedCipherSuites();
        // Then:
        assertEquals(expected, actual, "Whitespace should be preserved as the setter does not trim the value");
    }

    /**
     * Verify that passing {@code null} to the setter clears the internal field,
     * causing the getter to return {@code null}. Also checks that a previous non‑null
     * value is cleared.
     */
    @Test
    void getExcludedCipherSuites_nullInputClearsValue() {
        // Given a non‑null value first
        configuration.setExcludedCipherSuites("TLS_FAKE_CIPHER");
        assertNotNull(configuration.getExcludedCipherSuites(), "Pre‑condition: value should be set before clearing");
        // When setting null
        configuration.setExcludedCipherSuites(null);
        // Then the getter must return null
        assertNull(configuration.getExcludedCipherSuites(), "Getter should return null after the setter is invoked with null");
    }

    /**
     * Parameterised test covering the three typical inputs:
     *   - null (clears the field)
     *   - empty string
     *   - a regular comma‑separated list.
     *
     * This demonstrates that the getter mirrors the exact string supplied,
     * preserving emptiness and content.
     */
    @ParameterizedTest(name = "[{index}] set ''{0}'' → expect ''{1}''")
    @MethodSource("excludedCipherSuitesProvider")
    void getExcludedCipherSuites_parameterised(String input, String expected) {
        // When
        configuration.setExcludedCipherSuites(input);
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, () -> "After setting '" + input + "', expected getter to return '" + expected + "'");
    }
}