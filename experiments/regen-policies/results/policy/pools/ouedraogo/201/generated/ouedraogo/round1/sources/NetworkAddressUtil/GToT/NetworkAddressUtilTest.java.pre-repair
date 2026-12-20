package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation used only for the constructor
     *  and to capture potential errors. All methods that are not required for
     *  the tests throw {@link UnsupportedOperationException}.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "simple"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return 0L; }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override public java.util.concurrent.ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {
            throw new UnsupportedOperationException();
        }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            throw new UnsupportedOperationException();
        }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            throw new UnsupportedOperationException();
        }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            throw new UnsupportedOperationException();
        }
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void saveOriginalSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
    }

    /** --------------------------------------------------------------------
     *  1.  Public API extraction (for documentation purposes)
     *  -------------------------------------------------------------------- */
    // Constructor
    // public NetworkAddressUtil(Context context)

    // Static methods
    // public static String getLocalHostName() throws UnknownHostException, SocketException
    // public static String getCanonicalLocalHostName() throws UnknownHostException, SocketException

    // Instance methods
    // public String safelyGetLocalHostName()
    // public String safelyGetCanonicalLocalHostName()

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  -------------------------------------------------------------------- */

    @Test
    public void constructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        assertSame("Context supplied to constructor must be stored", ctx, util.getContext());
    }

    @Test
    public void getLocalHostName_returnsNonEmptyString() throws Exception {
        String hostName = NetworkAddressUtil.getLocalHostName();
        assertNotNull("Hostname must not be null", hostName);
        assertFalse("Hostname must not be empty", hostName.trim().isEmpty());
    }

    @Test
    public void getCanonicalLocalHostName_returnsNonEmptyString() throws Exception {
        String canonical = NetworkAddressUtil.getCanonicalLocalHostName();
        assertNotNull("Canonical hostname must not be null", canonical);
        assertFalse("Canonical hostname must not be empty", canonical.trim().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case tests for the private helper {@code acceptableAddress}
     *  -------------------------------------------------------------------- */
    @Test
    public void acceptableAddress_filtersLoopback() throws Exception {
        Method method = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        method.setAccessible(true);

        InetAddress loopback = InetAddress.getLoopbackAddress(); // 127.0.0.1 or ::1
        boolean result = (boolean) method.invoke(null, loopback);
        assertFalse("Loopback address must be rejected", result);
    }

    @Test
    public void acceptableAddress_acceptsRegularIPv4() throws Exception {
        Method method = NetworkAddressUtil.class.getDeclaredMethod("acceptableAddress", InetAddress.class);
        method.setAccessible(true);

        InetAddress normal = InetAddress.getByName("1.2.3.4"); // non‑loopback, non‑link‑local
        boolean result = (boolean) method.invoke(null, normal);
        assertTrue("Regular IPv4 address should be accepted", result);
    }

    /** --------------------------------------------------------------------
     *  4.  Tests that force the *safely* methods to hit their exception path.
     *      We install a SecurityManager that throws {@link SecurityException}
     *      for any permission check. Both static lookups inside the safe
     *      methods will therefore fail and the fallback value
     *      {@link CoreConstants#UNKNOWN_LOCALHOST} must be returned.
     *  -------------------------------------------------------------------- */
    private static class ThrowingSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(java.security.Permission perm) {
            throw new SecurityException("Denied by test security manager");
        }
    }

    @Test
    public void safelyGetLocalHostName_returnsUnknownWhenSecurityException() {
        System.setSecurityManager(new ThrowingSecurityManager());
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        String result = util.safelyGetLocalHostName();
        assertEquals("When a SecurityException occurs the fallback constant must be returned",
                CoreConstants.UNKNOWN_LOCALHOST, result);
    }

    @Test
    public void safelyGetCanonicalLocalHostName_returnsUnknownWhenSecurityException() {
        System.setSecurityManager(new ThrowingSecurityManager());
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        String result = util.safelyGetCanonicalLocalHostName();
        assertEquals("When a SecurityException occurs the fallback constant must be returned",
                CoreConstants.UNKNOWN_LOCALHOST, result);
    }

    /** --------------------------------------------------------------------
     *  5.  Additional sanity test: ensure that the safe methods return a
     *      *real* hostname when the security manager is not interfering.
     *  -------------------------------------------------------------------- */
    @Test
    public void safelyGetLocalHostName_returnsRealValueWhenNoException() {
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        String result = util.safelyGetLocalHostName();
        assertNotNull("Result must not be null", result);
        assertFalse("Result must not be empty", result.trim().isEmpty());
    }

    @Test
    public void safelyGetCanonicalLocalHostName_returnsRealValueWhenNoException() {
        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);
        String result = util.safelyGetCanonicalLocalHostName();
        assertNotNull("Result must not be null", result);
        assertFalse("Result must not be empty", result.trim().isEmpty());
    }
}
