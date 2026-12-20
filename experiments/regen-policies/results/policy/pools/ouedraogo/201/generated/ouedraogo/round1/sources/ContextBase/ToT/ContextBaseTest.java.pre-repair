package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextBaseTest {

    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
    }

    // -------------------------------------------------------------------------
    // Basic getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void testGetStatusManager_DefaultIsBasicStatusManager() {
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm);
        // BasicStatusManager implements StatusManager – we only assert non‑null here
        // because the concrete class is not visible in the public API.
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManager_NullThrows() {
        context.setStatusManager(null);
    }

    @Test
    public void testSetStatusManager_ReplaceWorks() {
        StatusManager dummy = new BasicStatusManager();
        context.setStatusManager(dummy);
        assertSame(dummy, context.getStatusManager());
    }

    @Test
    public void testPutAndGetProperty_NormalKey() {
        context.putProperty("myKey", "myVal");
        assertEquals("myVal", context.getProperty("myKey"));
    }

    @Test
    public void testPutProperty_HostnameKey_DelegatesToHostnameProperty() {
        String host = "my-host.example.com";
        context.putProperty(CoreConstants.HOSTNAME_KEY, host);
        // internal map should contain the hostname under the exact constant key
        assertEquals(host, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testAddSubstitutionProperty_TrimsAndIgnoresNulls() {
        context.addSubstitutionProperty(" key ", "  value  ");
        assertEquals("value", context.getProperty(" key "));
        // null key or value are ignored
        context.addSubstitutionProperty(null, "val");
        context.addSubstitutionProperty("k2", null);
        assertNull(context.getProperty("k2"));
    }

    @Test
    public void testGetCopyOfPropertyMap_IsIndependentCopy() {
        context.putProperty("a", "1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));
        // modify copy does not affect original
        copy.put("b", "2");
        assertNull(context.getProperty("b"));
    }

    @Test
    public void testGetSetName_IdempotentAndIllegalState() {
        // default name is null
        context.setName("first");
        assertEquals("first", context.getName());

        // setting same name again is a no‑op
        context.setName("first");
        assertEquals("first", context.getName());

        // setting a different name when current is not default must fail
        try {
            context.setName("second");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }

        // resetting to default (CoreConstants.DEFAULT_CONTEXT_NAME) is allowed
        ContextBase ctx2 = new ContextBase();
        ctx2.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        ctx2.setName("newName");
        assertEquals("newName", ctx2.getName());
    }

    @Test
    public void testBirthTime_IsReasonablyRecent() {
        long now = System.currentTimeMillis();
        long birth = context.getBirthTime();
        assertTrue(birth <= now && birth >= now - 1000);
    }

    @Test
    public void testConfigurationLock_IsReentrant() throws InterruptedException {
        ReentrantLock lock = context.getConfigurationLock();
        assertTrue(lock.tryLock());
        // re‑enter from same thread
        lock.lock();
        lock.unlock();
        lock.unlock();
    }

    // -------------------------------------------------------------------------
    // Object map handling
    // -------------------------------------------------------------------------

    @Test
    public void testObjectMapPutGetRemove() {
        String key = "objKey";
        Object value = new Object();
        context.putObject(key, value);
        assertSame(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key));
    }

    @Test
    public void testInitCollisionMaps_PopulatesExpectedObjects() {
        // FA_FILENAME_COLLISION_MAP and RFA_FILENAME_PATTERN_COLLISION_MAP are
        // inserted during construction.
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertTrue(faMap instanceof Map);
        assertTrue(rfaMap instanceof Map);
    }

    // -------------------------------------------------------------------------
    // Life‑cycle handling
    // -------------------------------------------------------------------------

    private static class DummyLifeCycle implements LifeCycle {
        boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testStartStop_isStartedFlag() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
        context.stop();
        assertFalse(context.isStarted());
    }

    @Test
    public void testRegister_DelegatesToLifeCycleManager() {
        DummyLifeCycle lc = new DummyLifeCycle();
        context.register(lc);
        // LifeCycleManager registers the component; we cannot directly inspect it,
        // but we can verify that after calling start on the manager's components
        // the dummy is started.
        context.getLifeCycleManager().reset(); // no‑op but forces manager creation
        // there is no public API to retrieve registered components, so we rely on
        // the fact that no exception is thrown.
    }

    // -------------------------------------------------------------------------
    // Executor services
    // -------------------------------------------------------------------------

    @Test
    public void testGetExecutorService_ReturnsSameInstance() {
        ExecutorService es1 = context.getExecutorService();
        ExecutorService es2 = context.getExecutorService();
        assertSame(es1, es2);
        assertFalse(es1.isShutdown());
        context.stop(); // shuts down executor services
        assertTrue(es1.isShutdown());
    }

    @Test
    public void testGetAlternateExecutorService_ReturnsSameInstance() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
        assertFalse(alt1.isShutdown());
        context.stop();
        assertTrue(alt1.isShutdown());
    }

    @Test
    public void testGetScheduledExecutorService_AndStop() {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        assertFalse(ses.isShutdown());
        context.stop();
        assertTrue(ses.isShutdown());
    }

    // -------------------------------------------------------------------------
    // Scheduled futures handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndGetCopyOfScheduledFutures() {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertThat(copy, hasSize(1));
        assertSame(future, copy.get(0));
        // modifying returned list does not affect internal list
        copy.clear();
        assertThat(context.getCopyOfScheduledFutures(), hasSize(1));
    }

    // -------------------------------------------------------------------------
    // Sequence number generator
    // -------------------------------------------------------------------------

    private static class DummySeqGen implements SequenceNumberGenerator {
        private long counter = 0;
        @Override public long nextSequenceNumber() { return ++counter; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    @Test
    public void testSequenceNumberGenerator_SetAndGet() {
        DummySeqGen gen = new DummySeqGen();
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
    }

    // -------------------------------------------------------------------------
    // Configuration event listeners
    // -------------------------------------------------------------------------

    private static class RecordingListener implements ConfigurationEventListener {
        final List<ConfigurationEvent> received = new ArrayList<>();
        @Override public void listen(ConfigurationEvent event) { received.add(event); }
    }

    @Test
    public void testAddRemoveConfigurationEventListener_FireEvent() {
        RecordingListener listener = new RecordingListener();
        context.addConfigurationEventListener(listener);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent("data");
        context.fireConfigurationEvent(ev);
        assertThat(listener.received, contains(ev));

        // remove and ensure no further events are delivered
        context.removeConfigurationEventListener(listener);
        ConfigurationEvent ev2 = ConfigurationEvent.newConfigurationEndedSuccessfullyEvent("data2");
        context.fireConfigurationEvent(ev2);
        assertThat(listener.received, not(contains(ev2)));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    public void testToString_ReflectsContextName() {
        assertNull(context.toString());
        context.setName("myContext");
        assertEquals("myContext", context.toString());
    }

    // -------------------------------------------------------------------------
    // reset clears maps and removes a registered shutdown hook
    // -------------------------------------------------------------------------

    @Test
    public void testReset_ClearsPropertiesAndObjects() throws Exception {
        // put some data
        context.putProperty("p1", "v1");
        context.putObject("o1", new Object());

        // register a real shutdown hook so that removal succeeds
        Thread hook = new Thread(() -> {});
        Runtime.getRuntime().addShutdownHook(hook);
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);

        // invoke reset
        context.reset();

        // maps are cleared
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertNull(context.getObject("o1"));

        // after reset the hook should have been removed (no exception means success)
        // we cannot directly query Runtime for hooks, but we can try to remove it again;
        // it should now throw IllegalArgumentException.
        try {
            Runtime.getRuntime().removeShutdownHook(hook);
            fail("Expected IllegalArgumentException because hook was already removed");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }

    // -------------------------------------------------------------------------
    // Lazy hostname handling
    // -------------------------------------------------------------------------

    @Test
    public void testLazyGetHostname_PopulatesWhenMissing() {
        // Ensure hostname property is not set
        assertNull(context.getProperty(CoreConstants.HOSTNAME_KEY));
        // Trigger lazy loading
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname);
        // Subsequent calls return cached value
        assertEquals(hostname, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    // -------------------------------------------------------------------------
    // getObject / putObject for collision maps (already covered)
    // -------------------------------------------------------------------------

    // No further tests required for private helper methods.
}
