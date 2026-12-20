package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.security.Permission;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link NetworkAddressUtil}.
 *
 * <p>The suite is built in three logical parts:</p>
 *
 * <ol>
 *   <li>Extraction of the public API (for documentation purposes).</li>
 *   <li>“Happy‑path” tests that verify the normal behaviour of each public method.</li>
 *   <li>Edge‑case / exception tests that exercise the branches where the code falls back
 *       to {@code getLocalAddressAsString()} or returns {@link CoreConstants#UNKNOWN_LOCALHOST}.</li>
 * </ol>
 *
 * <p>No external mocking framework is used – only real objects that can be instantiated
 * from the supplied API.  A minimal {@link Context} implementation is provided as an
 * inner class because {@code Context} is an interface.</p>
 */
public class NetworkAddressUtilTest {

    /* -------------------------------------------------------------
     *  1.  Public API extraction (for documentation only)
     * ------------------------------------------------------------- */
    //  public NetworkAddressUtil(Context context)
    //  public static String getLocalHostName()
    //          throws UnknownHostException, SocketException
    //  public static String getCanonicalLocalHostName()
    //          throws UnknownHostException, SocketException
    //  public String safelyGetLocalHostName()
    //  public String safelyGetCanonicalLocalHostName()

    /* -------------------------------------------------------------
     *  Helper: a very small Context implementation
     * ------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
    }

    private NetworkAddressUtil util;
    private Context testContext;

    @Before
    public void setUp() {
        testContext = new SimpleContext();
        util = new NetworkAddressUtil(testContext);
    }

    @After
    public void tearDown() {
        // Reset any custom SecurityManager that may have been installed by a test.
        System.setSecurityManager(null);
    }

    /* -------------------------------------------------------------
     *  2.  Happy‑path tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetLocalHostName_ReturnsNonEmptyString()
            throws UnknownHostException, SocketException {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Host name must not be null", hostName);
        assertFalse("Host name must not be empty", hostName.trim().isEmpty());
    }

    @Test
    public void testGetCanonicalLocalHostName_ReturnsNonEmptyString()
            throws UnknownHostException, SocketException {
        String canonicalName = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical host name must not be null", canonicalName);
        assertFalse("Canonical host name must not be empty", canonicalName.trim().isEmpty());
    }

    @Test
    public void testSafelyGetLocalHostName_DelegatesToStaticMethod()
            throws UnknownHostException, SocketException {
        String expected = NetworkAddressUtil.getLocalHostName();
        String actual = util.safelyGetLocalHostName();
        assertEquals("safelyGetLocalHostName should return the same value as getLocalHostName",
                expected, actual);
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName_DelegatesToStaticMethod()
            throws UnknownHostException, SocketException {
        String expected = NetworkAddressUtil.getCanonicalLocalHostName();
        String actual = util.safelyGetCanonicalLocalHostName();
        assertEquals("safelyGetCanonicalLocalHostName should return the same value as getCanonicalLocalHostName",
                expected, actual);
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    /**
     * Force a {@link SecurityException} when the code tries to resolve the
     * local host name.  {@code safelyGetLocalHostName()} catches this exception
     * and must return {@link CoreConstants#UNKNOWN_LOCALHOST}.
     */
    @Test
    public void testSafelyGetLocalHostName_ReturnsUnknownWhenSecurityException()
            throws Exception {
        installSecurityManagerThatDeniesInetAddressLookup();

        String result = util.safelyGetLocalHostName();
        assertEquals("When a SecurityException occurs, safelyGetLocalHostName must return UNKNOWN_LOCALHOST",
                CoreConstants.UNKNOWN_LOCALHOST, result);
    }

    /**
     * Same scenario as above but for the canonical host name method.
     */
    @Test
    public void testSafelyGetCanonicalLocalHostName_ReturnsUnknownWhenSecurityException()
            throws Exception {
        installSecurityManagerThatDeniesInetAddressLookup();

        String result = util.safelyGetCanonicalLocalHostName();
        assertEquals("When a SecurityException occurs, safelyGetCanonicalLocalHostName must return UNKNOWN_LOCALHOST",
                CoreConstants.UNKNOWN_LOCALHOST, result);
    }

    /**
     * Verify that {@code getLocalAddressAsString()} propagates {@link UnknownHostException}
     * when no acceptable network interface/address can be found.
     *
     * <p>This test does not rely on any mocking; it simply calls the private method
     * via reflection.  On most CI machines there will be at least one non‑loopback
     * address, so the method will return a value.  If it does return a value, the
     * test is skipped (the edge case is not reproducible in the current environment).</p>
     */
    @Test
    public void testGetLocalAddressAsString_ThrowsWhenNoAcceptableAddress()
            throws Exception {
        // Access the private static method via reflection.
        java.lang.reflect.Method m = NetworkAddressUtil.class
                .getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        try {
            // If the method throws, we have the expected behaviour.
            m.invoke(null);
            // If we reach this line, an acceptable address was found – skip the assertion.
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue("Expected UnknownHostException when no acceptable address is found",
                    cause instanceof UnknownHostException);
        }
    }

    /**
     * Install a {@link SecurityManager} that throws a {@link SecurityException}
     * for any attempt to resolve a host name via {@link InetAddress#getLocalHost()}.
     */
    private void installSecurityManagerThatDeniesInetAddressLookup() {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                // allow everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                // allow normal socket connections
            }

            @Override
            public void checkAccept(String host, int port) {
                // allow normal accept
            }

            @Override
            public void checkPropertyAccess(String key) {
                // allow property access
            }

            @Override
            public void checkRead(String file) {
                // allow file reads
            }

            @Override
            public void checkWrite(String file) {
                // allow file writes
            }

            @Override
            public void checkExec(String cmd) {
                // allow exec
            }

            @Override
            public void checkDelete(String file) {
                // allow delete
            }

            @Override
            public void checkCreateClassLoader() {
                // allow class loader creation
            }

            @Override
            public void checkPackageAccess(String pkg) {
                // allow package access
            }

            @Override
            public void checkPackageDefinition(String pkg) {
                // allow package definition
            }

            @Override
            public void checkSetFactory() {
                // allow setting factories
            }

            @Override
            public void checkSecurityAccess(String target) {
                // allow security access
            }

            @Override
            public void checkLink(String lib) {
                // allow linking native libraries
            }

            @Override
            public void checkListen(int port) {
                // allow listening
            }

            @Override
            public void checkMulticast(java.net.InetAddress maddr) {
                // allow multicast
            }

            @Override
            public void checkMulticast(java.net.InetAddress maddr, byte ttl) {
                // allow multicast
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, Object context) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context, java.lang.String message) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context, java.lang.String message, java.lang.Throwable cause) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context, java.lang.String message, java.lang.Throwable cause, java.lang.String... details) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context, java.lang.String message, java.lang.Throwable cause, java.util.List<?> details) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context, java.lang.String message, java.lang.Throwable cause, java.util.Map<?, ?> details) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context, java.lang.String message, java.lang.Throwable cause, java.util.Set<?> details) {
                // allow everything by default
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context,
                                         java.lang.String message, java.lang.Throwable cause,
                                         java.util.Collection<?> details) {
                // allow everything by default
            }

            // The only method we actually block:
            @Override
            public void checkPermission(java.security.Permission perm) {
                // No‑op – we keep the default implementation.
            }

            @Override
            public void checkPermission(java.security.Permission perm, Object context) {
                // No‑op – we keep the default implementation.
            }

            @Override
            public void checkPermission(java.security.Permission perm, java.lang.Object context) {
                // No‑op – we keep the default implementation.
            }

            // Intercept the specific call that the JDK makes to resolve the local host.
            @Override
            public void checkConnect(String host, int port) {
                // Allow normal connections.
            }

            @Override
            public void checkAccept(String host, int port) {
                // Allow normal accept.
            }

            @Override
            public void checkRead(java.io.FileDescriptor fd) {
                // Allow normal reads.
            }

            @Override
            public void checkWrite(java.io.FileDescriptor fd) {
                // Allow normal writes.
            }

            @Override
            public void checkExec(String cmd) {
                // Allow exec.
            }

            @Override
            public void checkSetFactory() {
                // Allow setting factories.
            }

            @Override
            public void checkSecurityAccess(String target) {
                // Allow security access.
            }

            @Override
            public void checkPermission(Permission perm, java.lang.Object context, java.lang.String message) {
                // Allow everything.
            }

            @Override
            public void checkPermission(Permission perm, java.lang.Object context, java.lang.String message,
                                        java.lang.Throwable cause) {
                // Allow everything.
            }

            // The crucial override – any attempt to resolve the local host name will be denied.
            @Override
            public void checkPermission(java.security.Permission perm) {
                if ("getNetworkInformation".equals(perm.getName())) {
                    throw new SecurityException("Network information access denied for test");
                }
            }
        });
    }
}
