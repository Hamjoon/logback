package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link SSLParametersConfiguration}.
 *
 * The tests cover:
 * <ul>
 *   <li>Hostname verification getter/setter.</li>
 *   <li>Protocol and cipher‑suite inclusion / exclusion logic.</li>
 *   <li>Client‑auth flags handling.</li>
 *   <li>Caching of the computed enabled protocols / cipher suites.</li>
 *   <li>Private helper methods {@code stringToArray} and {@code includedStrings} via reflection.</li>
 * </ul>
 */
public class SSLParametersConfigurationTest {

    /**
     * Simple {@link SSLConfigurable} implementation used for testing.
     */
    private static class DummySSLConfigurable implements SSLConfigurable {
        private final String[] defaultProtocols;
        private final String[] supportedProtocols;
        private final String[] defaultCipherSuites;
        private final String[] supportedCipherSuites;

        String[] enabledProtocolsCalled;
        String[] enabledCipherSuitesCalled;
        Boolean needClientAuthCalled;
        Boolean wantClientAuthCalled;
        Boolean hostnameVerificationCalled;

        DummySSLConfigurable(String[] defaultProtocols, String[] supportedProtocols,
                            String[] defaultCipherSuites, String[] supportedCipherSuites) {
            this.defaultProtocols = defaultProtocols;
            this.supportedProtocols = supportedProtocols;
            this.defaultCipherSuites = defaultCipherSuites;
            this.supportedCipherSuites = supportedCipherSuites;
        }

        @Override public String[] getDefaultProtocols() { return defaultProtocols; }
        @Override public String[] getSupportedProtocols() { return supportedProtocols; }
        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocolsCalled = protocols; }
        @Override public String[] getDefaultCipherSuites() { return defaultCipherSuites; }
        @Override public String[] getSupportedCipherSuites() { return supportedCipherSuites; }
        @Override public void setEnabledCipherSuites(String[] cipherSuites) { this.enabledCipherSuitesCalled = cipherSuites; }
        @Override public void setNeedClientAuth(boolean state) { this.needClientAuthCalled = state; }
        @Override public void setWantClientAuth(boolean state) { this.wantClientAuthCalled = state; }
        @Override public void setHostnameVerification(boolean verifyHostname) { this.hostnameVerificationCalled = verifyHostname; }
    }

    /**
     * Subclass that captures {@code addInfo} messages.
     */
    private static class TestableSSLParametersConfiguration extends SSLParametersConfiguration {
        final List<String> infoMessages = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        public List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    @Test
    public void testHostnameVerificationGetterAndSetter() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertFalse("Default hostname verification should be false", cfg.getHostnameVerification());

        cfg.setHostnameVerification(true);
        assertTrue("Hostname verification should be true after setting true", cfg.getHostnameVerification());

        cfg.setHostnameVerification(false);
        assertFalse("Hostname verification should be false after setting false", cfg.getHostnameVerification());
    }

    @Test
    public void testConfigureUsesDefaultProtocolsWhenNoInclusionsOrExclusions() {
        String[] defaults = {"TLSv1", "TLSv1.2"};
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        DummySSLConfigurable socket = new DummySSLConfigurable(defaults, supported, defaults, supported);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket);

        assertArrayEquals("Enabled protocols must match defaults", defaults, socket.enabledProtocolsCalled);
        assertArrayEquals("Enabled cipher suites must match defaults", defaults, socket.enabledCipherSuitesCalled);
    }

    @Test
    public void testConfigureWithIncludedProtocols() {
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        DummySSLConfigurable socket = new DummySSLConfigurable(defaults, supported, defaults, supported);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1.2");
        cfg.configure(socket);

        assertArrayEquals("Only TLSv1.2 must be enabled", new String[]{"TLSv1.2"}, socket.enabledProtocolsCalled);
    }

    @Test
    public void testConfigureWithExcludedProtocols() {
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        DummySSLConfigurable socket = new DummySSLConfigurable(defaults, supported, defaults, supported);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedProtocols("TLSv1");
        cfg.configure(socket);

        assertArrayEquals("TLSv1 must be excluded",
                new String[]{"TLSv1.1", "TLSv1.2"},
                socket.enabledProtocolsCalled);
    }

    @Test
    public void testConfigureWithIncludedAndExcludedProtocols() {
        String[] defaults = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        String[] supported = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        DummySSLConfigurable socket = new DummySSLConfigurable(defaults, supported, defaults, supported);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedProtocols("TLSv1,TLSv1.2");
        cfg.setExcludedProtocols("TLSv1");
        cfg.configure(socket);

        assertArrayEquals("Only TLSv1.2 should survive include+exclude",
                new String[]{"TLSv1.2"},
                socket.enabledProtocolsCalled);
    }

    @Test
    public void testConfigureWithIncludedCipherSuites() {
        String[] defaults = {"CS1", "CS2", "CS3"};
        String[] supported = {"CS1", "CS2", "CS3", "CS4"};
        DummySSLConfigurable socket = new DummySSLConfigurable(defaults, supported, defaults, supported);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites("CS3,CS4");
        cfg.configure(socket);

        // CS4 is supported but not default; inclusion works on supported set.
        assertArrayEquals("Only CS3 and CS4 must be enabled",
                new String[]{"CS3", "CS4"},
                socket.enabledCipherSuitesCalled);
    }

    @Test
    public void testConfigureWithExcludedCipherSuites() {
        String[] defaults = {"CS1", "CS2", "CS3"};
        String[] supported = {"CS1", "CS2", "CS3", "CS4"};
        DummySSLConfigurable socket = new DummySSLConfigurable(defaults, supported, defaults, supported);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setExcludedCipherSuites("CS2");
        cfg.configure(socket);

        assertArrayEquals("CS2 must be removed from the enabled list",
                new String[]{"CS1", "CS3"},
                socket.enabledCipherSuitesCalled);
    }

    @Test
    public void testConfigureClientAuthFlags() {
        DummySSLConfigurable socket = new DummySSLConfigurable(new String[0], new String[0],
                new String[0], new String[0]);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        cfg.configure(socket);

        assertTrue("needClientAuth should be set to true", socket.needClientAuthCalled);
        assertFalse("wantClientAuth should be set to false", socket.wantClientAuthCalled);
    }

    @Test
    public void testConfigureHostnameVerificationIsPropagatedAndLogged() {
        DummySSLConfigurable socket = new DummySSLConfigurable(new String[0], new String[0],
                new String[0], new String[0]);

        TestableSSLParametersConfiguration cfg = new TestableSSLParametersConfiguration();
        cfg.setHostnameVerification(true);
        cfg.configure(socket);

        assertTrue("Hostname verification should be propagated to socket", socket.hostnameVerificationCalled);
        assertThat("Info message must contain hostnameVerification=true",
                cfg.getInfoMessages().get(0), Matchers.containsString("hostnameVerification=true"));
    }

    @Test
    public void testEnabledProtocolsAndCipherSuitesAreCached() throws Exception {
        String[] defaults1 = {"TLSv1", "TLSv1.2"};
        String[] supported1 = {"TLSv1", "TLSv1.2"};
        DummySSLConfigurable socket1 = new DummySSLConfigurable(defaults1, supported1, defaults1, supported1);

        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.configure(socket1);
        String[] firstEnabledProtocols = socket1.enabledProtocolsCalled.clone();

        // Change the socket's defaults to something else before second configure
        String[] defaults2 = {"TLSv1.1"};
        String[] supported2 = {"TLSv1.1"};
        DummySSLConfigurable socket2 = new DummySSLConfigurable(defaults2, supported2, defaults2, supported2);

        cfg.configure(socket2);
        // Because of caching, the second call must receive the same array as the first call
        assertArrayEquals("Enabled protocols must be cached and not recomputed", firstEnabledProtocols,
                socket2.enabledProtocolsCalled);
    }

    @Test
    public void testStringToArraySplitsCorrectly() throws Exception {
        Method stringToArray = SSLParametersConfiguration.class.getDeclaredMethod("stringToArray", String.class);
        stringToArray.setAccessible(true);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String input = "  a ,b,   c  , d ";
        String[] result = (String[]) stringToArray.invoke(cfg, input);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, result);
    }

    @Test
    public void testIncludedStringsLogic() throws Exception {
        Method includedStrings = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        includedStrings.setAccessible(true);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"alpha", "beta", "gamma", "delta"};
        // include only alpha and gamma, then exclude gamma -> only alpha remains
        String include = "alpha,gamma";
        String exclude = "gamma";

        String[] result = (String[]) includedStrings.invoke(cfg, defaults, include, exclude);
        assertArrayEquals(new String[]{"alpha"}, result);
    }

    @Test
    public void testIncludedStringsHandlesNullIncludeAndExclude() throws Exception {
        Method includedStrings = SSLParametersConfiguration.class.getDeclaredMethod(
                "includedStrings", String[].class, String.class, String.class);
        includedStrings.setAccessible(true);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        String[] defaults = {"one", "two"};
        // both include and exclude are null -> should return a copy of defaults
        String[] result = (String[]) includedStrings.invoke(cfg, defaults, null, null);
        assertArrayEquals(defaults, result);
        // ensure it's a copy, not the same instance
        assertNotSame("Returned array should be a new copy", defaults, result);
    }
}
