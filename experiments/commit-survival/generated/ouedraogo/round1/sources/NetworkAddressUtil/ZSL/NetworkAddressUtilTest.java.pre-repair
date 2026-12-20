package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal dummy {@link Context} implementation required to instantiate
     *  {@link NetworkAddressUtil}.  All methods return harmless defaults.
     * -------------------------------------------------------------------- */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** --------------------------------------------------------------------
     *  Helper that invokes the private static method
     *  {@code acceptableAddress(InetAddress)} via reflection.
     * -------------------------------------------------------------------- */
    private static boolean isAddressAcceptable(InetAddress address) throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, address);
    }

    /** --------------------------------------------------------------------
     *  Verify that loopback, any‑local and link‑local addresses are rejected,
     *  while a normal site‑local address is accepted.
     * -------------------------------------------------------------------- */
    @Test
    public void testAcceptableAddress() throws Exception {
        // Loopback (e.g., 127.0.0.1)
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse("Loopback address must be rejected", isAddressAcceptable(loopback));

        // Any‑local (0.0.0.0)
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse("Any‑local address must be rejected", isAddressAcceptable(anyLocal));

        // Link‑local (169.254.1.1)
        InetAddress linkLocal = InetAddress.getByName("169.254.1.1");
        assertFalse("Link‑local address must be rejected", isAddressAcceptable(linkLocal));

        // Regular site‑local address (10.0.0.1) – should be accepted
        InetAddress siteLocal = InetAddress.getByName("10.0.0.1");
        assertTrue("Site‑local address should be accepted", isAddressAcceptable(siteLocal));
    }

    /** --------------------------------------------------------------------
     *  The static helper should return the host name of the local machine.
     *  The test does not enforce a particular value – it only checks that
     *  the call succeeds and the result is non‑empty.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLocalHostName() throws UnknownHostException, SocketException {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Hostname must not be null", hostName);
        assertFalse("Hostname must not be empty", hostName.trim().isEmpty());
        // The fallback string (IP address) should never be the constant UNKNOWN_LOCALHOST
        assertNotEquals("Hostname must not be the UNKNOWN_LOCALHOST constant",
                CoreConstants.UNKNOWN_LOCALHOST, hostName);
    }

    /** --------------------------------------------------------------------
     *  The static helper should return the canonical host name of the local
     *  machine.  As with {@code getLocalHostName()}, we only assert that a
     *  non‑blank value is returned.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetCanonicalLocalHostName() throws UnknownHostException, SocketException {
        String canonical = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical hostname must not be null", canonical);
        assertFalse("Canonical hostname must not be empty", canonical.trim().isEmpty());
        assertNotEquals("Canonical hostname must not be the UNKNOWN_LOCALHOST constant",
                CoreConstants.UNKNOWN_LOCALHOST, canonical);
    }

    /** --------------------------------------------------------------------
     *  The private fallback method {@code getLocalAddressAsString()} is
     *  exercised indirectly via {@code getLocalHostName()} when the normal
     *  lookup fails.  In most environments at least one non‑loopback address
     *  exists, therefore the method should either return a valid IP string
     *  or throw {@link UnknownHostException}.  The test tolerates both
     *  outcomes but validates the returned string when present.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLocalAddressAsStringFallback() throws Exception {
        try {
            // Directly invoke the private method via reflection
            Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
            m.setAccessible(true);
            String ip = (String) m.invoke(null);
            assertNotNull("Returned IP address must not be null", ip);
            // Verify that the returned string is a syntactically valid IP address
            InetAddress addr = InetAddress.getByName(ip);
            assertTrue("Returned address must be acceptable",
                    isAddressAcceptable(addr));
        } catch (Exception e) {
            // The reflective invocation wraps the original exception; unwrap if needed
            Throwable cause = e.getCause();
            if (cause instanceof UnknownHostException) {
                // Acceptable – no suitable address found on the host
                // The test passes because the method behaved as documented.
            } else {
                // Any other exception is unexpected
                fail("Unexpected exception while invoking getLocalAddressAsString: " + e);
            }
        }
    }

    /** --------------------------------------------------------------------
     *  Verify that the instance method {@code safelyGetLocalHostName()} returns
     *  the same value as the static counterpart when no error occurs, and that
     *  it never returns the {@code UNKNOWN_LOCALHOST} constant unless an
     *  exception is thrown internally.
     * -------------------------------------------------------------------- */
    @Test
    public void testSafelyGetLocalHostName() throws UnknownHostException, SocketException {
        NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());
        String staticResult = NetworkAddressUtil.getLocalHostName();
        String safeResult = util.safelyGetLocalHostName();
        assertEquals("safe method should return the same value as static method", staticResult, safeResult);
        assertNotEquals("Result must not be UNKNOWN_LOCALHOST in normal operation",
                CoreConstants.UNKNOWN_LOCALHOST, safeResult);
    }

    /** --------------------------------------------------------------------
     *  Verify that the instance method {@code safelyGetCanonicalLocalHostName()}
     *  mirrors the static method under normal conditions.
     * -------------------------------------------------------------------- */
    @Test
    public void testSafelyGetCanonicalLocalHostName() throws UnknownHostException, SocketException {
        NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());
        String staticResult = NetworkAddressUtil.getCanonicalLocalHostName();
        String safeResult = util.safelyGetCanonicalLocalHostName();
        assertEquals("safe method should return the same value as static method", staticResult, safeResult);
        assertNotEquals("Result must not be UNKNOWN_LOCALHOST in normal operation",
                CoreConstants.UNKNOWN_LOCALHOST, safeResult);
    }

    /** --------------------------------------------------------------------
     *  Simulate a failure scenario for the safe methods by installing a
     *  custom {@link SecurityManager} that throws a {@link SecurityException}
     *  when {@code InetAddress.getLocalHost()} is invoked.  The safe methods
     *  must catch the exception, log an error via {@code addError}, and
     *  return {@code CoreConstants.UNKNOWN_LOCALHOST}.
     * -------------------------------------------------------------------- */
    @Test
    public void testSafelyMethodsHandleSecurityException() {
        // Preserve any existing security manager
        final SecurityManager original = System.getSecurityManager();

        // Install a restrictive security manager that denies any network access
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                throw new SecurityException("Network access denied for testing");
            }

            @Override
            public void checkConnect(String host, int port, Object context) {
                throw new SecurityException("Network access denied for testing");
            }
        });

        try {
            NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());

            String safeHost = util.safelyGetLocalHostName();
            assertEquals("When a SecurityException occurs, UNKNOWN_LOCALHOST must be returned",
                    CoreConstants.UNKNOWN_LOCALHOST, safeHost);

            String safeCanonical = util.safelyGetCanonicalLocalHostName();
            assertEquals("When a SecurityException occurs, UNKNOWN_LOCALHOST must be returned",
                    CoreConstants.UNKNOWN_LOCALHOST, safeCanonical);
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}
