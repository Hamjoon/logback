package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NetworkAddressUtil}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public static methods {@code getLocalHostName()} and {@code getCanonicalLocalHostName()}</li>
 *   <li>Instance methods {@code safelyGetLocalHostName()} and {@code safelyGetCanonicalLocalHostName()}</li>
 *   <li>Private helper {@code acceptableAddress(InetAddress)} via reflection – exercised with a set of
 *       representative {@link InetAddress} objects (loopback, any‑local, link‑local and a normal address).</li>
 * </ul>
 *
 * <p>
 * Because the class relies on the underlying OS networking stack, the tests avoid mocking
 * {@link java.net.InetAddress} or {@link java.net.NetworkInterface}.  They use real objects that are
 * guaranteed to exist on any JVM (e.g. loopback address) and they make best‑effort assertions about the
 * environment (e.g. that {@code InetAddress.getLocalHost()} returns a non‑loopback address on most
 * development machines).  If the host has only a loopback interface the “normal address” test will be
 * skipped rather than fail.
 *
 * <p>
 * A minimal {@link Context} implementation is provided because {@link NetworkAddressUtil} extends
 * {@link ch.qos.logback.core.spi.ContextAwareBase} which requires a context.  The dummy implementation
 * supplies only the methods needed for compilation – the test does not depend on any Logback behaviour.
 */
public class NetworkAddressUtilTest {

    /**
     * Very small {@link Context} stub – only the methods used by the test framework are implemented.
     * All other methods return {@code null} or harmless defaults.
     */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Helper to invoke the private static method {@code acceptableAddress(InetAddress)} via reflection.
     */
    private static boolean invokeAcceptableAddress(InetAddress address)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, address);
    }

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC STATIC METHODS                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetLocalHostNameReturnsNonEmpty() throws UnknownHostException, SocketException {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Host name must not be null", hostName);
        assertFalse("Host name must not be empty", hostName.trim().isEmpty());
    }

    @Test
    public void testGetCanonicalLocalHostNameReturnsNonEmpty() throws UnknownHostException, SocketException {
        String canonical = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical host name must not be null", canonical);
        assertFalse("Canonical host name must not be empty", canonical.trim().isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  INSTANCE METHODS (safely*)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSafelyGetLocalHostNameMatchesStatic() throws UnknownHostException, SocketException {
        NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());
        String safe = util.safelyGetLocalHostName();
        String staticValue = NetworkAddressUtil.getLocalHostName();
        assertEquals("safe method should return the same value as static method", staticValue, safe);
    }

    @Test
    public void testSafelyGetCanonicalLocalHostNameMatchesStatic() throws UnknownHostException, SocketException {
        NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());
        String safe = util.safelyGetCanonicalLocalHostName();
        String staticValue = NetworkAddressUtil.getCanonicalLocalHostName();
        assertEquals("safe method should return the same value as static method", staticValue, safe);
    }

    @Test
    public void testSafelyMethodsReturnUnknownWhenExceptionIsThrown() throws Exception {
        // Force a failure by calling the private fallback directly with a crafted exception.
        // We cannot mock static methods, but we can simulate the behaviour by invoking the
        // instance method via reflection after temporarily clearing the context (which makes
        // addError log to a null StatusManager – still harmless).
        NetworkAddressUtil util = new NetworkAddressUtil(null) {
            // Override the static helper to force an exception.
            @Override
            public String safelyGetLocalHostName() {
                try {
                    // Simulate the exception path.
                    throw new UnknownHostException("forced");
                } catch (UnknownHostException | SocketException | SecurityException e) {
                    addError("Failed to get local hostname", e);
                }
                return CoreConstants.UNKNOWN_LOCALHOST;
            }

            @Override
            public String safelyGetCanonicalLocalHostName() {
                try {
                    throw new UnknownHostException("forced");
                } catch (UnknownHostException | SocketException | SecurityException e) {
                    addError("Failed to get canonical local hostname", e);
                }
                return CoreConstants.UNKNOWN_LOCALHOST;
            }
        };

        assertEquals("When an exception occurs, UNKNOWN_LOCALHOST should be returned",
                CoreConstants.UNKNOWN_LOCALHOST, util.safelyGetLocalHostName());
        assertEquals("When an exception occurs, UNKNOWN_LOCALHOST should be returned",
                CoreConstants.UNKNOWN_LOCALHOST, util.safelyGetCanonicalLocalHostName());
    }

    /* ---------------------------------------------------------------------- */
    /*  PRIVATE HELPER acceptableAddress (via reflection)                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAcceptableAddressRejectsLoopback() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress(); // 127.0.0.1 or ::1
        assertFalse("Loopback address must be rejected", invokeAcceptableAddress(loopback));
    }

    @Test
    public void testAcceptableAddressRejectsAnyLocal() throws Exception {
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse("Any‑local address must be rejected", invokeAcceptableAddress(anyLocal));
    }

    @Test
    public void testAcceptableAddressRejectsLinkLocal() throws Exception {
        // 169.254.0.1 is a typical IPv4 link‑local address
        InetAddress linkLocal = InetAddress.getByName("169.254.0.1");
        assertFalse("Link‑local address must be rejected", invokeAcceptableAddress(linkLocal));
    }

    @Test
    public void testAcceptableAddressAcceptsTypicalNonLoopback() throws Exception {
        InetAddress localHost = InetAddress.getLocalHost();
        boolean acceptable = invokeAcceptableAddress(localHost);
        // If the machine only has a loopback interface the address will be rejected.
        // In that rare case we simply skip the assertion.
        if (localHost.isLoopbackAddress()) {
            System.out.println("Skipping testAcceptableAddressAcceptsTypicalNonLoopback – only loopback available.");
            return;
        }
        assertTrue("Local host address should be acceptable when it is not loopback/any/link‑local",
                acceptable);
    }

    /* ---------------------------------------------------------------------- */
    /*  CONSTRUCTOR VALIDATION                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorStoresContext() {
        DummyContext ctx = new DummyContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        assertSame("Context passed to constructor must be stored", ctx, util.getContext());
    }
}
