package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setNeedClientAuth_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal implementation of {@link SSLConfigurable}. It records the
     * {@code needClientAuth} and {@code hostnameVerification} flags while providing
     * empty implementations for the rest of the contract.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private boolean needClientAuth = false;

        private boolean hostnameVerification = false;

        // not used in tests but required by the interface
        private boolean wantClientAuth = false;

        @Override
        public void setNeedClientAuth(boolean need) {
            this.needClientAuth = need;
        }

        public boolean isNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

        // -----------------------------------------------------------------
        // The remaining methods are part of the SSLConfigurable contract but
        // are irrelevant for the current tests. They are implemented as no‑ops.
        // -----------------------------------------------------------------
//         @Override
//         public void setKeyStore(String keyStore) {
//         }

//         @Override
//         public void setKeyStorePassword(String password) {
//         }

//         @Override
//         public void setTrustStore(String trustStore) {
//         }

//         @Override
//         public void setTrustStorePassword(String password) {
//         }

        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

        public boolean isHostnameVerification() {
            return hostnameVerification;
        }

//         @Override
//         public void setProtocol(String protocol) {
//         }

//         @Override
//         public void setProvider(String provider) {
//         }

//         @Override
//         public void setCiphers(String[] ciphers) {
//         }

        @Override
        public void setEnabledProtocols(String[] protocols) {
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    /**
     * Supplies the three possible inputs for {@code needClientAuth}: true, false and null.
     *
     * @return a stream of Boolean values (including null)
     */
    private static Stream<Boolean> needClientAuthProvider() {
        return Stream.of(Boolean.TRUE, Boolean.FALSE, null);
    }

    @Test
    @DisplayName("setNeedClientAuth(true) should enable client authentication on the configurable")
    void testSetNeedClientAuthTrue() {
        // given
        configuration.setNeedClientAuth(Boolean.TRUE);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.isNeedClientAuth(), "Configurable should have needClientAuth set to true after configuration");
    }

    @Test
    @DisplayName("When needClientAuth is not set, default behaviour of the configurable is preserved")
    void testDefaultNeedClientAuthWhenNotSet() {
        // given: no call to setNeedClientAuth on configuration
        // when
        configuration.configure(configurable);
        // then: the configurable's default (false) should remain unchanged
        assertFalse(configurable.isNeedClientAuth(), "Configurable should retain its default needClientAuth value (false) when not configured");
    }

    @Test
    @DisplayName("setNeedClientAuth(null) should leave the configurable's setting unchanged")
    void testSetNeedClientAuthNull() {
        // given
        // set an explicit value first
        configurable.setNeedClientAuth(true);
        configuration.setNeedClientAuth(null);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.isNeedClientAuth(), "Configurable's needClientAuth should remain true when configuration is set to null");
    }

    /**
     * Verifies that {@link SSLParametersConfiguration#isNeedClientAuth()} returns exactly the
     * value supplied to {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)}.
     *
     * @param needClientAuth the value to set (true, false or null)
     */
    @ParameterizedTest(name = "setNeedClientAuth({0}) → isNeedClientAuth() returns {0}")
    @MethodSource("needClientAuthProvider")
    void testIsNeedClientAuthReflectsSetter(Boolean needClientAuth) {
        // when
        configuration.setNeedClientAuth(needClientAuth);
        // then
        assertEquals(needClientAuth, configuration.isNeedClientAuth(), "isNeedClientAuth() should return the same value that was set");
    }

    @Test
    @DisplayName("setNeedClientAuth(false) should disable client authentication on the configurable")
    void testSetNeedClientAuthFalse() {
        // given: explicitly set false on the configuration
        configuration.setNeedClientAuth(Boolean.FALSE);
        // when
        configuration.configure(configurable);
        // then: the configurable must reflect the false setting
        assertFalse(configurable.isNeedClientAuth(), "Configurable should have needClientAuth set to false after configuration");
    }
}