package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Unit tests for {@link SSLParametersConfiguration}.
 *
 * The tests cover:
 * <ul>
 *   <li>Simple getters/setters.</li>
 *   <li>Default behaviour of {@code configure(..)} when no include/exclude patterns are supplied.</li>
 *   <li>Filtering logic for include / exclude protocol and cipher suite patterns.</li>
 *   <li>Edge‑case handling of null / empty / whitespace patterns.</li>
 *   <li>Caching of computed enabled protocols / cipher suites.</li>
 *   <li>Hostname verification default handling.</li>
 * </ul>
 */
public class SSLParametersConfigurationTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementation of SSLConfigurable used by the tests            */
    /* --------------------------------------------------------------------- */
    private static class TestSSLConfigurable implements SSLConfigurable {

        private final String[] supportedProtocols;
        private final String[] defaultProtocols;
        private final String[] supportedCipherSuites;
        private final String[] defaultCipherSuites;

        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private Boolean needClientAuth;
        private Boolean wantClientAuth;
        private Boolean hostnameVerification;

        TestSSLConfigurable(String[] supportedProtocols, String[] defaultProtocols,
                            String[] supportedCipherSuites, String[] defaultCipherSuites) {
            this.supportedProtocols = supportedProtocols.clone();
            this.defaultProtocols = defaultProtocols.clone();
            this.supportedCipherSuites = supportedCipherSuites.clone();
            this.defaultCipherSuites = defaultCipherSuites.clone();
        }

        @Override public String[] getSupportedProtocols() { return supportedProtocols.clone(); }
        @Override public String[] getDefaultProtocols()   { return defaultProtocols.clone(); }
        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols.clone(); }
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }
        @Override public String[] getDefaultCipherSuites()   { return defaultCipherSuites.clone(); }
        @Override public void setEnabledCipherSuites(String[] cipherSuites) { this.enabledCipherSuites = cipherSuites.clone(); }

        @Override public void setNeedClientAuth(boolean state) { this.needClientAuth = state; }
        @Override public void setWantClientAuth(boolean state) { this.wantClientAuth = state; }
        @Override public void setHostnameVerification(boolean verifyHostname) { this.hostnameVerification = verifyHostname; }

        // accessor methods for assertions
        String[] getEnabledProtocols() { return enabledProtocols == null ? null : enabledProtocols.clone(); }
        String[] getEnabledCipherSuites() { return enabledCipherSuites == null ? null : enabledCipherSuites.clone(); }
        Boolean getNeedClientAuth() { return needClientAuth; }
        Boolean getWantClientAuth() { return wantClientAuth; }
        Boolean getHostnameVerification() { return hostnameVerification; }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Simple getter / setter tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIncludedProtocolsGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        assertEquals("TLSv1.2, TLSv1.3", cfg.getIncludedProtocols());
    }

    @Test
    public void testExcludedProtocolsGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("SSLv3");
        assertEquals("SSLv3", cfg.getExcludedProtocols());
    }

    @Test
    public void testIncludedCipherSuitesGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA");
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA",
                cfg.getIncludedCipherSuites());
    }

    @Test
    public void testExcludedCipherSuitesGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("TLS_NULL_WITH_NULL_NULL");
        assertEquals("TLS_NULL_WITH_NULL_NULL", cfg.getExcludedCipherSuites());
    }

    @Test
    public void testNeedClientAuthGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertTrue(cfg.isNeedClientAuth());
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertFalse(cfg.isNeedClientAuth());
    }

    @Test
    public void testWantClientAuthGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setWantClientAuth(Boolean.TRUE);
        assertTrue(cfg.isWantClientAuth());
        cfg.setWantClientAuth(Boolean.FALSE);
        assertFalse(cfg.isWantClientAuth());
    }

    @Test
    public void testHostnameVerificationDefaultFalse() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertFalse(cfg.getHostnameVerification());
    }

    @Test
    public void testHostnameVerificationGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());
        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    /* --------------------------------------------------------------------- */
    /* 2. configure(..) – default behaviour (no include/exclude patterns)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureUsesDefaultWhenNoPatterns() {
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultProtocols   = {"TLSv1.2"};
        String[] supportedCiphers   = {"CIPHER_A", "CIPHER_B", "CIPHER_C"};
        String[] defaultCiphers     = {"CIPHER_B"};

        TestSSLConfigurable socket = new TestSSLConfigurable(
                supportedProtocols, defaultProtocols,
                supportedCiphers, defaultCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // No include / exclude configuration -> should fall back to defaults
        cfg.configure(socket);

        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCiphers, socket.getEnabledCipherSuites());

        // client‑auth flags are null – nothing should be set on the socket
        assertNull(socket.getNeedClientAuth());
        assertNull(socket.getWantClientAuth());

        // hostname verification is null – nothing should be set
        assertNull(socket.getHostnameVerification());
    }

    /* --------------------------------------------------------------------- */
    /* 3. configure(..) – include / exclude filtering                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureWithIncludeExcludeProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        String[] defaults  = {"TLSv1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(
                supported, defaults,
                new String[]{"C1"}, new String[]{"C1"}); // cipher suites irrelevant for this test

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        cfg.setExcludedProtocols("TLSv1.3"); // exclude TLSv1.3 after inclusion

        cfg.configure(socket);

        // Expected: only TLSv1.2 survives
        assertArrayEquals(new String[]{"TLSv1.2"}, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludeExcludeCipherSuites() {
        String[] supportedCiphers = {"C1", "C2", "C3", "C4"};
        String[] defaultCiphers   = {"C1", "C2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[]{"P1"}, new String[]{"P1"},
                supportedCiphers, defaultCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("C2, C3, C4");
        cfg.setExcludedCipherSuites("C3"); // remove C3 after inclusion

        cfg.configure(socket);

        // Expected: C2 and C4 (C3 excluded, C1 never included)
        assertArrayEquals(new String[]{"C2", "C4"}, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureAppliesClientAuthAndHostnameVerification() {
        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[]{"P"}, new String[]{"P"},
                new String[]{"C"}, new String[]{"C"});

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        cfg.configure(socket);

        assertTrue(socket.getNeedClientAuth());
        assertFalse(socket.getWantClientAuth());
        assertTrue(socket.getHostnameVerification());
    }

    /* --------------------------------------------------------------------- */
    /* 4. Edge‑case handling for include / exclude strings                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIncludeStringWithSpacesAndEmptyEntries() {
        String[] supported = {"A", "B", "C"};
        String[] defaults  = {"A", "B", "C"};
        TestSSLConfigurable socket = new TestSSLConfigurable(
                supported, defaults,
                new String[]{"X"}, new String[]{"X"});

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // note the spaces and the empty entry after the final comma
        cfg.setIncludedProtocols("  B  , , C ,   ");
        cfg.configure(socket);

        // Expected: B and C (empty entries are ignored)
        assertArrayEquals(new String[]{"B", "C"}, socket.getEnabledProtocols());
    }

    @Test
    public void testExcludeStringThatMatchesAll() {
        String[] supported = {"P1", "P2"};
        String[] defaults  = {"P1", "P2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(
                supported, defaults,
                new String[]{"C1"}, new String[]{"C1"});

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("P1, P2");
        cfg.configure(socket);

        // All protocols excluded → empty array
        assertArrayEquals(new String[0], socket.getEnabledProtocols());
    }

    @Test
    public void testIncludeAndExcludeBothNullShouldYieldDefaults() {
        String[] supported = {"X", "Y"};
        String[] defaults   = {"Y"};
        TestSSLConfigurable socket = new TestSSLConfigurable(
                supported, defaults,
                new String[]{"C1"}, new String[]{"C1"});

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols(null);
        cfg.setExcludedProtocols(null);
        cfg.configure(socket);

        // Should fall back to defaults
        assertArrayEquals(defaults, socket.getEnabledProtocols());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Caching behaviour – enabled arrays are computed once               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEnabledArraysAreCachedAcrossMultipleConfigureCalls() {
        String[] supported1 = {"P1", "P2"};
        String[] defaults1  = {"P1"};
        TestSSLConfigurable socket1 = new TestSSLConfigurable(
                supported1, defaults1,
                new String[]{"C1"}, new String[]{"C1"});

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("P2"); // include only P2
        cfg.configure(socket1);
        assertArrayEquals(new String[]{"P2"}, socket1.getEnabledProtocols());

        // Second socket has different defaults; because of caching,
        // the previously computed enabledProtocols array (["P2"]) must be reused.
        String[] supported2 = {"P1", "P2", "P3"};
        String[] defaults2  = {"P3"};
        TestSSLConfigurable socket2 = new TestSSLConfigurable(
                supported2, defaults2,
                new String[]{"C1"}, new String[]{"C1"});
        cfg.configure(socket2);
        assertArrayEquals(new String[]{"P2"}, socket2.getEnabledProtocols());
    }

    @Test
    public void testEnabledCipherSuitesAreCachedAcrossMultipleConfigureCalls() {
        String[] supportedCiphers1 = {"C1", "C2"};
        String[] defaultsCiphers1  = {"C1"};
        TestSSLConfigurable socket1 = new TestSSLConfigurable(
                new String[]{"P"}, new String[]{"P"},
                supportedCiphers1, defaultsCiphers1);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("C2");
        cfg.configure(socket1);
        assertArrayEquals(new String[]{"C2"}, socket1.getEnabledCipherSuites());

        // Second socket with different defaults – cached result must be reused.
        String[] supportedCiphers2 = {"C1", "C2", "C3"};
        String[] defaultsCiphers2  = {"C3"};
        TestSSLConfigurable socket2 = new TestSSLConfigurable(
                new String[]{"P"}, new String[]{"P"},
                supportedCiphers2, defaultsCiphers2);
        cfg.configure(socket2);
        assertArrayEquals(new String[]{"C2"}, socket2.getEnabledCipherSuites());
    }

    /* --------------------------------------------------------------------- */
    /* 6. Direct tests of the private helper methods via reflection (optional) */
    /* --------------------------------------------------------------------- */

    // The private methods are exercised indirectly through the public API.
    // If one wishes to test them directly, reflection can be used, but the
    // current test suite already provides coverage for the underlying logic.
}
