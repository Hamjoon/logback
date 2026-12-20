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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link SSLParametersConfiguration}.
 *
 * The tests cover:
 * <ul>
 *   <li>default protocol/cipher suite handling</li>
 *   <li>include / exclude logic for protocols and cipher suites</li>
 *   <li>client‑auth flags</li>
 *   <li>hostname verification flag</li>
 *   <li>private helper methods via reflection</li>
 * </ul>
 */
public class SSLParametersConfigurationTest {

    /**
     * Simple {@link SSLConfigurable} implementation that records the values
     * passed to it. This allows us to verify that {@link SSLParametersConfiguration#configure}
     * correctly forwards the calculated values.
     */
    private static class DummySSLConfigurable implements SSLConfigurable {

        private String[] enabledProtocols;
        private String[] enabledCipherSuites;
        private Boolean needClientAuth;
        private Boolean wantClientAuth;
        private Boolean hostnameVerification;

        // Fixed default / supported values used by the tests
        private final String[] defaultProtocols;
        private final String[] supportedProtocols;
        private final String[] defaultCipherSuites;
        private final String[] supportedCipherSuites;

        DummySSLConfigurable(String[] defaultProtocols, String[] supportedProtocols,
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

        // Getters for assertions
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

    /**
     * Subclass of {@link SSLParametersConfiguration} that captures the INFO
     * messages emitted via {@code addInfo}. This is useful for verifying that
     * hostname verification logging occurs.
     */
    private static class TestableSSLParametersConfiguration extends SSLParametersConfiguration {
        private final List<String> infoMessages = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
            super.addInfo(msg);
        }

        List<String> getInfoMessages() {
            return new ArrayList<>(infoMessages);
        }
    }

    // -------------------------------------------------------------------------
    // Helper methods to invoke private methods via reflection
    // -------------------------------------------------------------------------

    private String[] invokeEnabledProtocols(SSLParametersConfiguration cfg,
                                            String[] supported, String[] defaults) throws Exception {
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "enabledProtocols", String[].class, String[].class);
        m.setAccessible(true);
        return (String[]) m.invoke(cfg, supported, defaults);
    }

    private String[] invokeEnabledCipherSuites(SSLParametersConfiguration cfg,
                                               String[] supported, String[] defaults) throws Exception {
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "enabledCipherSuites", String[].class, String[].class);
        m.setAccessible(true);
        return (String[]) m.invoke(cfg, supported, defaults);
    }

    private String[] invokeIncludedStrings(SSLParametersConfiguration cfg,
                                           String[] defaults, String inc, String exc) throws Exception {
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        m.setAccessible(true);
        return (String[]) m.invoke(cfg, defaults, inc, exc);
    }

    private String[] invokeStringToArray(SSLParametersConfiguration cfg, String s) throws Exception {
        Method m = SSLParametersConfiguration.class.getDeclaredMethod(
                "stringToArray", String.class);
        m.setAccessible(true);
        return (String[]) m.invoke(cfg, s);
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultProtocolAndCipherSelection() throws Exception {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] defaultCipherSuites = {"CS1", "CS2"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3"};

        DummySSLConfigurable socket = new DummySSLConfigurable(
                defaultProtocols, supportedProtocols,
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration(); // no includes/excludes

        cfg.configure(socket);

        // Expect defaults because no include/exclude is set
        assertArrayEquals(defaultProtocols, socket.getEnabledProtocols());
        assertArrayEquals(defaultCipherSuites, socket.getEnabledCipherSuites());
    }

    @Test
    public void testProtocolIncludeFiltering() throws Exception {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};

        DummySSLConfigurable socket = new DummySSLConfigurable(
                defaultProtocols, supportedProtocols,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, SSLv3"); // include only these two

        cfg.configure(socket);

        // The enabled protocols should be the intersection of supported and includes
        String[] expected = {"TLSv1.2", "SSLv3"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testProtocolExcludeFiltering() throws Exception {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};

        DummySSLConfigurable socket = new DummySSLConfigurable(
                defaultProtocols, supportedProtocols,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1.1, SSLv3"); // exclude these

        cfg.configure(socket);

        // Result should be defaults (since includes are empty) minus the excluded ones
        String[] expected = {"TLSv1"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testProtocolIncludeAndExcludeCombined() throws Exception {
        String[] defaultProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2", "SSLv3"};

        DummySSLConfigurable socket = new DummySSLConfigurable(
                defaultProtocols, supportedProtocols,
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1, TLSv1.2, SSLv3");
        cfg.setExcludedProtocols("SSLv3"); // exclude SSLv3 after inclusion

        cfg.configure(socket);

        String[] expected = {"TLSv1", "TLSv1.2"};
        assertArrayEquals(expected, socket.getEnabledProtocols());
    }

    @Test
    public void testCipherSuiteIncludeExclude() throws Exception {
        String[] defaultCipherSuites = {"CS1", "CS2", "CS3"};
        String[] supportedCipherSuites = {"CS1", "CS2", "CS3", "CS4"};

        DummySSLConfigurable socket = new DummySSLConfigurable(
                new String[0], new String[0],
                defaultCipherSuites, supportedCipherSuites);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS2, CS4");
        cfg.setExcludedCipherSuites("CS2"); // exclude CS2 after inclusion

        cfg.configure(socket);

        // Expected: only CS4 (CS2 is excluded)
        String[] expected = {"CS4"};
        assertArrayEquals(expected, socket.getEnabledCipherSuites());
    }

    @Test
    public void testClientAuthFlagsArePropagated() {
        DummySSLConfigurable socket = new DummySSLConfigurable(
                new String[0], new String[0],
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);

        cfg.configure(socket);

        assertTrue(socket.getNeedClientAuth());   // TRUE set
        assertFalse(socket.getWantClientAuth());  // FALSE set
    }

    @Test
    public void testHostnameVerificationIsHandledAndLogged() {
        DummySSLConfigurable socket = new DummySSLConfigurable(
                new String[0], new String[0],
                new String[0], new String[0]);

        TestableSSLParametersConfiguration cfg = new TestableSSLParametersConfiguration();
        cfg.setHostnameVerification(true);

        cfg.configure(socket);

        assertTrue(socket.getHostnameVerification());
        // Verify that a log message about hostnameVerification was emitted
        boolean found = cfg.getInfoMessages().stream()
                .anyMatch(msg -> msg.contains("hostnameVerification=true"));
        assertTrue("Expected hostnameVerification log entry", found);
    }

    @Test
    public void testGetAndSetHostnameVerificationFlag() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default should be false
        assertFalse(cfg.getHostnameVerification());

        cfg.setHostnameVerification(true);
        assertTrue(cfg.getHostnameVerification());

        cfg.setHostnameVerification(false);
        assertFalse(cfg.getHostnameVerification());
    }

    // -------------------------------------------------------------------------
    // Direct tests of private helper methods via reflection
    // -------------------------------------------------------------------------

    @Test
    public void testStringToArraySplitsCorrectly() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String input = "a, b ,c ,  d";
        String[] result = invokeStringToArray(cfg, input);

        String[] expected = {"a", "b", "c", "d"};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testIncludedStringsWithOnlyInclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"one", "two", "three", "four"};
        String inc = "two, four";

        String[] result = invokeIncludedStrings(cfg, defaults, inc, null);
        String[] expected = {"two", "four"};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testIncludedStringsWithOnlyExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"alpha", "beta", "gamma", "delta"};
        String exc = "beta, delta";

        String[] result = invokeIncludedStrings(cfg, defaults, null, exc);
        String[] expected = {"alpha", "gamma"};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testIncludedStringsWithIncludeAndExclude() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"a", "b", "c", "d", "e"};
        String inc = "a, b, c, d";
        String exc = "b, d";

        String[] result = invokeIncludedStrings(cfg, defaults, inc, exc);
        String[] expected = {"a", "c"};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testEnabledProtocolsCachingBehaviour() throws Exception {
        // Prepare config with include pattern – first call should compute, second call should return cached array
        String[] defaultProtocols = {"TLSv1", "TLSv1.1"};
        String[] supportedProtocols = {"TLSv1", "TLSv1.1", "TLSv1.2"};

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2, TLSv1");

        // First invocation – compute
        String[] first = invokeEnabledProtocols(cfg, supportedProtocols, defaultProtocols);
        String[] expectedFirst = {"TLSv1.2", "TLSv1"};
        assertArrayEquals(expectedFirst, first);

        // Modify the supported list to see that cached result is returned (should NOT change)
        String[] alteredSupported = {"TLSv1", "TLSv1.1"};
        String[] second = invokeEnabledProtocols(cfg, alteredSupported, defaultProtocols);
        // Should be identical to first (cached)
        assertSame(first, second);
    }

    @Test
    public void testEnabledCipherSuitesCachingBehaviour() throws Exception {
        String[] defaultCiphers = {"CS1", "CS2"};
        String[] supportedCiphers = {"CS1", "CS2", "CS3"};

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS3, CS1");

        // First call computes
        String[] first = invokeEnabledCipherSuites(cfg, supportedCiphers, defaultCiphers);
        String[] expectedFirst = {"CS3", "CS1"};
        assertArrayEquals(expectedFirst, first);

        // Second call with different supported list should return the cached array
        String[] alteredSupported = {"CS1"};
        String[] second = invokeEnabledCipherSuites(cfg, alteredSupported, defaultCiphers);
        assertSame(first, second);
    }
}
