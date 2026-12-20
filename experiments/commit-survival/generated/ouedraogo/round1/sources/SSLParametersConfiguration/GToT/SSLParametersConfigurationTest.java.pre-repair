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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLParametersConfiguration}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public getters/setters.</li>
 *   <li>Basic configuration behaviour (default handling, inclusion/exclusion).</li>
 *   <li>Edge‑case handling for null / empty strings, whitespace handling and pattern precedence.</li>
 *   <li>Client‑auth and hostname‑verification flags.</li>
 *   <li>Internal private helpers via reflection (string splitting and inclusion logic).</li>
 * </ul>
 */
public class SSLParametersConfigurationTest {

    /** Simple concrete implementation of {@link SSLConfigurable} used for testing. */
    private static class TestSSLConfigurable implements SSLConfigurable {

        private String[] defaultProtocols;
        private String[] supportedProtocols;
        private String[] defaultCipherSuites;
        private String[] supportedCipherSuites;

        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private Boolean needClientAuth;
        private Boolean wantClientAuth;
        private Boolean hostnameVerification;

        TestSSLConfigurable(String[] defaultProtocols, String[] supportedProtocols,
                            String[] defaultCipherSuites, String[] supportedCipherSuites) {
            this.defaultProtocols = defaultProtocols;
            this.supportedProtocols = supportedProtocols;
            this.defaultCipherSuites = defaultCipherSuites;
            this.supportedCipherSuites = supportedCipherSuites;
        }

        @Override public String[] getDefaultProtocols() { return defaultProtocols; }

        @Override public String[] getSupportedProtocols() { return supportedProtocols; }

        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols; }

        @Override public String[] getDefaultCipherSuites() { return defaultCipherSuites; }

        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites; }

        @Override public void setEnabledCipherSuites(String[] cipherSuites) { this.enabledCipherSuites = cipherSuites; }

        @Override public void setNeedClientAuth(boolean state) { this.needClientAuth = state; }

        @Override public void setWantClientAuth(boolean state) { this.wantClientAuth = state; }

        @Override public void setHostnameVerification(boolean verifyHostname) { this.hostnameVerification = verifyHostname; }

        // Helper getters for assertions
        String[] getEnabledProtocols() { return enabledProtocols; }
        String[] getEnabledCipherSuites() { return enabledCipherSuites; }
        Boolean getNeedClientAuth() { return needClientAuth; }
        Boolean getWantClientAuth() { return wantClientAuth; }
        Boolean getHostnameVerification() { return hostnameVerification; }
    }

    /* ---------------------------------------------------------------------- */
    /*  Public getter / setter tests                                           */
    /* ---------------------------------------------------------------------- */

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
        cfg.setExcludedCipherSuites("TLS_DHE_RSA_WITH_AES_128_CBC_SHA");
        assertEquals("TLS_DHE_RSA_WITH_AES_128_CBC_SHA", cfg.getExcludedCipherSuites());
    }

    @Test
    public void testNeedClientAuthGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertTrue(cfg.isNeedClientAuth());
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertFalse(cfg.isNeedClientAuth());
        cfg.setNeedClientAuth(null);
        assertNull(cfg.isNeedClientAuth());
    }

    @Test
    public void testWantClientAuthGetterSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setWantClientAuth(Boolean.TRUE);
        assertTrue(cfg.isWantClientAuth());
        cfg.setWantClientAuth(Boolean.FALSE);
        assertFalse(cfg.isWantClientAuth());
        cfg.setWantClientAuth(null);
        assertNull(cfg.isWantClientAuth());
    }

    @Test
    public void testHostnameVerificationDefaultAndSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // default is false when null
        assertFalse(cfg.getHostnameVerification());
        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());
        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    /* ---------------------------------------------------------------------- */
    /*  configure() basic behaviour                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConfigureUsesDefaultWhenNoInclusionExclusion() {
        String[] defaultProtocols = {"TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};
        String[] defaultCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        String[] supportedCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket);

        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCiphers, socket.getEnabledCipherSuites());
        assertNull(socket.getNeedClientAuth());
        assertNull(socket.getWantClientAuth());
        assertNull(socket.getHostnameVerification());
    }

    @Test
    public void testConfigureWithIncludedProtocolsOnly() {
        String[] defaultProtocols = {"TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3", "TLSv1.1"};
        String[] defaultCiphers = {"C1", "C2"};
        String[] supportedCiphers = {"C1", "C2", "C3"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1, TLSv1.3"); // include TLSv1 (supported) and TLSv1.3
        cfg.configure(socket);

        // Expected: only the two included protocols that are supported
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.3"}, socket.getEnabledProtocols());
        // Cipher suites unchanged (no inclusion/exclusion)
        assertArrayEquals(defaultCiphers, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWithExcludedProtocolsOnly() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1");
        cfg.configure(socket);

        // Expected: default list minus the excluded one
        assertArrayEquals(new String[]{"TLSv1.2", "TLSv1.3"}, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludedAndExcludedProtocols() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3", "TLSv1.1"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1, TLSv1.2, TLSv1.3");
        cfg.setExcludedProtocols("TLSv1");
        cfg.configure(socket);

        // Expected: included set minus excluded => TLSv1.2, TLSv1.3
        assertArrayEquals(new String[]{"TLSv1.2", "TLSv1.3"}, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithCipherInclusionAndExclusion() {
        String[] defaultProtocols = {"TLSv1.2"};
        String[] supportedProtocols = {"TLSv1.2"};
        String[] defaultCiphers = {"C1", "C2", "C3"};
        String[] supportedCiphers = {"C1", "C2", "C3", "C4"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("C2, C4");
        cfg.setExcludedCipherSuites("C2");
        cfg.configure(socket);

        // Expected: only C4 (included) after exclusion of C2
        assertArrayEquals(new String[]{"C4"}, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureClientAuthFlags() {
        String[] defaultProtocols = {"TLSv1.2"};
        String[] supportedProtocols = {"TLSv1.2"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.configure(socket);

        assertTrue(socket.getNeedClientAuth());
        assertFalse(socket.getWantClientAuth());
    }

    @Test
    public void testConfigureHostnameVerificationFlag() {
        String[] defaultProtocols = {"TLSv1.2"};
        String[] supportedProtocols = {"TLSv1.2"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        cfg.configure(socket);

        assertTrue(socket.getHostnameVerification());
    }

    @Test
    public void testConfigureDoesNotTouchClientAuthWhenNull() {
        String[] defaultProtocols = {"TLSv1.2"};
        String[] supportedProtocols = {"TLSv1.2"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // leave needClientAuth and wantClientAuth as null
        cfg.configure(socket);

        assertNull(socket.getNeedClientAuth());
        assertNull(socket.getWantClientAuth());
    }

    /* ---------------------------------------------------------------------- */
    /*  Private helper tests via reflection                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringToArraySplitsCorrectly() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("stringToArray", String.class);
        m.setAccessible(true);

        String input = "  TLSv1 ,TLSv1.2 , TLSv1.3 ";
        String[] result = (String[]) m.invoke(cfg, input);
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.2", "TLSv1.3"}, result);
    }

    @Test
    public void testIncludedStringsHandlesNullsAndEmptyPatterns() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] defaults = {"A", "B", "C", "D"};

        // No include / exclude => returns copy of defaults
        String[] result1 = (String[]) m.invoke(cfg, defaults, null, null);
        assertArrayEquals(defaults, result1);

        // Include only "B, D"
        String[] result2 = (String[]) m.invoke(cfg, defaults, "B, D", null);
        assertArrayEquals(new String[]{"B", "D"}, result2);

        // Exclude only "C"
        String[] result3 = (String[]) m.invoke(cfg, defaults, null, "C");
        assertArrayEquals(new String[]{"A", "B", "D"}, result3);

        // Include "A,B" and exclude "B"
        String[] result4 = (String[]) m.invoke(cfg, defaults, "A, B", "B");
        assertArrayEquals(new String[]{"A"}, result4);
    }

    @Test
    public void testEnabledProtocolsMemoisation() throws Exception {
        // Verify that the enabledProtocols array is cached after first call.
        String[] defaultProtocols = {"TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1, TLSv1.3");
        // Use reflection to invoke the private method directly twice.
        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("enabledProtocols", String[].class, String[].class);
        m.setAccessible(true);

        String[] first = (String[]) m.invoke(cfg, supportedProtocols, defaultProtocols);
        String[] second = (String[]) m.invoke(cfg, supportedProtocols, defaultProtocols);

        // Both calls should return the same cached instance.
        assertSame(first, second);
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.3"}, first);
    }

    @Test
    public void testEnabledCipherSuitesMemoisation() throws Exception {
        String[] defaultCiphers = {"C1", "C2"};
        String[] supportedCiphers = {"C1", "C2", "C3"};

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("C2");
        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("enabledCipherSuites", String[].class, String[].class);
        m.setAccessible(true);

        String[] first = (String[]) m.invoke(cfg, supportedCiphers, defaultCiphers);
        String[] second = (String[]) m.invoke(cfg, supportedCiphers, defaultCiphers);

        assertSame(first, second);
        assertArrayEquals(new String[]{"C1"}, first);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case handling tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConfigureWithWhitespaceOnlyPatterns() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};
        String[] defaultCiphers = {"C1", "C2"};
        String[] supportedCiphers = {"C1", "C2", "C3"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // Patterns that resolve to empty after trimming should behave as if they were null
        cfg.setIncludedProtocols("   ");
        cfg.setExcludedProtocols("   ");
        cfg.configure(socket);

        // Should fallback to defaults because both are effectively empty
        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCiphers, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWhenIncludedPatternMatchesNothing() {
        String[] defaultProtocols = {"TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.3"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("NON_EXISTENT");
        cfg.configure(socket);

        // No protocol matches the include pattern => resulting array is empty
        assertArrayEquals(new String[0], socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWhenAllCipherSuitesExcluded() {
        String[] defaultProtocols = {"TLSv1.2"};
        String[] supportedProtocols = {"TLSv1.2"};
        String[] defaultCiphers = {"C1", "C2"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("C1, C2");
        cfg.configure(socket);

        // All cipher suites excluded => empty array
        assertArrayEquals(new String[0], socket.getEnabledCipherSuites());
    }
}
