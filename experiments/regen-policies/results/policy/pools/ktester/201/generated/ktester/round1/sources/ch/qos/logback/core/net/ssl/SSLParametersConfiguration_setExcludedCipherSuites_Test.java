package ch.qos.logback.core.net.ssl;

import java.util.Arrays;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setExcludedCipherSuites_Test {

    /**
     * Mock implementation of {@link SSLConfigurable} used in the tests.
     */
    private MockSSLConfigurable configurable;

    /**
     * Instance under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * Simple mock implementation of {@link SSLConfigurable} used in the tests.
     * It stores the supported, default and enabled cipher suites (and the
     * other SSL‑related properties) without any additional behaviour.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        /* ----- cipher‑suite related fields ----- */
        private String[] supportedCipherSuites;

        private String[] defaultCipherSuites;

        private String[] enabledCipherSuites;

        /* ----- other SSL configuration fields ----- */
        private String keyStore;

        private String keyStorePassword;

        private String trustStore;

        private String trustStorePassword;

        private boolean hostnameVerification;

        private String[] supportedProtocols;

        private String[] defaultProtocols;

        private String[] enabledProtocols;

        /* ----- cipher‑suite methods ----- */
//         @Override
//         public void setSupportedCipherSuites(String[] suites) {
//             this.supportedCipherSuites = suites != null ? suites.clone() : null;
//         }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites != null ? supportedCipherSuites.clone() : null;
        }

//         @Override
//         public void setDefaultCipherSuites(String[] suites) {
//             this.defaultCipherSuites = suites != null ? suites.clone() : null;
//         }

        @Override
        public String[] getDefaultCipherSuites() {
            return defaultCipherSuites != null ? defaultCipherSuites.clone() : null;
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites != null ? suites.clone() : null;
        }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return enabledCipherSuites != null ? enabledCipherSuites.clone() : null;
//         }

        /* ----- keystore / truststore methods ----- */
//         @Override
//         public void setKeyStore(String keyStore) {
//             this.keyStore = keyStore;
//         }

//         @Override
//         public String getKeyStore() {
//             return this.keyStore;
//         }

//         @Override
//         public void setKeyStorePassword(String password) {
//             this.keyStorePassword = password;
//         }

//         @Override
//         public String getKeyStorePassword() {
//             return this.keyStorePassword;
//         }

//         @Override
//         public void setTrustStore(String trustStore) {
//             this.trustStore = trustStore;
//         }

//         @Override
//         public String getTrustStore() {
//             return this.trustStore;
//         }

//         @Override
//         public void setTrustStorePassword(String password) {
//             this.trustStorePassword = password;
//         }

//         @Override
//         public String getTrustStorePassword() {
//             return this.trustStorePassword;
//         }

        /* ----- hostname verification ----- */
        @Override
        public void setHostnameVerification(boolean verify) {
            this.hostnameVerification = verify;
        }

//         @Override
//         public boolean getHostnameVerification() {
//             return this.hostnameVerification;
//         }

        /* ----- protocol related methods ----- */
//         @Override
//         public void setSupportedProtocols(String[] protocols) {
//             this.supportedProtocols = protocols != null ? protocols.clone() : null;
//         }

        @Override
        public String[] getSupportedProtocols() {
            return this.supportedProtocols != null ? this.supportedProtocols.clone() : null;
        }

//         @Override
//         public void setDefaultProtocols(String[] protocols) {
//             this.defaultProtocols = protocols != null ? protocols.clone() : null;
//         }

        @Override
        public String[] getDefaultProtocols() {
            return this.defaultProtocols != null ? this.defaultProtocols.clone() : null;
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols != null ? protocols.clone() : null;
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return this.enabledProtocols != null ? this.enabledProtocols.clone() : null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        // The configuration class extends ContextAwareBase and therefore needs a context.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure no lingering state is kept.
        configurable = null;
        configuration = null;
    }

    /**
     * Provides a series of input values together with the expected value
     * returned by {@link SSLParametersConfiguration#getExcludedCipherSuites()}.
     *
     * The data mirrors the JSON test cases supplied in the task description.
     */
    private static Stream<Arguments> excludedCipherSuitesProvider() {
        return Stream.of(// null input → getter must return null
        Arguments.of(null, null, "Passing null should store a null value"), // empty string → getter returns empty string
        Arguments.of("", "", "An empty string should be stored unchanged"), // typical comma‑separated list
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", "Typical comma‑separated list should be stored verbatim"), // single value
        Arguments.of("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "Single cipher suite should be stored unchanged"), // leading/trailing whitespace is preserved
        Arguments.of("  TLS_RSA_WITH_AES_128_CBC_SHA  ", "  TLS_RSA_WITH_AES_128_CBC_SHA  ", "Whitespace should not be trimmed"), // string consisting only of spaces
        Arguments.of("   ", "   ", "Only‑space string should be stored unchanged"), // leading and trailing commas are kept
        Arguments.of(",TLS_RSA_WITH_AES_128_CBC_SHA,", ",TLS_RSA_WITH_AES_128_CBC_SHA,", "Leading/trailing commas are stored verbatim"), // duplicate entries are not deduplicated
        Arguments.of("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA", "Duplicate entries are kept as‑is"), // extremely long string (≈2 KB)
        Arguments.of(generateVeryLongString(), generateVeryLongString(), "Very long string should be stored without alteration"));
    }

    /**
     * Helper that creates a very long cipher‑suite string (≈2 KB) used
     * in one of the parameterized test cases.
     */
    private static String generateVeryLongString() {
        // repeat a short pattern many times to build a large string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            sb.append("TLS_FAKE_SUITE_").append(i).append(',');
        }
        // remove trailing comma
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /**
     * Verify that a cipher suite listed in {@code excludedCipherSuites}
     * is removed from the enabled list while all other supported suites remain.
     */
    @Test
    void testSetExcludedCipherSuites() {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        configuration.setExcludedCipherSuites("B");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "A", "C" }, configurable.getEnabledCipherSuites()), "Cipher suite 'B' should be excluded, leaving A and C enabled");
    }

    /**
     * Verify that when both {@code includedCipherSuites} and {@code excludedCipherSuites}
     * are set, the exclusion takes precedence over the inclusion.
     */
    @Test
    void testSetExcludedAndIncludedCipherSuites() {
        // given
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C", "D" });
        configuration.setIncludedCipherSuites("A, B, C");
        configuration.setExcludedCipherSuites("B");
        // when
        configuration.configure(configurable);
        // then
        // Expected enabled suites: A and C (B is excluded)
        assertTrue(Arrays.equals(new String[] { "A", "C" }, configurable.getEnabledCipherSuites()), "Cipher suite 'B' should be excluded even though it was included");
    }

    /**
     * Verify that a null or empty excluded list does not alter the enabled cipher suites
     * when an inclusion list is present.
     */
    @Test
    void testSetExcludedCipherSuitesEmpty() {
        // given
        configurable.setSupportedCipherSuites(new String[] { "X", "Y", "Z" });
        configuration.setIncludedCipherSuites("X, Y");
        // empty string should be ignored
        configuration.setExcludedCipherSuites("");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "X", "Y" }, configurable.getEnabledCipherSuites()), "Empty excluded list should not affect the included cipher suites");
    }

    /**
     * Verify that when no inclusion or exclusion is defined, the default cipher suites
     * supplied by the configurable are used.
     */
    @Test
    void testPassDefaultCipherSuitesWhenNoConfig() {
        // given
        final String[] defaultSuites = new String[] { "DEFAULT1", "DEFAULT2" };
        configurable.setDefaultCipherSuites(defaultSuites);
        // No calls to setIncludedCipherSuites or setExcludedCipherSuites
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(defaultSuites, configurable.getEnabledCipherSuites()), "When no explicit configuration is provided, default cipher suites should be used");
    }

    /**
     * Parameterized test that checks the setter stores the exact value
     * supplied and that the getter returns the same reference (or {@code null}).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("excludedCipherSuitesProvider")
    void testSetExcludedCipherSuites_storeAndRetrieve(String input, String expected, String description) {
        // when
        configuration.setExcludedCipherSuites(input);
        // then
        assertEquals(expected, configuration.getExcludedCipherSuites(), "Getter should return the exact value that was set");
    }

    /**
     * After a non‑null value has been set, calling the setter with {@code null}
     * must overwrite the previous value and cause the getter to return {@code null}.
     */
    @Test
    void testOverwriteWithNull() {
        // given: a non‑null initial value
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        assertNotNull(configuration.getExcludedCipherSuites(), "Pre‑condition: getter should return the non‑null value we just set");
        // when: we overwrite with null
        configuration.setExcludedCipherSuites(null);
        // then: getter must return null
        assertNull(configuration.getExcludedCipherSuites(), "After setting null the getter should return null");
    }

    /**
     * After a non‑empty value has been set, calling the setter with an empty
     * string must replace the previous value.
     */
    @Test
    void testOverwriteWithEmptyString() {
        // given: a non‑empty initial value
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", configuration.getExcludedCipherSuites(), "Pre‑condition: getter should return the value we set");
        // when: we overwrite with an empty string
        configuration.setExcludedCipherSuites("");
        // then: getter must return the empty string (not null)
        assertEquals("", configuration.getExcludedCipherSuites(), "After setting an empty string the getter should return an empty string");
    }

    /**
     * Setting the same value repeatedly should keep the stored value unchanged.
     */
    @Test
    void testRepeatedSameValue() {
        String value = "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384";
        configuration.setExcludedCipherSuites(value);
        configuration.setExcludedCipherSuites(value);
        configuration.setExcludedCipherSuites(value);
        assertEquals(value, configuration.getExcludedCipherSuites(), "Repeatedly setting the same value should leave the getter unchanged");
    }
}