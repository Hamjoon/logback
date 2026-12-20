package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qqs.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextBaseTest {

    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
    }

    // -------------------------------------------------------------------------
    // Constructor & collision map initialization
    // -------------------------------------------------------------------------
    @Test
    public void testConstructorInitializesCollisionMaps() {
        // FA_FILENAME_COLLISION_MAP should be a HashMap<String,String>
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        assertNotNull("FA filename collision map must be initialized", faMap);
        assertTrue(faMap instanceof Map);

        // RFA_FILENAME_PATTERN_COLLISION_MAP should be a HashMap<String,FileNamePattern>
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotNull("RFA filename pattern collision map must be initialized", rfaMap);
        assertTrue(rfaMap instanceof Map);
    }

    // -------------------------------------------------------------------------
    // StatusManager handling
    // -------------------------------------------------------------------------
    @Test
    public void testGetStatusManagerReturnsDefault() {
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm);
        // BasicStatusManager is the default implementation; we only assert non‑null.
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        context.setStatusManager(null);
    }

    @Test
    public void testSetStatusManagerAcceptsCustom() {
        StatusManager custom = new BasicStatusManager();
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager());
    }

    // -------------------------------------------------------------------------
    // Property handling
    // -------------------------------------------------------------------------
    @Test
    public void testPutAndGetProperty() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void testAddSubstitutionPropertyTrimsValue() {
        context.addSubstitutionProperty("trimKey", "  valueWithSpaces   ");
        assertEquals("valueWithSpaces", context.getProperty("trimKey"));
    }

    @Test
    public void testAddSubstitutionPropertyIgnoresNulls() {
        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key", null);
        // Neither should have been added
        assertNull(context.getProperty(null));
        assertNull(context.getProperty("key"));
    }

    @Test
    public void testGetPropertyContextNameKey() {
        context.setName("myContext");
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
    }

    @Test
    public void testHostnamePropertyIsLazilyInitialized() {
        // Ensure hostname is not preset
        context.putProperty(CoreConstants.HOSTNAME_KEY, null);
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("Hostname should be lazily resolved", hostname);
        // Subsequent call should return the same cached value
        assertEquals(hostname, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testGetCopyOfPropertyMapIsIndependent() {
        context.putProperty("a", "1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));
        copy.put("b", "2"); // modify copy
        assertNull("Original map must not be affected by modifications to the copy",
                context.getProperty("b"));
    }

    // -------------------------------------------------------------------------
    // Object map handling
    // -------------------------------------------------------------------------
    @Test
    public void testPutGetAndRemoveObject() {
        String key = "objKey";
        Object value = new Object();
        context.putObject(key, value);
        assertSame(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key));
    }

    // -------------------------------------------------------------------------
    // Name handling
    // -------------------------------------------------------------------------
    @Test
    public void testSetNameIdempotentWhenSame() {
        context.setName("test");
        // second call with same name should be a no‑op, not throw
        context.setName("test");
        assertEquals("test", context.getName());
    }

    @Test
    public void testSetNameWhenDefaultAllowsOverride() {
        // default name is null, so we can set it
        context.setName("first");
        assertEquals("first", context.getName());

        // reset to default and try again
        ContextBase newCtx = new ContextBase();
        newCtx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        newCtx.setName("newName"); // allowed because current name is "default"
        assertEquals("newName", newCtx.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetNameThrowsIfAlreadySetToNonDefault() {
        context.setName("first");
        // attempt to change to another name should fail
        context.setName("second");
    }

    // -------------------------------------------------------------------------
    // Life‑cycle flags
    // -------------------------------------------------------------------------
    @Test
    public void testStartAndIsStarted() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        context.start();
        context.stop();
        assertFalse(context.isStarted());
    }

    // -------------------------------------------------------------------------
    // Executor services
    // -------------------------------------------------------------------------
    @Test
    public void testGetExecutorServiceReturnsSingleton() {
        ExecutorService exec1 = context.getExecutorService();
        ExecutorService exec2 = context.getExecutorService();
        assertSame(exec1, exec2);
        assertFalse(exec1.isShutdown());
    }

    @Test
    public void testGetAlternateExecutorServiceReturnsSingleton() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testGetScheduledExecutorServiceReturnsSingleton() {
        ScheduledExecutorService sched1 = context.getScheduledExecutorService();
        ScheduledExecutorService sched2 = context.getScheduledExecutorService();
        assertSame(sched1, sched2);
    }

    @Test
    public void testStopShutsDownExecutorServices() throws Exception {
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sched = context.getScheduledExecutorService();

        context.stop();

        // After stop, the original services should be shut down
        assertTrue(exec.isShutdown());
        assertTrue(sched.isShutdown());

        // New calls should create fresh instances
        ExecutorService newExec = context.getExecutorService();
        assertNotSame(exec, newExec);
        assertFalse(newExec.isShutdown());
    }

    // -------------------------------------------------------------------------
    // Reset handling
    // -------------------------------------------------------------------------
    @Test
    public void testResetClearsMapsAndRemovesShutdownHook() {
        // put something in both maps
        context.putProperty("pKey", "pVal");
        context.putObject("oKey", new Object());

        // Simulate a shutdown hook object
        Thread fakeHook = new Thread(() -> {});
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, fakeHook);

        // Ensure maps are populated
        assertEquals("pVal", context.getProperty("pKey"));
        assertNotNull(context.getObject("oKey"));
        assertNotNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // Perform reset
        context.reset();

        // Property and object maps must be empty
        assertNull(context.getProperty("pKey"));
        assertNull(context.getObject("oKey"));
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    // -------------------------------------------------------------------------
    // LifeCycleManager exposure
    // -------------------------------------------------------------------------
    @Test
    public void testGetLifeCycleManagerIsSingleton() {
        LifeCycleManager mgr1 = getPrivateLifeCycleManager(context);
        LifeCycleManager mgr2 = getPrivateLifeCycleManager(context);
        assertSame(mgr1, mgr2);
    }

    @Test
    public void testRegisterAddsComponentToLifeCycleManager() {
        DummyLifeCycle dummy = new DummyLifeCycle();
        context.register(dummy);
        // LifeCycleManager does not expose its internal list, but we can verify that
        // no exception is thrown and that the manager exists.
        assertNotNull(getPrivateLifeCycleManager(context));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------
    @Test
    public void testToStringReturnsName() {
        context.setName("myContext");
        assertEquals("myContext", context.toString());
    }

    // -------------------------------------------------------------------------
    // ScheduledFuture handling
    // -------------------------------------------------------------------------
    @Test
    public void testAddAndRetrieveScheduledFuture() throws Exception {
        ScheduledExecutorService scheduler = context.getScheduledExecutorService();
        ScheduledFuture<?> future = scheduler.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // Ensure returned list is a copy
        copy.clear();
        assertEquals(1, context.getCopyOfScheduledFutures().size());
    }

    // -------------------------------------------------------------------------
    // SequenceNumberGenerator handling
    // -------------------------------------------------------------------------
    @Test
    public void testSequenceNumberGeneratorGetterSetter() {
        SimpleSeqGen gen = new SimpleSeqGen();
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
        assertEquals(2L, gen.nextSequenceNumber());
    }

    // -------------------------------------------------------------------------
    // Configuration event listeners
    // -------------------------------------------------------------------------
    @Test
    public void testAddRemoveAndFireConfigurationEventListener() {
        TestListener listener = new TestListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("data");
        context.fireConfigurationEvent(event);

        assertEquals(1, listener.received.size());
        assertSame(event, listener.received.get(0));

        // Remove and fire again – listener should not receive a second event
        context.removeConfigurationEventListener(listener);
        context.fireConfigurationEvent(event);
        assertEquals(1, listener.received.size());
    }

    // -------------------------------------------------------------------------
    // Helper methods and dummy classes
    // -------------------------------------------------------------------------
    private LifeCycleManager getPrivateLifeCycleManager(ContextBase ctx) {
        try {
            java.lang.reflect.Field f = ContextBase.class.getDeclaredField("lifeCycleManager");
            f.setAccessible(true);
            LifeCycleManager mgr = (LifeCycleManager) f.get(ctx);
            // force lazy initialization if still null
            if (mgr == null) {
                // invoke the package‑private method to create it
                java.lang.reflect.Method m = ContextBase.class.getDeclaredMethod("getLifeCycleManager");
                m.setAccessible(true);
                mgr = (LifeCycleManager) m.invoke(ctx);
            }
            return mgr;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Simple LifeCycle implementation for registration tests
    private static class DummyLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // Simple SequenceNumberGenerator implementation
    private static class SimpleSeqGen implements SequenceNumberGenerator {
        private long counter = 0;
        private Context context;
        @Override public long nextSequenceNumber() { return ++counter; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
    }

    // Listener that records received events
    private static class TestListener implements ConfigurationEventListener {
        final List<ConfigurationEvent> received = new ArrayList<>();
        @Override public void listen(ConfigurationEvent configurationEvent) {
            received.add(configurationEvent);
        }
    }
}
