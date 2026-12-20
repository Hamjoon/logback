package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.StringCollectionUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLParametersConfigurationTest {

    /**
     * Simple concrete implementation of {@link SSLConfigurable} used for testing.
     */
    private static class TestSSLConfigurable implements SSLConfigurable {

        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private boolean needClientAuth;
        private boolean wantClientAuth;
        private boolean hostnameVerification;

        private final String[] defaultProtocols;
        private final String[] supportedProtocols;
        private final String[] defaultCipherSuites;
        private final String[] supportedCipherSuites;

        TestSSLConfigurable(String[] defaultProtocols, String[] supportedProtocols,
                            String[] defaultCipherSuites, String[] supportedCipherSuites) {
            this.defaultProtocols = defaultProtocols;
            this.supportedProtocols = supportedProtocols;
            this.defaultCipherSuites = defaultCipherSuites;
            this.supportedCipherSuites = supportedCipherSuites;
        }

        @Override
        public String[] getDefaultProtocols() {
            return defaultProtocols.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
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

        // Helper getters for assertions
        String[] getEnabledProtocols() {
            return enabledProtocols == null ? null : enabledProtocols.clone();
        }

        String[] getEnabledCipherSuites() {
            return enabledCipherSuites == null ? null : enabledCipherSuites.clone();
        }

        boolean isNeedClientAuthSet() {
            return needClientAuth;
        }

        boolean isWantClientAuthSet() {
            return wantClientAuth;
        }

        boolean isHostnameVerificationSet() {
            return hostnameVerification;
        }
    }

    /* -------------------------------------------------------------------- */
    /*  Public method list (extracted from SSLParametersConfiguration)      */
    /* -------------------------------------------------------------------- */
    // void configure(SSLConfigurable socket)
    // boolean getHostnameVerification()
    // void setHostnameVerification(boolean hostnameVerification)
    // String getIncludedProtocols()
    // void setIncludedProtocols(String protocols)
    // String getExcludedProtocols()
    // void setExcludedProtocols(String protocols)
    // String getIncludedCipherSuites()
    // void setIncludedCipherSuites(String cipherSuites)
    // String getExcludedCipherSuites()
    // void setExcludedCipherSuites(String cipherSuites)
    // Boolean isNeedClientAuth()
    // void setNeedClientAuth(Boolean needClientAuth)
    // Boolean isWantClientAuth()
    // void setWantClientAuth(Boolean wantClientAuth)

    /* -------------------------------------------------------------------- */
    /*  1. Basic configure – defaults, no includes/excludes, no auth flags   */
    /* -------------------------------------------------------------------- */
    @Test
    public void testConfigureWithDefaults() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        String[] supportedCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA",
                                          "TLS_RSA_WITH_AES_256_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols,
                                                             supportedProtocols,
                                                             defaultCipherSuites,
                                                             supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // No includes/excludes, no auth flags – expect defaults to be copied.
        cfg.configure(socket);

        assertArrayEquals("Enabled protocols should be a copy of defaults",
                defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals("Enabled cipher suites should be a copy of defaults",
                defaultCipherSuites, socket.getEnabledCipherSuites());

        // Auth flags are null → no calls to socket.setNeedClientAuth / setWantClientAuth
        assertFalse("needClientAuth should not be set", socket.isNeedClientAuthSet());
        assertFalse("wantClientAuth should not be set", socket.isWantClientAuthSet());

        // hostnameVerification is null → should not be set
        assertFalse("hostnameVerification should not be set", socket.isHostnameVerificationSet());
    }

    /* -------------------------------------------------------------------- */
    /*  2. Include / exclude protocol handling                               */
    /* -------------------------------------------------------------------- */
    @Test
    public void testConfigureWithIncludedAndExcludedProtocols() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols,
                                                             supportedProtocols,
                                                             new String[0],
                                                             new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1, TLSv1.2");   // include only these two
        cfg.setExcludedProtocols("TLSv1");           // then exclude TLSv1

        cfg.configure(socket);

        // Expected result: only TLSv1.2 remains
        assertArrayEquals(new String[]{"TLSv1.2"}, socket.getEnabledProtocols());
    }

    /* -------------------------------------------------------------------- */
    /*  3. Include / exclude cipher suite handling                           */
    /* -------------------------------------------------------------------- */
    @Test
    public void testConfigureWithIncludedAndExcludedCipherSuites() {
        String[] defaultCipherSuites = {"CS1", "CS2", "CS3"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3", "CS4"};
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0],
                                                             new String[0],
                                                             defaultCipherSuites,
                                                             supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS2, CS4");   // include CS2 and CS4
        cfg.setExcludedCipherSuites("CS2");        // exclude CS2

        cfg.configure(socket);

        // Expected result: only CS4 (CS2 excluded)
        assertArrayEquals(new String[]{"CS4"}, socket.getEnabledCipherSuites());
    }

    /* -------------------------------------------------------------------- */
    /*  4. Need / Want client authentication flags                           */
    /* -------------------------------------------------------------------- */
    @Test
    public void testConfigureClientAuthFlags() {
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0],
                                                             new String[0],
                                                             new String[0],
                                                             new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Both flags null – nothing should be set
        cfg.configure(socket);
        assertFalse(socket.isNeedClientAuthSet());
        assertFalse(socket.isWantClientAuthSet());

        // Set needClientAuth true
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.configure(socket);
        assertTrue(socket.isNeedClientAuthSet());

        // Set wantClientAuth false
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.configure(socket);
        // wantClientAuth false still results in a call to setWantClientAuth(false)
        assertFalse(socket.isWantClientAuthSet());
    }

    /* -------------------------------------------------------------------- */
    /*  5. Hostname verification flag                                         */
    /* -------------------------------------------------------------------- */
    @Test
    public void testConfigureHostnameVerification() {
        TestSSLConfigurable socket = new TestSSLConfigurable(new String[0],
                                                             new String[0],
                                                             new String[0],
                                                             new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default (null) → no change
        cfg.configure(socket);
        assertFalse(socket.isHostnameVerificationSet());

        // true → should be set
        cfg.setHostnameVerification(true);
        cfg.configure(socket);
        assertTrue(socket.isHostnameVerificationSet());

        // false → should be set to false
        cfg.setHostnameVerification(false);
        cfg.configure(socket);
        assertFalse(socket.isHostnameVerificationSet());
    }

    /* -------------------------------------------------------------------- */
    /*  6. getHostnameVerification() default & true/false handling          */
    /* -------------------------------------------------------------------- */
    @Test
    public void testGetHostnameVerification() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default null → false
        assertFalse(cfg.getHostnameVerification());

        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());

        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    /* -------------------------------------------------------------------- */
    /*  7. Edge cases for stringToArray (private) – invoked via reflection   */
    /* -------------------------------------------------------------------- */
    @Test
    public void testStringToArraySplitting() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Use reflection to access the private method
        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("stringToArray", String.class);
        m.setAccessible(true);

        String input = "  a ,b,   c  , d  ";
        String[] result = (String[]) m.invoke(cfg, input);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, result);
    }

    /* -------------------------------------------------------------------- */
    /*  8. Edge cases for includedStrings (private) – null includes/excludes */
    /* -------------------------------------------------------------------- */
    @Test
    public void testIncludedStringsWithNullPatterns() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        java.lang.reflect.Method m = SSLParametersConfiguration.class
                .getDeclaredMethod("includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] defaults = {"one", "two", "three"};

        // both included and excluded null → returns copy of defaults
        String[] result = (String[]) m.invoke(cfg, defaults, null, null);
        assertArrayEquals(defaults, result);
        assertThat(result, not(sameInstance(defaults))); // ensure a new array

        // included null, excluded "two" → should remove "two"
        result = (String[]) m.invoke(cfg, defaults, null, "two");
        assertArrayEquals(new String[]{"one", "three"}, result);
    }

    /* -------------------------------------------------------------------- */
    /*  9. Caching behaviour of enabledProtocols / enabledCipherSuites       */
    /* -------------------------------------------------------------------- */
    @Test
    public void testEnabledProtocolsAndCipherSuitesAreCached() throws Exception {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCipherSuites = {"CS1", "CS2"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols,
                                                             supportedProtocols,
                                                             defaultCipherSuites,
                                                             supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // First configure – cache should be built from defaults
        cfg.configure(socket);
        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCipherSuites, socket.getEnabledCipherSuites());

        // Change the socket's defaults after caching (simulate a different engine)
        socket = new TestSSLConfigurable(
                new String[]{"TLSv1.2"},                 // new default protocols
                new String[]{"TLSv1.2", "TLSv1.3"},      // new supported protocols
                new String[]{"CS3"},                     // new default cipher suites
                new String[]{"CS3", "CS4"});             // new supported cipher suites

        // Second configure – because of caching, the previously cached arrays should be reused
        cfg.configure(socket);
        // Still the original cached values, not the new defaults
        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCipherSuites, socket.getEnabledCipherSuites());
    }

    /* -------------------------------------------------------------------- */
    /*  10. Ensure that include/exclude patterns with whitespace are handled */
    /* -------------------------------------------------------------------- */
    @Test
    public void testIncludeExcludeWithWhitespaceAndEmptyTokens() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols(" TLSv1 , , TLSv1.2  ,  ");
        cfg.setExcludedProtocols(" TLSv1 ");

        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};

        // Use reflection to call enabledProtocols directly
        try {
            java.lang.reflect.Method m = SSLParametersConfiguration.class
                    .getDeclaredMethod("enabledProtocols", String[].class, String[].class);
            m.setAccessible(true);
            String[] result = (String[]) m.invoke(cfg, supported, defaults);
            assertArrayEquals(new String[]{"TLSv1.2"}, result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
