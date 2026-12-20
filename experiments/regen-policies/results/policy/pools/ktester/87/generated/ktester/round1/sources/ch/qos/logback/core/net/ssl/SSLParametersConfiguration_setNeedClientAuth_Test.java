package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setNeedClientAuth_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal mock implementation used only for these unit tests.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private Boolean needClientAuth;

        private Boolean wantClientAuth;

        private Boolean hostnameVerification;

        private Boolean verifyHostname;

        // --------------------------------------------------------------------
        // Methods required by SSLConfigurable
        // --------------------------------------------------------------------
//         @Override
//         public void setNeedClientAuth(Boolean needClientAuth) {
//             this.needClientAuth = needClientAuth;
//         }

//         @Override
//         public Boolean isNeedClientAuth() {
//             return needClientAuth;
//         }

//         @Override
//         public void setWantClientAuth(Boolean wantClientAuth) {
//             this.wantClientAuth = wantClientAuth;
//         }

//         @Override
//         public Boolean isWantClientAuth() {
//             return wantClientAuth;
//         }

        @Override
        public void setEnabledCipherSuites(String[] enabledCipherSuites) {
            // no‑op for the test
        }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return new String[0];
//         }

        @Override
        public void setEnabledProtocols(String[] enabledProtocols) {
            // no‑op for the test
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return new String[0];
//         }

//         @Override
//         public void setSSLProtocol(String protocol) {
//             // no‑op for the test
//         }

//         @Override
//         public String getSSLProtocol() {
//             return null;
//         }

//         @Override
//         public void setKeyStore(String keyStore) {
//             // no‑op for the test
//         }

//         @Override
//         public void setKeyStorePassword(String keyStorePassword) {
//             // no‑op for the test
//         }

//         @Override
//         public void setKeyPassword(String keyPassword) {
//             // no‑op for the test
//         }

//         @Override
//         public void setTrustStore(String trustStore) {
//             // no‑op for the test
//         }

//         @Override
//         public void setTrustStorePassword(String trustStorePassword) {
//             // no‑op for the test
//         }

//         @Override
//         public void setVerifyHostname(Boolean verifyHostname) {
//             this.verifyHostname = verifyHostname;
//         }

//         @Override
//         public Boolean isVerifyHostname() {
//             return verifyHostname;
//         }

//         @Override
//         public void setSslProvider(String sslProvider) {
//             // no‑op for the test
//         }

//         @Override
//         public String getSslProvider() {
//             return null;
//         }

//         @Override
//         public void setHostnameVerification(Boolean hostnameVerification) {
//             this.hostnameVerification = hostnameVerification;
//         }

//         @Override
//         public Boolean isHostnameVerification() {
//             return hostnameVerification;
//         }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getSupportedProtocols() {
            return new String[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    @AfterEach
    void teardownAfterEach() {
        configuration = null;
        configurable = null;
    }

    private static Stream<Arguments> provideNeedClientAuthValues() {
        return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of(Boolean.FALSE), Arguments.of((Object) null));
    }

    private static Stream<Arguments> provideMultipleCalls() {
        return Stream.of(// true -> false
        Arguments.of(Boolean.TRUE, Boolean.FALSE), // false -> true
        Arguments.of(Boolean.FALSE, Boolean.TRUE), // true -> true (no change)
        Arguments.of(Boolean.TRUE, Boolean.TRUE), // null -> true
        Arguments.of(null, Boolean.TRUE), // true -> null
        Arguments.of(Boolean.TRUE, null), // null -> false
        Arguments.of(null, Boolean.FALSE));
    }

    @Test
    void testSetNeedClientAuthTrue() {
        configuration.setNeedClientAuth(true);
        configuration.configure(configurable);
        assertTrue(configurable.isNeedClientAuth(), "Socket should require client authentication when setNeedClientAuth(true) is called");
    }

    @Test
    void testSetNeedClientAuthOverridesDefault() {
        // configurable defaults to requiring client auth
        configurable.setNeedClientAuth(Boolean.TRUE);
        // configuration explicitly disables it
        configuration.setNeedClientAuth(false);
        configuration.configure(configurable);
        assertFalse(configurable.isNeedClientAuth(), "Socket should NOT require client authentication when setNeedClientAuth(false) overrides default");
    }

    @Test
    void testSetNeedClientAuthNullLeavesDefaultUnchanged() {
        // configurable defaults to needClientAuth = true
        configurable.setNeedClientAuth(Boolean.TRUE);
        // configuration does not set needClientAuth (remains null)
        configuration.configure(configurable);
        assertTrue(configurable.isNeedClientAuth(), "When needClientAuth is not set on configuration, the socket should retain its original value");
    }

    /**
     * Verify that {@code setNeedClientAuth} stores the supplied value and that
     * {@code isNeedClientAuth} returns exactly the same value (including {@code null}).
     */
    @ParameterizedTest(name = "setNeedClientAuth({0}) → isNeedClientAuth() returns {0}")
    @MethodSource("provideNeedClientAuthValues")
    void testSetNeedClientAuthGetter(Boolean input) {
        configuration.setNeedClientAuth(input);
        assertEquals(input, configuration.isNeedClientAuth(), () -> "Getter should return the same value that was set: " + input);
    }

    /**
     * Verify that multiple successive calls to {@code setNeedClientAuth}
     * result in the last supplied value being retained.
     */
    @ParameterizedTest(name = "first={0}, second={1} → isNeedClientAuth() returns {1}")
    @MethodSource("provideMultipleCalls")
    void testSetNeedClientAuthMultipleCalls(Boolean first, Boolean second) {
        configuration.setNeedClientAuth(first);
        configuration.setNeedClientAuth(second);
        assertEquals(second, configuration.isNeedClientAuth(), () -> String.format("After setting %s then %s, expected getter to return %s", first, second, second));
    }
}