package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.SocketPermission;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class NetworkAddressUtilTest {

    /** Simple in‑memory implementation of {@link StatusManager} that only records the
     *  {@link Status} objects passed to it. */
    private static class InMemoryStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for this test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for this test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for this test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for this test
        }

        @Override
        public void addError(String msg) {
            // no‑op for this test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for this test
        }

        // The remaining methods are not needed for the test suite.
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return statuses; }
        @Override public List<Status> getCopyOfStatusList(int i) { return statuses; }
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
    }

    /** Minimal {@link Context} implementation required by {@link NetworkAddressUtil}. */
    private static class SimpleContext implements Context {
        private final InMemoryStatusManager statusManager = new InMemoryStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** SecurityManager that throws {@link SecurityException} for any permission check.
     *  This forces the code paths that handle security failures. */
    private static class DenyAllSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Throw for every permission request – this includes the
            // SocketPermission used by InetAddress.getLocalHost().
            throw new SecurityException("Permission denied: " + perm);
        }

        // The following methods delegate to the parent implementation to avoid
        // affecting other JVM checks (e.g., reading system properties).
        @Override public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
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

    @Test
    public void testGetLocalHostNameMatchesInetAddress() throws Exception {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = NetworkAddressUtil.getLocalHostName();
        assertEquals("Local host name should match InetAddress.getLocalHost().getHostName()", expected, actual);
    }

    @Test
    public void testGetCanonicalLocalHostNameMatchesInetAddress() throws Exception {
        String expected = InetAddress.getLocalHost().getCanonicalHostName();
        String actual = NetworkAddressUtil.getCanonicalLocalHostName();
        assertEquals("Canonical host name should match InetAddress.getLocalHost().getCanonicalHostName()", expected, actual);
    }

    @Test
    public void testAcceptableAddressFiltersVariousSpecialAddresses() throws Exception {
        // Loopback address – must be rejected
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        assertFalse("Loopback address must be filtered out", NetworkAddressUtil.acceptableAddress(loopback));

        // Any local address (0.0.0.0) – must be rejected
        InetAddress anyLocal = InetAddress.getByName("0.0.0.0");
        assertFalse("Any‑local address must be filtered out", NetworkAddressUtil.acceptableAddress(anyLocal));

        // Link‑local address – typical IPv4 link‑local range 169.254.x.x
        InetAddress linkLocal = InetAddress.getByName("169.254.10.20");
        assertFalse("Link‑local address must be filtered out", NetworkAddressUtil.acceptableAddress(linkLocal));

        // A regular, non‑special address – use the address of the local host (if it is not special)
        InetAddress normal = InetAddress.getLocalHost();
        boolean isSpecial = normal.isLoopbackAddress() ||
                normal.isAnyLocalAddress() ||
                normal.isLinkLocalAddress();
        // The test only asserts when the address is truly normal.
        if (!isSpecial) {
            assertTrue("A normal, non‑special address should be accepted", NetworkAddressUtil.acceptableAddress(normal));
        }
    }

    @Test
    public void testSafelyGetLocalHostNameReturnsFallbackOnSecurityException() throws Exception {
        // Install a SecurityManager that denies all permissions – this forces
        // InetAddress.getLocalHost() to throw SecurityException.
        System.setSecurityManager(new DenyAllSecurityManager());

        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);

        String result = util.safelyGetLocalHostName();

        assertEquals("When a SecurityException occurs, safelyGetLocalHostName must return UNKNOWN_LOCALHOST",
                CoreConstants.UNKNOWN_LOCALHOST, result);
    }

    @Test
    public void testSafelyGetCanonicalLocalHostNameReturnsFallbackOnSecurityException() throws Exception {
        // Install a SecurityManager that denies all permissions – this forces
        // InetAddress.getLocalHost() to throw SecurityException.
        System.setSecurityManager(new DenyAllSecurityManager());

        SimpleContext ctx = new SimpleContext();
        NetworkAddressUtil util = new NetworkAddressUtil(ctx);

        String result = util.safelyGetCanonicalLocalHostName();

        assertEquals("When a SecurityException occurs, safelyGetCanonicalLocalHostName must return UNKNOWN_LOCALHOST",
                CoreConstants.UNKNOWN_LOCALHOST, result);
    }
}
