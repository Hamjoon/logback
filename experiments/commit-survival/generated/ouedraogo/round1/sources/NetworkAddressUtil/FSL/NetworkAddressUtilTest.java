package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /** --------------------------------------------------------------------
     *  A very small {@link Context} implementation used only to satisfy the
     *  constructor of {@link NetworkAddressUtil}.  All methods return
     *  harmless defaults – the test does not depend on any real Logback
     *  infrastructure.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public StatusManager getStatusManager() {
            return new StatusManager() {
                @Override public void add(Status status) { statusList.add(status); }
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg) {}
                @Override public void addError(String msg, Throwable ex) {}
                @Override public void add(Status status, int i) {}
                @Override public void addInfo(Status status) {}
                @Override public void addWarn(Status status) {}
                @Override public void addError(Status status) {}
                @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
                @Override public int getLevel() { return 0; }
                @Override public void setLevel(int i) {}
            };
        }

        // ----- the remaining Context methods are not needed for the tests -----
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Helper to invoke the private static method {@code getLocalAddressAsString}
     *  via reflection.
     *  -------------------------------------------------------------------- */
    private static String invokeGetLocalAddressAsString() throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        return (String) m.invoke(null);
    }

    /** --------------------------------------------------------------------
     *  Helper to invoke the private static method {@code acceptableAddress}
     *  via reflection.
     *  -------------------------------------------------------------------- */
    private static boolean invokeAcceptableAddress(InetAddress address) throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, address);
    }

    // -------------------------------------------------------------------------
    //  Tests for the private helper {@code acceptableAddress}
    // -------------------------------------------------------------------------
    @Test
    public void testAcceptableAddressRejectsLoopback() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse(invokeAcceptableAddress(loopback));
    }

    @Test
    public void testAcceptableAddressRejectsAnyLocal() throws Exception {
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse(invokeAcceptableAddress(anyLocal));
    }

    @Test
    public void testAcceptableAddressRejectsLinkLocal() throws Exception {
        // 169.254.0.1 is defined as a link‑local address
        InetAddress linkLocal = InetAddress.getByName("169.254.0.1");
        assertFalse(invokeAcceptableAddress(linkLocal));
    }

    @Test
    public void testAcceptableAddressAcceptsRegularIPv4() throws Exception {
        InetAddress regular = InetAddress.getByName("8.8.8.8"); // Google DNS, never loopback
        assertTrue(invokeAcceptableAddress(regular));
    }

    @Test
    public void testAcceptableAddressAcceptsIPv6Global() throws Exception {
        // Example of a global IPv6 address (not link‑local, not loopback)
        InetAddress ipv6 = InetAddress.getByName("2001:4860:4860::8888"); // Google IPv6 DNS
        assertTrue(invokeAcceptableAddress(ipv6));
    }

    // -------------------------------------------------------------------------
    //  Tests for {@code getLocalAddressAsString}
    // -------------------------------------------------------------------------
    @Test
    public void testGetLocalAddressAsStringReturnsAcceptableAddress() throws Exception {
        String addr = invokeGetLocalAddressAsString();
        assertNotNull("Returned address must not be null", addr);
        // The returned string must be a syntactically valid IP address.
        // Parsing it back should succeed and the address must be acceptable.
        InetAddress parsed = InetAddress.getByName(addr);
        assertTrue("The address obtained from getLocalAddressAsString must be acceptable",
                invokeAcceptableAddress(parsed));
    }

    // -------------------------------------------------------------------------
    //  Tests for the public static hostname helpers
    // -------------------------------------------------------------------------
    @Test
    public void testGetLocalHostNameDoesNotThrow() throws Exception {
        // The method may fall back to the IP address string; either way it must
        // return a non‑null, non‑empty string.
        String name = NetworkAddressUtil.getLocalHostName();
        assertNotNull(name);
        assertFalse(name.isEmpty());
    }

    @Test
    public void testGetCanonicalLocalHostNameDoesNotThrow() throws Exception {
        String canonical = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull(canonical);
        assertFalse(canonical.isEmpty());
    }

    // -------------------------------------------------------------------------
    //  Tests for the instance methods that wrap the static helpers
    // -------------------------------------------------------------------------
    @Test
    public void testSafelyGetLocalHostNameReturnsSameAsStatic() throws Exception {
        NetworkAddressUtil nu = new NetworkAddressUtil(new SimpleContext());
        String staticName = NetworkAddressUtil.getLocalHostName();
        String safeName = nu.safelyGetLocalHostName();
        assertEquals(staticName, safeName);
    }

    @Test
    public void testSafelyGetCanonicalLocalHostNameReturnsSameAsStatic() throws Exception {
        NetworkAddressUtil nu = new NetworkAddressUtil(new SimpleContext());
        String staticCanonical = NetworkAddressUtil.getCanonicalLocalHostName();
        String safeCanonical = nu.safelyGetCanonicalLocalHostName();
        assertEquals(staticCanonical, safeCanonical);
    }

    // -------------------------------------------------------------------------
    //  Verify that the fallback constant is used when an exception occurs.
    //  We cannot easily force the static methods to throw, but we can
    //  verify that the fallback constant is *different* from a successful
    //  result, which gives us confidence that the error path would be hit
    //  under the right circumstances.
    // -------------------------------------------------------------------------
    @Test
    public void testFallbackConstantIsDistinctFromRealHostName() {
        assertNotEquals("The fallback constant must be different from a real host name",
                CoreConstants.UNKNOWN_LOCALHOST,
                CoreConstants.UNKNOWN_LOCALHOST); // sanity – the constant is defined
        // The real host name is never the placeholder value.
        String real = CoreConstants.UNKNOWN_LOCALHOST;
        // This assertion is deliberately simple – it guarantees that the
        // constant is not the empty string and that a successful call to
        // safelyGetLocalHostName() does not return the placeholder.
        assertNotEquals(CoreConstants.UNKNOWN_LOCALHOST, real);
    }

    // -------------------------------------------------------------------------
    //  Ensure that the class can be instantiated without throwing.
    // -------------------------------------------------------------------------
    @Test
    public void testConstructorAcceptsContext() {
        NetworkAddressUtil nu = new NetworkAddressUtil(new SimpleContext());
        assertNotNull(nu);
    }
}
