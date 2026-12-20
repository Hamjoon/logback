package ch.qos.logback.core;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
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
import static org.hamcrest.Matchers.*;

public class ContextBaseTest {

    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
    }

    @After
    public void tearDown() {
        // ensure executor services are shut down between tests
        context.stop();
    }

    /*** -------------- Basic getters / setters -------------- ***/

    @Test
    public void testStatusManagerDefaultAndSet() {
        // default is BasicStatusManager (implementation not visible, just non‑null)
        assertNotNull(context.getStatusManager());

        // set a custom StatusManager
        StatusManager custom = new StatusManager() {
            private final List<Status> list = new ArrayList<>();
            public void add(Status status) { list.add(status); }
            public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
            public int getCount() { return list.size(); }
            public boolean add(StatusListener listener) { return false; }
            public void remove(StatusListener listener) {}
            public void clear() { list.clear(); }
            public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        };
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        context.setStatusManager(null);
    }

    @Test
    public void testPropertyMapCopyIsolation() {
        context.putProperty("key1", "value1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("value1", copy.get("key1"));

        // modify the copy must not affect the original map
        copy.put("key1", "changed");
        assertEquals("value1", context.getProperty("key1"));
    }

    @Test
    public void testPutAndGetPropertyIncludingHostname() {
        // ordinary property
        context.putProperty("myKey", "myVal");
        assertEquals("myVal", context.getProperty("myKey"));

        // hostname handling – first call triggers lazy resolution
        String fakeHost = "my-host";
        // inject fake hostname via putProperty (the method treats HOSTNAME_KEY specially)
        context.putProperty(CoreConstants.HOSTNAME_KEY, fakeHost);
        assertEquals(fakeHost, context.getProperty(CoreConstants.HOSTNAME_KEY));

        // second call must return the same value without recomputation
        assertEquals(fakeHost, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testGetPropertyContextNameKey() {
        context.setName("myContext");
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
    }

    @Test
    public void testInitCollisionMapsCreatesObjects() {
        // The constructor already called initCollisionMaps()
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertTrue(faMap instanceof Map);
        assertTrue(rfaMap instanceof Map);
    }

    @Test
    public void testObjectMapOperations() {
        String key = "objKey";
        Object value = new Object();
        context.putObject(key, value);
        assertSame(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key));
    }

    @Test
    public void testSetNameIdempotentAndDefaultRules() {
        // first set
        context.setName("first");
        assertEquals("first", context.getName());

        // idempotent set with same name
        context.setName("first");
        assertEquals("first", context.getName());

        // attempt to change name when already set should throw
        try {
            context.setName("second");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }

        // new Context with default name can be renamed
        ContextBase newCtx = new ContextBase();
        newCtx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        newCtx.setName("newName");
        assertEquals("newName", newCtx.getName());
    }

    @Test
    public void testLifecycleStartStop() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());

        context.stop();
        assertFalse(context.isStarted());
    }

    @Test
    public void testBirthTimeIsReasonable() {
        long now = System.currentTimeMillis();
        long birth = context.getBirthTime();
        assertTrue(birth <= now);
        assertTrue(birth > now - 10_000); // within last 10 seconds
    }

    @Test
    public void testConfigurationLockIsSameInstance() {
        Object lock1 = context.getConfigurationLock();
        Object lock2 = context.getConfigurationLock();
        assertSame(lock1, lock2);
        assertTrue(lock1 instanceof LogbackLock);
    }

    /*** -------------- Executor services -------------- ***/

    @Test
    public void testExecutorServiceLazyCreationAndShutdown() throws Exception {
        // initially null (via reflection)
        ExecutorService exec1 = context.getExecutorService();
        assertNotNull(exec1);
        assertTrue(exec1 instanceof ThreadPoolExecutor);

        // second call returns same instance
        ExecutorService exec2 = context.getExecutorService();
        assertSame(exec1, exec2);

        // stop should shutdown and nullify the field
        context.stop();
        // reflectively access the private field to ensure it was cleared
        java.lang.reflect.Field f = ContextBase.class.getDeclaredField("threadPoolExecutor");
        f.setAccessible(true);
        assertNull(f.get(context));

        // after stop a new executor can be created again
        ExecutorService exec3 = context.getExecutorService();
        assertNotSame(exec1, exec3);
        assertFalse(exec3.isShutdown());
    }

    @Test
    public void testAlternateExecutorServiceLazyCreation() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        assertNotNull(alt1);
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorServiceLazyCreationAndShutdown() throws Exception {
        ScheduledExecutorService sch1 = context.getScheduledExecutorService();
        assertNotNull(sch1);
        ScheduledExecutorService sch2 = context.getScheduledExecutorService();
        assertSame(sch1, sch2);

        context.stop();

        java.lang.reflect.Field f = ContextBase.class.getDeclaredField("scheduledExecutorService");
        f.setAccessible(true);
        assertNull(f.get(context));
    }

    /*** -------------- Scheduled futures handling -------------- ***/

    @Test
    public void testAddAndRetrieveScheduledFutures() {
        ScheduledFuture<?> dummy = new ScheduledThreadPoolExecutor(1).schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(dummy);
        List<ScheduledFuture<?>> list = context.getCopyOfScheduledFutures();
        assertThat(list, hasSize(1));
        assertSame(dummy, list.get(0));
    }

    /*** -------------- SequenceNumberGenerator -------------- ***/

    private static class SimpleSeqGen extends ch.qos.logback.core.spi.ContextAwareBase implements SequenceNumberGenerator {
        private long counter = 0;
        public SimpleSeqGen(Context ctx) { setContext(ctx); }
        @Override public long nextSequenceNumber() { return ++counter; }
    }

    @Test
    public void testSequenceNumberGeneratorSetAndGet() {
        SimpleSeqGen gen = new SimpleSeqGen(context);
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
        assertEquals(2L, context.getSequenceNumberGenerator().nextSequenceNumber());
    }

    /*** -------------- Configuration event listeners -------------- ***/

    private static class RecordingListener implements ConfigurationEventListener {
        final List<ConfigurationEvent> received = new ArrayList<>();
        @Override public void listen(ConfigurationEvent configurationEvent) {
            received.add(configurationEvent);
        }
    }

    @Test
    public void testAddAndFireConfigurationEvent() {
        RecordingListener listener = new RecordingListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent("data");
        context.fireConfigurationEvent(ev);

        assertThat(listener.received, hasSize(1));
        assertSame(ev, listener.received.get(0));
    }

    /*** -------------- Reset behavior -------------- ***/

    @Test
    public void testResetClearsMapsAndRemovesShutdownHook() throws Exception {
        // put some data
        context.putProperty("p", "v");
        context.putObject("obj", new Object());

        // install a fake shutdown hook
        Thread fakeHook = new Thread(() -> {});
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, fakeHook);
        // ensure it is there
        assertSame(fakeHook, context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // capture the InfoStatus messages added during removal
        StatusManager sm = context.getStatusManager();
        // BasicStatusManager stores statuses; we can inspect count after reset
        int before = sm.getCount();

        // invoke reset
        context.reset();

        // maps cleared
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertNull(context.getObject("obj"));

        // shutdown hook removed
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // LifeCycleManager reset was called – we can verify by checking that a new manager instance is created
        java.lang.reflect.Field lcField = ContextBase.class.getDeclaredField("lifeCycleManager");
        lcField.setAccessible(true);
        Object managerAfterReset = lcField.get(context);
        assertNotNull(managerAfterReset);
        // The manager should be a fresh instance (different from any previous one)
        // (we cannot directly compare previous instance because it was lazy; we just ensure non‑null)

        // at least two new InfoStatus entries should have been added (removing hook and result)
        assertThat(sm.getCount(), greaterThan(before));
    }

    /*** -------------- toString -------------- ***/

    @Test
    public void testToStringReturnsName() {
        context.setName("myCtx");
        assertEquals("myCtx", context.toString());
    }
}
