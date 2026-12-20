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
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Comprehensive JUnit4 tests for {@link SSLParametersConfiguration}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default behaviour (no include/exclude patterns)</li>
 *   <li>Include‑only, exclude‑only and combined include/exclude logic for protocols and cipher suites</li>
 *   <li>Caching of enabled protocols/cipher suites</li>
 *   <li>Hostname verification flag propagation</li>
 *   <li>Client‑authentication flags propagation</li>
 *   <li>Private helper methods {@code stringToArray} and {@code includedStrings}</li>
 *   <li>Getter/Setter pairs for all configurable properties</li>
 * </ul>
 *
 * A tiny concrete implementation of {@link SSLConfigurable} is used instead of mocking,
 * as required by the task description.
 */
public class SSLParametersConfigurationTest {

    /**
     * Simple concrete {@link SSLConfigurable} that records the values it receives.
     */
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

        @Override public String[] getDefaultProtocols() { return defaultProtocols.clone(); }

        @Override public String[] getSupportedProtocols() { return supportedProtocols.clone(); }

        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols.clone(); }

        @Override public String[] getDefaultCipherSuites() { return defaultCipherSuites.clone(); }

        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites.clone(); }

        @Override public void setEnabledCipherSuites(String[] cipherSuites) { this.enabledCipherSuites = cipherSuites.clone(); }

        @Override public void setNeedClientAuth(boolean state) { this.needClientAuth = state; }

        @Override public void setWantClientAuth(boolean state) { this.wantClientAuth = state; }

        @Override public void setHostnameVerification(boolean verifyHostname) { this.hostnameVerification = verifyHostname; }

        // Accessors for assertions
        String[] getEnabledProtocols() { return enabledProtocols != null ? enabledProtocols.clone() : null; }

        String[] getEnabledCipherSuites() { return enabledCipherSuites != null ? enabledCipherSuites.clone() : null; }

        Boolean getNeedClientAuth() { return needClientAuth; }

        Boolean getWantClientAuth() { return wantClientAuth; }

        Boolean getHostnameVerification() { return hostnameVerification; }
    }

    /**
     * Helper to invoke private methods via reflection.
     */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testDefaultConfigurationUsesDefaultValues() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] supportedCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             defaultCiphers, supportedCiphers);

        cfg.configure(socket);

        assertArrayEquals("Enabled protocols should be the defaults when no include/exclude is set",
                defaultProtocols, socket.getEnabledProtocols());

        assertArrayEquals("Enabled cipher suites should be the defaults when no include/exclude is set",
                defaultCiphers, socket.getEnabledCipherSuites());
    }

    @Test
    public void testIncludeOnlyProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.1");

        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             new String[0], new String[0]);

        cfg.configure(socket);

        String[] expected = {"TLSv1.1", "TLSv1.2"};
        // Order follows the order in supportedProtocols after filtering
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testExcludeOnlyProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1");

        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             new String[0], new String[0]);

        cfg.configure(socket);

        String[] expected = {"TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testIncludeAndExcludeProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1, TLSv1.2");
        cfg.setExcludedProtocols("TLSv1");

        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                                                             new String[0], new String[0]);

        cfg.configure(socket);

        String[] expected = {"TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testIncludeOnlyCipherSuites() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256, TLS_RSA_WITH_AES_256_CBC_SHA");

        String[] defaultCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] supportedCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA",
                                    "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             defaultCiphers, supportedCiphers);

        cfg.configure(socket);

        String[] expected = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testExcludeOnlyCipherSuites() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");

        String[] defaultCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] supportedCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             defaultCiphers, supportedCiphers);

        cfg.configure(socket);

        String[] expected = {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testCachingOfEnabledProtocols() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2");

        String[] defaultProtocols1 = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket1 = new TestSSLConfigurable(defaultProtocols1, supportedProtocols,
                                                             new String[0], new String[0]);

        cfg.configure(socket1);
        assertArrayEquals(new String[]{"TLSv1.2"}, socket1.getEnabledProtocols());

        // Change defaults – the cached value should still be used
        String[] defaultProtocols2 = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket2 = new TestSSLConfigurable(defaultProtocols2, supportedProtocols,
                                                             new String[0], new String[0]);
        cfg.configure(socket2);
        // Still only TLSv1.2 because the result was cached after first call
        assertArrayEquals(new String[]{"TLSv1.2"}, socket2.getEnabledProtocols());
    }

    @Test
    public void testHostnameVerificationPropagation() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);

        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             new String[0], new String[0]);

        cfg.configure(socket);
        assertTrue("Hostname verification flag should be propagated", socket.getHostnameVerification());
    }

    @Test
    public void testClientAuthFlagsPropagation() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);

        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                                                             new String[0], new String[0]);

        cfg.configure(socket);
        assertEquals(Boolean.TRUE, socket.getNeedClientAuth());
        assertEquals(Boolean.FALSE, socket.getWantClientAuth());
    }

    @Test
    public void testStringToArrayPrivateMethod() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String input = "  TLSv1 ,TLSv1.2 , TLSv1.1  ";
        String[] result = (String[]) invokePrivate(cfg, "stringToArray",
                new Class[]{String.class}, input);

        String[] expected = {"TLSv1", "TLSv1.2", "TLSv1.1"};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testIncludedStringsPrivateMethod() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"A", "B", "C", "D"};
        String include = "A, C";
        String exclude = "C";

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, include, exclude);

        String[] expected = {"A"};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testGetterSetterPairs() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedProtocols("TLSv1");
        assertEquals("TLSv1", cfg.getIncludedProtocols());

        cfg.setExcludedProtocols("TLSv1.1");
        assertEquals("TLSv1.1", cfg.getExcludedProtocols());

        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", cfg.getIncludedCipherSuites());

        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_256_CBC_SHA");
        assertEquals("TLS_RSA_WITH_AES_256_CBC_SHA", cfg.getExcludedCipherSuites());

        cfg.setNeedClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, cfg.isNeedClientAuth());

        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, cfg.isWantClientAuth());

        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());
    }
}
