package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SSLParametersConfiguration_isWantClientAuth_Test {

    private SSLParametersConfiguration configuration;

    /**
     * Minimal stub of {@link SSLConfigurable} used only for the configure‑propagation test.
     * It records the value passed to {@code setWantClientAuth(boolean)} and exposes it via
     * {@code isWantClientAuth()}.
     */
    private static class MockSSLConfigurable implements SSLConfigurable {

        private boolean wantClientAuth;

        @Override
        public void setWantClientAuth(boolean wantClientAuth) {
            this.wantClientAuth = wantClientAuth;
        }

//         @Override
//         public boolean isWantClientAuth() {
//             return wantClientAuth;
//         }

        // -----------------------------------------------------------------
        // The remaining methods of SSLConfigurable are irrelevant for this test.
        // They are provided as empty implementations (or simple stubs) to
        // satisfy the interface contract.
        // -----------------------------------------------------------------
        @Override
        public void setNeedClientAuth(boolean needClientAuth) {
        }

//         @Override
//         public boolean isNeedClientAuth() {
//             return false;
//         }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
        }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return null;
//         }

        @Override
        public void setEnabledProtocols(String[] protocols) {
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return null;
//         }

        @Override
        public void setHostnameVerification(boolean verify) {
        }

//         @Override
//         public boolean isHostnameVerification() {
//             return false;
//         }

//         @Override
//         public void setSSLContext(javax.net.ssl.SSLContext context) {
//         }

//         @Override
//         public javax.net.ssl.SSLContext getSSLContext() {
//             return null;
//         }

//         @Override
//         public void setKeyManagerFactory(javax.net.ssl.KeyManagerFactory kmf) {
//         }

//         @Override
//         public javax.net.ssl.KeyManagerFactory getKeyManagerFactory() {
//             return null;
//         }

//         @Override
//         public void setTrustManagerFactory(javax.net.ssl.TrustManagerFactory tmf) {
//         }

//         @Override
//         public javax.net.ssl.TrustManagerFactory getTrustManagerFactory() {
//             return null;
//         }

//         @Override
//         public void setSSLParameters(javax.net.ssl.SSLParameters params) {
//         }

//         @Override
//         public javax.net.ssl.SSLParameters getSSLParameters() {
//             return null;
//         }

//         @Override
//         public void setSSLParametersConfiguration(SSLParametersConfiguration config) {
//         }

//         @Override
//         public SSLParametersConfiguration getSSLParametersConfiguration() {
//             return null;
//         }

//         @Override
//         public void setUseCipherSuitesOrder(boolean useCipherSuitesOrder) {
//         }

//         @Override
//         public boolean isUseCipherSuitesOrder() {
//             return false;
//         }

//         @Override
//         public void setEndpointIdentificationAlgorithm(String algorithm) {
//         }

//         @Override
//         public String getEndpointIdentificationAlgorithm() {
//             return null;
//         }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getSupportedProtocols() {
            return new String[0];
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getDefaultProtocols() {
            return new String[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    @Test
    void shouldReturnNullWhenWantClientAuthNotSet() {
        // Given: a freshly created configuration (setUp already performed)
        // When:
        Boolean result = configuration.isWantClientAuth();
        // Then:
        assertNull(result, "isWantClientAuth() should return null if not configured");
    }

    @Test
    void shouldReturnTrueWhenWantClientAuthSetToTrue() {
        // Given:
        configuration.setWantClientAuth(Boolean.TRUE);
        // When:
        Boolean result = configuration.isWantClientAuth();
        // Then:
        assertEquals(Boolean.TRUE, result, "isWantClientAuth() should return TRUE after being set");
    }

    @Test
    void shouldReturnFalseWhenWantClientAuthSetToFalse() {
        // Given:
        configuration.setWantClientAuth(Boolean.FALSE);
        // When:
        Boolean result = configuration.isWantClientAuth();
        // Then:
        assertEquals(Boolean.FALSE, result, "isWantClientAuth() should return FALSE after being set");
    }

    @Test
    void configureShouldPropagateWantClientAuthToSocket() throws Exception {
        // This test verifies that the configure(...) method uses isWantClientAuth()
        // to set the flag on the provided SSLConfigurable instance.
        // Given:
        MockSSLConfigurable socket = new MockSSLConfigurable();
        configuration.setWantClientAuth(Boolean.TRUE);
        // When:
        configuration.configure(socket);
        // Then:
        assertTrue(socket.isWantClientAuth(), "Socket should have wantClientAuth set to true after configuration");
    }

    /**
     * 3. Null assignment must not overwrite previous value **
     */
    @Test
    void shouldPreserveTrueWhenSettingNullAfterTrue() {
        // Given: true was set first
        configuration.setWantClientAuth(Boolean.TRUE);
        // When: we attempt to set null
        configuration.setWantClientAuth(null);
        // Then: the getter must still return true
        assertEquals(Boolean.TRUE, configuration.isWantClientAuth(), "Calling setWantClientAuth(null) after true must keep the value TRUE");
    }

    @Test
    void shouldPreserveFalseWhenSettingNullAfterFalse() {
        // Given: false was set first
        configuration.setWantClientAuth(Boolean.FALSE);
        // When: we attempt to set null
        configuration.setWantClientAuth(null);
        // Then: the getter must still return false
        assertEquals(Boolean.FALSE, configuration.isWantClientAuth(), "Calling setWantClientAuth(null) after false must keep the value FALSE");
    }
}