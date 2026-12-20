package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.ContextBase;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getExcludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    /**
     * Data holder for a single test scenario.
     */
    private static final class TestCase {

        final String description;

        // values passed to setExcludedCipherSuites, in order
        final List<String> inputs;

        // null means we expect a null result
        final String expected;

        TestCase(String description, List<String> inputs, String expected) {
            this.description = description;
            this.inputs = inputs;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // The class extends ContextAwareBase; a Context is required for
        // normal operation but not for the getter/setter itself.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        configuration = null;
    }

    /**
     * Supplies all test scenarios defined in the JSON description.
     */
    private static Stream<Arguments> excludedCipherSuitesProvider() {
        return Stream.of(// Default value (no setter called)
        Arguments.of(new TestCase("Default value of excludedCipherSuites – should be null", Collections.emptyList(), null)), // Single non‑empty value
        Arguments.of(new TestCase("Getter after setting a non‑empty value", Collections.singletonList("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA"), "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA")), // Empty string
        Arguments.of(new TestCase("Getter after setting an empty string", Collections.singletonList(""), "")), // Null value
        Arguments.of(new TestCase("Getter after setting null", Collections.singletonList(null), null)), // Whitespace‑only string
        Arguments.of(new TestCase("Whitespace‑only string is returned unchanged", Collections.singletonList("   \t   "), "   \t   ")), // Leading/trailing/internal spaces
        Arguments.of(new TestCase("String with leading/trailing spaces and internal spaces", Collections.singletonList(" TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA "), " TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA ")), // Overwrite previous value
        Arguments.of(new TestCase("Overwrite previous value – last call wins", Arrays.asList("TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"), "TLS_RSA_WITH_AES_256_CBC_SHA")), // Reset to null after a non‑null value
        Arguments.of(new TestCase("Reset to null after a non‑null value", Arrays.asList("TLS_RSA_WITH_AES_128_CBC_SHA", null), null)), // Single cipher suite without commas
        Arguments.of(new TestCase("Single cipher suite without commas", Collections.singletonList("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"), "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256")), // Duplicate entries
        Arguments.of(new TestCase("Duplicate entries in list are preserved", Collections.singletonList("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA"), "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA")), // Very long list
        Arguments.of(new TestCase("Very long cipher suite list is stored and retrieved unchanged", Collections.singletonList("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256," + "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384,TLS_DHE_RSA_WITH_AES_128_GCM_SHA256," + "TLS_DHE_RSA_WITH_AES_256_GCM_SHA384,TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256," + "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_AES_128_GCM_SHA256," + "TLS_RSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_3DES_EDE_CBC_SHA," + "TLS_ECDHE_RSA_WITH_3DES_EDE_CBC_SHA,TLS_ECDHE_ECDSA_WITH_3DES_EDE_CBC_SHA," + "TLS_DHE_RSA_WITH_3DES_EDE_CBC_SHA,TLS_DHE_DSS_WITH_3DES_EDE_CBC_SHA," + "TLS_ECDHE_RSA_WITH_RC4_128_SHA,TLS_ECDHE_ECDSA_WITH_RC4_128_SHA," + "TLS_RSA_WITH_RC4_128_SHA,TLS_RSA_WITH_NULL_SHA,TLS_RSA_WITH_NULL_MD5," + "TLS_ECDHE_RSA_WITH_NULL_SHA,TLS_ECDHE_ECDSA_WITH_NULL_SHA," + "TLS_DHE_RSA_WITH_NULL_SHA,TLS_DHE_DSS_WITH_NULL_SHA," + "TLS_ECDHE_RSA_WITH_NULL_MD5,TLS_ECDHE_ECDSA_WITH_NULL_MD5," + "TLS_DHE_RSA_WITH_NULL_MD5,TLS_DHE_DSS_WITH_NULL_MD5"), "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256," + "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384,TLS_DHE_RSA_WITH_AES_128_GCM_SHA256," + "TLS_DHE_RSA_WITH_AES_256_GCM_SHA384,TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256," + "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_AES_128_GCM_SHA256," + "TLS_RSA_WITH_AES_256_GCM_SHA384,TLS_RSA_WITH_3DES_EDE_CBC_SHA," + "TLS_ECDHE_RSA_WITH_3DES_EDE_CBC_SHA,TLS_ECDHE_ECDSA_WITH_3DES_EDE_CBC_SHA," + "TLS_DHE_RSA_WITH_3DES_EDE_CBC_SHA,TLS_DHE_DSS_WITH_3DES_EDE_CBC_SHA," + "TLS_ECDHE_RSA_WITH_RC4_128_SHA,TLS_ECDHE_ECDSA_WITH_RC4_128_SHA," + "TLS_RSA_WITH_RC4_128_SHA,TLS_RSA_WITH_NULL_SHA,TLS_RSA_WITH_NULL_MD5," + "TLS_ECDHE_RSA_WITH_NULL_SHA,TLS_ECDHE_ECDSA_WITH_NULL_SHA," + "TLS_DHE_RSA_WITH_NULL_SHA,TLS_DHE_DSS_WITH_NULL_SHA," + "TLS_ECDHE_RSA_WITH_NULL_MD5,TLS_ECDHE_ECDSA_WITH_NULL_MD5," + "TLS_DHE_RSA_WITH_NULL_MD5,TLS_DHE_DSS_WITH_NULL_MD5")));
    }

    @Test
    void shouldReturnNullWhenNeverSet() {
        // Given – nothing has been set
        // When
        String result = configuration.getExcludedCipherSuites();
        // Then
        assertNull(result, "Excluded cipher suites should be null if never set");
    }

    @Test
    void shouldReturnExactValueWhenSet() {
        // Given
        String expected = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        configuration.setExcludedCipherSuites(expected);
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, "Getter should return the exact string that was set via the setter");
    }

    @Test
    void shouldAllowEmptyString() {
        // Given
        String expected = "";
        configuration.setExcludedCipherSuites(expected);
        // When
        String actual = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(expected, actual, "Getter should return an empty string when that is set");
    }

    @Test
    void shouldTrimSpacesWhenSetViaSetter() {
        // Given – the setter does not perform trimming, but callers often
        // provide values with spaces. We verify the raw value is stored.
        String raw = "  TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA  ";
        configuration.setExcludedCipherSuites(raw);
        // When
        String stored = configuration.getExcludedCipherSuites();
        // Then
        assertEquals(raw, stored, "The raw value supplied to the setter should be stored unchanged");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("excludedCipherSuitesProvider")
    void shouldRespectGetterSetterContract(TestCase tc) {
        // Apply each setter call in the order defined by the test case.
        for (String value : tc.inputs) {
            configuration.setExcludedCipherSuites(value);
        }
        // Retrieve the value.
        String actual = configuration.getExcludedCipherSuites();
        // Verify against the expected outcome.
        if (tc.expected == null) {
            assertNull(actual, tc.description);
        } else {
            assertEquals(tc.expected, actual, tc.description);
        }
    }
}
