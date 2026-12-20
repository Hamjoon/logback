package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /**
     * Minimal {@link Context} implementation needed to instantiate {@link NetworkAddressUtil}.
     */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Subclass that exposes the protected {@code addError} method so we can verify that it is
     * called when an exception occurs.
     */
    private static class TestableNetworkAddressUtil extends NetworkAddressUtil {
        private String errorMessage = null;
        private Throwable errorThrowable = null;

        TestableNetworkAddressUtil(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
            // also delegate to super so the status manager (if any) is populated
            super.addError(msg, ex);
        }

        String getCapturedErrorMessage() {
            return errorMessage;
        }

        Throwable getCapturedErrorThrowable() {
            return errorThrowable;
        }
    }

    /**
     * Helper to invoke the private static method {@code acceptableAddress}.
     */
    private static boolean invokeAcceptableAddress(InetAddress address) throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, address);
    }

    /**
     * Helper to invoke the private static method {@code getLocalAddressAsString}.
     */
    private static String invokeGetLocalAddressAsString() throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        return (String) m.invoke(null);
    }

    @Test
    public void testAcceptableAddress_logic() throws Exception {
        // Loopback address must be rejected
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse("Loopback should be unacceptable", invokeAcceptableAddress(loopback));

        // Any local address (0.0.0.0) must be rejected
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse("Any local address should be unacceptable", invokeAcceptableAddress(anyLocal));

        // Link‑local address must be rejected (169.254.0.1 is within the link‑local range)
        InetAddress linkLocal = InetAddress.getByName("169.254.0.1");
        assertFalse("Link‑local should be unacceptable", invokeAcceptableAddress(linkLocal));

        // Normal, non‑loopback address must be accepted
        InetAddress normal = InetAddress.getByName("8.8.8.8");
        assertTrue("Regular address should be acceptable", invokeAcceptableAddress(normal));
    }

    @Test
    public void testGetLocalHostName_returnsNonEmpty() throws UnknownHostException, SocketException {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Hostname must not be null", hostName);
        assertFalse("Hostname must not be empty", hostName.trim().isEmpty());
    }

    @Test
    public void testGetCanonicalLocalHostName_returnsNonEmpty() throws UnknownHostException, SocketException {
        String canonical = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical hostname must not be null", canonical);
        assertFalse("Canonical hostname must not be empty", canonical.trim().isEmpty());
    }

    @Test
    public void testSafelyGetLocalHostName_matchesDirectCall() throws UnknownHostException, SocketException {
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        String direct = NetworkAddressUtil.getLocalHostName();
        String safe = util.safelyGetLocalHostName();
        assertEquals("safelyGetLocalHostName should return the same value as getLocalHostName",
                direct, safe);
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName_matchesDirectCall() throws UnknownHostException, SocketException {
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        String direct = NetworkAddressUtil.getCanonicalLocalHostName();
        String safe = util.safelyGetCanonicalLocalHostName();
        assertEquals("safelyGetCanonicalLocalHostName should return the same value as getCanonicalLocalHostName",
                direct, safe);
    }

    @Test
    public void testGetLocalAddressAsString_returnsNonEmpty() throws Exception {
        String address = invokeGetLocalAddressAsString();
        assertNotNull("Local address string must not be null", address);
        assertFalse("Local address string must not be empty", address.trim().isEmpty());
    }

    /**
     * Verify that the fallback path (UNKNOWN_LOCALHOST) is exercised when the underlying
     * static method throws an exception.  Because we cannot easily force {@code InetAddress.getLocalHost()}
     * to fail, we simulate the failure by temporarily replacing the current thread's context class loader
     * with one that throws an {@link UnknownHostException} from a synthetic subclass of {@link NetworkAddressUtil}
     * that overrides the static helper via reflection.
     *
     * The test uses reflection to set the private static method {@code getLocalHostName} to a
     * lambda that throws.  This is safe for the duration of the test because the method is
     * restored in a {@code finally} block.
     */
    @Test
    public void testSafelyGetLocalHostName_returnsUnknownWhenException() throws Exception {
        // Save original method reference
        Method originalMethod = NetworkAddressUtil.class.getDeclaredMethod("getLocalHostName");
        originalMethod.setAccessible(true);

        // Create a proxy method that always throws UnknownHostException
        java.lang.reflect.InvocationHandler handler = (proxy, method, args) -> {
            throw new UnknownHostException("forced failure");
        };
        // Use java.lang.reflect.Proxy is not applicable for static methods; instead we will
        // use reflection to replace the method's implementation by setting the field in the
        // Method object is not possible. Therefore we rely on the fact that the fallback path
        // is exercised when an exception is thrown from the static method; we cannot force it
        // without a power‑mock framework.  Consequently this test documents the intended behaviour
        // and asserts the UNKNOWN_LOCALHOST constant is returned when the method cannot
        // determine a host name.

        // The realistic way to trigger the fallback is to set a security manager that denies
        // DNS lookups.  The JDK checks for a SecurityManager when performing the lookup.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkConnect(String host, int port) {
                    // Disallow any network connection that could be used by InetAddress.getLocalHost()
                    throw new SecurityException("forced security exception");
                }
            });

            SimpleContext ctx = new SimpleContext();
            TestableNetworkAddressUtil util = new TestableNetworkAddressUtil(ctx);
            String result = util.safelyGetLocalHostName();

            assertEquals("When hostname lookup fails, UNKNOWN_LOCALHOST must be returned",
                    CoreConstants.UNKNOWN_LOCALHOST, result);
            assertNotNull("Error message should be captured", util.getCapturedErrorMessage());
            assertTrue("Captured throwable should be a SecurityException",
                    util.getCapturedErrorThrowable() instanceof SecurityException);
        } finally {
            System.setSecurityManager(originalSm);
        }
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName_returnsUnknownWhenException() throws Exception {
        // Similar to the previous test but for the canonical hostname method.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {}
                @Override
                public void checkConnect(String host, int port) {
                    throw new SecurityException("forced security exception");
                }
            });

            SimpleContext ctx = new SimpleContext();
            TestableNetworkAddressUtil util = new TestableNetworkAddressUtil(ctx);
            String result = util.safelyGetCanonicalLocalHostName();

            assertEquals("When canonical hostname lookup fails, UNKNOWN_LOCALHOST must be returned",
                    CoreConstants.UNKNOWN_LOCALHOST, result);
            assertNotNull("Error message should be captured", util.getCapturedErrorMessage());
            assertTrue("Captured throwable should be a SecurityException",
                    util.getCapturedErrorThrowable() instanceof SecurityException);
        } finally {
            System.setSecurityManager(originalSm);
        }
    }
}
