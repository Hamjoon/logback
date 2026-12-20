package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setIncludedCipherSuites_Test {

    /**
     * The configuration object under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * A lightweight mock implementation of {@link SSLConfigurable}.
     */
    private MockSSLConfigurable configurable;

    /**
     * Minimal mock implementation of {@link SSLConfigurable} used only for the
     * unit‑tests in this class.
     */
    private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedCipherSuites;

        private String[] defaultCipherSuites;

        private String[] enabledCipherSuites;

        private String[] supportedProtocols;

        private String[] defaultProtocols;

        private String[] enabledProtocols;

        private boolean hostnameVerificationEnabled;

        // client‑auth related flags (not used in the tests but required by the interface)
        private boolean wantClientAuth;

        private boolean needClientAuth;

        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites;
        }

        public void setSupportedCipherSuites(String[] suites) {
            this.supportedCipherSuites = suites;
        }

        public String[] getDefaultCipherSuites() {
            return defaultCipherSuites;
        }

        public void setDefaultCipherSuites(String[] suites) {
            this.defaultCipherSuites = suites;
        }

        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites;
        }

        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites;
        }

        public String[] getSupportedProtocols() {
            return supportedProtocols;
        }

        public void setSupportedProtocols(String[] protocols) {
            this.supportedProtocols = protocols;
        }

        public String[] getDefaultProtocols() {
            return defaultProtocols;
        }

        public void setDefaultProtocols(String[] protocols) {
            this.defaultProtocols = protocols;
        }

        public String[] getEnabledProtocols() {
            return enabledProtocols;
        }

        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols;
        }

        /* -----------------------------------------------------------------
         * Hostname verification handling – not needed for the current tests
         * but required to fulfil the SSLConfigurable contract.
         * ----------------------------------------------------------------- */
        public boolean isHostnameVerificationEnabled() {
            return hostnameVerificationEnabled;
        }

        public void setHostnameVerificationEnabled(boolean enabled) {
            this.hostnameVerificationEnabled = enabled;
        }

        // Older Logback versions expose a method named setHostnameVerification.
        // Providing it as a no‑op alias keeps the mock compatible with both
        // signatures.
        public void setHostnameVerification(boolean enabled) {
            this.hostnameVerificationEnabled = enabled;
        }

        /* -----------------------------------------------------------------
         * Client‑auth handling – required by the SSLConfigurable interface.
         * ----------------------------------------------------------------- */
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

        public void setNeedClientAuth(boolean need) {
            this.needClientAuth = need;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh configuration for each test and inject a context.
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Initialise a fresh mock configurable.
        configurable = new MockSSLConfigurable();
    }

    /**
     * Provides a wide range of inputs, covering ordinary, edge‑case and
     * extremely long strings.  The expected value is the literal string that
     * should be returned by {@link SSLParametersConfiguration#getIncludedCipherSuites()}.
     */
    private static Stream<Arguments> provideCipherSuiteValues() {
        final String longList = String.join(",", Collections.nCopies(30, "TLS_RSA_WITH_AES_128_CBC_SHA"));
        return Stream.of(// null handling
        Arguments.of(null, null), // simple strings
        Arguments.of("", ""), Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA"), Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"), // whitespace preservation
        Arguments.of("   TLS_RSA_WITH_AES_128_CBC_SHA   ", "   TLS_RSA_WITH_AES_128_CBC_SHA   "), // leading / trailing commas
        Arguments.of(",TLS_RSA_WITH_AES_128_CBC_SHA", ",TLS_RSA_WITH_AES_128_CBC_SHA"), Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,", "TLS_RSA_WITH_AES_128_CBC_SHA,"), // consecutive commas (empty element)
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA,,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"), // spaces around commas
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"), // newline & tab characters
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA\nTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA\nTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"), Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA\tTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA\tTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"), // Unicode characters
        Arguments.of("TLS_😀_WITH_AES_128_CBC_SHA", "TLS_😀_WITH_AES_128_CBC_SHA"), // strings consisting only of spaces or commas
        Arguments.of("   ", "   "), Arguments.of(",,,", ",,,"), // very long comma‑separated list (≈ 1 KB)
        Arguments.of(longList, longList));
    }

    /**
     * Verify that a comma‑separated list of cipher suite names (with arbitrary
     * whitespace) is correctly parsed and applied to the configurable.
     */
    @Test
    void testSetIncludedCipherSuites_parsesAndAppliesCorrectly() throws Exception {
        // GIVEN a configurable that supports four cipher suites
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C", "D" });
        // AND a configuration that includes a subset (with spaces)
        configuration.setIncludedCipherSuites("A,B ,C, D");
        // WHEN the configuration is applied
        configuration.configure(configurable);
        // THEN only the supported cipher suites that were listed are enabled
        assertTrue(Arrays.equals(new String[] { "A", "B", "C", "D" }, configurable.getEnabledCipherSuites()), "Enabled cipher suites should match the included list");
    }

    /**
     * Verify that when both included and excluded cipher suites are specified,
     * the exclusion wins (i.e. the excluded suite is removed from the final list).
     */
    @Test
    void testSetIncludedAndExcludedCipherSuites_exclusionTakesPrecedence() throws Exception {
        // GIVEN a configurable that supports three cipher suites
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        // AND a configuration that includes A and B, but excludes B
        configuration.setIncludedCipherSuites("A, B");
        configuration.setExcludedCipherSuites("B");
        // WHEN the configuration is applied
        configuration.configure(configurable);
        // THEN only A remains enabled
        assertTrue(Arrays.equals(new String[] { "A" }, configurable.getEnabledCipherSuites()), "Cipher suite B should be excluded even though it was included");
    }

    /**
     * Verify that a {@code null} value for the included cipher suites does not
     * cause a failure and leaves the configurable untouched (i.e. it will use
     * whatever defaults it has).
     */
    @Test
    void testSetIncludedCipherSuites_nullIsHandledGracefully() throws Exception {
        // GIVEN a configurable with a default cipher suite
        final String[] defaultSuites = new String[] { "DEFAULT" };
        configurable.setDefaultCipherSuites(defaultSuites);
        // AND the configuration is asked to include a null list
        configuration.setIncludedCipherSuites(null);
        // WHEN the configuration is applied
        configuration.configure(configurable);
        // THEN the configurable should retain its default cipher suites
        assertTrue(Arrays.equals(defaultSuites, configurable.getEnabledCipherSuites()), "When null is supplied, the default cipher suites should be used");
    }

    /**
     * Verify that an empty string (or a string containing only whitespace) is
     * treated as “no cipher suites requested”, resulting in an empty enabled
     * list.
     */
    @Test
    void testSetIncludedCipherSuites_emptyStringResultsInNoEnabledSuites() throws Exception {
        // GIVEN a configurable that supports a few cipher suites
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        // AND the configuration is given an empty/whitespace‑only string
        configuration.setIncludedCipherSuites("   ");
        // WHEN the configuration is applied
        configuration.configure(configurable);
        // THEN the enabled list should be empty (no suites selected)
        assertTrue(configurable.getEnabledCipherSuites() == null || configurable.getEnabledCipherSuites().length == 0, "An empty or whitespace‑only included list should result in no enabled cipher suites");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the *setter/getter* contract.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setIncludedCipherSuites(''{0}'') → getter returns ''{1}''")
    @MethodSource("provideCipherSuiteValues")
    void testSetIncludedCipherSuites_storesValue(String input, String expected) {
        configuration.setIncludedCipherSuites(input);
        assertEquals(expected, configuration.getIncludedCipherSuites(), "Getter should return exactly the value stored by the setter");
    }

    /* --------------------------------------------------------------
     *  Tests that verify overwriting behaviour when the setter is called
     *  multiple times.
     * -------------------------------------------------------------- */
    @Test
    void testSetIncludedCipherSuites_overwritesPreviousValue() {
        // First call with null
        configuration.setIncludedCipherSuites(null);
        // Second call with a valid value – this should replace the previous one
        configuration.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", configuration.getIncludedCipherSuites(), "The last call to setIncludedCipherSuites should overwrite any previous value");
    }

    @Test
    void testSetIncludedCipherSuites_multipleAssignmentsWithDifferentValues() {
        // Simulate the JSON case where two assignments are made sequentially
        configuration.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        configuration.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        assertEquals("TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", configuration.getIncludedCipherSuites(), "The getter must return the value from the most recent setter call");
    }
}
