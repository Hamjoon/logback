package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 tests for {@link SSLParametersConfiguration}.
 *
 * The tests cover:
 *   • basic getter/setter behaviour,
 *   • default handling of hostname verification,
 *   • inclusion/exclusion logic for protocols and cipher suites,
 *   • forwarding of client‑auth and hostname‑verification flags,
 *   • caching of the computed enabled arrays,
 *   • edge‑cases such as null/empty strings and whitespace handling.
 */
public class SSLParametersConfigurationTest {

    /** Simple concrete implementation of {@link SSLConfigurable} used in the tests. */
    private static class TestSSLConfigurable implements SSLConfigurable {

        // supplied by the test
        private final String[] supportedProtocols;
        private final String[] defaultProtocols;
        private final String[] supportedCipherSuites;
        private final String[] defaultCipherSuites;

        // values set by configure()
        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private Boolean needClientAuth;
        private Boolean wantClientAuth;
        private Boolean hostnameVerification;

        // counters to verify caching behaviour
        final AtomicInteger getSupportedProtocolsCalls = new AtomicInteger(0);
        final AtomicInteger getSupportedCipherSuitesCalls = new AtomicInteger(0);

        TestSSLConfigurable(String[] supportedProtocols, String[] defaultProtocols,
                            String[] supportedCipherSuites, String[] defaultCipherSuites) {
            this.supportedProtocols = supportedProtocols;
            this.defaultProtocols = defaultProtocols;
            this.supportedCipherSuites = supportedCipherSuites;
            this.defaultCipherSuites = defaultCipherSuites;
        }

        @Override
        public String[] getDefaultProtocols() {
            return defaultProtocols.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            getSupportedProtocolsCalls.incrementAndGet();
            return supportedProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols.clone();
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return defaultCipherSuites.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            getSupportedCipherSuitesCalls.incrementAndGet();
            return supportedCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] cipherSuites) {
            this.enabledCipherSuites = cipherSuites.clone();
        }

        @Override
        public void setNeedClientAuth(boolean state) {
            this.needClientAuth = state;
        }

        @Override
        public void setWantClientAuth(boolean state) {
            this.wantClientAuth = state;
        }

        @Override
        public void setHostnameVerification(boolean verifyHostname) {
            this.hostnameVerification = verifyHostname;
        }

        // Helper accessors for assertions
        String[] getEnabledProtocols() { return enabledProtocols; }
        String[] getEnabledCipherSuites() { return enabledCipherSuites; }
        Boolean getNeedClientAuthFlag() { return needClientAuth; }
        Boolean getWantClientAuthFlag() { return wantClientAuth; }
        Boolean getHostnameVerificationFlag() { return hostnameVerification; }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Simple getter / setter tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHostnameVerificationGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // default is false when internal flag is null
        assertFalse(cfg.getHostnameVerification());

        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());

        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    @Test
    public void testProtocolInclusionExclusionGettersSetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        assertEquals("TLSv1.2, TLSv1.3", cfg.getIncludedProtocols());

        cfg.setExcludedProtocols("SSLv3");
        assertEquals("SSLv3", cfg.getExcludedProtocols());

        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_GCM_SHA256");
        assertEquals("TLS_RSA_WITH_AES_128_GCM_SHA256", cfg.getIncludedCipherSuites());

        cfg.setExcludedCipherSuites("TLS_DHE_RSA_WITH_AES_256_CBC_SHA");
        assertEquals("TLS_DHE_RSA_WITH_AES_256_CBC_SHA", cfg.getExcludedCipherSuites());
    }

    @Test
    public void testClientAuthFlagsGettersSetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setNeedClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, cfg.isNeedClientAuth());

        cfg.setNeedClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, cfg.isNeedClientAuth());

        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, cfg.isWantClientAuth());

        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, cfg.isWantClientAuth());
    }

    /* --------------------------------------------------------------------- */
    /* 2. configure() – default behaviour (no includes/excludes)             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureUsesDefaultsWhenNoIncludeExclude() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1.2"};
        String[] supportedCiphers = {"TLS_RSA_WITH_AES_128_GCM_SHA256",
                                     "TLS_RSA_WITH_AES_256_GCM_SHA384"};
        String[] defaultCiphers = {"TLS_RSA_WITH_AES_128_GCM_SHA256"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.configure(socket);

        // enabled protocols/ciphers should be the defaults (copied)
        assertArrayEquals(defaults, socket.getEnabledProtocols());
        assertArrayEquals(defaultCiphers, socket.getEnabledCipherSuites());

        // client‑auth flags are null → no calls to socket setters
        assertNull(socket.getNeedClientAuthFlag());
        assertNull(socket.getWantClientAuthFlag());

        // hostname verification flag is null → no call
        assertNull(socket.getHostnameVerificationFlag());
    }

    /* --------------------------------------------------------------------- */
    /* 3. configure() – include only protocols                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureWithIncludedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        String[] defaults = {"TLSv1.2", "TLSv1.3"};
        String[] supportedCiphers = {"A", "B"};
        String[] defaultCiphers = {"A"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3"); // whitespace around comma

        cfg.configure(socket);

        // only the included protocols, intersected with supported, should be enabled
        String[] expected = {"TLSv1.2", "TLSv1.3"};
        assertArrayEquals(expected, socket.getEnabledProtocols());

        // cipher suites still default because we didn't touch them
        assertArrayEquals(defaultCiphers, socket.getEnabledCipherSuites());

        // caching: second configure must NOT call getSupportedProtocols again
        int callsBefore = socket.getSupportedProtocolsCalls.get();
        cfg.configure(socket);
        assertEquals(callsBefore, socket.getSupportedProtocolsCalls.get());
    }

    /* --------------------------------------------------------------------- */
    /* 4. configure() – exclude protocols                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureWithExcludedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] supportedCiphers = {"A"};
        String[] defaultCiphers = {"A"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("SSLv3");

        cfg.configure(socket);

        // All defaults except the excluded one
        String[] expected = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    /* --------------------------------------------------------------------- */
    /* 5. configure() – include & exclude cipher suites                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureWithIncludedAndExcludedCipherSuites() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] supportedCiphers = {
                "TLS_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_GCM_SHA384",
                "TLS_DHE_RSA_WITH_AES_256_CBC_SHA"
        };
        String[] defaultCiphers = supportedCiphers.clone();

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_GCM_SHA256, TLS_DHE_RSA_WITH_AES_256_CBC_SHA");
        cfg.setExcludedCipherSuites("TLS_DHE_RSA_WITH_AES_256_CBC_SHA"); // should be removed after include

        cfg.configure(socket);

        String[] expected = {"TLS_RSA_WITH_AES_128_GCM_SHA256"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    /* --------------------------------------------------------------------- */
    /* 6. configure() – need / want client auth forwarding                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureForClientAuthFlags() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] supportedCiphers = {"A"};
        String[] defaultCiphers = {"A"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // set both flags
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);

        cfg.configure(socket);

        assertEquals(Boolean.TRUE, socket.getNeedClientAuthFlag());
        assertEquals(Boolean.FALSE, socket.getWantClientAuthFlag());
    }

    @Test
    public void testConfigureDoesNotCallAuthWhenFlagIsNull() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] supportedCiphers = {"A"};
        String[] defaultCiphers = {"A"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // leave both flags null
        cfg.configure(socket);

        assertNull(socket.getNeedClientAuthFlag());
        assertNull(socket.getWantClientAuthFlag());
    }

    /* --------------------------------------------------------------------- */
    /* 7. configure() – hostname verification flag forwarding                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureHostnameVerificationForwarded() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] supportedCiphers = {"A"};
        String[] defaultCiphers = {"A"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setHostnameVerification(true);
        cfg.configure(socket);

        assertTrue(socket.getHostnameVerificationFlag());
    }

    @Test
    public void testConfigureDoesNotForwardHostnameVerificationWhenNull() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] supportedCiphers = {"A"};
        String[] defaultCiphers = {"A"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // hostnameVerification stays null → no call
        cfg.configure(socket);
        assertNull(socket.getHostnameVerificationFlag());
    }

    /* --------------------------------------------------------------------- */
    /* 8. Edge cases for include / exclude strings (null, empty, whitespace) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullEmptyAndWhitespaceIncludeExcludeStringsAreIgnored() {
        String[] supported = {"TLSv1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.2"};
        String[] supportedCiphers = {"A", "B"};
        String[] defaultCiphers = {"A", "B"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // All three variations should behave like “no rule”
        cfg.setIncludedProtocols(null);
        cfg.setExcludedProtocols("");
        cfg.configure(socket);
        assertArrayEquals(defaults, socket.getEnabledProtocols());

        // reset and try with whitespace only
        socket = new TestSSLConfigurable(supported, defaults, supportedCiphers, defaultCiphers);
        cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("   ");
        cfg.setExcludedProtocols("   ");
        cfg.configure(socket);
        assertArrayEquals(defaults, socket.getEnabledProtocols());
    }

    @Test
    public void testWhitespaceAroundCommaIsHandledCorrectly() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supportedCiphers = {"A", "B", "C"};
        String[] defaultCiphers = {"A", "B", "C"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // include with spaces around commas
        cfg.setIncludedProtocols("TLSv1.2 , TLSv1");
        cfg.configure(socket);
        String[] expected = {"TLSv1.2", "TLSv1"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    /* --------------------------------------------------------------------- */
    /* 9. Verify that private helper methods work via public API (indirect)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIncludedStringsLogicViaProtocolIncludeExclude() {
        // This test indirectly validates `includedStrings` and `stringToArray`.
        String[] supported = {"P1", "P2", "P3", "P4"};
        String[] defaults = {"P1", "P2", "P3", "P4"};
        String[] supportedCiphers = {"C1"};
        String[] defaultCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             supportedCiphers, defaultCiphers);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedProtocols("P2, P3");
        cfg.setExcludedProtocols("P3"); // exclude overrides include
        cfg.configure(socket);

        String[] expected = {"P2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }
}
