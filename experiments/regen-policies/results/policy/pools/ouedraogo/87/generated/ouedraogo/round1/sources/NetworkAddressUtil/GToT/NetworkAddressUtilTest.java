package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /** --------------------------------------------------------------------
     *  Helper: a very small {@link Context} implementation used only to
     *  satisfy the constructor of {@link NetworkAddressUtil}.  All methods
     *  that are not required for the tests throw {@link UnsupportedOperationException}
     *  ------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------
     *  Utility to invoke private static methods via reflection.
     *  ------------------------------------------------------------------- */
    private static Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method m = NetworkAddressUtil.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    /** --------------------------------------------------------------------
     *  1. PUBLIC STATIC METHOD: getLocalHostName()
     *  ------------------------------------------------------------------- */
    @Test
    public void testGetLocalHostName_returnsNonEmptyString() throws Exception {
        String name = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Hostname must not be null", name);
        assertFalse("Hostname must not be empty", name.isEmpty());
    }

    /** --------------------------------------------------------------------
     *  2. PUBLIC STATIC METHOD: getCanonicalLocalHostName()
     *  ------------------------------------------------------------------- */
    @Test
    public void testGetCanonicalLocalHostName_returnsNonEmptyString() throws Exception {
        String name = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical hostname must not be null", name);
        assertFalse("Canonical hostname must not be empty", name.isEmpty());
    }

    /** --------------------------------------------------------------------
     *  3. PUBLIC INSTANCE METHOD: safelyGetLocalHostName()
     *  ------------------------------------------------------------------- */
    @Test
    public void testSafelyGetLocalHostName_returnsSameAsStaticWhenNoException() {
        NetworkAddressUtil util = new NetworkAddressUtil(new SimpleContext());
        String safeName = util.safelyGetLocalHostName();
        assertNotNull("Safe hostname must not be null", safeName);
        assertFalse("Safe hostname must not be empty", safeName.isEmpty());
        // The static method should give the same result under normal conditions
        try {
            String staticName = NetworkAddressUtil.getLocalHostName();
            assertEquals("Safe method should return the same value as the static method", staticName, safeName);
        } catch (Exception e) {
            fail("Unexpected exception while calling static getLocalHostName: " + e);
        }
    }

    /** --------------------------------------------------------------------
     *  4. PUBLIC INSTANCE METHOD: safelyGetCanonicalLocalHostName()
     *  ------------------------------------------------------------------- */
    @Test
    public void testSafelyGetCanonicalLocalHostName_returnsSameAsStaticWhenNoException() {
        NetworkAddressUtil util = new NetworkAddressUtil(new SimpleContext());
        String safeName = util.safelyGetCanonicalLocalHostName();
        assertNotNull("Safe canonical hostname must not be null", safeName);
        assertFalse("Safe canonical hostname must not be empty", safeName.isEmpty());
        try {
            String staticName = NetworkAddressUtil.getCanonicalLocalHostName();
            assertEquals("Safe method should return the same value as the static method", staticName, safeName);
        } catch (Exception e) {
            fail("Unexpected exception while calling static getCanonicalLocalHostName: " + e);
        }
    }

    /** --------------------------------------------------------------------
     *  5. PRIVATE STATIC METHOD: acceptableAddress(InetAddress)
     *  ------------------------------------------------------------------- */
    @Test
    public void testAcceptableAddress_nullAddress() throws Exception {
        boolean result = (boolean) invokePrivateStatic(
                "acceptableAddress",
                new Class[]{InetAddress.class},
                (Object) null);
        assertFalse("null address must be considered unacceptable", result);
    }

    @Test
    public void testAcceptableAddress_loopback() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        boolean result = (boolean) invokePrivateStatic(
                "acceptableAddress",
                new Class[]{InetAddress.class},
                loopback);
        assertFalse("Loopback address must be considered unacceptable", result);
    }

    @Test
    public void testAcceptableAddress_anyLocal() throws Exception {
        // 0.0.0.0 is the IPv4 any‑local address
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        boolean result = (boolean) invokePrivateStatic(
                "acceptableAddress",
                new Class[]{InetAddress.class},
                anyLocal);
        assertFalse("Any‑local address must be considered unacceptable", result);
    }

    @Test
    public void testAcceptableAddress_linkLocal() throws Exception {
        // 169.254.1.1 is a typical IPv4 link‑local address
        InetAddress linkLocal = InetAddress.getByName("169.254.1.1");
        boolean result = (boolean) invokePrivateStatic(
                "acceptableAddress",
                new Class[]{InetAddress.class},
                linkLocal);
        assertFalse("Link‑local address must be considered unacceptable", result);
    }

    @Test
    public void testAcceptableAddress_regularGlobal() throws Exception {
        // Use a well‑known public address (Google DNS) that is neither loopback nor link‑local
        InetAddress global = InetAddress.getByName("8.8.8.8");
        boolean result = (boolean) invokePrivateStatic(
                "acceptableAddress",
                new Class[]{InetAddress.class},
                global);
        assertTrue("A regular global address should be acceptable", result);
    }

    /** --------------------------------------------------------------------
     *  6. PRIVATE STATIC METHOD: getLocalAddressAsString()
     *  ------------------------------------------------------------------- */
    @Test
    public void testGetLocalAddressAsString_fallsBackWhenNoAcceptableInterface() {
        // The environment of the CI runner typically has at least one
        // acceptable interface, therefore we cannot guarantee the method
        // will throw.  Instead we assert that the method either returns a
        // non‑null string or throws UnknownHostException – both are valid
        // behaviours according to the implementation contract.
        try {
            Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
            m.setAccessible(true);
            Object result = m.invoke(null);
            assertNotNull("When an acceptable address exists the method should return a non‑null string", result);
            assertTrue("Result should be a String", result instanceof String);
            assertFalse("Returned address string should not be empty", ((String) result).isEmpty());
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue("Expected UnknownHostException when no acceptable address is found",
                    cause instanceof UnknownHostException);
        } catch (Exception e) {
            fail("Unexpected exception while invoking getLocalAddressAsString: " + e);
        }
    }
}
