package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setIncludedCipherSuites_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Very small mock implementation of {@link SSLConfigurable} used only for the
     * unit‑tests in this class. It stores the supported cipher suites supplied by
     * the test and records the enabled cipher suites that {@link SSLParametersConfiguration}
     * asks it to set.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedCipherSuites;

        private String[] enabledCipherSuites;

        private boolean hostnameVerification;

        private boolean needClientAuth;

        private boolean wantClientAuth;

        /* --------------------------------------------------------------------- *
         *                SSLConfigurable – cipher‑suite handling                *
         * --------------------------------------------------------------------- */
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites;
        }

        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites;
        }

        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites;
        }

        void setSupportedCipherSuites(String[] suites) {
            this.supportedCipherSuites = suites;
        }

        /* --------------------------------------------------------------------- *
         *                 SSLConfigurable – other required methods            *
         * --------------------------------------------------------------------- */
        public void setEnabledProtocols(String[] protocols) {
            // no‑op for this test suite
        }

        public String[] getEnabledProtocols() {
            return null;
        }

        public String[] getSupportedProtocols() {
            return null;
        }

        public void setKeyStore(String keyStore) {
            // no‑op
        }

        public void setKeyStorePassword(String password) {
            // no‑op
        }

        public void setKeyStoreType(String type) {
            // no‑op
        }

        public void setTrustStore(String trustStore) {
            // no‑op
        }

        public void setTrustStorePassword(String password) {
            // no‑op
        }

        public void setTrustStoreType(String type) {
            // no‑op
        }

        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

        public boolean isHostnameVerificationEnabled() {
            return hostnameVerification;
        }

        public void setNeedClientAuth(boolean needClientAuth) {
            this.needClientAuth = needClientAuth;
        }

        public void setWantClientAuth(boolean wantClientAuth) {
            this.wantClientAuth = wantClientAuth;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    /**
     * Provides a stream of arguments representing the various edge‑case
     * inputs described in the JSON test specification. Each argument
     * consists of:
     *   1. The value to pass to {@code setIncludedCipherSuites}
     *   2. The expected result from {@code getIncludedCipherSuites}
     *   3. A short description used as the test display name.
     */
    private static Stream<Arguments> includedCipherSuitesProvider() {
        return Stream.of(// null input – getter should return null
        Arguments.of(null, null, "null input should be stored as null"), // empty string – should be stored unchanged
        Arguments.of("", "", "empty string is stored unchanged"), // single suite without commas
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA", "single suite string is stored unchanged"), // two suites separated by a comma
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "comma‑separated list is stored unchanged"), // leading/trailing whitespace should be preserved
        Arguments.of("  TLS_RSA_WITH_AES_128_CBC_SHA  ", "  TLS_RSA_WITH_AES_128_CBC_SHA  ", "whitespace around the whole string is preserved"), // spaces around commas are not trimmed
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "spaces around commas are kept"), // trailing comma
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,", "TLS_RSA_WITH_AES_128_CBC_SHA,", "trailing comma is stored unchanged"), // consecutive commas (empty element)
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA,,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "consecutive commas are preserved"), // newline character inside the string
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA\nTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA\nTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "newline characters are preserved"), // tab character inside the string
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA\tTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_RSA_WITH_AES_128_CBC_SHA\tTLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "tab characters are preserved"), // Unicode characters
        Arguments.of("TLS_测试_套件", "TLS_测试_套件", "Unicode characters are stored without corruption"), // duplicate entries – should not be deduplicated
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA", "duplicate entries are stored as‑is"), // minimal non‑empty string
        Arguments.of("A", "A", "single‑character input is stored correctly"));
    }

    @Test
    void shouldEnableAllSupportedCipherSuitesWhenAllAreIncluded() throws Exception {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C", "D" });
        configuration.setIncludedCipherSuites("A,B ,C, D");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "A", "B", "C", "D" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldFilterOutUnsupportedCipherSuitesWhenIncludedListContainsThem() throws Exception {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        // C is not supported
        configuration.setIncludedCipherSuites("A,B,C");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "A", "B" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldTrimWhitespaceAroundCipherSuiteNames() throws Exception {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        configuration.setIncludedCipherSuites("  A ,  B ,C  ");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "A", "B", "C" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldRespectExcludedCipherSuitesWhenBothIncludedAndExcludedAreSet() throws Exception {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        configuration.setIncludedCipherSuites("A, B, C");
        configuration.setExcludedCipherSuites("B");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "A", "C" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldLeaveEnabledCipherSuitesUnchangedWhenIncludedCipherSuitesIsNull() throws Exception {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        // explicit null
        configuration.setIncludedCipherSuites(null);
        // when
        configuration.configure(configurable);
        // then
        // When no inclusion list is provided the implementation falls back to the
        // default behaviour of the configurable (i.e., no explicit enable list).
        // In the mock implementation this results in null for enabled cipher suites.
        assertNull(configurable.getEnabledCipherSuites(), "Enabled cipher suites should be null when no inclusion list is set");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("includedCipherSuitesProvider")
    void setIncludedCipherSuites_shouldStoreExactValue(String input, String expected, String description) {
        // Act: set the value using the focal method
        configuration.setIncludedCipherSuites(input);
        // Assert: the getter must return exactly what was stored (including null)
        assertEquals(expected, configuration.getIncludedCipherSuites(), "Getter did not return the expected value for input: " + description);
    }
}