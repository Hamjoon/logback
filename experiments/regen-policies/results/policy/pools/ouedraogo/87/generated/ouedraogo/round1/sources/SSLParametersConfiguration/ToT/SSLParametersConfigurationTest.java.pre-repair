package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLParametersConfiguration}.
 *
 * <p>The tests exercise all public behaviour, the interaction with an
 * {@link SSLConfigurable} implementation, and the private helper methods
 * {@code includedStrings} and {@code stringToArray} via reflection (allowed
 * because the test resides in the same package).</p>
 *
 * <p>No external mocking frameworks are used – a simple concrete
 * {@code TestSSLConfigurable} is provided that records the values passed to
 * the configuration methods.</p>
 */
public class SSLParametersConfigurationTest {

    /** Simple concrete {@link SSLConfigurable} used by the tests. */
    private static class TestSSLConfigurable implements SSLConfigurable {

        private final String[] defaultProtocols;
        private final String[] supportedProtocols;
        private final String[] defaultCipherSuites;
        private final String[] supportedCipherSuites;

        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private Boolean needClientAuth;
        private Boolean wantClientAuth;
        private Boolean hostnameVerification;

        TestSSLConfigurable(String[] defaultProtocols, String[] supportedProtocols,
                            String[] defaultCipherSuites, String[] supportedCipherSuites) {
            this.defaultProtocols = defaultProtocols.clone();
            this.supportedProtocols = supportedProtocols.clone();
            this.defaultCipherSuites = defaultCipherSuites.clone();
            this.supportedCipherSuites = supportedCipherSuites.clone();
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

        // Accessors for assertions
        String[] getEnabledProtocols() { return enabledProtocols; }
        String[] getEnabledCipherSuites() { return enabledCipherSuites; }
        Boolean getNeedClientAuth() { return needClientAuth; }
        Boolean getWantClientAuth() { return wantClientAuth; }
        Boolean getHostnameVerification() { return hostnameVerification; }
    }

    /** Helper to invoke a private method via reflection. */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** Helper to read a private field via reflection. */
    private static Object readPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testHostnameVerificationFlag() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default is false when not set
        assertFalse(cfg.getHostnameVerification());

        // set to true and verify getter returns true
        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());

        // set back to false
        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    @Test
    public void testConfigureWithDefaultOnly() {
        // default and supported arrays are identical – no include/exclude set
        String[] defaultProtocols = {"TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1.2", "TLSv1.3"};
        String[] defaultCipherSuites = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                                         "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"};
        String[] supportedCipherSuites = defaultCipherSuites.clone();

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             defaultCipherSuites, supportedCipherSuites);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // No include/exclude, no client‑auth flags – configure should simply copy defaults
        cfg.configure(socket);

        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCipherSuites, socket.getEnabledCipherSuites());
        assertNull(socket.getNeedClientAuth());
        assertNull(socket.getWantClientAuth());
        assertNull(socket.getHostnameVerification());
    }

    @Test
    public void testConfigureWithIncludedAndExcludedPatterns() throws Exception {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3", "SSLv3"};
        String[] defaultCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA",
                                        "TLS_RSA_WITH_AES_256_CBC_SHA",
                                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        String[] supportedCipherSuites = defaultCipherSuites.clone();

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             defaultCipherSuites, supportedCipherSuites);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Include only TLSv1.2 and TLSv1.3, exclude TLSv1.3 → only TLSv1.2 should survive
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        cfg.setExcludedProtocols("TLSv1.3");

        // Include only RSA suites, exclude the 256‑bit one
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA");
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_256_CBC_SHA");

        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        cfg.configure(socket);

        // Protocol expectations
        String[] expectedProtocols = {"TLSv1.2"};
        assertArrayEquals(expectedProtocols, socket.getEnabledProtocols());

        // Cipher suite expectations
        String[] expectedCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        assertArrayEquals(expectedCipherSuites, socket.getEnabledCipherSuites());

        // Auth flags
        assertTrue(socket.getNeedClientAuth());
        assertFalse(socket.getWantClientAuth());

        // Hostname verification flag
        assertTrue(socket.getHostnameVerification());
    }

    @Test
    public void testIncludedStringsFiltering() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"alpha", "beta", "gamma", "delta", "epsilon"};

        // Include pattern matches "alpha" and "gamma", exclude "gamma"
        String included = "alpha, gamma";
        String excluded = "gamma";

        // invoke private method
        String[] result = (String[]) invokePrivate(cfg,
                "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, included, excluded);

        // Expect only "alpha"
        assertArrayEquals(new String[]{"alpha"}, result);
    }

    @Test
    public void testStringToArraySplitting() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Various whitespace combinations around commas
        String input = "  one ,two,  three ,   four  ,five  ";
        String[] expected = {"one", "two", "three", "four", "five"};

        String[] result = (String[]) invokePrivate(cfg,
                "stringToArray",
                new Class[]{String.class},
                input);

        assertArrayEquals(expected, result);
    }

    @Test
    public void testNeedAndWantClientAuthSettersAndGetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        assertNull(cfg.isNeedClientAuth());
        assertNull(cfg.isWantClientAuth());

        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);

        assertTrue(cfg.isNeedClientAuth());
        assertFalse(cfg.isWantClientAuth());
    }

    @Test
    public void testCachingOfEnabledProtocolsAndCipherSuites() throws Exception {
        String[] defaultProtocols = {"TLSv1.2", "TLSv1.3"};
        String[] supportedProtocols = {"TLSv1.2", "TLSv1.3", "TLSv1.1"};
        String[] defaultCipherSuites = {"CS1", "CS2"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             defaultCipherSuites, supportedCipherSuites);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // First configure – caches are null, so calculation happens
        cfg.configure(socket);
        String[] firstEnabledProtocols = socket.getEnabledProtocols();
        String[] firstEnabledCipherSuites = socket.getEnabledCipherSuites();

        // Change the socket defaults to something else to verify that second configure
        // does NOT recompute the cached arrays (they are stored inside the configuration)
        socket = new TestSSLConfigurable(
                new String[]{"TLSv1.1"},
                new String[]{"TLSv1.1"},
                new String[]{"CSX"},
                new String[]{"CSX"});

        // Second configure – should reuse cached values
        cfg.configure(socket);
        String[] secondEnabledProtocols = socket.getEnabledProtocols();
        String[] secondEnabledCipherSuites = socket.getEnabledCipherSuites();

        // The cached values must be identical to the ones obtained during the first call
        assertArrayEquals(firstEnabledProtocols, secondEnabledProtocols);
        assertArrayEquals(firstEnabledCipherSuites, secondEnabledCipherSuites);

        // Verify that the internal fields indeed hold the cached references
        String[] cachedProtocols = (String[]) readPrivateField(cfg, "enabledProtocols");
        String[] cachedCipherSuites = (String[]) readPrivateField(cfg, "enabledCipherSuites");
        assertSame(firstEnabledProtocols, cachedProtocols);
        assertSame(firstEnabledCipherSuites, cachedCipherSuites);
    }

    @Test
    public void testOptionHelperBehaviourWhenNoIncludesOrExcludes() {
        // Directly test the branch where both include and exclude strings are null/empty.
        // This is exercised through configure when the configuration fields are not set.
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Ensure the fields are null (the default state)
        assertNull(cfg.getIncludedProtocols());
        assertNull(cfg.getExcludedProtocols());
        assertNull(cfg.getIncludedCipherSuites());
        assertNull(cfg.getExcludedCipherSuites());

        // The private methods will fall back to defaults; we verify via reflection that
        // after invoking them the cached fields are populated.
        String[] dummySupported = {"TLSv1", "TLSv1.2"};
        String[] dummyDefault = {"TLSv1.2"};

        // invoke enabledProtocols
        String[] protos = (String[]) invokePrivate(cfg,
                "enabledProtocols",
                new Class[]{String[].class, String[].class},
                dummySupported, dummyDefault);
        assertArrayEquals(dummyDefault, protos);

        // invoke enabledCipherSuites
        String[] suites = (String[]) invokePrivate(cfg,
                "enabledCipherSuites",
                new Class[]{String[].class, String[].class},
                new String[]{"CS1"}, new String[]{"CS1"});
        assertArrayEquals(new String[]{"CS1"}, suites);
    }
}
