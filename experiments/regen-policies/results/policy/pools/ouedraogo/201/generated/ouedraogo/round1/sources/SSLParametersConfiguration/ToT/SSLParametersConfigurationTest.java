package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLParametersConfiguration}.
 *
 * <p>The tests exercise:
 * <ul>
 *   <li>all public getters / setters</li>
 *   <li>the {@code configure} method (including client‑auth and hostname‑verification flags)</li>
 *   <li>the private helper methods {@code enabledProtocols},
 *       {@code enabledCipherSuites}, {@code includedStrings} and {@code stringToArray}
 *       via reflection.</li>
 *   <li>edge cases such as null / empty include‑exclude strings and full exclusion.</li>
 * </ul>
 *
 * <p>Only classes that appear in the supplied source or the allowed dependency list are used.
 * No mocking framework is employed; a lightweight concrete implementation of {@link SSLConfigurable}
 * is provided locally for the purpose of the tests.
 */
public class SSLParametersConfigurationTest {

    /** Simple concrete {@link SSLConfigurable} used by the tests. */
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

        @Override public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        @Override public String[] getDefaultProtocols() {
            return defaultProtocols.clone();
        }

        @Override public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols.clone();
        }

        @Override public String[] getSupportedCipherSuites() {
            return supportedCipherSuites.clone();
        }

        @Override public String[] getDefaultCipherSuites() {
            return defaultCipherSuites.clone();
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

        // Accessors used by assertions
        String[] getEnabledProtocols() {
            return enabledProtocols == null ? null : enabledProtocols.clone();
        }

        String[] getEnabledCipherSuites() {
            return enabledCipherSuites == null ? null : enabledCipherSuites.clone();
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

    /* ---------------------------------------------------------------------- */
    /* Helper to invoke private methods via reflection                        */
    private static Object invokePrivate(String methodName, Class<?>[] paramTypes,
                                         Object target, Object... args) throws Exception {
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. getters / setters – simple sanity check                              */
    @Test
    public void testGettersAndSetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedProtocols("TLSv1,TLSv1.2");
        cfg.setExcludedProtocols("SSLv3");
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_256_CBC_SHA");
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        assertEquals("TLSv1,TLSv1.2", cfg.getIncludedProtocols());
        assertEquals("SSLv3", cfg.getExcludedProtocols());
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", cfg.getIncludedCipherSuites());
        assertEquals("TLS_RSA_WITH_AES_256_CBC_SHA", cfg.getExcludedCipherSuites());
        assertTrue(cfg.isNeedClientAuth());
        assertFalse(cfg.isWantClientAuth());
        assertTrue(cfg.getHostnameVerification());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. configure – default behaviour (no includes / excludes)              */
    @Test
    public void testConfigureUsesDefaultsWhenNoInclusionExclusion() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1.2"};
        String[] cipherSupported = {"TLS_RSA_WITH_AES_128_CBC_SHA",
                                     "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] cipherDefaults = {"TLS_RSA_WITH_AES_128_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                              cipherSupported, cipherDefaults);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // No includes / excludes, no client‑auth flags, no hostname verification
        cfg.configure(socket);

        assertArrayEquals(defaults, socket.getEnabledProtocols());
        assertArrayEquals(cipherDefaults, socket.getEnabledCipherSuites());
        assertNull(socket.getNeedClientAuth());
        assertNull(socket.getWantClientAuth());
        assertNull(socket.getHostnameVerification());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. configure – inclusion / exclusion of protocols and cipher suites    */
    @Test
    public void testConfigureWithIncludeAndExcludePatterns() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] cipherSupported = {"CIPHER_A", "CIPHER_B", "CIPHER_C"};
        String[] cipherDefaults = {"CIPHER_A", "CIPHER_B", "CIPHER_C"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                              cipherSupported, cipherDefaults);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedProtocols("TLSv1,TLSv1.2,SSLv3");
        cfg.setExcludedProtocols("TLSv1"); // should leave TLSv1.2 and SSLv3
        cfg.setIncludedCipherSuites("CIPHER_A, CIPHER_C");
        cfg.setExcludedCipherSuites("CIPHER_A"); // should leave only CIPHER_C

        cfg.configure(socket);

        // Expected protocol list after include+exclude
        String[] expectedProtocols = {"TLSv1.2", "SSLv3"};
        // Expected cipher suite list after include+exclude
        String[] expectedCiphers = {"CIPHER_C"};

        assertArrayEquals(expectedProtocols, socket.getEnabledProtocols());
        assertArrayEquals(expectedCiphers, socket.getEnabledCipherSuites());
    }

    /* ---------------------------------------------------------------------- */
    /* 4. configure – client‑auth and hostname verification flags            */
    @Test
    public void testConfigureClientAuthAndHostnameVerification() {
        String[] supported = {"TLSv1.2"};
        String[] defaults = {"TLSv1.2"};
        String[] cipherSupported = {"CIPHER_X"};
        String[] cipherDefaults = {"CIPHER_X"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                              cipherSupported, cipherDefaults);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        cfg.configure(socket);

        assertTrue(socket.getNeedClientAuth());
        assertFalse(socket.getWantClientAuth());
        assertTrue(socket.getHostnameVerification());
    }

    /* ---------------------------------------------------------------------- */
    /* 5. private stringToArray – handling of spaces and empty input          */
    @Test
    public void testStringToArraySplitsCorrectly() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Normal comma‑separated list with spaces
        String input = "TLSv1, TLSv1.2 ,TLSv1.3";
        String[] result = (String[]) invokePrivate("stringToArray",
                new Class[]{String.class}, cfg, input);
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.2", "TLSv1.3"}, result);

        // Single element (no comma)
        result = (String[]) invokePrivate("stringToArray",
                new Class[]{String.class}, cfg, "SSLv3");
        assertArrayEquals(new String[]{"SSLv3"}, result);

        // Empty string – split returns {""}
        result = (String[]) invokePrivate("stringToArray",
                new Class[]{String.class}, cfg, "");
        assertArrayEquals(new String[]{""}, result);
    }

    /* ---------------------------------------------------------------------- */
    /* 6. private includedStrings – include, exclude and combined scenarios   */
    @Test
    public void testIncludedStringsFiltering() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        String[] defaults = {"A", "B", "C", "D"};

        // include only B and C
        String[] result = (String[]) invokePrivate(
                "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                cfg,
                defaults,
                "B, C",
                null);
        assertArrayEquals(new String[]{"B", "C"}, result);

        // exclude D
        result = (String[]) invokePrivate(
                "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                cfg,
                defaults,
                null,
                "D");
        assertArrayEquals(new String[]{"A", "B", "C"}, result);

        // include B, exclude B (result should be empty)
        result = (String[]) invokePrivate(
                "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                cfg,
                defaults,
                "B",
                "B");
        assertArrayEquals(new String[]{}, result);
    }

    /* ---------------------------------------------------------------------- */
    /* 7. enabledProtocols – caching behaviour (method called twice)          */
    @Test
    public void testEnabledProtocolsIsCached() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                                                              new String[0], new String[0]);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // First call – should compute and store the array
        String[] first = (String[]) invokePrivate("enabledProtocols",
                new Class[]{String[].class, String[].class}, cfg,
                socket.getSupportedProtocols(),
                socket.getDefaultProtocols());

        // Change defaults to something else to prove caching (should have no effect)
        socket = new TestSSLConfigurable(supported,
                                         new String[]{"TLSv1"}, // different defaults
                                         new String[0],
                                         new String[0]);

        String[] second = (String[]) invokePrivate("enabledProtocols",
                new Class[]{String[].class, String[].class}, cfg,
                socket.getSupportedProtocols(),
                socket.getDefaultProtocols());

        // Both arrays must be identical (cached)
        assertSame(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /* 8. enabledCipherSuites – caching behaviour (method called twice)       */
    @Test
    public void testEnabledCipherSuitesIsCached() throws Exception {
        String[] supported = {"C1", "C2"};
        String[] defaults = {"C1", "C2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                              supported, defaults);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // First evaluation
        String[] first = (String[]) invokePrivate("enabledCipherSuites",
                new Class[]{String[].class, String[].class}, cfg,
                socket.getSupportedCipherSuites(),
                socket.getDefaultCipherSuites());

        // Change defaults – should not affect cached result
        socket = new TestSSLConfigurable(new String[0], new String[0],
                                         supported,
                                         new String[]{"C1"}); // different default list

        String[] second = (String[]) invokePrivate("enabledCipherSuites",
                new Class[]{String[].class, String[].class}, cfg,
                socket.getSupportedCipherSuites(),
                socket.getDefaultCipherSuites());

        assertSame(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /* 9. getHostnameVerification – null handling                             */
    @Test
    public void testGetHostnameVerificationWhenNull() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // hostnameVerification is null by default
        assertFalse(cfg.getHostnameVerification());
    }
}
