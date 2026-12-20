package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class SSLParametersConfigurationTest {

    /**
     * Simple in‑memory implementation of {@link SSLConfigurable} used for testing.
     */
    private static class TestSSLConfigurable implements SSLConfigurable {

        private final String[] supportedProtocols;
        private final String[] defaultProtocols;
        private final String[] supportedCipherSuites;
        private final String[] defaultCipherSuites;

        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private Boolean needClientAuthSet;
        private Boolean wantClientAuthSet;
        private Boolean hostnameVerificationSet;

        TestSSLConfigurable(String[] supportedProtocols, String[] defaultProtocols,
                            String[] supportedCipherSuites, String[] defaultCipherSuites) {
            this.supportedProtocols = supportedProtocols;
            this.defaultProtocols = defaultProtocols;
            this.supportedCipherSuites = supportedCipherSuites;
            this.defaultCipherSuites = defaultCipherSuites;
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
            this.needClientAuthSet = state;
        }

        @Override
        public void setWantClientAuth(boolean state) {
            this.wantClientAuthSet = state;
        }

        @Override
        public void setHostnameVerification(boolean verifyHostname) {
            this.hostnameVerificationSet = verifyHostname;
        }

        // Helper getters for assertions
        String[] getEnabledProtocols() {
            return enabledProtocols;
        }

        String[] getEnabledCipherSuites() {
            return enabledCipherSuites;
        }

        Boolean getNeedClientAuthSet() {
            return needClientAuthSet;
        }

        Boolean getWantClientAuthSet() {
            return wantClientAuthSet;
        }

        Boolean getHostnameVerificationSet() {
            return hostnameVerificationSet;
        }
    }

    /* --------------------------------------------------------------
     *  Public getter / setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetIncludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        assertEquals("TLSv1.2, TLSv1.3", cfg.getIncludedProtocols());
    }

    @Test
    public void testSetAndGetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("SSLv3");
        assertEquals("SSLv3", cfg.getExcludedProtocols());
    }

    @Test
    public void testSetAndGetIncludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA");
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA",
                cfg.getIncludedCipherSuites());
    }

    @Test
    public void testSetAndGetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_DES_CBC_SHA");
        assertEquals("TLS_RSA_WITH_DES_CBC_SHA", cfg.getExcludedCipherSuites());
    }

    @Test
    public void testSetAndGetNeedClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertTrue(cfg.isNeedClientAuth());
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertFalse(cfg.isNeedClientAuth());
    }

    @Test
    public void testSetAndGetWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setWantClientAuth(Boolean.TRUE);
        assertTrue(cfg.isWantClientAuth());
        cfg.setWantClientAuth(Boolean.FALSE);
        assertFalse(cfg.isWantClientAuth());
    }

    @Test
    public void testHostnameVerificationDefaultAndSet() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // default is false when the internal Boolean is null
        assertFalse(cfg.getHostnameVerification());

        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());

        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    /* --------------------------------------------------------------
     *  Tests for enabledProtocols logic (private method exercised via configure)
     * -------------------------------------------------------------- */

    @Test
    public void testConfigureUsesDefaultProtocolsWhenNoIncludeOrExclude() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket);

        assertArrayEquals(defaults, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        String[] defaults = {"TLSv1"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        cfg.configure(socket);

        String[] expected = {"TLSv1.2", "TLSv1.3"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithExcludedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1");
        cfg.configure(socket);

        String[] expected = {"TLSv1.1", "TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludeAndExcludeProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1,TLSv1.2");
        cfg.setExcludedProtocols("TLSv1");
        cfg.configure(socket);

        String[] expected = {"TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithEmptyIncludeStringTreatedAsNoInclude() {
        String[] supported = {"TLSv1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.2"};
        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols(""); // empty string
        cfg.configure(socket);

        // Should fall back to defaults because OptionHelper.isNullOrEmpty treats "" as empty
        assertArrayEquals(defaults, socket.getEnabledProtocols());
    }

    /* --------------------------------------------------------------
     *  Tests for enabledCipherSuites logic (private method exercised via configure)
     * -------------------------------------------------------------- */

    @Test
    public void testConfigureUsesDefaultCipherSuitesWhenNoIncludeOrExclude() {
        String[] supported = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] defaults = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket);

        assertArrayEquals(defaults, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWithIncludedCipherSuites() {
        String[] supported = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        String[] defaults = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256, TLS_RSA_WITH_AES_256_CBC_SHA");
        cfg.configure(socket);

        String[] expected = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWithExcludedCipherSuites() {
        String[] supported = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] defaults = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        cfg.configure(socket);

        String[] expected = {"TLS_RSA_WITH_AES_256_CBC_SHA"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWithIncludeAndExcludeCipherSuites() {
        String[] supported = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        String[] defaults = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0], new String[0],
                supported, defaults);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        cfg.configure(socket);

        String[] expected = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    /* --------------------------------------------------------------
     *  Tests for client‑auth and hostname‑verification handling inside configure()
     * -------------------------------------------------------------- */

    @Test
    public void testConfigureSetsClientAuthFlagsAndHostnameVerification() {
        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[]{"TLSv1"}, new String[]{"TLSv1"},
                new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}, new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}
        );

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        cfg.configure(socket);

        assertTrue(socket.getNeedClientAuthSet());
        assertFalse(socket.getWantClientAuthSet());
        assertTrue(socket.getHostnameVerificationSet());
    }

    @Test
    public void testConfigureDoesNotTouchClientAuthWhenFlagsAreNull() {
        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[]{"TLSv1"}, new String[]{"TLSv1"},
                new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}, new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}
        );

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // leave needClientAuth and wantClientAuth as null
        cfg.configure(socket);

        // The stub records null when the setter was never invoked
        assertNull(socket.getNeedClientAuthSet());
        assertNull(socket.getWantClientAuthSet());
        assertNull(socket.getHostnameVerificationSet()); // hostnameVerification also null
    }

    @Test
    public void testConfigureDoesNotTouchHostnameVerificationWhenFlagIsNull() {
        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[]{"TLSv1"}, new String[]{"TLSv1"},
                new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}, new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"}
        );

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        cfg.setHostnameVerification(false);
        // reset to null via reflection (simulating not set)
        cfg.hostnameVerification = null; // direct field access allowed inside test class

        cfg.configure(socket);
        assertNull(socket.getHostnameVerificationSet());
    }

    /* --------------------------------------------------------------
     *  Edge‑case tests for string parsing (stringToArray) via includedStrings
     * -------------------------------------------------------------- */

    @Test
    public void testStringToArrayHandlesSpacesAndMultipleCommas() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Use reflection to invoke the private method stringToArray
        java.lang.reflect.Method m = SSLParametersConfiguration.class.getDeclaredMethod("stringToArray", String.class);
        m.setAccessible(true);

        String input = "  TLSv1 ,TLSv1.2 ,  TLSv1.3  ,";
        String[] result = (String[]) m.invoke(cfg, input);
        // trailing empty element after last comma should be an empty string
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.2", "TLSv1.3", ""}, result);
    }

    @Test
    public void testIncludedStringsWithNoMatchResultsInEmptyArray() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Prepare defaults that do not contain the included pattern
        String[] defaults = {"TLSv1", "TLSv1.1"};

        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] result = (String[]) m.invoke(cfg, defaults, "TLSv1.3", null);
        assertEquals(0, result.length);
    }

    @Test
    public void testIncludedStringsExcludeAllResultsInEmptyArray() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"TLSv1", "TLSv1.2"};

        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] result = (String[]) m.invoke(cfg, defaults, null, "TLSv1,TLSv1.2");
        assertEquals(0, result.length);
    }
}
