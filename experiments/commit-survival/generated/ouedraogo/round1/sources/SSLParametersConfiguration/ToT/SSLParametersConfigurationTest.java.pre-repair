package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Arrays;
import static org.junit.Assert.*;

public class SSLParametersConfigurationTest {

    /**
     * Simple concrete implementation of {@link SSLConfigurable} used for testing.
     */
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

        @Override
        public String[] getDefaultProtocols() {
            return defaultProtocols;
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols;
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols;
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return defaultCipherSuites;
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites;
        }

        @Override
        public void setEnabledCipherSuites(String[] cipherSuites) {
            this.enabledCipherSuites = cipherSuites;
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

        // getters for assertions
        String[] getEnabledProtocols() {
            return enabledProtocols;
        }

        String[] getEnabledCipherSuites() {
            return enabledCipherSuites;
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

    /* --------------------------------------------------------------------- */
    /* Helper to invoke private methods via reflection                       */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* -------------------------- configure() ----------------------------- */

    @Test
    public void testConfigureUsesDefaultProtocolsWhenNoIncludeExclude() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        String[] supportedCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket);

        assertArrayEquals("Enabled protocols should be the default set",
                defaultProtos, socket.getEnabledProtocols());

        assertArrayEquals("Enabled cipher suites should be the default set",
                defaultCiphers, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWithIncludedProtocol() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2");

        cfg.configure(socket);
        assertArrayEquals(new String[]{"TLSv1.2"}, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithExcludedProtocol() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1.1");

        cfg.configure(socket);
        // Expected: all supported except TLSv1.1
        String[] expected = {"TLSv1", "TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludeAndExcludeProtocol() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1", "C2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.1, TLSv1.2");
        cfg.setExcludedProtocols("TLSv1.1");

        cfg.configure(socket);
        assertArrayEquals(new String[]{"TLSv1.2"}, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureCipherSuiteIncludeExclude() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1"};
        String[] defaultCiphers = {"C1", "C2"};
        String[] supportedCiphers = {"C1", "C2", "C3", "C4"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("C3, C4");
        cfg.setExcludedCipherSuites("C3");

        cfg.configure(socket);
        assertArrayEquals(new String[]{"C4"}, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureClientAuthFlags() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);

        cfg.configure(socket);
        assertTrue("needClientAuth should be set to true", socket.getNeedClientAuth());
        assertFalse("wantClientAuth should be set to false", socket.getWantClientAuth());
    }

    @Test
    public void testConfigureHostnameVerification() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);

        cfg.configure(socket);
        assertTrue("hostnameVerification should be true", cfg.getHostnameVerification());
        assertTrue("socket should receive hostnameVerification true", socket.getHostnameVerification());
    }

    /* --------------------------- getHostnameVerification --------------------------- */

    @Test
    public void testGetHostnameVerificationDefaultsToFalse() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertFalse("When not set, hostnameVerification should be false", cfg.getHostnameVerification());
    }

    @Test
    public void testSetAndGetHostnameVerification() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());
    }

    /* --------------------------- private helper methods --------------------------- */

    @Test
    public void testStringToArraySplitsCorrectly() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        String input = "TLSv1, TLSv1.1 ,TLSv1.2 ,  TLSv1.3";
        String[] expected = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};

        String[] result = (String[]) invokePrivate(cfg, "stringToArray",
                new Class[]{String.class}, input);
        assertArrayEquals(expected, result);
    }

    @Test
    public void testIncludedStringsWithOnlyInclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        String[] defaults = {"A", "B", "C", "D"};
        String include = "B, D";

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, include, null);
        assertArrayEquals(new String[]{"B", "D"}, result);
    }

    @Test
    public void testIncludedStringsWithOnlyExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        String[] defaults = {"A", "B", "C", "D"};
        String exclude = "B, D";

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, null, exclude);
        assertArrayEquals(new String[]{"A", "C"}, result);
    }

    @Test
    public void testIncludedStringsWithIncludeAndExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        String[] defaults = {"A", "B", "C", "D", "E"};
        String include = "B, C, D, E";
        String exclude = "C, D";

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, include, exclude);
        assertArrayEquals(new String[]{"B", "E"}, result);
    }

    @Test
    public void testIncludedStringsWhenBothParametersNullReturnsAll() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        String[] defaults = {"X", "Y", "Z"};

        String[] result = (String[]) invokePrivate(cfg, "includedStrings",
                new Class[]{String[].class, String.class, String.class},
                defaults, null, null);
        assertArrayEquals(defaults, result);
    }

    /* --------------------------- enabledProtocols / enabledCipherSuites caching --------------------------- */

    @Test
    public void testEnabledProtocolsCaching() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1", "TLSv1.2"};
        String[] defaultCiphers = {"C1"};
        String[] supportedCiphers = {"C1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2");

        // first call populates cache
        String[] first = (String[]) invokePrivate(cfg, "enabledProtocols",
                new Class[]{String[].class, String[].class},
                socket.getSupportedProtocols(), socket.getDefaultProtocols());

        // second call should return the same cached array instance
        String[] second = (String[]) invokePrivate(cfg, "enabledProtocols",
                new Class[]{String[].class, String[].class},
                socket.getSupportedProtocols(), socket.getDefaultProtocols());

        assertSame("enabledProtocols should be cached and return same instance", first, second);
        assertArrayEquals(new String[]{"TLSv1.2"}, first);
    }

    @Test
    public void testEnabledCipherSuitesCaching() throws Exception {
        String[] defaultProtos = {"TLSv1"};
        String[] supportedProtos = {"TLSv1"};
        String[] defaultCiphers = {"C1", "C2"};
        String[] supportedCiphers = {"C1", "C2", "C3"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtos, supportedProtos,
                                                             defaultCiphers, supportedCiphers);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("C3");

        String[] first = (String[]) invokePrivate(cfg, "enabledCipherSuites",
                new Class[]{String[].class, String[].class},
                socket.getSupportedCipherSuites(), socket.getDefaultCipherSuites());

        String[] second = (String[]) invokePrivate(cfg, "enabledCipherSuites",
                new Class[]{String[].class, String[].class},
                socket.getSupportedCipherSuites(), socket.getDefaultCipherSuites());

        assertSame("enabledCipherSuites should be cached", first, second);
        assertArrayEquals(new String[]{"C3"}, first);
    }
}
