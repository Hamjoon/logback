package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusListener;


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
        // Ensure any executor services created during a test are shut down.
        context.stop();
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (signatures) in ContextBase
     * -------------------------------------------------------------------- */
    // public StatusManager getStatusManager()
    // public void setStatusManager(StatusManager statusManager)
    // public Map<String,String> getCopyOfPropertyMap()
    // public void putProperty(String key, String val)
    // public void addSubstitutionProperty(String key, String value)
    // public String getProperty(String key)
    // public Object getObject(String key)
    // public void putObject(String key, Object value)
    // public void removeObject(String key)
    // public String getName()
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public void reset()
    // public void setName(String name)
    // public long getBirthTime()
    // public ReentrantLock getConfigurationLock()
    // public synchronized ExecutorService getExecutorService()
    // public synchronized ExecutorService getAlternateExecutorService()
    // public synchronized ScheduledExecutorService getScheduledExecutorService()
    // public void register(LifeCycle component)
    // public void addScheduledFuture(ScheduledFuture<?> scheduledFuture)
    // public List<ScheduledFuture<?>> getScheduledFutures()        // deprecated
    // public List<ScheduledFuture<?>> getCopyOfScheduledFutures()
    // public SequenceNumberGenerator getSequenceNumberGenerator()
    // public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator)
    // public void addConfigurationEventListener(ConfigurationEventListener listener)
    // public void removeConfigurationEventListener(ConfigurationEventListener listener)
    // public void fireConfigurationEvent(ConfigurationEvent configurationEvent)

    /** --------------------------------------------------------------------
     *  2. Basic test cases for each method
     * -------------------------------------------------------------------- */

    @Test
    public void testGetStatusManager_NotNullByDefault() {
        assertNotNull("Default StatusManager should be non‑null", context.getStatusManager());
    }

    @Test
    public void testSetStatusManager_ValidInstance() {
        StatusManager custom = new BasicStatusManager();
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManager_NullThrows() {
        context.setStatusManager(null);
    }

    @Test
    public void testPutAndGetProperty_NormalKey() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void testPutAndGetProperty_HostnameKeyTriggersSpecialHandling() {
        // Ensure the hostname property is not pre‑set
        context.removeObject(CoreConstants.HOSTNAME_KEY);
        // Use putProperty with the special key
        context.putProperty(CoreConstants.HOSTNAME_KEY, "myHost");
        assertEquals("myHost", context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testAddSubstitutionProperty_TrimSpacesAndIgnoreNulls() {
        context.addSubstitutionProperty("key1", "  valueWithSpaces  ");
        assertEquals("valueWithSpaces", context.getProperty("key1"));

        // null key/value should be ignored – no exception and map unchanged
        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key2", null);
        assertNull(context.getProperty("key2"));
    }

    @Test
    public void testGetCopyOfPropertyMap_ReturnsIndependentMap() {
        context.putProperty("a", "1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("1", copy.get("a"));
        // modify the copy – original map should stay unchanged
        copy.put("a", "changed");
        assertEquals("1", context.getProperty("a"));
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
        context.setName("testContext");
        assertEquals("testContext", context.getName());

        // idempotent set (same name again) should not throw
        context.setName("testContext");
    }

    @Test(expected = IllegalStateException.class)
    public void testSetName_IllegalWhenAlreadySetToNonDefault() {
        context.setName("first");
        // second attempt with a different name must fail
        context.setName("second");
    }

    @Test
    public void testGetBirthTime_IsPositive() {
        assertTrue(context.getBirthTime() > 0);
    }

    @Test
    public void testGetConfigurationLock_IsReentrantLock() {
        assertNotNull(context.getConfigurationLock());
        assertTrue(context.getConfigurationLock().isLocked() == false);
    }

    @Test
    public void testStartAndIsStarted() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
    }

    @Test
    public void testStopAndIsStarted() {
        context.start();
        context.stop();
        assertFalse(context.isStarted());
    }

    @Test
    public void testExecutorService_LazyInitialization() {
        ExecutorService es1 = context.getExecutorService();
        assertNotNull(es1);
        ExecutorService es2 = context.getExecutorService();
        assertSame(es1, es2);
    }

    @Test
    public void testAlternateExecutorService_LazyInitialization() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        assertNotNull(alt1);
        ExecutorService alt2 = context.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorService_LazyInitialization() {
        ScheduledExecutorService ses1 = context.getScheduledExecutorService();
        assertNotNull(ses1);
        ScheduledExecutorService ses2 = context.getScheduledExecutorService();
        assertSame(ses1, ses2);
    }

    @Test
    public void testStopShutsDownExecutorServices() throws InterruptedException {
        // create services
        ExecutorService es = context.getExecutorService();
        ScheduledExecutorService ses = context.getScheduledExecutorService();

        // submit a trivial task to each to make them start
        Future<Integer> f1 = es.submit(() -> 1);
        Future<Integer> f2 = ses.submit(() -> 2);
        assertEquals(Integer.valueOf(1), f1.get());
        assertEquals(Integer.valueOf(2), f2.get());

        // stop the context – services should be shut down
        context.stop();

        assertTrue(es.isShutdown());
        assertTrue(ses.isShutdown());

        // after stop, lazy re‑creation should give new instances
        ExecutorService esNew = context.getExecutorService();
        assertNotSame(es, esNew);
        assertFalse(esNew.isShutdown());
    }

    @Test
    public void testAddScheduledFutureAndCopy() {
        ScheduledFuture<?> dummy = ExecutorServiceUtil.newScheduledExecutorService()
                .schedule(() -> {}, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(dummy);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertTrue(copy.contains(dummy));
        // modify the returned list – internal list must stay unchanged
        copy.clear();
        assertFalse(context.getCopyOfScheduledFutures().isEmpty());
        dummy.cancel(true); // cleanup
    }

    @Test
    public void testSequenceNumberGeneratorGetterSetter() {
        SequenceNumberGenerator gen = new SequenceNumberGenerator() {
            @Override
            public long nextSequenceNumber() { return 42; }
            @Override
            public void setContext(Context context) {}
            @Override
            public Context getContext() { return null; }
        };
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
    }

    @Test
    public void testConfigurationEventListenerInvocation() {
        TestListener listener = new TestListener();
        context.addConfigurationEventListener(listener);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent("payload");
        context.fireConfigurationEvent(ev);
        assertEquals(1, listener.invoked);
        assertSame(ev, listener.lastEvent);
        // remove and verify no further invocations
        context.removeConfigurationEventListener(listener);
        context.fireConfigurationEvent(ev);
        assertEquals(1, listener.invoked); // unchanged
    }

    @Test
    public void testRegisterDelegatesToLifeCycleManager() {
        TestLifeCycle component = new TestLifeCycle();
        context.register(component);
        // The LifeCycleManager registers the component; we can verify that the
        // component's start method is *not* automatically called – the contract
        // only stores the reference. Hence we simply assert that no exception was thrown.
        assertFalse(component.started);
    }

    @Test
    public void testResetClearsPropertiesAndObjects() {
        context.putProperty("p", "v");
        context.putObject("o", new Object());
        assertFalse(context.getCopyOfPropertyMap().isEmpty());
        assertNotNull(context.getObject("o"));

        context.reset();

        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertNull(context.getObject("o"));
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case and exception tests
     * -------------------------------------------------------------------- */

    @Test
    public void testPutProperty_NullKeyOrValueHandledByAddSubstitutionProperty() {
        // putProperty does not guard against nulls, but addSubstitutionProperty does.
        // Here we test that a null key/value passed to addSubstitutionProperty is ignored.
        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key", null);
        assertNull(context.getProperty("key"));
    }

    @Test
    public void testGetProperty_UnknownKeyReturnsNull() {
        assertNull(context.getProperty("nonexistent"));
    }

    @Test
    public void testSetName_NullIsAllowedAndLeavesNameNull() {
        // According to the implementation, a null name is ignored (no exception)
        context.setName(null);
        assertNull(context.getName());
    }

    @Test
    public void testSetName_DefaultContextNameCanBeOverridden() {
        // Simulate the default context name situation
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        // Now change to a custom name – allowed because current name is default
        context.setName("custom");
        assertEquals("custom", context.getName());
    }

    /** --------------------------------------------------------------------
     *  Helper classes used in tests
     * -------------------------------------------------------------------- */

    // Simple LifeCycle implementation for registration tests
    static class TestLifeCycle implements LifeCycle {
        boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // Listener that records invocations
    static class TestListener implements ConfigurationEventListener {
        int invoked = 0;
        ConfigurationEvent lastEvent = null;
        @Override
        public void listen(ConfigurationEvent configurationEvent) {
            invoked++;
            lastEvent = configurationEvent;
        }
    }

    // Minimal StatusManager implementation (uses BasicStatusManager internally)
    static class BasicStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public int getCount() { return 0; }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() {}
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return null; }
    }
}
