package ch.qos.logback.core;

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
        // Ensure any executors are shut down to avoid thread leakage during tests
        context.stop();
    }

    /*** Constructor & initialization ***/
    @Test
    public void testCollisionMapsInitialized() {
        // The constructor calls initCollisionMaps which puts two objects into the objectMap.
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertTrue(faMap instanceof Map);
        assertTrue(rfaMap instanceof Map);
        // The maps should be empty initially
        assertTrue(((Map<?, ?>) faMap).isEmpty());
        assertTrue(((Map<?, ?>) rfaMap).isEmpty());
    }

    @Test
    public void testDefaultStatusManagerIsNotNull() {
        assertNotNull("Default StatusManager should be a BasicStatusManager", context.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        context.setStatusManager(null);
    }

    /*** Property handling ***/
    @Test
    public void testPutAndGetProperty() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void testHostnamePropertySpecialHandling() {
        // Explicitly set hostname
        context.putProperty(CoreConstants.HOSTNAME_KEY, "myHost");
        assertEquals("myHost", context.getProperty(CoreConstants.HOSTNAME_KEY));

        // Remove and test lazy resolution
        context.removeObject(CoreConstants.HOSTNAME_KEY); // ensure not cached as object
        context.getCopyOfPropertyMap().remove(CoreConstants.HOSTNAME_KEY);
        // Now request hostname; it should be lazily obtained from NetworkAddressUtil
        String lazyHostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("Lazy hostname should not be null", lazyHostname);
        // Subsequent calls should return the same cached value
        assertEquals(lazyHostname, context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testAddSubstitutionPropertyTrimsAndIgnoresNulls() {
        context.addSubstitutionProperty("key1", "  valueWithSpaces  ");
        assertEquals("valueWithSpaces", context.getProperty("key1"));

        // Null key/value should be ignored
        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key2", null);
        assertNull(context.getProperty(null));
        assertNull(context.getProperty("key2"));
    }

    @Test
    public void testCopyOfPropertyMapIsIndependent() {
        context.putProperty("a", "1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));

        // Mutate the copy
        copy.put("a", "changed");
        copy.put("b", "new");
        // Original map must stay unchanged
        assertEquals("1", context.getProperty("a"));
        assertNull(context.getProperty("b"));
    }

    /*** Object map handling ***/
    @Test
    public void testObjectMapOperations() {
        Object testObj = new Object();
        context.putObject("objKey", testObj);
        assertSame(testObj, context.getObject("objKey"));

        context.removeObject("objKey");
        assertNull(context.getObject("objKey"));
    }

    /*** Name handling ***/
    @Test
    public void testSetNameIdempotentAndDefaultBehaviour() {
        // Initially name is null
        context.setName("first");
        assertEquals("first", context.getName());

        // Setting the same name again is a no‑op
        context.setName("first");
        assertEquals("first", context.getName());

        // Setting a different name should throw
        try {
            context.setName("second");
            fail("Expected IllegalStateException when changing name after it is set");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    @Test
    public void testSetNameWhenDefaultIsAllowed() {
        // Simulate default name scenario
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // Now we can change it because the current name is the default
        context.setName("newName");
        assertEquals("newName", context.getName());
    }

    @Test
    public void testSetNameWithNull() {
        // Setting null when name is null should be fine
        context.setName(null);
        assertNull(context.getName());

        // Setting null again is idempotent
        context.setName(null);
        assertNull(context.getName());
    }

    /*** Birth time ***/
    @Test
    public void testBirthTimeIsReasonable() {
        long before = System.currentTimeMillis() - 1000;
        long birth = context.getBirthTime();
        long after = System.currentTimeMillis() + 1000;
        assertTrue("Birth time should be within a reasonable range", birth >= before && birth <= after);
    }

    /*** Configuration lock ***/
    @Test
    public void testConfigurationLockWorks() throws InterruptedException {
        ReentrantLock lock = context.getConfigurationLock();
        assertTrue(lock.tryLock());
        // lock is held, another tryLock must fail
        assertFalse(lock.tryLock());
        lock.unlock();
    }

    /*** Executor services ***/
    @Test
    public void testExecutorServiceSingleton() {
        ExecutorService es1 = context.getExecutorService();
        ExecutorService es2 = context.getExecutorService();
        assertSame(es1, es2);
        assertTrue(es1 instanceof ThreadPoolExecutor);
    }

    @Test
    public void testAlternateExecutorServiceSingleton() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorServiceSingleton() {
        ScheduledExecutorService ses1 = context.getScheduledExecutorService();
        ScheduledExecutorService ses2 = context.getScheduledExecutorService();
        assertSame(ses1, ses2);
    }

    @Test
    public void testStopShutsDownExecutorsAndCreatesNewOnDemand() {
        ExecutorService exec1 = context.getExecutorService();
        ScheduledExecutorService ses1 = context.getScheduledExecutorService();

        context.stop(); // should shutdown and nullify them

        // After stop a new executor should be created on next request
        ExecutorService exec2 = context.getExecutorService();
        ScheduledExecutorService ses2 = context.getScheduledExecutorService();

        assertNotSame(exec1, exec2);
        assertNotSame(ses1, ses2);
    }

    /*** Lifecycle start/stop ***/
    @Test
    public void testStartAndIsStarted() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
        context.stop();
        assertFalse(context.isStarted());
    }

    /*** Reset clears maps ***/
    @Test
    public void testResetClearsState() {
        context.putProperty("p1", "v1");
        context.putObject("o1", new Object());

        // Register a dummy shutdown hook to verify removal does not throw
        Thread hook = new Thread(() -> {});
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);
        // Reset should clear both maps
        context.reset();

        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP) == null);
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /*** LifeCycleManager registration ***/
    @Test
    public void testRegisterComponentInvokesLifeCycleManager() {
        TestLifeCycle component = new TestLifeCycle();
        context.register(component);
        // The component should have been registered; we verify by starting the context's manager
        // LifeCycleManager.reset clears its internal list, but we can indirectly verify registration
        // by checking that the component's start method has not been called yet (register does not start).
        assertFalse(component.started);
    }

    /*** toString returns name ***/
    @Test
    public void testToStringReflectsName() {
        context.setName("myContext");
        assertEquals("myContext", context.toString());
    }

    /*** Scheduled futures handling ***/
    @Test
    public void testAddAndRetrieveScheduledFuture() throws Exception {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));
    }

    /*** SequenceNumberGenerator getter/setter ***/
    @Test
    public void testSequenceNumberGenerator() {
        TestSequenceGenerator generator = new TestSequenceGenerator();
        context.setSequenceNumberGenerator(generator);
        assertSame(generator, context.getSequenceNumberGenerator());

        long first = generator.nextSequenceNumber();
        long second = generator.nextSequenceNumber();
        assertEquals(first + 1, second);
    }

    /*** Configuration event listeners ***/
    @Test
    public void testConfigurationEventListenerInvocation() {
        TestConfigurationListener listener = new TestConfigurationListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("payload");
        context.fireConfigurationEvent(event);

        assertTrue(listener.called);
        assertSame(event, listener.receivedEvent);
    }

    @Test
    public void testRemoveConfigurationEventListener() {
        TestConfigurationListener listener = new TestConfigurationListener();
        context.addConfigurationEventListener(listener);
        context.removeConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("payload");
        context.fireConfigurationEvent(event);

        assertFalse(listener.called);
    }

    /*** Helper classes for testing ***/
    private static class TestLifeCycle implements LifeCycle {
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
            return started && !stopped;
        }
    }

    private static class TestSequenceGenerator implements SequenceNumberGenerator {
        private long counter = 0;

        @Override
        public long nextSequenceNumber() {
            return ++counter;
        }

        @Override
        public void setContext(Context context) {
            // no-op for test
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    private static class TestConfigurationListener implements ConfigurationEventListener {
        volatile boolean called = false;
        volatile ConfigurationEvent receivedEvent = null;

        @Override
        public void listen(ConfigurationEvent configurationEvent) {
            called = true;
            receivedEvent = configurationEvent;
        }
    }
}
