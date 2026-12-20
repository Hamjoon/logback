package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;

/**
 * Comprehensive JUnit‑4 test suite for {@link NetworkAddressUtil}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal resolution of the local host name and canonical host name.</li>
 *   <li>The fallback behaviour of the {@code safely*} methods when an exception is
 *       thrown (simulated via a custom {@link SecurityManager}).</li>
 *   <li>The private {@code acceptableAddress} utility method via reflection,
 *       ensuring that loopback, any‑local and link‑local addresses are filtered
 *       out while a regular address is accepted.</li>
 * </ul>
 *
 * <p>Only public constructors and methods from the supplied source are used.
 * No mocking of Logback classes is performed; a {@code null} {@link Context}
 * is supplied because the implementation does not depend on it for the logic
 * under test.
 */
public class NetworkAddressUtilTest {

    /**
     * Verify that {@code getLocalHostName()} returns the host name reported
     * by {@link InetAddress#getLocalHost()}.  The test is environment‑dependent
     * but will pass on any sane JVM where {@code getLocalHost()} does not throw.
     */
    @Test
    public void testGetLocalHostNameMatchesInetAddress() throws UnknownHostException, SocketException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = NetworkAddressUtil.getLocalHostName();
        assertEquals("Local host name should match InetAddress.getLocalHost().getHostName()", expected, actual);
    }

    /**
     * Verify that {@code getCanonicalLocalHostName()} returns the canonical host
     * name reported by {@link InetAddress#getLocalHost()}.
     */
    @Test
    public void testGetCanonicalLocalHostNameMatchesInetAddress() throws UnknownHostException, SocketException {
        String expected = InetAddress.getLocalHost().getCanonicalHostName();
        String actual = NetworkAddressUtil.getCanonicalLocalHostName();
        assertEquals("Canonical host name should match InetAddress.getLocalHost().getCanonicalHostName()", expected, actual);
    }

    /**
     * The {@code safelyGetLocalHostName()} method should return the same value as
     * {@code getLocalHostName()} when no exception occurs, and it must never
     * return the {@link CoreConstants#UNKNOWN_LOCALHOST} placeholder in that case.
     */
    @Test
    public void testSafelyGetLocalHostNameNormalPath() throws UnknownHostException, SocketException {
        NetworkAddressUtil util = new NetworkAddressUtil(null);
        String expected = NetworkAddressUtil.getLocalHostName();
        String actual = util.safelyGetLocalHostName();
        assertEquals("safelyGetLocalHostName() should return the same value as getLocalHostName()", expected, actual);
        assertNotEquals("Result must not be UNKNOWN_LOCALHOST", CoreConstants.UNKNOWN_LOCALHOST, actual);
    }

    /**
     * The {@code safelyGetCanonicalLocalHostName()} method should return the same
     * value as {@code getCanonicalLocalHostName()} when no exception occurs.
     */
    @Test
    public void testSafelyGetCanonicalLocalHostNameNormalPath() throws UnknownHostException, SocketException {
        NetworkAddressUtil util = new NetworkAddressUtil(null);
        String expected = NetworkAddressUtil.getCanonicalLocalHostName();
        String actual = util.safelyGetCanonicalLocalHostName();
        assertEquals("safelyGetCanonicalLocalHostName() should return the same value as getCanonicalLocalHostName()", expected, actual);
        assertNotEquals("Result must not be UNKNOWN_LOCALHOST", CoreConstants.UNKNOWN_LOCALHOST, actual);
    }

    /**
     * Simulate a security restriction that causes {@code getLocalHostName()} to
     * throw a {@link SecurityException}.  The {@code safelyGetLocalHostName()}
     * method must catch the exception, log an error (via {@code addError}) and
     * return {@link CoreConstants#UNKNOWN_LOCALHOST}.
     */
    @Test
    public void testSafelyGetLocalHostNameHandlesSecurityException() {
        // Install a SecurityManager that forbids any call to InetAddress.getLocalHost()
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                // block any attempt to resolve host names
                throw new SecurityException("Network access blocked for test");
            }

            @Override
            public void checkPropertyAccess(String key) {
                // allow property access
            }
        });

        try {
            NetworkAddressUtil util = new NetworkAddressUtil(null);
            String result = util.safelyGetLocalHostName();
            assertEquals("When a SecurityException occurs, safelyGetLocalHostName() must return UNKNOWN_LOCALHOST",
                    CoreConstants.UNKNOWN_LOCALHOST, result);
        } finally {
            // Restore original security manager to avoid side effects on other tests
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * Simulate a security restriction that causes {@code getCanonicalLocalHostName()}
     * to throw a {@link SecurityException}.  The {@code safelyGetCanonicalLocalHostName()}
     * method must return {@link CoreConstants#UNKNOWN_LOCALHOST}.
     */
    @Test
    public void testSafelyGetCanonicalLocalHostNameHandlesSecurityException() {
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                throw new SecurityException("Network access blocked for test");
            }
        });

        try {
            NetworkAddressUtil util = new NetworkAddressUtil(null);
            String result = util.safelyGetCanonicalLocalHostName();
            assertEquals("When a SecurityException occurs, safelyGetCanonicalLocalHostName() must return UNKNOWN_LOCALHOST",
                    CoreConstants.UNKNOWN_LOCALHOST, result);
        } finally {
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * Directly test the private {@code acceptableAddress(InetAddress)} method using
     * reflection.  The method should reject:
     * <ul>
     *   <li>loopback addresses (e.g., 127.0.0.1)</li>
     *   <li>any‑local addresses (0.0.0.0)</li>
     *   <li>link‑local addresses (169.254.x.x)</li>
     * </ul>
     * and accept a normal routable address such as 8.8.8.8.
     */
    @Test
    public void testAcceptableAddressFiltering() throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        m.setAccessible(true);

        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        InetAddress linkLocal = InetAddress.getByName("169.254.0.1");
        InetAddress normal = InetAddress.getByName("8.8.8.8");

        assertFalse("Loopback address must be rejected", (Boolean) m.invoke(null, loopback));
        assertFalse("Any‑local address must be rejected", (Boolean) m.invoke(null, anyLocal));
        assertFalse("Link‑local address must be rejected", (Boolean) m.invoke(null, linkLocal));
        assertTrue("Regular address must be accepted", (Boolean) m.invoke(null, normal));
    }
}
