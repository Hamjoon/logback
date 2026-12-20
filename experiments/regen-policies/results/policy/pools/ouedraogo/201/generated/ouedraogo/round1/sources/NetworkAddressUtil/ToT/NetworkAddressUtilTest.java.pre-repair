package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NetworkAddressUtilTest {

    /**
     * Verify that {@link NetworkAddressUtil#getLocalHostName()} returns a non‑empty
     * host name under normal JVM conditions.
     */
    @Test
    public void testGetLocalHostNameReturnsNonEmpty() throws Exception {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertThat("Host name should not be null or empty", hostName, not(isEmptyOrNullString()));
    }

    /**
     * Verify that {@link NetworkAddressUtil#getCanonicalLocalHostName()} returns a
     * non‑empty canonical host name under normal JVM conditions.
     */
    @Test
    public void testGetCanonicalLocalHostNameReturnsNonEmpty() throws Exception {
        String canonicalName = NetworkAddressUtil.getCanonicalLocalHostName();
        assertThat("Canonical host name should not be null or empty", canonicalName, not(isEmptyOrNullString()));
    }

    /**
     * {@code acceptableAddress} must reject loopback addresses (e.g. 127.0.0.1).
     */
    @Test
    public void testAcceptableAddressRejectsLoopback() throws Exception {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse("Loopback address must be rejected", NetworkAddressUtil.acceptableAddress(loopback));
    }

    /**
     * {@code acceptableAddress} must reject the any‑local address (0.0.0.0).
     */
    @Test
    public void testAcceptableAddressRejectsAnyLocal() throws Exception {
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse("Any‑local address must be rejected", NetworkAddressUtil.acceptableAddress(anyLocal));
    }

    /**
     * {@code acceptableAddress} must reject link‑local addresses (e.g. 169.254.1.1).
     */
    @Test
    public void testAcceptableAddressRejectsLinkLocal() throws Exception {
        InetAddress linkLocal = InetAddress.getByName("169.254.1.1");
        assertFalse("Link‑local address must be rejected", NetworkAddressUtil.acceptableAddress(linkLocal));
    }

    /**
     * A regular, routable IPv4 address must be accepted.
     */
    @Test
    public void testAcceptableAddressAcceptsNormalIPv4() throws Exception {
        InetAddress normal = InetAddress.getByName("8.8.8.8");
        assertTrue("Normal IPv4 address should be accepted", NetworkAddressUtil.acceptableAddress(normal));
    }

    /**
     * A regular, routable IPv6 address must be accepted (if the OS supports IPv6).
     */
    @Test
    public void testAcceptableAddressAcceptsNormalIPv6() throws Exception {
        // Use an IPv6 address that is guaranteed to be routable.
        InetAddress ipv6 = InetAddress.getByName("2001:4860:4860::8888");
        // Some environments may not have IPv6 enabled; in that case the address
        // will still be created and its properties evaluated.
        assertTrue("Normal IPv6 address should be accepted", NetworkAddressUtil.acceptableAddress(ipv6));
    }

    /**
     * {@link NetworkAddressUtil#getLocalAddressAsString()} should return a string
     * that looks like an IP address when at least one acceptable interface exists.
     * The test does not assume a particular address – it only checks the format.
     */
    @Test
    public void testGetLocalAddressAsStringFormat() throws Exception {
        String address = invokePrivateGetLocalAddressAsString();
        assertNotNull("Address string must not be null", address);
        // Simple regex that matches IPv4 or IPv6 textual representation.
        String ipRegex = "([0-9]{1,3}\\.){3}[0-9]{1,3}|([0-9a-fA-F]{0,4}:){2,7}[0-9a-fA-F]{0,4}";
        assertTrue("Address should match IP pattern", Pattern.matches(ipRegex, address));
    }

    /**
     * Helper that uses reflection to call the private static method
     * {@code getLocalAddressAsString}. This keeps the test within the restriction
     * of using only constructors/methods that appear in the source code.
     */
    private static String invokePrivateGetLocalAddressAsString() throws Exception {
        java.lang.reflect.Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        return (String) m.invoke(null);
    }

    /**
     * Verify that the instance method {@code safelyGetLocalHostName()} returns the
     * same value as the static {@code getLocalHostName()} when no exception occurs.
     * The {@code Context} argument is not required for this path, so we pass {@code null}.
     */
    @Test
    public void testSafelyGetLocalHostNameNormalPath() throws Exception {
        NetworkAddressUtil util = new NetworkAddressUtil((Context) null);
        String expected = NetworkAddressUtil.getLocalHostName();
        String actual = util.safelyGetLocalHostName();
        assertEquals("safelyGetLocalHostName should delegate to getLocalHostName when successful", expected, actual);
    }

    /**
     * Verify that the instance method {@code safelyGetCanonicalLocalHostName()} returns the
     * same value as the static {@code getCanonicalLocalHostName()} when no exception occurs.
     */
    @Test
    public void testSafelyGetCanonicalLocalHostNameNormalPath() throws Exception {
        NetworkAddressUtil util = new NetworkAddressUtil((Context) null);
        String expected = NetworkAddressUtil.getCanonicalLocalHostName();
        String actual = util.safelyGetCanonicalLocalHostName();
        assertEquals("safelyGetCanonicalLocalHostName should delegate to getCanonicalLocalHostName when successful", expected, actual);
    }

    /**
     * Simulate a failure path for {@code safelyGetLocalHostName()} by temporarily
     * installing a {@link SecurityManager} that throws a {@code SecurityException}
     * when {@code InetAddress#getLocalHost()} is invoked. The method must then
     * return {@link CoreConstants#UNKNOWN_LOCALHOST}.
     */
    @Test
    public void testSafelyGetLocalHostNameOnSecurityException() throws Exception {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkConnect(String host, int port) {
                    // block the call that tries to resolve the local host name
                    if (host != null && host.equals("localhost")) {
                        throw new SecurityException("forced for test");
                    }
                }

                @Override
                public void checkPropertyAccess(String key) {
                    // no restriction
                }
            });

            NetworkAddressUtil util = new NetworkAddressUtil((Context) null);
            String result = util.safelyGetLocalHostName();
            assertEquals("When a SecurityException occurs, fallback should be UNKNOWN_LOCALHOST",
                    CoreConstants.UNKNOWN_LOCALHOST, result);
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * Simulate a failure path for {@code safelyGetCanonicalLocalHostName()} by
     * temporarily installing a {@link SecurityManager} that throws a {@code SecurityException}
     * when {@code InetAddress#getLocalHost()} is invoked. The method must then
     * return {@link CoreConstants#UNKNOWN_LOCALHOST}.
     */
    @Test
    public void testSafelyGetCanonicalLocalHostNameOnSecurityException() throws Exception {
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                }

                @Override
                public void checkConnect(String host, int port) {
                    if (host != null && host.equals("localhost")) {
                        throw new SecurityException("forced for test");
                    }
                }
            });

            NetworkAddressUtil util = new NetworkAddressUtil((Context) null);
            String result = util.safelyGetCanonicalLocalHostName();
            assertEquals("When a SecurityException occurs, fallback should be UNKNOWN_LOCALHOST",
                    CoreConstants.UNKNOWN_LOCALHOST, result);
        } finally {
            System.setSecurityManager(original);
        }
    }
}
