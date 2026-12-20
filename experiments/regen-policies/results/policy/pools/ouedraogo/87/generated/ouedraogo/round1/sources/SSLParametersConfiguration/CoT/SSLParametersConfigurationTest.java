package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLParametersConfigurationTest {

    /**
     * Simple concrete implementation of SSLConfigurable used only for testing.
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

    // -----------------------------------------------------------------------
    //  Public method signatures of SSLParametersConfiguration
    // -----------------------------------------------------------------------
    // public void configure(SSLConfigurable socket)
    // public boolean getHostnameVerification()
    // public void setHostnameVerification(boolean hostnameVerification)
    // public String getIncludedProtocols()
    // public void setIncludedProtocols(String protocols)
    // public String getExcludedProtocols()
    // public void setExcludedProtocols(String protocols)
    // public String getIncludedCipherSuites()
    // public void setIncludedCipherSuites(String cipherSuites)
    // public String getExcludedCipherSuites()
    // public void setExcludedCipherSuites(String cipherSuites)
    // public Boolean isNeedClientAuth()
    // public void setNeedClientAuth(Boolean needClientAuth)
    // public Boolean isWantClientAuth()
    // public void setWantClientAuth(Boolean wantClientAuth)

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testHostnameVerificationDefaultIsFalse() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertFalse("Hostname verification should default to false", cfg.getHostnameVerification());
    }

    @Test
    public void testSetAndGetHostnameVerification() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        assertTrue("Hostname verification should be true after setting", cfg.getHostnameVerification());
        cfg.setHostnameVerification(false);
        assertFalse("Hostname verification should be false after resetting", cfg.getHostnameVerification());
    }

    @Test
    public void testConfigureUsesDefaultProtocolsWhenNoIncludeExclude() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        String[] supportedCipherSuites = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket);

        assertArrayEquals("Enabled protocols should be the defaults", defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals("Enabled cipher suites should be the defaults", defaultCipherSuites, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureRespectsIncludedAndExcludedProtocols() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] defaultCipherSuites = {"CS1", "CS2"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1");
        cfg.setExcludedProtocols("TLSv1"); // exclude one of the included values

        cfg.configure(socket);

        // Expected: only TLSv1.2 remains
        assertArrayEquals("Only TLSv1.2 should be enabled after include/exclude", new String[]{"TLSv1.2"},
                socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureRespectsIncludedAndExcludedCipherSuites() {
        String[] defaultProtocols = {"TLSv1"};
        String[] supportedProtocols = {"TLSv1"};
        String[] defaultCipherSuites = {"CS1", "CS2", "CS3"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3", "CS4"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS1, CS3");
        cfg.setExcludedCipherSuites("CS3"); // exclude CS3

        cfg.configure(socket);

        // Expected: only CS1 remains
        assertArrayEquals("Only CS1 should be enabled after include/exclude", new String[]{"CS1"},
                socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureSetsClientAuthAndHostnameVerificationFlags() {
        String[] defaultProtocols = {"TLSv1"};
        String[] supportedProtocols = {"TLSv1"};
        String[] defaultCipherSuites = {"CS1"};
        String[] supportedCipherSuites = {"CS1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        cfg.configure(socket);

        assertEquals("Need client auth should be true", Boolean.TRUE, socket.getNeedClientAuth());
        assertEquals("Want client auth should be false", Boolean.FALSE, socket.getWantClientAuth());
        assertEquals("Hostname verification should be true", Boolean.TRUE, socket.getHostnameVerification());
    }

    @Test
    public void testConfigureDoesNotOverwriteAlreadyComputedEnabledArrays() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCipherSuites = {"CS1", "CS2"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3"};

        TestSSLConfigurable socket1 = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);
        TestSSLConfigurable socket2 = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // First configure – will compute and cache enabled arrays
        cfg.configure(socket1);
        // Change configuration after caching – these changes must NOT affect the second configure call
        cfg.setIncludedProtocols("TLSv1");
        cfg.setIncludedCipherSuites("CS1");

        // Second configure – should reuse cached values (i.e., defaults)
        cfg.configure(socket2);

        assertArrayEquals("First socket should have defaults", defaultProtocols, socket1.getEnabledProtocols());
        assertArrayEquals("Second socket should also have defaults (cached)", defaultProtocols, socket2.getEnabledProtocols());

        assertArrayEquals("First socket should have defaults", defaultCipherSuites, socket1.getEnabledCipherSuites());
        assertArrayEquals("Second socket should also have defaults (cached)", defaultCipherSuites, socket2.getEnabledCipherSuites());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case tests for private helper logic (indirectly via public API)
    // -----------------------------------------------------------------------

    @Test
    public void testIncludedStringsWithNullIncludeAndExcludeReturnsAllDefaults() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Use reflection to invoke the private method includedStrings
        // Since the method is private we test its effect via the public configure method
        String[] defaults = {"A", "B", "C"};
        String[] defaultProtocols = {"TLSv1"};
        String[] defaultCipherSuites = {"CS1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, defaults,
                defaultCipherSuites, defaults);

        cfg.configure(socket);

        // No include/exclude set – should receive the defaults for protocols and cipher suites
        assertArrayEquals("Enabled protocols should be defaults when include/exclude are null",
                defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals("Enabled cipher suites should be defaults when include/exclude are null",
                defaultCipherSuites, socket.getEnabledCipherSuites());
    }

    @Test
    public void testStringToArraySplitsOnCommaWithWhitespace() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Use reflection to access the private method stringToArray
        java.lang.reflect.Method method = SSLParametersConfiguration.class.getDeclaredMethod("stringToArray", String.class);
        method.setAccessible(true);

        String input = "  TLSv1 ,TLSv1.2 ,  TLSv1.1  ";
        String[] result = (String[]) method.invoke(cfg, input);
        assertArrayEquals("String should be split correctly ignoring surrounding whitespace",
                new String[]{"TLSv1", "TLSv1.2", "TLSv1.1"}, result);
    }

    @Test
    public void testIncludePatternThatMatchesNoneResultsInEmptyArray() {
        String[] defaultCipherSuites = {"CS1", "CS2", "CS3"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3", "CS4"};

        TestSSLConfigurable socket = new TestSSLConfigurable(new String[]{"TLSv1"},
                new String[]{"TLSv1"}, defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("NON_EXISTENT_SUITE");

        cfg.configure(socket);

        assertEquals("Enabled cipher suites should be empty when include pattern matches none",
                0, socket.getEnabledCipherSuites().length);
    }

    @Test
    public void testExcludePatternThatRemovesAllDefaultsResultsInEmptyArray() {
        String[] defaultProtocols = {"TLSv1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.2", "TLSv1.1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                new String[]{"CS1"}, new String[]{"CS1"});

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1,TLSv1.2");

        cfg.configure(socket);

        assertEquals("Enabled protocols should be empty after excluding all defaults",
                0, socket.getEnabledProtocols().length);
    }

    @Test
    public void testNullValuesForNeedClientAuthAndWantClientAuthAreIgnored() {
        String[] defaultProtocols = {"TLSv1"};
        String[] supportedProtocols = {"TLSv1"};
        String[] defaultCipherSuites = {"CS1"};
        String[] supportedCipherSuites = {"CS1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(null);
        cfg.setWantClientAuth(null);
        cfg.configure(socket);

        assertNull("Need client auth should remain null when not set", socket.getNeedClientAuth());
        assertNull("Want client auth should remain null when not set", socket.getWantClientAuth());
    }

    // -----------------------------------------------------------------------
    //  Getter/Setter simple tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetSetIncludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1,TLSv1.2");
        assertEquals("Getter should return the same value set via setter", "TLSv1,TLSv1.2", cfg.getIncludedProtocols());
    }

    @Test
    public void testGetSetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("SSLv3");
        assertEquals("Getter should return the same value set via setter", "SSLv3", cfg.getExcludedProtocols());
    }

    @Test
    public void testGetSetIncludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS1,CS2");
        assertEquals("Getter should return the same value set via setter", "CS1,CS2", cfg.getIncludedCipherSuites());
    }

    @Test
    public void testGetSetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("CS3");
        assertEquals("Getter should return the same value set via setter", "CS3", cfg.getExcludedCipherSuites());
    }

    @Test
    public void testGetSetNeedClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertTrue("isNeedClientAuth should reflect the value set", cfg.isNeedClientAuth());
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertFalse("isNeedClientAuth should reflect the new value", cfg.isNeedClientAuth());
    }

    @Test
    public void testGetSetWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setWantClientAuth(Boolean.TRUE);
        assertTrue("isWantClientAuth should reflect the value set", cfg.isWantClientAuth());
        cfg.setWantClientAuth(Boolean.FALSE);
        assertFalse("isWantClientAuth should reflect the new value", cfg.isWantClientAuth());
    }
}
