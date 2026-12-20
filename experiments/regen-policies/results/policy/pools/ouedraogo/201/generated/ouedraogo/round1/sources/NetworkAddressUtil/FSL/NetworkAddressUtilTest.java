package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /**
     * Verify that {@link NetworkAddressUtil#getLocalHostName()} returns a non‑null,
     * non‑empty string. The method may fall back to {@code getLocalAddressAsString()}
     * when {@code InetAddress.getLocalHost()} throws {@link UnknownHostException}.
     */
    @Test
    public void testGetLocalHostNameIsNotEmpty() throws UnknownHostException, SocketException {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Host name must not be null", hostName);
        assertFalse("Host name must not be empty", hostName.isEmpty());
    }

    /**
     * Verify that {@link NetworkAddressUtil#getCanonicalLocalHostName()} returns a
     * non‑null, non‑empty string. The method may fall back to {@code getLocalAddressAsString()}
     * when {@code InetAddress.getLocalHost()} throws {@link UnknownHostException}.
     */
    @Test
    public void testGetCanonicalLocalHostNameIsNotEmpty() throws UnknownHostException, SocketException {
        String canonicalName = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical host name must not be null", canonicalName);
        assertFalse("Canonical host name must not be empty", canonicalName.isEmpty());
    }

    /**
     * Direct tests for the private {@code acceptableAddress} logic using a variety
     * of well‑known IP literals.
     */
    @Test
    public void testAcceptableAddress() throws Exception {
        // Loopback address – should be rejected
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse("Loopback address must be unacceptable",
                invokeAcceptableAddress(loopback));

        // Any‑local address (0.0.0.0) – should be rejected
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse("Any‑local address must be unacceptable",
                invokeAcceptableAddress(anyLocal));

        // Link‑local address – should be rejected
        InetAddress linkLocal = InetAddress.getByName("169.254.0.1");
        assertFalse("Link‑local address must be unacceptable",
                invokeAcceptableAddress(linkLocal));

        // Regular IPv4 address – should be accepted
        InetAddress regular = InetAddress.getByName("8.8.8.8");
        assertTrue("Regular IPv4 address must be acceptable",
                invokeAcceptableAddress(regular));

        // IPv6 global address – should be accepted (if the platform supports it)
        try {
            InetAddress ipv6 = InetAddress.getByName("2001:4860:4860::8888");
            assertTrue("Global IPv6 address must be acceptable",
                    invokeAcceptableAddress(ipv6));
        } catch (Exception ignored) {
            // IPv6 may be unavailable on some CI boxes – ignore the test for this case
        }
    }

    /**
     * Helper that uses reflection to call the private static method
     * {@code acceptableAddress(InetAddress)}.
     */
    private static boolean invokeAcceptableAddress(InetAddress address) throws Exception {
        java.lang.reflect.Method m = NetworkAddressUtil.class
                .getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, address);
    }

    /**
     * The {@code getLocalAddressAsString()} method should either return a syntactically
     * valid IP address string or throw {@link UnknownHostException} when no suitable
     * address can be found. This test accepts both outcomes but validates the format
     * of a returned address.
     */
    @Test
    public void testGetLocalAddressAsStringValidity() throws Exception {
        java.lang.reflect.Method m = NetworkAddressUtil.class
                .getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        try {
            String address = (String) m.invoke(null);
            assertNotNull("Returned address must not be null", address);
            assertFalse("Returned address must not be empty", address.isEmpty());

            // Very simple validation – accepts IPv4 or IPv6 literals
            String ipv4Pattern = "^((25[0-5]|2[0-4]\\d|[01]?\\d?\\d)\\.){3}"
                    + "(25[0-5]|2[0-4]\\d|[01]?\\d?\\d)$";
            String ipv6Pattern = "^[0-9a-fA-F:]+$";
            boolean matches = Pattern.compile(ipv4Pattern).matcher(address).matches()
                    || Pattern.compile(ipv6Pattern).matcher(address).matches();
            assertTrue("Address must be a valid IPv4 or IPv6 literal", matches);
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The underlying method may throw UnknownHostException – unwrap and assert type
            Throwable cause = ite.getCause();
            assertTrue("Expected UnknownHostException when no address is acceptable",
                    cause instanceof UnknownHostException);
        }
    }

    /**
     * Verify that {@link NetworkAddressUtil#safelyGetLocalHostName()} never returns the
     * sentinel {@link CoreConstants#UNKNOWN_LOCALHOST} under normal JVM conditions.
     */
    @Test
    public void testSafelyGetLocalHostName() {
        NetworkAddressUtil util = new NetworkAddressUtil(null);
        String name = util.safelyGetLocalHostName();
        assertNotNull("safelyGetLocalHostName must not return null", name);
        assertNotEquals("safelyGetLocalHostName must not return UNKNOWN_LOCALHOST",
                CoreConstants.UNKNOWN_LOCALHOST, name);
    }

    /**
     * Verify that {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()} never returns the
     * sentinel {@link CoreConstants#UNKNOWN_LOCALHOST} under normal JVM conditions.
     */
    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        NetworkAddressUtil util = new NetworkAddressUtil(null);
        String name = util.safelyGetCanonicalLocalHostName();
        assertNotNull("safelyGetCanonicalLocalHostName must not return null", name);
        assertNotEquals("safelyGetCanonicalLocalHostName must not return UNKNOWN_LOCALHOST",
                CoreConstants.UNKNOWN_LOCALHOST, name);
    }

    /**
     * The constructor should accept a {@code null} context without throwing.
     */
    @Test
    public void testConstructorWithNullContext() {
        // No exception should be thrown
        new NetworkAddressUtil(null);
    }

    /**
     * The constructor should accept a minimal {@link Context} implementation.
     * This test provides a tiny anonymous implementation that satisfies the API.
     */
    @Test
    public void testConstructorWithSimpleContext() {
        Context dummyContext = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return System.currentTimeMillis(); }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
            @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        };

        // Should not throw any exception
        new NetworkAddressUtil(dummyContext);
    }
}
