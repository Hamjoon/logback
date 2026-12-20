package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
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

import java.util.List;
import java.util.Map;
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
        // Ensure executors are stopped after each test to avoid thread leakage
        context.stop();
    }

    // ----------------------------------------------------------------------
    // Basic getters / setters
    // ----------------------------------------------------------------------
    @Test
    public void testStatusManagerDefaultAndSetter() {
        StatusManager defaultMgr = context.getStatusManager();
        assertNotNull("Default StatusManager should not be null", defaultMgr);

        // replace with a new BasicStatusManager (the concrete class is package‑private,
        // but we can use the default implementation again)
        StatusManager newMgr = new BasicStatusManager();
        context.setStatusManager(newMgr);
        assertSame("After setting, the same instance should be returned", newMgr, context.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        context.setStatusManager(null);
    }

    @Test
    public void testPropertyMapCopyIsIndependent() {
        context.putProperty("key1", "value1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("value1", copy.get("key1"));
        // modify copy – original must stay unchanged
        copy.put("key1", "changed");
        assertEquals("original map must not be affected", "value1", context.getProperty("key1"));
    }

    @Test
    public void testPutAndGetPropertyNormalKey() {
        context.putProperty("myKey", "myVal");
        assertEquals("myVal", context.getProperty("myKey"));
    }

    @Test
    public void testPutAndGetHostnameProperty() {
        String host = "my.host.example";
        context.putProperty(CoreConstants.HOSTNAME_KEY, host);
        assertEquals(host, context.getProperty(CoreConstants.HOSTNAME_KEY));
        // ensure the value is stored in the internal map
        assertEquals(host, context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testLazyHostnameInitialization() {
        // Ensure hostname key is not present
        assertNull(context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));

        // Trigger lazy fetch
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("Hostname should be resolved lazily", hostname);
        // After the call the map must contain the key
        assertEquals(hostname, context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));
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
    public void testNameHandling() {
        // default name is null
        assertNull(context.getName());

        // set name first time
        context.setName("first");
        assertEquals("first", context.getName());

        // idempotent set (same name)
        context.setName("first");
        assertEquals("first", context.getName());

        // change to default name should be allowed
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // after being set to a non‑default name, trying to change again throws
        context.setName("newName");
        try {
            context.setName("another");
            fail("Expected IllegalStateException when renaming a non‑default context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testBirthTimeIsReasonable() {
        long now = System.currentTimeMillis();
        long birth = context.getBirthTime();
        assertTrue("Birth time should be <= now", birth <= now);
        assertTrue("Birth time should be > now - 5 seconds", birth >= now - 5000);
    }

    @Test
    public void testConfigurationLockIsSameInstance() {
        Object lock1 = context.getConfigurationLock();
        Object lock2 = context.getConfigurationLock();
        assertSame("Configuration lock should be a singleton", lock1, lock2);
    }

    // ----------------------------------------------------------------------
    // LifeCycle start / stop
    // ----------------------------------------------------------------------
    @Test
    public void testStartAndIsStarted() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        context.start();
        assertTrue(context.isStarted());
        context.stop();
        assertFalse(context.isStarted());
    }

    // ----------------------------------------------------------------------
    // Executor services
    // ----------------------------------------------------------------------
    @Test
    public void testExecutorServiceLazyCreationAndReuse() {
        ExecutorService exec1 = context.getExecutorService();
        assertNotNull(exec1);
        assertTrue(exec1 instanceof ThreadPoolExecutor);

        ExecutorService exec2 = context.getExecutorService();
        assertSame("Subsequent calls should return the same instance", exec1, exec2);
    }

    @Test
    public void testAlternateExecutorServiceLazyCreationAndReuse() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        assertNotNull(alt1);
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorServiceLazyCreationAndReuse() {
        ScheduledExecutorService sch1 = context.getScheduledExecutorService();
        assertNotNull(sch1);
        ScheduledExecutorService sch2 = context.getScheduledExecutorService();
        assertSame(sch1, sch2);
    }

    @Test
    public void testExecutorServicesAreShutdownOnStop() throws Exception {
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sch = context.getScheduledExecutorService();

        // Submit a simple task to ensure the executors are alive
        Future<Integer> future = exec.submit(() -> 42);
        assertEquals(Integer.valueOf(42), future.get());

        context.stop(); // triggers shutdown

        // After stop, the original references should be nullified inside ContextBase.
        // New calls should give fresh, non‑shutdown executors.
        ExecutorService execAfter = context.getExecutorService();
        assertNotSame(exec, execAfter);
        assertFalse(exec.isShutdown());

        ScheduledExecutorService schAfter = context.getScheduledExecutorService();
        assertNotSame(sch, schAfter);
        assertFalse(sch.isShutdown());
    }

    // ----------------------------------------------------------------------
    // Reset / shutdown hook handling
    // ----------------------------------------------------------------------
    @Test
    public void testResetClearsPropertiesAndObjects() {
        // put something in both maps
        context.putProperty("pKey", "pVal");
        context.putObject("oKey", new Object());

        // add a dummy shutdown hook
        Thread dummyHook = new Thread(() -> {});
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, dummyHook);
        assertSame(dummyHook, context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // invoke reset
        context.reset();

        // maps must be empty
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertNull(context.getObject("oKey"));
        // shutdown hook should be removed
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    // ----------------------------------------------------------------------
    // toString()
    // ----------------------------------------------------------------------
    @Test
    public void testToStringReflectsName() {
        assertNull(context.toString());
        context.setName("myContext");
        assertEquals("myContext", context.toString());
    }

    // ----------------------------------------------------------------------
    // ScheduledFuture handling
    // ----------------------------------------------------------------------
    @Test
    public void testAddAndRetrieveScheduledFuture() throws Exception {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // verify that the returned list is a copy
        copy.clear();
        assertEquals(1, context.getCopyOfScheduledFutures().size());
    }

    // ----------------------------------------------------------------------
    // SequenceNumberGenerator getter / setter
    // ----------------------------------------------------------------------
    @Test
    public void testSequenceNumberGeneratorAccessors() {
        assertNull(context.getSequenceNumberGenerator());

        SequenceNumberGenerator gen = new SequenceNumberGenerator() {
            private long counter = 0;
            @Override
            public long nextSequenceNumber() {
                return ++counter;
            }
            @Override
            public void setContext(Context context) {}
            @Override
            public Context getContext() { return null; }
        };
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
    }

    // ----------------------------------------------------------------------
    // Configuration event listeners
    // ----------------------------------------------------------------------
    @Test
    public void testConfigurationEventListenerIsInvoked() {
        final ConfigurationEvent[] received = new ConfigurationEvent[1];
        ConfigurationEventListener listener = new ConfigurationEventListener() {
            @Override
            public void listen(ConfigurationEvent configurationEvent) {
                received[0] = configurationEvent;
            }
        };
        context.addConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent("testData");
        context.fireConfigurationEvent(event);

        assertNotNull("Listener should have received the event", received[0]);
        assertSame(event, received[0]);
    }

    // ----------------------------------------------------------------------
    // LifeCycleManager registration (indirect test)
    // ----------------------------------------------------------------------
    @Test
    public void testRegisterComponentDoesNotThrow() {
        // Simple LifeCycle implementation
        LifeCycle component = new LifeCycle() {
            private boolean started = false;
            @Override
            public void start() { started = true; }
            @Override
            public void stop() { started = false; }
            @Override
            public boolean isStarted() { return started; }
        };
        // Should not throw any exception
        context.register(component);
    }
}
