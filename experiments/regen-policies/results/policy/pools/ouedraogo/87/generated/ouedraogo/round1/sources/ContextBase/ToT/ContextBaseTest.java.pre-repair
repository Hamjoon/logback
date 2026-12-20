package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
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
        // Ensure executor services are shut down after each test to avoid thread leakage
        context.stop();
    }

    /* --------------------------------------------------------------------- */
    /*  StatusManager related tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultStatusManagerIsNotNull() {
        assertNotNull("Default StatusManager should be instantiated", context.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        context.setStatusManager(null);
    }

    @Test
    public void testSetStatusManagerAcceptsCustomImplementation() {
        // Use the default implementation again – it's a concrete class.
        StatusManager custom = context.getStatusManager();
        context.setStatusManager(custom);
        assertSame("The status manager should be the one we set", custom, context.getStatusManager());
    }

    /* --------------------------------------------------------------------- */
    /*  Property handling tests                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutAndGetPropertyNormalKey() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void testPutPropertyHostnameKeyTriggersLazyResolution() {
        // Ensure hostname is not yet present
        assertNull(context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));

        // Request HOSTNAME property – should lazily resolve via NetworkAddressUtil
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("Hostname should be resolved lazily", hostname);
        // The resolved hostname must now be cached in the property map
        assertEquals(hostname, context.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testAddSubstitutionPropertyTrimsAndIgnoresNulls() {
        context.addSubstitutionProperty(" key ", "  value  ");
        assertEquals("value", context.getProperty(" key "));

        // Null key/value should be ignored
        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key2", null);
        assertNull(context.getProperty(null));
        assertNull(context.getProperty("key2"));
    }

    @Test
    public void testGetPropertyContextNameKeyReturnsName() {
        context.setName("myContext");
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
    }

    @Test
    public void testGetCopyOfPropertyMapIsDefensiveCopy() {
        context.putProperty("a", "1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));
        copy.put("a", "2");
        // Original map must stay unchanged
        assertEquals("1", context.getProperty("a"));
    }

    /* --------------------------------------------------------------------- */
    /*  Object map handling tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutGetRemoveObject() {
        String key = "objKey";
        Object value = new Object();
        context.putObject(key, value);
        assertSame(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key));
    }

    /* --------------------------------------------------------------------- */
    /*  Name handling tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetNameIdempotentWhenSameName() {
        context.setName("same");
        // second call with same name should not throw
        context.setName("same");
        assertEquals("same", context.getName());
    }

    @Test
    public void testSetNameWhenDefaultIsAllowed() {
        // By default name is null, which is treated like default
        context.setName("first");
        assertEquals("first", context.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetNameThrowsWhenAlreadyNamedNonDefault() {
        context.setName("first");
        // Change to a second non‑default name should fail
        context.setName("second");
    }

    /* --------------------------------------------------------------------- */
    /*  Lifecycle tests                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartSetsStartedFlag() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
    }

    @Test
    public void testStopResetsStartedFlagAndShutsDownExecutors() {
        context.start();
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sched = context.getScheduledExecutorService();
        assertFalse(exec.isShutdown());
        assertFalse(sched.isShutdown());

        context.stop();
        assertFalse(context.isStarted());
        // Executors are set to null after shutdown, but we can verify they are shutdown
        assertTrue(exec.isShutdown());
        assertTrue(sched.isShutdown());
    }

    /* --------------------------------------------------------------------- */
    /*  Reset tests                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testResetClearsPropertiesAndObjectsAndRemovesShutdownHook() throws Exception {
        // Put a property and an object
        context.putProperty("p", "v");
        context.putObject("o", "value");

        // Register a dummy shutdown hook
        Thread hook = new Thread(() -> {});
        context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);
        // Verify hook is present before reset
        assertSame(hook, context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // Perform reset
        context.reset();

        // Property map and object map must be empty
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getLifeCycleManager().resetCalled); // not part of API – we just check maps
        assertNull(context.getObject("o"));
        // Hook must have been removed
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /* --------------------------------------------------------------------- */
    /*  Executor services tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetExecutorServiceCreatesThreadPoolExecutor() {
        ExecutorService exec = context.getExecutorService();
        assertTrue(exec instanceof ThreadPoolExecutor);
    }

    @Test
    public void testGetAlternateExecutorServiceCreatesExecutor() {
        ExecutorService alt = context.getAlternateExecutorService();
        assertNotNull(alt);
    }

    @Test
    public void testGetScheduledExecutorServiceCreatesScheduledExecutor() {
        ScheduledExecutorService sched = context.getScheduledExecutorService();
        assertNotNull(sched);
    }

    /* --------------------------------------------------------------------- */
    /*  Scheduled futures handling                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveScheduledFuture() throws Exception {
        ScheduledExecutorService scheduler = context.getScheduledExecutorService();
        ScheduledFuture<?> future = scheduler.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  SequenceNumberGenerator handling                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetSequenceNumberGenerator() {
        SequenceNumberGenerator gen = new SequenceNumberGenerator() {
            @Override
            public long nextSequenceNumber() { return 42L; }
            @Override
            public void setContext(Context context) {}
            @Override
            public Context getContext() { return null; }
        };
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
    }

    /* --------------------------------------------------------------------- */
    /*  Configuration event listener tests                                    */
    /* --------------------------------------------------------------------- */

    private static class TestListener implements ConfigurationEventListener {
        volatile ConfigurationEvent receivedEvent;

        @Override
        public void listen(ConfigurationEvent configurationEvent) {
            this.receivedEvent = configurationEvent;
        }
    }

    @Test
    public void testAddRemoveConfigurationEventListenerAndFireEvent() {
        TestListener listener = new TestListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(this);
        context.fireConfigurationEvent(event);

        assertSame(event, listener.receivedEvent);

        // Remove and ensure no further events are received
        listener.receivedEvent = null;
        context.removeConfigurationEventListener(listener);
        context.fireConfigurationEvent(event);
        assertNull("Listener should not receive events after removal", listener.receivedEvent);
    }

    /* --------------------------------------------------------------------- */
    /*  Miscellaneous getters                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetBirthTimeIsReasonable() {
        long now = System.currentTimeMillis();
        long birth = context.getBirthTime();
        assertTrue("Birth time should be <= now", birth <= now);
        assertTrue("Birth time should be > now - 10 seconds", birth > now - 10_000);
    }

    @Test
    public void testGetConfigurationLockIsReentrantLock() {
        assertTrue(context.getConfigurationLock() instanceof ReentrantLock);
    }

    @Test
    public void testToStringReturnsName() {
        context.setName("myContext");
        assertEquals("myContext", context.toString());
    }

    @Test
    public void testGetCopyOfScheduledFuturesIsDefensiveCopy() {
        ScheduledExecutorService scheduler = context.getScheduledExecutorService();
        ScheduledFuture<?> future = scheduler.schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy1 = context.getCopyOfScheduledFutures();
        assertEquals(1, copy1.size());

        // Modify the returned list should not affect internal list
        copy1.clear();
        List<ScheduledFuture<?>> copy2 = context.getCopyOfScheduledFutures();
        assertEquals(1, copy2.size());
    }
}
