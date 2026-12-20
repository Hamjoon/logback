package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Ignore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NetworkAddressUtilTest {

    /** ------------------------------------------------------------
     *  Helper: a minimal stub implementation of {@link Context}.
     *  Only the methods required for the constructor are needed.
     *  ------------------------------------------------------------ */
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
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newCachedThreadPool(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** ------------------------------------------------------------
     *  1. List of public methods (extracted from the source)
     *  ------------------------------------------------------------
     *  public NetworkAddressUtil(Context context)
     *  public static String getLocalHostName() throws UnknownHostException, SocketException
     *  public static String getCanonicalLocalHostName() throws UnknownHostException, SocketException
     *  public String safelyGetLocalHostName()
     *  public String safelyGetCanonicalLocalHostName()
     */

    /** ------------------------------------------------------------
     *  Basic functional tests for the public API
     *  ------------------------------------------------------------ */

    @Test
    public void testGetLocalHostName_returnsNonNull() throws Exception {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Host name should not be null", hostName);
        assertThat(hostName, not(isEmptyOrNullString()));
    }

    @Test
    public void testGetCanonicalLocalHostName_returnsNonNull() throws Exception {
        String canonical = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical host name should not be null", canonical);
        assertThat(canonical, not(isEmptyOrNullString()));
    }

    @Test
    public void testSafelyGetLocalHostName_returnsSameOrFallback() {
        NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());
        String safe = util.safelyGetLocalHostName();
        assertNotNull("Safe host name should not be null", safe);
        // The method should never return the UNKNOWN_LOCALHOST constant unless an error occurs.
        assertNotEquals("Should not return UNKNOWN_LOCALHOST", CoreConstants.UNKNOWN_LOCALHOST, safe);
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName_returnsSameOrFallback() {
        NetworkAddressUtil util = new NetworkAddressUtil(new DummyContext());
        String safe = util.safelyGetCanonicalLocalHostName();
        assertNotNull("Safe canonical host name should not be null", safe);
        assertNotEquals("Should not return UNKNOWN_LOCALHOST", CoreConstants.UNKNOWN_LOCALHOST, safe);
    }

    /** ------------------------------------------------------------
     *  Tests for the private helper method acceptableAddress(...)
     *  (accessed via reflection)
     *  ------------------------------------------------------------ */

    private boolean invokeAcceptableAddress(InetAddress address) throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, address);
    }

    @Test
    public void testAcceptableAddress_null_returnsFalse() throws Exception {
        assertFalse("null address must be rejected", invokeAcceptableAddress(null));
    }

    @Test
    public void testAcceptableAddress_loopback_returnsFalse() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertTrue("Loopback address should be identified as loopback", loopback.isLoopbackAddress());
        assertFalse("Loopback address must be rejected", invokeAcceptableAddress(loopback));
    }

    @Test
    public void testAcceptableAddress_anyLocal_returnsFalse() throws Exception {
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertTrue("0.0.0.0 isAnyLocalAddress", anyLocal.isAnyLocalAddress());
        assertFalse("Any‑local address must be rejected", invokeAcceptableAddress(anyLocal));
    }

    @Test
    public void testAcceptableAddress_linkLocal_returnsFalse() throws Exception {
        // 169.254.0.1 is a typical link‑local IPv4 address
        InetAddress linkLocal = InetAddress.getByName("169.254.0.1");
        assertTrue("Link‑local address should be identified", linkLocal.isLinkLocalAddress());
        assertFalse("Link‑local address must be rejected", invokeAcceptableAddress(linkLocal));
    }

    @Test
    public void testAcceptableAddress_regularNonLoopback_returnsTrue() throws Exception {
        // Use a well‑known public address that is certainly not loopback, any‑local or link‑local.
        InetAddress publicAddr = InetAddress.getByName("8.8.8.8");
        assertFalse("Public address must not be loopback", publicAddr.isLoopbackAddress());
        assertFalse("Public address must not be any‑local", publicAddr.isAnyLocalAddress());
        assertFalse("Public address must not be link‑local", publicAddr.isLinkLocalAddress());
        assertTrue("Public address should be accepted", invokeAcceptableAddress(publicAddr));
    }

    /** ------------------------------------------------------------
     *  Edge‑case tests for the private method getLocalAddressAsString()
     *  (cannot be fully exercised without mocking static calls; we
     *   provide an ignored test that documents the expected behaviour)
     *  ------------------------------------------------------------ */

    @Ignore("Cannot reliably force a system without any acceptable network interfaces without mocking static methods.")
    @Test(expected = UnknownHostException.class)
    public void testGetLocalAddressAsString_noAcceptableInterface_throws() throws Exception {
        // The intention of this test is to verify that when no network interface
        // provides an acceptable address the method throws UnknownHostException.
        // In a real environment this situation is extremely unlikely, therefore
        // the test is ignored pending a mocking framework that can replace
        // NetworkInterface.getNetworkInterfaces().
        Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        m.invoke(null);
    }

    /** ------------------------------------------------------------
     *  Additional sanity test: the fallback path of getLocalHostName()
     *  (the catch block calls getLocalAddressAsString()).  We cannot
     *  force InetAddress.getLocalHost() to throw, but we can verify
     *  that the method never returns null.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetLocalHostName_neverReturnsNull() throws Exception {
        String name = NetworkAddressUtil.getLocalHostName();
        assertNotNull("getLocalHostName must never return null", name);
    }

    /** ------------------------------------------------------------
     *  Additional sanity test for the canonical variant.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetCanonicalLocalHostName_neverReturnsNull() throws Exception {
        String name = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("getCanonicalLocalHostName must never return null", name);
    }
}
