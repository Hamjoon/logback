package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setIncludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal mock implementation of {@link SSLConfigurable} used only for the
     * purpose of these unit tests.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedCipherSuites;

        private String[] defaultCipherSuites;

        private String[] enabledCipherSuites;

        /* --------------------------------------------------------------------- *
         * Methods required by SSLConfigurable                                    *
         * --------------------------------------------------------------------- */
        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites;
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            // No‑op for the current tests.
        }

        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            // No‑op for the current tests.
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites;
        }

        @Override
        public String[] getSupportedProtocols() {
            // Not needed for these tests.
            return new String[0];
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return defaultCipherSuites;
        }

        @Override
        public String[] getDefaultProtocols() {
            // Not needed for these tests.
            return new String[0];
        }

        /* --------------------------------------------------------------------- *
         * Helper methods used by the test cases                                 *
         * --------------------------------------------------------------------- */
        public void setSupportedCipherSuites(String[] suites) {
            this.supportedCipherSuites = suites;
        }

        public void setDefaultCipherSuites(String[] suites) {
            this.defaultCipherSuites = suites;
        }

        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configuration and mock configurable for each test.
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        configuration = null;
        configurable = null;
    }

    /**
     * Provider for normal‑value test cases.
     */
    private static Stream<Arguments> normalValuesProvider() {
        return Stream.of(Arguments.of("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "Single valid cipher suite should be stored unchanged"), Arguments.of("TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384", "Comma‑separated list should be stored as‑is"), Arguments.of("  TLS_RSA_WITH_AES_128_CBC_SHA  ", "  TLS_RSA_WITH_AES_128_CBC_SHA  ", "Leading/trailing whitespace must be preserved"));
    }

    /**
     * Provider for null / empty test cases.
     */
    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(Arguments.of(null, null, "null input must be stored as null"), Arguments.of("", "", "empty string must be stored unchanged"));
    }

    @Test
    void shouldEnableOnlyListedCipherSuites() throws Exception {
        // GIVEN: a configurable that supports four cipher suites.
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C", "D" });
        // AND: a configuration that includes a subset (with irregular spacing).
        configuration.setIncludedCipherSuites("A,B ,C, D");
        // WHEN: the configuration is applied.
        configuration.configure(configurable);
        // THEN: only the listed cipher suites are enabled, preserving order.
        assertTrue(Arrays.equals(new String[] { "A", "B", "C", "D" }, configurable.getEnabledCipherSuites()), "Enabled cipher suites should match the included list");
    }

    @Test
    void shouldIgnoreUnknownCipherSuitesWhenIncluded() throws Exception {
        // GIVEN: a configurable that supports only "A" and "B".
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        // AND: a configuration that tries to include an unsupported suite "X".
        configuration.setIncludedCipherSuites("A, X, B");
        // WHEN: the configuration is applied.
        configuration.configure(configurable);
        // THEN: only the supported cipher suites that were listed are enabled.
        assertTrue(Arrays.equals(new String[] { "A", "B" }, configurable.getEnabledCipherSuites()), "Unsupported cipher suites must be ignored");
    }

    @Test
    void shouldHandleEmptyStringAsNoInclusion() throws Exception {
        // GIVEN: a configurable with default cipher suites.
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        configurable.setDefaultCipherSuites(new String[] { "A" });
        // AND: an empty inclusion string.
        configuration.setIncludedCipherSuites("");
        // WHEN: the configuration is applied.
        configuration.configure(configurable);
        // THEN: the default cipher suites are used (i.e., no change).
        assertTrue(Arrays.equals(new String[] { "A" }, configurable.getEnabledCipherSuites()), "Empty inclusion should fall back to defaults");
    }

    @Test
    void shouldTrimWhitespaceAroundIndividualEntries() throws Exception {
        // GIVEN: a configurable supporting three suites.
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        // AND: a configuration string with extra spaces.
        configuration.setIncludedCipherSuites("  A  ,   B ,C   ");
        // WHEN: applied.
        configuration.configure(configurable);
        // THEN: spaces are ignored and all three suites are enabled.
        assertTrue(Arrays.equals(new String[] { "A", "B", "C" }, configurable.getEnabledCipherSuites()), "Whitespace around entries must be trimmed");
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("normalValuesProvider")
    void setIncludedCipherSuites_NormalValues(String cipherSuites, String expected, String description) {
        // WHEN: the setter is invoked with the supplied value.
        configuration.setIncludedCipherSuites(cipherSuites);
        // THEN: getter returns exactly the same string (no trimming or alteration).
        assertEquals(expected, configuration.getIncludedCipherSuites(), description);
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("nullAndEmptyProvider")
    void setIncludedCipherSuites_NullAndEmpty(String cipherSuites, String expected, String description) {
        // WHEN
        configuration.setIncludedCipherSuites(cipherSuites);
        // THEN
        assertEquals(expected, configuration.getIncludedCipherSuites(), description);
    }

    @Test
    void setIncludedCipherSuites_OverrideBehavior() {
        // GIVEN: an initial value.
        configuration.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_GCM_SHA256");
        assertEquals("TLS_RSA_WITH_AES_128_GCM_SHA256", configuration.getIncludedCipherSuites(), "Pre‑condition: first value stored");
        // WHEN: a second, different value is set.
        configuration.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        // THEN: the second value completely replaces the first.
        assertEquals("TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", configuration.getIncludedCipherSuites(), "Second call must override the previous value");
    }
}