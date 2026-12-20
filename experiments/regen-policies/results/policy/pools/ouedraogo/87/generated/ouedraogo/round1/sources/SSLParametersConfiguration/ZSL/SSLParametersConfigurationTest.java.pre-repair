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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLParametersConfiguration}.
 *
 * <p>The tests use a simple concrete implementation of {@link SSLConfigurable}
 * defined as an inner class.  No external mocking frameworks are used – the
 * implementation records the values passed to the configuration methods so
 * that assertions can be made about the behaviour of {@code SSLParametersConfiguration}
 * under various configuration scenarios.</p>
 */
public class SSLParametersConfigurationTest {

    /**
     * Minimal concrete {@link SSLConfigurable} used only for testing.
     */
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

        TestSSLConfigurable(String[] supportedProtocols,
                            String[] defaultProtocols,
                            String[] supportedCipherSuites,
                            String[] defaultCipherSuites) {
            this.supportedProtocols = supportedProtocols.clone();
            this.defaultProtocols = defaultProtocols.clone();
            this.supportedCipherSuites = supportedCipherSuites.clone();
            this.defaultCipherSuites = defaultCipherSuites.clone();
        }

        @Override public String[] getDefaultProtocols() {
            return defaultProtocols.clone();
        }

        @Override public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        @Override public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols.clone();
        }

        @Override public String[] getDefaultCipherSuites() {
            return defaultCipherSuites.clone();
        }

        @Override public String[] getSupportedCipherSuites() {
            return supportedCipherSuites.clone();
        }

        @Override public void setEnabledCipherSuites(String[] cipherSuites) {
            this.enabledCipherSuites = cipherSuites.clone();
        }

        @Override public void setNeedClientAuth(boolean state) {
            this.needClientAuth = state;
        }

        @Override public void setWantClientAuth(boolean state) {
            this.wantClientAuth = state;
        }

        @Override public void setHostnameVerification(boolean verifyHostname) {
            this.hostnameVerification = verifyHostname;
        }

        // Helper getters for assertions
        String[] getEnabledProtocols() {
            return enabledProtocols != null ? enabledProtocols.clone() : null;
        }

        String[] getEnabledCipherSuites() {
            return enabledCipherSuites != null ? enabledCipherSuites.clone() : null;
        }

        Boolean getNeedClientAuth() {
            return needClientAuth;
        }

        Boolean getWantClientAuth() {
            return wantClientAuth;
        }

        Boolean getHostnameVerification() {
            return hostnameVerification;
        }
    }

    /**
     * Utility to invoke private methods via reflection.
     */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    // -------------------------------------------------------------------------
    //  Tests for basic configuration (no includes / excludes)
    // -------------------------------------------------------------------------

    @Test
    public void testConfigureUsesDefaultWhenNoIncludeOrExclude() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1.1", "TLSv1.2"};
        String[] cipherSupported = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] cipherDefaults = {"TLS_RSA_WITH_AES_128_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             cipherSupported, cipherDefaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // no includes / excludes set
        cfg.configure(socket);

        // Expect default protocols & cipher suites unchanged
        assertArrayEquals(defaults, socket.getEnabledProtocols());
        assertArrayEquals(cipherDefaults, socket.getEnabledCipherSuites());

        // client‑auth and hostname verification remain untouched (null)
        assertNull(socket.getNeedClientAuth());
        assertNull(socket.getWantClientAuth());
        assertNull(socket.getHostnameVerification());
    }

    // -------------------------------------------------------------------------
    //  Tests for include / exclude handling of protocols
    // -------------------------------------------------------------------------

    @Test
    public void testIncludeAndExcludeProtocols() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3"); // include two
        cfg.setExcludedProtocols("TLSv1.2");        // exclude one

        cfg.configure(socket);

        // Expected: only TLSv1.3 remains (included then excluded)
        String[] expected = {"TLSv1.3"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testIncludeOnlyProtocols() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2"); // only TLSv1.2 should survive

        cfg.configure(socket);

        String[] expected = {"TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testExcludeOnlyProtocols() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1.1");

        cfg.configure(socket);

        String[] expected = {"TLSv1", "TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    // -------------------------------------------------------------------------
    //  Tests for include / exclude handling of cipher suites
    // -------------------------------------------------------------------------

    @Test
    public void testIncludeAndExcludeCipherSuites() throws Exception {
        String[] supported = {"CS1", "CS2", "CS3"};
        String[] defaults = {"CS1", "CS2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS2,CS3");
        cfg.setExcludedCipherSuites("CS2");

        cfg.configure(socket);

        String[] expected = {"CS3"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testIncludeOnlyCipherSuites() throws Exception {
        String[] supported = {"CS_A", "CS_B", "CS_C"};
        String[] defaults = {"CS_A", "CS_B"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS_C");

        cfg.configure(socket);

        String[] expected = {"CS_C"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testExcludeOnlyCipherSuites() throws Exception {
        String[] supported = {"CS_X", "CS_Y", "CS_Z"};
        String[] defaults = {"CS_X", "CS_Y", "CS_Z"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("CS_Y");

        cfg.configure(socket);

        String[] expected = {"CS_X", "CS_Z"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    // -------------------------------------------------------------------------
    //  Tests for client‑auth and hostname verification flags
    // -------------------------------------------------------------------------

    @Test
    public void testNeedAndWantClientAuthAreApplied() throws Exception {
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.configure(socket);

        assertTrue(socket.getNeedClientAuth());
        assertFalse(socket.getWantClientAuth());
    }

    @Test
    public void testHostnameVerificationFlag() throws Exception {
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        cfg.configure(socket);

        // getter should reflect the value we set
        assertTrue(cfg.getHostnameVerification());
        // socket must have received the same flag
        assertTrue(socket.getHostnameVerification());
    }

    @Test
    public void testHostnameVerificationDefaultIsFalse() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertFalse(cfg.getHostnameVerification());
    }

    // -------------------------------------------------------------------------
    //  Direct tests of private helper methods (via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void testStringToArraySplitsOnCommasAndIgnoresSpaces() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String input = "  TLSv1 , TLSv1.2 ,TLSv1.3  ";
        String[] result = (String[]) invokePrivate(cfg, "stringToArray",
                new Class[]{String.class}, input);

        assertArrayEquals(new String[]{"TLSv1", "TLSv1.2", "TLSv1.3"}, result);
    }

    @Test
    public void testIncludedStringsRespectsIncludeThenExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"A", "B", "C", "D"};
        // include B and C, then exclude C -> only B should survive
        String included = "B, C";
        String excluded = "C";

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, included, excluded);

        assertArrayEquals(new String[]{"B"}, result);
    }

    @Test
    public void testIncludedStringsWithNullIncludeUsesAllAndThenExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"A", "B", "C"};
        String excluded = "B";

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, null, excluded);

        assertArrayEquals(new String[]{"A", "C"}, result);
    }

    @Test
    public void testEnabledProtocolsCaching() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.2"};
        String[] defaults = {"TLSv1"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                             new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // first call – should compute and cache
        String[] first = (String[]) invokePrivate(cfg, "enabledProtocols",
                new Class[]{String[].class, String[].class},
                socket.getSupportedProtocols(), socket.getDefaultProtocols());

        // modify the socket defaults after caching (should have no effect)
        socket = new TestSSLConfigurable(supported, new String[]{"TLSv1.2"},
                                         new String[0], new String[0]);

        // second call – should return the cached value, not the new default
        String[] second = (String[]) invokePrivate(cfg, "enabledProtocols",
                new Class[]{String[].class, String[].class},
                socket.getSupportedProtocols(), socket.getDefaultProtocols());

        assertArrayEquals(first, second);
        assertArrayEquals(new String[]{"TLSv1"}, second);
    }

    @Test
    public void testEnabledCipherSuitesCaching() throws Exception {
        String[] supported = {"CS1", "CS2"};
        String[] defaults = {"CS1"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // first computation
        String[] first = (String[]) invokePrivate(cfg, "enabledCipherSuites",
                new Class[]{String[].class, String[].class},
                socket.getSupportedCipherSuites(), socket.getDefaultCipherSuites());

        // Change defaults – should not affect cached result
        socket = new TestSSLConfigurable(new String[0], new String[0],
                                         supported, new String[]{"CS2"});

        String[] second = (String[]) invokePrivate(cfg, "enabledCipherSuites",
                new Class[]{String[].class, String[].class},
                socket.getSupportedCipherSuites(), socket.getDefaultCipherSuites());

        assertArrayEquals(first, second);
        assertArrayEquals(new String[]{"CS1"}, second);
    }
}
