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

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal stub implementation of {@link SSLConfigurable} used only for the
     * unit‑tests in this class. It stores supported and enabled cipher suites in
     * simple arrays and provides no‑op implementations for the other methods of
     * the interface.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedCipherSuites;

        private String[] enabledCipherSuites;

        private String[] supportedProtocols;

        private String[] enabledProtocols;

        // ----------------------------------------------------------------------
        // SSLConfigurable contract – only the methods exercised by the tests
        // ----------------------------------------------------------------------
        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites;
        }

//         @Override
//         public void setSupportedCipherSuites(String[] suites) {
//             this.supportedCipherSuites = suites;
//         }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites;
        }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return enabledCipherSuites;
//         }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols;
        }

//         @Override
//         public void setSupportedProtocols(String[] protocols) {
//             this.supportedProtocols = protocols;
//         }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols;
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return enabledProtocols;
//         }

        // ----------------------------------------------------------------------
        // No‑op stubs for the remaining methods of the interface
        // ----------------------------------------------------------------------
//         @Override
//         public void setKeyStore(String keyStore) {
//             // no‑op for test
//         }

//         @Override
//         public void setKeyStorePassword(String password) {
//             // no‑op for test
//         }

//         @Override
//         public void setTrustStore(String trustStore) {
//             // no‑op for test
//         }

//         @Override
//         public void setTrustStorePassword(String password) {
//             // no‑op for test
//         }

//         @Override
//         public void setKeyManagerFactoryAlgorithm(String algorithm) {
//             // no‑op for test
//         }

//         @Override
//         public void setTrustManagerFactoryAlgorithm(String algorithm) {
//             // no‑op for test
//         }

//         @Override
//         public void setProtocol(String protocol) {
//             // no‑op for test
//         }

//         @Override
//         public void setEnabledCipherSuites(String cipherSuites) {
//             // This overload is not used by the tests.
//         }

//         @Override
//         public void setEnabledProtocols(String protocols) {
//             // This overload is not used by the tests.
//         }

//         @Override
//         public void setProvider(String provider) {
//             // no‑op for test
//         }

        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            // no‑op for test
        }

        // The method that caused the compilation error.
        @Override
        public void setWantClientAuth(boolean want) {
            // no‑op for test
        }

        // If the interface also declares setNeedClientAuth, we provide a stub as well.
        @Override
        public void setNeedClientAuth(boolean need) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh configuration and a mock configurable for each test.
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the template tidy.
        configuration = null;
        configurable = null;
    }

    /**
     * Provides a comprehensive set of inputs for {@link #setExcludedCipherSuites}
     * together with the expected value returned by {@link #getExcludedCipherSuites}.
     * The data mirrors the JSON test cases supplied in the task description.
     */
    private static Stream<Arguments> excludedCipherSuitesProvider() {
        // Regular (non‑edge) cases
        String typical = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        String longList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA," + "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384," + "TLS_DHE_RSA_WITH_AES_128_GCM_SHA256,TLS_DHE_RSA_WITH_AES_256_GCM_SHA384";
        // Very long repeated string (≈22 KB)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("TLS_AES_128_GCM_SHA256,");
        }
        String veryLong = sb.toString();
        return Stream.of(// -------- group: setExcludedCipherSuites ----------
        Arguments.of(typical, typical), Arguments.of("", ""), Arguments.of(null, null), Arguments.of("   TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256   ", "   TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256   "), Arguments.of(longList, longList), // -------- group: setExcludedCipherSuites_additional ----------
        Arguments.of("   ", "   "), Arguments.of("TLS_AES_128_GCM_SHA256,", "TLS_AES_128_GCM_SHA256,"), Arguments.of(",TLS_AES_128_GCM_SHA256", ",TLS_AES_128_GCM_SHA256"), Arguments.of("TLS_AES_128_GCM_SHA256,,TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256,,TLS_AES_256_GCM_SHA384"), Arguments.of("TLS_AES_128_GCM_SHA256\nTLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256\nTLS_AES_256_GCM_SHA384"), Arguments.of("TLS_AES_128_GCM_SHA256\tTLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256\tTLS_AES_256_GCM_SHA384"), Arguments.of("TLS_😊_WITH_AES_128_GCM_SHA256", "TLS_😊_WITH_AES_128_GCM_SHA256"), Arguments.of(veryLong, veryLong));
    }

    @Test
    void excludedCipherSuiteIsRemovedFromSupportedList() {
        // GIVEN a configurable that supports two cipher suites
        configurable.setSupportedCipherSuites(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" });
        // AND an exclusion list that contains the first suite
        configuration.setExcludedCipherSuites("TLS_AES_128_GCM_SHA256");
        // WHEN the configuration is applied
        configuration.configure(configurable);
        // THEN only the non‑excluded suite remains enabled
        assertTrue(Arrays.equals(new String[] { "TLS_AES_256_GCM_SHA384" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void excludedCipherSuiteParsingHandlesWhitespace() {
        // GIVEN a configurable with three supported suites
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        // AND an exclusion string that contains spaces and commas
        configuration.setExcludedCipherSuites(" A ,  B ");
        // WHEN applied
        configuration.configure(configurable);
        // THEN only "C" stays enabled
        assertTrue(Arrays.equals(new String[] { "C" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void excludedCipherSuitesDoNotAffectIncludedWhenBothSet() {
        // GIVEN a configurable supporting three suites
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        // AND both included and excluded settings are provided
        configuration.setIncludedCipherSuites("A, B, C");
        configuration.setExcludedCipherSuites("B");
        // WHEN applied
        configuration.configure(configurable);
        // THEN only the included-but-not-excluded suite remains
        assertTrue(Arrays.equals(new String[] { "A", "C" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void emptyExcludedCipherSuitesStringLeavesAllSupportedEnabled() {
        // GIVEN a configurable with two supported suites
        configurable.setSupportedCipherSuites(new String[] { "X", "Y" });
        // AND an empty exclusion string
        configuration.setExcludedCipherSuites("");
        // WHEN applied
        configuration.configure(configurable);
        // THEN both suites stay enabled
        assertTrue(Arrays.equals(new String[] { "X", "Y" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void nullExcludedCipherSuitesStringIsTreatedAsNoExclusion() {
        // GIVEN a configurable with two supported suites
        configurable.setSupportedCipherSuites(new String[] { "X", "Y" });
        // AND a null exclusion (simulating the default state)
        configuration.setExcludedCipherSuites(null);
        // WHEN applied
        configuration.configure(configurable);
        // THEN both suites stay enabled
        assertTrue(Arrays.equals(new String[] { "X", "Y" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void getExcludedCipherSuitesReturnsOriginalString() {
        // GIVEN an exclusion string
        String exclusion = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        configuration.setExcludedCipherSuites(exclusion);
        // THEN the getter should return exactly what was set
        assertEquals(exclusion, configuration.getExcludedCipherSuites());
    }

    @ParameterizedTest(name = "[{index}] setExcludedCipherSuites(\"{0}\") → getter returns \"{1}\"")
    @MethodSource("excludedCipherSuitesProvider")
    void setExcludedCipherSuitesStoresExactValue(String input, String expected) {
        // WHEN the setter is invoked with the supplied input
        configuration.setExcludedCipherSuites(input);
        // THEN the getter must return exactly the same string (including null)
        assertEquals(expected, configuration.getExcludedCipherSuites(), () -> "Getter did not return the expected value for input: " + String.valueOf(input));
    }
}