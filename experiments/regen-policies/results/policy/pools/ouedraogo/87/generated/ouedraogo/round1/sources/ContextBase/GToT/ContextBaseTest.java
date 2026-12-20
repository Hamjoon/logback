package ch.qos.logback.core;
import ch.qos.logback.core.BasicStatusManager;


import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextBaseTest {

    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
    }

    @After
    public void tearDown() {
        // Ensure any executor services are shut down after each test
        context.stop();
    }

    /** --------------------------------------------------------------------
     *  1. Constructor & basic getters
     *  ----------------------------------------------------------------- */
    @Test
    public void testConstructorInitializesCollisionMaps() {
        // FA_FILENAME_COLLISION_MAP and RFA_FILENAME_PATTERN_COLLISION_MAP are inserted in initCollisionMaps()
        assertNotNull(context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP));
        assertNotNull(context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP));
        assertTrue(context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP) instanceof Map);
        assertTrue(context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP) instanceof Map);
    }

    @Test
    public void testGetStatusManager_DefaultIsBasicStatusManager() {
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm);
        assertTrue(sm instanceof BasicStatusManager);
    }

    @Test
    public void testSetStatusManager_NullThrows() {
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting null StatusManager");
        } catch (IllegalArgumentException e) {
            assertEquals("null StatusManager not allowed", e.getMessage());
        }
    }

    @Test
    public void testSetStatusManager_ValidReplaces() {
        StatusManager dummy = new BasicStatusManager();
        context.setStatusManager(dummy);
        assertSame(dummy, context.getStatusManager());
    }

    /** --------------------------------------------------------------------
     *  2. Property handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testPutAndGetProperty_NormalKey() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void testAddSubstitutionProperty_TrimSpaces() {
        context.addSubstitutionProperty("trimKey", "   spaced   ");
        assertEquals("spaced", context.getProperty("trimKey"));
    }

    @Test
    public void testAddSubstitutionProperty_NullKeyOrValueIgnored() {
        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key", null);
        // neither should be added
        assertNull(context.getProperty(null));
        assertNull(context.getProperty("key"));
    }

    @Test
    public void testGetProperty_ContextNameKey() {
        context.setName("myContext");
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
    }

    @Test
    public void testGetProperty_HostnameKey_LazyInitialisation() {
        // Ensure hostname is not set initially
        assertNull(context.getObject(CoreConstants.HOSTNAME_KEY));

        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname);
        // After lazy init the hostname should be cached
        assertEquals(hostname, context.getObject(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testPutProperty_HostnameKeyUsesSpecialLogic() {
        String customHost = "myHost123";
        context.putProperty(CoreConstants.HOSTNAME_KEY, customHost);
        assertEquals(customHost, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testGetCopyOfPropertyMap_IsDefensiveCopy() {
        context.putProperty("k1", "v1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("v1", copy.get("k1"));
        // modify copy should not affect original
        copy.put("k2", "v2");
        assertNull(context.getProperty("k2"));
    }

    /** --------------------------------------------------------------------
     *  3. Object map handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testPutGetRemoveObject() {
        String key = "objKey";
        Object value = new Object();
        context.putObject(key, value);
        assertSame(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key));
    }

    /** --------------------------------------------------------------------
     *  4. Context name handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetName_IdempotentWhenSameName() {
        context.setName("alpha");
        context.setName("alpha"); // should not throw
        assertEquals("alpha", context.getName());
    }

    @Test
    public void testSetName_AllowedWhenDefaultOrNull() {
        // default name is null at start
        context.setName("first");
        assertEquals("first", context.getName());

        // reset to default (null) via reflection for test purpose
        try {
            java.lang.reflect.Field f = ContextBase.class.getDeclaredField("name");
            f.setAccessible(true);
            f.set(context, CoreConstants.DEFAULT_CONTEXT_NAME);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        context.setName("second");
        assertEquals("second", context.getName());
    }

    @Test
    public void testSetName_IllegalStateWhenAlreadyNamedDifferently() {
        context.setName("original");
        try {
            context.setName("newOne");
            fail("Expected IllegalStateException when renaming a non-default context");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already given a name", e.getMessage());
        }
    }

    /** --------------------------------------------------------------------
     *  5. Life‑cycle (start / stop / isStarted)
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartSetsStartedFlag() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
    }

    @Test
    public void testStopResetsStartedFlagAndShutsDownExecutors() throws Exception {
        // Obtain executors so they are created
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sched = context.getScheduledExecutorService();
        ExecutorService alt = context.getAlternateExecutorService();

        context.start();
        assertTrue(context.isStarted());

        context.stop();
        assertFalse(context.isStarted());

        // After stop the executors should be shut down
        assertTrue(exec.isShutdown());
        assertTrue(sched.isShutdown());
        assertTrue(alt.isShutdown());

        // New calls should create fresh instances
        ExecutorService exec2 = context.getExecutorService();
        assertNotSame(exec, exec2);
        assertFalse(exec2.isShutdown());
    }

    /** --------------------------------------------------------------------
     *  6. Reset
     *  ----------------------------------------------------------------- */
    @Test
    public void testResetClearsPropertiesAndObjects() {
        context.putProperty("p", "v");
        context.putObject("o", new Object());

        // ensure they are present
        assertEquals("v", context.getProperty("p"));
        assertNotNull(context.getObject("o"));

        context.reset();

        assertNull(context.getProperty("p"));
        assertNull(context.getObject("o"));
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  7. Birth time & configuration lock
     *  ----------------------------------------------------------------- */
    @Test
    public void testBirthTimeIsReasonable() {
        long before = System.currentTimeMillis() - 1000;
        long birth = context.getBirthTime();
        long after = System.currentTimeMillis() + 1000;
        assertTrue(birth >= before && birth <= after);
    }

    @Test
    public void testGetConfigurationLockReturnsSameInstance() {
        ReentrantLock lock1 = context.getConfigurationLock();
        ReentrantLock lock2 = context.getConfigurationLock();
        assertSame(lock1, lock2);
    }

    /** --------------------------------------------------------------------
     *  8. Executor services (lazy creation & reuse)
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetExecutorService_LazyAndSingleton() {
        ExecutorService exec1 = context.getExecutorService();
        assertNotNull(exec1);
        ExecutorService exec2 = context.getExecutorService();
        assertSame(exec1, exec2);
    }

    @Test
    public void testGetAlternateExecutorService_LazyAndSingleton() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        assertNotNull(alt1);
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testGetScheduledExecutorService_LazyAndSingleton() {
        ScheduledExecutorService s1 = context.getScheduledExecutorService();
        assertNotNull(s1);
        ScheduledExecutorService s2 = context.getScheduledExecutorService();
        assertSame(s1, s2);
    }

    /** --------------------------------------------------------------------
     *  9. Scheduled futures handling
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddScheduledFutureAndCopy() throws Exception {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // Deprecated method should delegate to the copy method
        List<ScheduledFuture<?>> deprecated = context.getScheduledFutures();
        assertEquals(copy, deprecated);
    }

    /** --------------------------------------------------------------------
     * 10. Sequence number generator
     * ----------------------------------------------------------------- */
    private static class SimpleSeqGen implements SequenceNumberGenerator {
        private long counter = 0;
        @Override public long nextSequenceNumber() { return ++counter; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    @Test
    public void testSetAndGetSequenceNumberGenerator() {
        SimpleSeqGen gen = new SimpleSeqGen();
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
    }

    /** --------------------------------------------------------------------
     * 11. Configuration event listeners
     * ----------------------------------------------------------------- */
    private static class RecordingListener implements ConfigurationEventListener {
        final List<ConfigurationEvent> received = new ArrayList<>();
        @Override public void listen(ConfigurationEvent configurationEvent) {
            received.add(configurationEvent);
        }
    }

    @Test
    public void testAddRemoveAndFireConfigurationEvent() {
        RecordingListener listener = new RecordingListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent("data");
        context.fireConfigurationEvent(ev);

        assertEquals(1, listener.received.size());
        assertSame(ev, listener.received.get(0));

        context.removeConfigurationEventListener(listener);
        listener.received.clear();

        context.fireConfigurationEvent(ev);
        assertTrue(listener.received.isEmpty());
    }

    /** --------------------------------------------------------------------
     * 12. toString returns context name
     * ----------------------------------------------------------------- */
    @Test
    public void testToStringReflectsName() throws Exception {
        assertNull(context.toString()); // name not set yet
        context.setName("myCtx");
        assertEquals("myCtx", context.toString());
    }

    /** --------------------------------------------------------------------
     * 13. Register LifeCycle component
     * ----------------------------------------------------------------- */
    private static class DummyLifeCycle implements LifeCycle {
        boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testRegisterAddsComponentToLifeCycleManager() {
        DummyLifeCycle lc = new DummyLifeCycle();
        context.register(lc);
        // No public API to inspect the manager; the test simply ensures no exception.
        // As a sanity check, we can start the whole context and verify the component gets started.
        context.start();
        assertTrue(lc.isStarted());
        context.stop();
        assertFalse(lc.isStarted());
    }
}
