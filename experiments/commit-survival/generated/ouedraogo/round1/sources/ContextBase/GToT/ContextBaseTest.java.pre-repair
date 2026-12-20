package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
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
        // Ensure that any executor services created during a test are shut down.
        context.stop();
    }

    /** -----------------------------------------------------------------------
     *  1. getStatusManager / setStatusManager
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetAndSetStatusManager() {
        StatusManager defaultMgr = context.getStatusManager();
        assertNotNull(defaultMgr);
        // replace with a new manager
        StatusManager newMgr = new BasicStatusManager();
        context.setStatusManager(newMgr);
        assertSame(newMgr, context.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        context.setStatusManager(null);
    }

    /** -----------------------------------------------------------------------
     *  2. Property handling (put/get) – normal keys
     * ----------------------------------------------------------------------- */
    @Test
    public void testPutAndGetProperty_NormalKey() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void testGetCopyOfPropertyMapIsIndependent() {
        context.putProperty("a", "1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));
        // mutate original map, copy must stay unchanged
        context.putProperty("b", "2");
        assertNull(copy.get("b"));
    }

    /** -----------------------------------------------------------------------
     *  3. Property handling – special keys (CONTEXT_NAME, HOSTNAME)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetProperty_ContextNameKey() throws Exception {
        context.setName("myContext");
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
    }

    @Test
    public void testPutAndGetHostnameProperty() throws Exception {
        // putProperty with HOSTNAME_KEY should delegate to putHostnameProperty
        context.putProperty(CoreConstants.HOSTNAME_KEY, "host123");
        assertEquals("host123", context.getProperty(CoreConstants.HOSTNAME_KEY));

        // second put with same key must not override (putHostnameProperty does nothing)
        context.putProperty(CoreConstants.HOSTNAME_KEY, "newHost");
        assertEquals("host123", context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testLazyHostnameResolution() {
        // Ensure hostname is lazily resolved when not present
        // Clear any existing hostname entry
        context.removeObject(CoreConstants.HOSTNAME_KEY);
        // The property map does not contain the hostname key yet
        assertNull(context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));

        // Trigger lazy resolution
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname);
        // After lazy resolution the hostname should be cached
        assertEquals(hostname, context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));
    }

    /** -----------------------------------------------------------------------
     *  4. Object handling (put/get/remove)
     * ----------------------------------------------------------------------- */
    @Test
    public void testPutGetRemoveObject() {
        String key = "myObj";
        Object value = new Object();
        context.putObject(key, value);
        assertSame(value, context.getObject(key));

        context.removeObject(key);
        assertNull(context.getObject(key));
    }

    /** -----------------------------------------------------------------------
     *  5. Context name handling (setName)
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetName_IdempotentWhenSame() {
        context.setName("first");
        // second call with same name must be ignored, not throw
        context.setName("first");
        assertEquals("first", context.getName());
    }

    @Test
    public void testSetName_AllowedWhenDefault() {
        // default name is "default" (CoreConstants.DEFAULT_CONTEXT_NAME)
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        context.setName("newName");
        assertEquals("newName", context.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetName_IllegalWhenAlreadyNamed() {
        context.setName("first");
        // attempt to change to a different name – should fail
        context.setName("second");
    }

    /** -----------------------------------------------------------------------
     *  6. Lifecycle (start/stop/isStarted)
     * ----------------------------------------------------------------------- */
    @Test
    public void testStartStopLifecycle() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());

        context.stop();
        assertFalse(context.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  7. Executor services – lazy creation and reuse
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetExecutorService_LazyAndSingleton() {
        ExecutorService exec1 = context.getExecutorService();
        assertNotNull(exec1);
        assertTrue(exec1 instanceof ThreadPoolExecutor);

        ExecutorService exec2 = context.getExecutorService();
        assertSame(exec1, exec2);
    }

    @Test
    public void testGetAlternateExecutorService_LazyAndSingleton() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        assertNotNull(alt1);
        assertTrue(alt1 instanceof ThreadPoolExecutor);

        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testGetScheduledExecutorService_LazyAndSingleton() {
        ScheduledExecutorService sch1 = context.getScheduledExecutorService();
        assertNotNull(sch1);
        ScheduledExecutorService sch2 = context.getScheduledExecutorService();
        assertSame(sch1, sch2);
    }

    @Test
    public void testStopShutsDownExecutorServices() throws Exception {
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sch = context.getScheduledExecutorService();
        context.stop(); // triggers shutdown

        // After stop the references should be cleared (null) inside ContextBase,
        // subsequent calls should return brand‑new instances.
        ExecutorService execAfter = context.getExecutorService();
        ScheduledExecutorService schAfter = context.getScheduledExecutorService();

        assertNotSame(exec, execAfter);
        assertNotSame(sch, schAfter);
    }

    /** -----------------------------------------------------------------------
     *  8. Scheduled futures handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testAddAndCopyScheduledFutures() throws Exception {
        ScheduledFuture<?> dummy = Executors.newSingleThreadScheduledExecutor()
                .schedule(() -> {}, 1, TimeUnit.SECONDS);
        try {
            context.addScheduledFuture(dummy);
            List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
            assertEquals(1, copy.size());
            assertSame(dummy, copy.get(0));

            // Ensure the returned list is a copy
            copy.clear();
            assertEquals(1, context.getCopyOfScheduledFutures().size());
        } finally {
            dummy.cancel(true);
        }
    }

    /** -----------------------------------------------------------------------
     *  9. SequenceNumberGenerator getter/setter
     * ----------------------------------------------------------------------- */
    private static class SimpleSeqGen implements SequenceNumberGenerator {
        private long counter = 0;
        @Override public long nextSequenceNumber() { return ++counter; }
        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
    }

    @Test
    public void testSequenceNumberGeneratorSetAndGet() {
        SimpleSeqGen gen = new SimpleSeqGen();
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
    }

    /** -----------------------------------------------------------------------
     * 10. reset – clears maps and removes shutdown hook
     * ----------------------------------------------------------------------- */
    @Test
    public void testResetClearsPropertiesAndObjects() {
        context.putProperty("p1", "v1");
        context.putObject("o1", new Object());

        // add a dummy shutdown hook
        Thread hook = new Thread(() -> {});
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);

        context.reset();

        // property and object maps must be empty
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertNull(context.getObject("o1"));
        // shutdown hook should have been removed
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /** -----------------------------------------------------------------------
     * 11. Configuration event listener registration and firing
     * ----------------------------------------------------------------------- */
    private static class RecordingListener implements ConfigurationEventListener {
        final List<ConfigurationEvent> received = new ArrayList<>();
        @Override public void listen(ConfigurationEvent configurationEvent) {
            received.add(configurationEvent);
        }
    }

    @Test
    public void testAddConfigurationEventListenerAndFireEvent() {
        RecordingListener listener = new RecordingListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent evt = ConfigurationEvent.newConfigurationStartedEvent("data");
        context.fireConfigurationEvent(evt);

        assertEquals(1, listener.received.size());
        assertSame(evt, listener.received.get(0));
    }

    /** -----------------------------------------------------------------------
     * 12. Miscellaneous getters
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetBirthTimeIsReasonable() {
        long now = System.currentTimeMillis();
        long birth = context.getBirthTime();
        assertTrue(birth <= now && birth > now - 1000); // within the last second
    }

    @Test
    public void testGetConfigurationLockIsSameInstance() {
        Object lock1 = context.getConfigurationLock();
        Object lock2 = context.getConfigurationLock();
        assertSame(lock1, lock2);
    }

    @Test
    public void testToStringReflectsName() {
        context.setName("myContext");
        assertEquals("myContext", context.toString());
    }

    /** -----------------------------------------------------------------------
     * 13. register – ensure LifeCycle component can be registered without error
     * ----------------------------------------------------------------------- */
    private static class DummyLifeCycle implements LifeCycle {
        boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testRegisterLifeCycleComponent() {
        DummyLifeCycle dummy = new DummyLifeCycle();
        context.register(dummy);
        // No direct observable effect; the test simply verifies that no exception is thrown.
        assertFalse(dummy.isStarted());
    }
}
