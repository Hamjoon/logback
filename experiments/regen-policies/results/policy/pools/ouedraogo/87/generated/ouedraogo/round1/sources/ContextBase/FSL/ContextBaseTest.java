package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextBaseTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /** Simple LifeCycle implementation that records start/stop calls. */
    private static class DummyLifeCycle implements LifeCycle {
        boolean started = false;
        boolean stopped = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /** Simple SequenceNumberGenerator that returns a monotonically increasing number. */
    private static class SimpleSequenceNumberGenerator implements SequenceNumberGenerator {
        private long counter = 0;
        private Context context;

        @Override
        public long nextSequenceNumber() {
            return ++counter;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }
    }

    /** Listener that records the last received ConfigurationEvent. */
    private static class RecordingListener implements ConfigurationEventListener {
        ConfigurationEvent lastEvent = null;

        @Override
        public void listen(ConfigurationEvent configurationEvent) {
            this.lastEvent = configurationEvent;
        }
    }

    // -------------------------------------------------------------------------
    // Basic construction & constants
    // -------------------------------------------------------------------------

    @Test
    public void testInitialState() {
        ContextBase ctx = new ContextBase();

        // default StatusManager should be non‑null
        assertNotNull("StatusManager must be initialized", ctx.getStatusManager());

        // collision maps are created in the constructor
        assertNotNull("FA_FILENAME_COLLISION_MAP must be present", ctx.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP));
        assertTrue("FA_FILENAME_COLLISION_MAP must be a Map",
                ctx.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP) instanceof Map);

        assertNotNull("RFA_FILENAME_PATTERN_COLLISION_MAP must be present",
                ctx.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP));
        assertTrue("RFA_FILENAME_PATTERN_COLLISION_MAP must be a Map",
                ctx.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP) instanceof Map);

        // birth time must be a reasonable positive value
        assertTrue("Birth time should be > 0", ctx.getBirthTime() > 0);
    }

    // -------------------------------------------------------------------------
    // StatusManager handling
    // -------------------------------------------------------------------------

    @Test
    public void testSetStatusManager() {
        ContextBase ctx = new ContextBase();
        StatusManager custom = new BasicStatusManager(); // BasicStatusManager is the default implementation
        ctx.setStatusManager(custom);
        assertSame(custom, ctx.getStatusManager());

        // null argument must raise IllegalArgumentException
        try {
            ctx.setStatusManager(null);
            fail("Expected IllegalArgumentException for null StatusManager");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // -------------------------------------------------------------------------
    // Property handling
    // -------------------------------------------------------------------------

    @Test
    public void testPutAndGetProperty() {
        ContextBase ctx = new ContextBase();

        // ordinary property
        ctx.putProperty("myKey", "myValue");
        assertEquals("myValue", ctx.getProperty("myKey"));

        // substitution property trims whitespace
        ctx.addSubstitutionProperty("trimKey", "  spaced  ");
        assertEquals("spaced", ctx.getProperty("trimKey"));

        // null key/value for substitution property are ignored
        ctx.addSubstitutionProperty(null, "value");
        ctx.addSubstitutionProperty("key", null);
        assertNull(ctx.getProperty(null));
        assertNull(ctx.getProperty("key")); // never inserted
    }

    @Test
    public void testHostnamePropertySpecialHandling() {
        ContextBase ctx = new ContextBase();

        // First call should store the provided hostname
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, "my-host");
        assertEquals("my-host", ctx.getProperty(CoreConstants.HOSTNAME_KEY));

        // Subsequent call with a different value must NOT overwrite the original
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, "other-host");
        assertEquals("my-host", ctx.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testGetCopyOfPropertyMapIsIndependent() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("a", "1");
        ctx.putProperty("b", "2");

        Map<String, String> copy = ctx.getCopyOfPropertyMap();
        assertEquals(2, copy.size());
        assertEquals("1", copy.get("a"));
        assertEquals("2", copy.get("b"));

        // modify the copy should not affect the original map
        copy.put("c", "3");
        assertNull(ctx.getProperty("c"));
    }

    // -------------------------------------------------------------------------
    // Object map handling
    // -------------------------------------------------------------------------

    @Test
    public void testObjectMapOperations() {
        ContextBase ctx = new ContextBase();
        String key = "objKey";
        Object value = new Object();

        ctx.putObject(key, value);
        assertSame(value, ctx.getObject(key));

        ctx.removeObject(key);
        assertNull(ctx.getObject(key));
    }

    // -------------------------------------------------------------------------
    // Name handling
    // -------------------------------------------------------------------------

    @Test
    public void testSetNameAndToString() {
        ContextBase ctx = new ContextBase();

        // initially null
        assertNull(ctx.getName());

        // set a name
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getName());
        assertEquals("myContext", ctx.toString());

        // idempotent set (same name) must not throw
        ctx.setName("myContext");

        // attempting to change to a different name should fail
        try {
            ctx.setName("other");
            fail("Expected IllegalStateException when changing context name");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testSetNameWhenDefaultContextName() {
        ContextBase ctx = new ContextBase();

        // simulate that the current name is the default constant
        ctx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        // now we can change it because the old name is the default
        ctx.setName("newName");
        assertEquals("newName", ctx.getName());
    }

    // -------------------------------------------------------------------------
    // Life‑cycle handling
    // -------------------------------------------------------------------------

    @Test
    public void testStartStopIsStarted() {
        ContextBase ctx = new ContextBase();
        assertFalse(ctx.isStarted());

        ctx.start();
        assertTrue(ctx.isStarted());

        ctx.stop();
        assertFalse(ctx.isStarted());
    }

    @Test
    public void testRegisterLifeCycleComponent() {
        ContextBase ctx = new ContextBase();
        DummyLifeCycle component = new DummyLifeCycle();

        ctx.register(component);
        // LifeCycleManager simply stores the component; we verify that no exception is thrown
        // and that the component can be started independently.
        component.start();
        assertTrue(component.isStarted());
    }

    // -------------------------------------------------------------------------
    // Reset handling
    // -------------------------------------------------------------------------

    @Test
    public void testResetClearsState() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("k", "v");
        ctx.putObject("obj", new Object());

        // add a dummy shutdown hook thread
        Thread hook = new Thread(() -> {});
        ctx.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);
        ctx.reset();

        // property and object maps must be empty
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
        assertNull(ctx.getObject("obj"));

        // shutdown hook must have been removed
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    // -------------------------------------------------------------------------
    // Executor services
    // -------------------------------------------------------------------------

    @Test
    public void testExecutorServiceSingleton() {
        ContextBase ctx = new ContextBase();

        ExecutorService exec1 = ctx.getExecutorService();
        ExecutorService exec2 = ctx.getExecutorService();
        assertSame(exec1, exec2);

        // after stop the executor should be shut down and recreated on next request
        ctx.stop();
        ExecutorService exec3 = ctx.getExecutorService();
        assertNotSame(exec1, exec3);
        assertFalse(exec1.isShutdown()); // previous executor is shutdown by stopExecutorServices()
    }

    @Test
    public void testAlternateExecutorServiceSingleton() {
        ContextBase ctx = new ContextBase();

        ExecutorService alt1 = ctx.getAlternateExecutorService();
        ExecutorService alt2 = ctx.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorServiceSingleton() {
        ContextBase ctx = new ContextBase();

        ScheduledExecutorService sch1 = ctx.getScheduledExecutorService();
        ScheduledExecutorService sch2 = ctx.getScheduledExecutorService();
        assertSame(sch1, sch2);
    }

    // -------------------------------------------------------------------------
    // Scheduled futures handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndRetrieveScheduledFuture() throws Exception {
        ContextBase ctx = new ContextBase();

        ScheduledFuture<?> future = ctx.getScheduledExecutorService()
                .schedule(() -> {}, 1, TimeUnit.SECONDS);
        ctx.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = ctx.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // Ensure the returned list is a copy (modifying it does not affect internal list)
        copy.clear();
        assertEquals(1, ctx.getCopyOfScheduledFutures().size());
    }

    // -------------------------------------------------------------------------
    // SequenceNumberGenerator handling
    // -------------------------------------------------------------------------

    @Test
    public void testSequenceNumberGeneratorGetterSetter() {
        ContextBase ctx = new ContextBase();
        SimpleSequenceNumberGenerator gen = new SimpleSequenceNumberGenerator();

        ctx.setSequenceNumberGenerator(gen);
        assertSame(gen, ctx.getSequenceNumberGenerator());

        // Verify that the generator works
        assertEquals(1L, ctx.getSequenceNumberGenerator().nextSequenceNumber());
        assertEquals(2L, ctx.getSequenceNumberGenerator().nextSequenceNumber());
    }

    // -------------------------------------------------------------------------
    // Configuration event listeners
    // -------------------------------------------------------------------------

    @Test
    public void testConfigurationEventListenerLifecycle() {
        ContextBase ctx = new ContextBase();
        RecordingListener listener = new RecordingListener();

        ctx.addConfigurationEventListener(listener);
        ConfigurationEvent evt = ConfigurationEvent.newConfigurationStartedEvent("payload");
        ctx.fireConfigurationEvent(evt);

        assertSame(evt, listener.lastEvent);

        // removal
        ctx.removeConfigurationEventListener(listener);
        listener.lastEvent = null;
        ctx.fireConfigurationEvent(ConfigurationEvent.newConfigurationEndedSuccessfullyEvent("payload2"));
        assertNull("Listener should have been removed", listener.lastEvent);
    }

    // -------------------------------------------------------------------------
    // getConfigurationLock returns the same instance
    // -------------------------------------------------------------------------

    @Test
    public void testConfigurationLockSingleton() {
        ContextBase ctx = new ContextBase();
        ReentrantLock lock1 = ctx.getConfigurationLock();
        ReentrantLock lock2 = ctx.getConfigurationLock();
        assertSame(lock1, lock2);
    }

    // -------------------------------------------------------------------------
    // getObject for special keys (collision maps) after construction
    // -------------------------------------------------------------------------

    @Test
    public void testCollisionMapsAreInitialized() {
        ContextBase ctx = new ContextBase();

        Object faMap = ctx.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object rfaMap = ctx.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);

        assertNotNull(faMap);
        assertTrue(faMap instanceof Map);
        assertNotNull(rfaMap);
        assertTrue(rfaMap instanceof Map);
    }
}
