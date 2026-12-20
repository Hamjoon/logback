package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Unit tests for {@link SSLParametersConfiguration}.
 *
 * The tests use a simple concrete implementation of {@link SSLConfigurable}
 * that records the values passed to it. No external mocking frameworks are used,
 * as required by the task description.
 */
public class SSLParametersConfigurationTest {

    /**
     * Minimal in‑memory implementation of {@link SSLConfigurable} used by the
     * test suite. It stores the values supplied to the setters so that they can
     * be inspected later.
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

        // Accessor methods for assertions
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
    /*  Basic getter / setter tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHostnameVerificationDefaultAndSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default is false when the internal Boolean is null
        assertFalse("Hostname verification should be false by default", cfg.getHostnameVerification());

        cfg.setHostnameVerification(true);
        assertTrue("Hostname verification should reflect the value set to true", cfg.getHostnameVerification());

        cfg.setHostnameVerification(false);
        assertFalse("Hostname verification should reflect the value set to false", cfg.getHostnameVerification());
    }

    @Test
    public void testClientAuthFlagsGettersAndSetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // initially null
        assertNull(cfg.isNeedClientAuth());
        assertNull(cfg.isWantClientAuth());

        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);

        assertEquals(Boolean.TRUE, cfg.isNeedClientAuth());
        assertEquals(Boolean.FALSE, cfg.isWantClientAuth());
    }

    @Test
    public void testIncludedAndExcludedProtocolSettersGetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        cfg.setExcludedProtocols("TLSv1");

        assertEquals("TLSv1.2, TLSv1.3", cfg.getIncludedProtocols());
        assertEquals("TLSv1", cfg.getExcludedProtocols());
    }

    @Test
    public void testIncludedAndExcludedCipherSuitesSettersGetters() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");

        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
                cfg.getIncludedCipherSuites());
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", cfg.getExcludedCipherSuites());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the private utility methods (via reflection)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStringToArraySplitting() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        Method m = SSLParametersConfiguration.class.getDeclaredMethod("stringToArray", String.class);
        m.setAccessible(true);

        String input = "TLSv1, TLSv1.1 ,TLSv1.2";
        String[] result = (String[]) m.invoke(cfg, input);
        assertArrayEquals(new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" }, result);
    }

    @Test
    public void testIncludedStringsIncludeAndExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] defaults = new String[] { "A", "B", "C", "D" };
        String included = "B, C, X";
        String excluded = "C";

        String[] result = (String[]) m.invoke(cfg, defaults, included, excluded);
        // Expected: B (included) and C (included then excluded) -> only B remains, plus X is ignored because not in defaults
        assertArrayEquals(new String[] { "B" }, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for enabledProtocols logic                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEnabledProtocolsUsesDefaultWhenNoIncludeExclude() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaultProtocols = new String[] { "TLSv1", "TLSv1.1" };
        String[] supportedProtocols = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };

        TestSSLConfigurable socket = new TestSSLConfigurable(
                defaultProtocols, supportedProtocols,
                new String[0], new String[0]);

        cfg.configure(socket);

        assertArrayEquals("Enabled protocols should be a copy of the defaults",
                defaultProtocols, socket.getEnabledProtocols());

        // Verify that a defensive copy was made (modifying the original default
        // array after configuration does not affect the stored enabled protocols)
        defaultProtocols[0] = "CHANGED";
        assertNotEquals("Internal enabled protocols must not reflect external modifications",
                "CHANGED", socket.getEnabledProtocols()[0]);
    }

    @Test
    public void testEnabledProtocolsIncludeExcludeLogicAndCaching() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1.3");
        cfg.setExcludedProtocols("TLSv1.2");

        String[] defaultProtocols = new String[] { "TLSv1", "TLSv1.2" };
        String[] supportedProtocols = new String[] { "TLSv1", "TLSv1.2", "TLSv1.3", "TLSv1.4" };

        TestSSLConfigurable socket = new TestSSLConfigurable(
                defaultProtocols, supportedProtocols,
                new String[0], new String[0]);

        // First configure – enabled protocols should be computed according to include/exclude
        cfg.configure(socket);
        assertArrayEquals(new String[] { "TLSv1.3" }, socket.getEnabledProtocols());

        // Change the socket's defaults to something else and invoke configure again.
        // Because SSLParametersConfiguration caches the result after the first call,
        // the second configure must return the same array instance.
        socket = new TestSSLConfigurable(
                new String[] { "TLSv1", "TLSv1.4" }, // different defaults
                supportedProtocols,
                new String[0], new String[0]);

        cfg.configure(socket);
        // Should still be the cached value from the first call.
        assertArrayEquals(new String[] { "TLSv1.3" }, socket.getEnabledProtocols());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for enabledCipherSuites logic                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEnabledCipherSuitesUsesDefaultWhenNoIncludeExclude() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaultCipherSuites = new String[] { "CS1", "CS2" };
        String[] supportedCipherSuites = new String[] { "CS1", "CS2", "CS3" };

        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[0], new String[0],
                defaultCipherSuites, supportedCipherSuites);

        cfg.configure(socket);

        assertArrayEquals("Enabled cipher suites should be a copy of the defaults",
                defaultCipherSuites, socket.getEnabledCipherSuites());

        // Verify defensive copy
        defaultCipherSuites[0] = "MODIFIED";
        assertNotEquals("Internal enabled cipher suites must not reflect external modifications",
                "MODIFIED", socket.getEnabledCipherSuites()[0]);
    }

    @Test
    public void testEnabledCipherSuitesIncludeExcludeLogicAndCaching() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS2, CS3");
        cfg.setExcludedCipherSuites("CS2");

        String[] defaultCipherSuites = new String[] { "CS1", "CS2" };
        String[] supportedCipherSuites = new String[] { "CS1", "CS2", "CS3", "CS4" };

        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[0], new String[0],
                defaultCipherSuites, supportedCipherSuites);

        // First configure – compute based on include/exclude
        cfg.configure(socket);
        assertArrayEquals(new String[] { "CS3" }, socket.getEnabledCipherSuites());

        // Second configure with a different socket – should return the cached array
        socket = new TestSSLConfigurable(
                new String[0], new String[0],
                new String[] { "CS5" }, // different defaults
                supportedCipherSuites);
        cfg.configure(socket);
        assertArrayEquals(new String[] { "CS3" }, socket.getEnabledCipherSuites());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for configure() – side‑effects on SSLConfigurable               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureAppliesClientAuthAndHostnameVerification() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.setHostnameVerification(true);

        // Simple socket with empty protocol/cipher data – we are only interested in the auth flags
        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[0], new String[0],
                new String[0], new String[0]);

        cfg.configure(socket);

        assertEquals("Need client auth flag should be applied", Boolean.TRUE, socket.getNeedClientAuth());
        assertEquals("Want client auth flag should be applied", Boolean.FALSE, socket.getWantClientAuth());
        assertEquals("Hostname verification flag should be applied", Boolean.TRUE, socket.getHostnameVerification());
    }

    @Test
    public void testConfigureIgnoresNullAuthFlags() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        // Do NOT set needClientAuth / wantClientAuth / hostnameVerification

        TestSSLConfigurable socket = new TestSSLConfigurable(
                new String[0], new String[0],
                new String[0], new String[0]);

        cfg.configure(socket);

        // All flags should remain null (i.e., not set)
        assertNull("Need client auth should remain null when not configured", socket.getNeedClientAuth());
        assertNull("Want client auth should remain null when not configured", socket.getWantClientAuth());
        assertNull("Hostname verification should remain null when not configured", socket.getHostnameVerification());
    }

    /* --------------------------------------------------------------------- */
    /*  Defensive programming – ensure that null/empty strings are handled   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmptyIncludeExcludeStringsBehaveLikeNoConfiguration() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols(""); // empty string
        cfg.setExcludedProtocols(""); // empty string

        String[] defaultProtocols = new String[] { "TLSv1", "TLSv1.1" };
        String[] supportedProtocols = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };

        TestSSLConfigurable socket = new TestSSLConfigurable(
                defaultProtocols, supportedProtocols,
                new String[0], new String[0]);

        cfg.configure(socket);
        // Because both strings are empty, OptionHelper.isNullOrEmpty treats them as empty,
        // therefore the defaults should be used.
        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
    }

    @Test
    public void testIncludedStringsWithOnlyExcludePattern() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] defaults = new String[] { "A", "B", "C", "D" };
        String included = null; // no include pattern
        String excluded = "B, D";

        String[] result = (String[]) m.invoke(cfg, defaults, included, excluded);
        assertArrayEquals(new String[] { "A", "C" }, result);
    }

    @Test
    public void testIncludedStringsWithOnlyIncludePattern() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);

        String[] defaults = new String[] { "A", "B", "C", "D" };
        String included = "B, C";
        String excluded = null; // no exclude pattern

        String[] result = (String[]) m.invoke(cfg, defaults, included, excluded);
        assertArrayEquals(new String[] { "B", "C" }, result);
    }
}
