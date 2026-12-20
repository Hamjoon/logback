package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class SSLParametersConfigurationTest {

    /**
     * Simple concrete implementation of SSLConfigurable used only for testing.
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

        TestSSLConfigurable(String[] supportedProtocols, String[] defaultProtocols,
                            String[] supportedCipherSuites, String[] defaultCipherSuites) {
            this.supportedProtocols = supportedProtocols.clone();
            this.defaultProtocols = defaultProtocols.clone();
            this.supportedCipherSuites = supportedCipherSuites.clone();
            this.defaultCipherSuites = defaultCipherSuites.clone();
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

        // getters for assertions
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

    @Test
    public void testConfigureUsesDefaultWhenNoIncludeOrExclude() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1.2"};
        String[] cipherSupported = {"TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"};
        String[] cipherDefaults = {"TLS_RSA_WITH_AES_128_CBC_SHA"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // No include/exclude set
        config.configure(socket);

        assertArrayEquals("Enabled protocols should be the defaults", defaults, socket.getEnabledProtocols());
        assertArrayEquals("Enabled cipher suites should be the defaults", cipherDefaults, socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureWithIncludedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};
        String[] defaults = {"TLSv1.2"};
        String[] cipherSupported = {"CS1", "CS2"};
        String[] cipherDefaults = {"CS1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setIncludedProtocols("TLSv1, TLSv1.2");

        config.configure(socket);

        String[] expected = {"TLSv1", "TLSv1.2"};
        assertArrayEquals("Enabled protocols should match the included list", expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithExcludedProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] cipherSupported = {"CS1", "CS2"};
        String[] cipherDefaults = {"CS1", "CS2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setExcludedProtocols("TLSv1.1");

        config.configure(socket);

        String[] expected = {"TLSv1", "TLSv1.2"};
        assertArrayEquals("Enabled protocols should exclude TLSv1.1", expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludeAndExcludeProtocols() {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        String[] defaults = {"TLSv1.2", "TLSv1.3"};
        String[] cipherSupported = {"CS1", "CS2", "CS3"};
        String[] cipherDefaults = {"CS1", "CS2"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setIncludedProtocols("TLSv1, TLSv1.2, TLSv1.3");
        config.setExcludedProtocols("TLSv1.2");

        config.configure(socket);

        String[] expected = {"TLSv1", "TLSv1.3"};
        assertArrayEquals("Enabled protocols should reflect include then exclude", expected, socket.getEnabledProtocols());
    }

    @Test
    public void testConfigureWithIncludedAndExcludedCipherSuites() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] cipherSupported = {"CS_A", "CS_B", "CS_C"};
        String[] cipherDefaults = {"CS_A", "CS_B"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setIncludedCipherSuites("CS_A, CS_B, CS_C");
        config.setExcludedCipherSuites("CS_B");

        config.configure(socket);

        String[] expected = {"CS_A", "CS_C"};
        assertArrayEquals("Enabled cipher suites should include A and C after exclusion of B", expected,
                socket.getEnabledCipherSuites());
    }

    @Test
    public void testConfigureClientAuthAndHostnameVerification() {
        String[] supported = {"TLSv1"};
        String[] defaults = {"TLSv1"};
        String[] cipherSupported = {"CS1"};
        String[] cipherDefaults = {"CS1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setNeedClientAuth(Boolean.TRUE);
        config.setWantClientAuth(Boolean.FALSE);
        config.setHostnameVerification(true);

        config.configure(socket);

        assertTrue("needClientAuth should be set to true", socket.getNeedClientAuth());
        assertFalse("wantClientAuth should be set to false", socket.getWantClientAuth());
        assertTrue("hostnameVerification should be true", socket.getHostnameVerification());
    }

    @Test
    public void testGetAndSetHostnameVerification() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default is false
        assertFalse("Default hostnameVerification should be false", config.getHostnameVerification());

        config.setHostnameVerification(true);
        assertTrue("After setting to true, hostnameVerification should be true", config.getHostnameVerification());

        config.setHostnameVerification(false);
        assertFalse("After setting to false, hostnameVerification should be false", config.getHostnameVerification());
    }

    @Test
    public void testStringToArraySplitsCorrectly() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        Method method = SSLParametersConfiguration.class.getDeclaredMethod("stringToArray", String.class);
        method.setAccessible(true);

        String input = "TLSv1 , TLSv1.1, TLSv1.2  ,TLSv1.3";
        String[] result = (String[]) method.invoke(config, input);
        String[] expected = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        assertArrayEquals("stringToArray should split on commas and trim spaces", expected, result);
    }

    @Test
    public void testIncludedStringsRetainsAndRemovesCorrectly() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        Method method = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        method.setAccessible(true);

        String[] defaults = {"A", "B", "C", "D", "E"};

        // include B and D, then exclude D -> only B remains
        String included = "B, D";
        String excluded = "D";

        String[] result = (String[]) method.invoke(config, defaults, included, excluded);
        String[] expected = {"B"};
        assertArrayEquals("includedStrings should retain B and then remove D", expected, result);
    }

    @Test
    public void testIncludedStringsWhenNoIncludeOrExcludeReturnsAll() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        Method method = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        method.setAccessible(true);

        String[] defaults = {"X", "Y", "Z"};
        String[] result = (String[]) method.invoke(config, defaults, null, null);
        assertArrayEquals("When both include and exclude are null, all defaults should be returned",
                defaults, result);
    }

    @Test
    public void testRepeatedConfigureDoesNotRecomputeEnabledArrays() throws Exception {
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaults = {"TLSv1.2"};
        String[] cipherSupported = {"CS1", "CS2"};
        String[] cipherDefaults = {"CS1"};

        TestSSLConfigurable socket = new TestSSLConfigurable(supported, defaults, cipherSupported, cipherDefaults);
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setIncludedProtocols("TLSv1, TLSv1.2");
        config.setIncludedCipherSuites("CS2");

        // First configure – computes enabled arrays
        config.configure(socket);
        String[] firstEnabledProtocols = socket.getEnabledProtocols();
        String[] firstEnabledCipherSuites = socket.getEnabledCipherSuites();

        // Change socket defaults to something else to verify that second configure does NOT recompute
        socket = new TestSSLConfigurable(supported,
                new String[]{"TLSv1.1"}, // different default protocols
                cipherSupported,
                new String[]{"CS2"});   // different default cipher suites

        // Second configure – should reuse previously cached arrays
        config.configure(socket);
        String[] secondEnabledProtocols = socket.getEnabledProtocols();
        String[] secondEnabledCipherSuites = socket.getEnabledCipherSuites();

        assertArrayEquals("Enabled protocols should be cached after first configure", firstEnabledProtocols, secondEnabledProtocols);
        assertArrayEquals("Enabled cipher suites should be cached after first configure", firstEnabledCipherSuites, secondEnabledCipherSuites);
    }
}
