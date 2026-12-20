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
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextBaseTest {

    /* ----------------------------------------------------------------------
     * List of public methods (signatures) in ContextBase
     * ---------------------------------------------------------------------- */
    // StatusManager getStatusManager()
    // void setStatusManager(StatusManager statusManager)
    // Map<String,String> getCopyOfPropertyMap()
    // void putProperty(String key, String val)
    // void addSubstitutionProperty(String key, String value)
    // String getProperty(String key)
    // Object getObject(String key)
    // void putObject(String key, Object value)
    // void removeObject(String key)
    // String getName()
    // void start()
    // void stop()
    // boolean isStarted()
    // void reset()
    // void setName(String name)
    // long getBirthTime()
    // ReentrantLock getConfigurationLock()
    // ExecutorService getExecutorService()
    // ExecutorService getAlternateExecutorService()
    // ScheduledExecutorService getScheduledExecutorService()
    // void register(LifeCycle component)
    // void addScheduledFuture(ScheduledFuture<?> scheduledFuture)
    // List<ScheduledFuture<?>> getCopyOfScheduledFutures()
    // SequenceNumberGenerator getSequenceNumberGenerator()
    // void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator)
    // void addConfigurationEventListener(ConfigurationEventListener listener)
    // void removeConfigurationEventListener(ConfigurationEventListener listener)
    // void fireConfigurationEvent(ConfigurationEvent configurationEvent)
    // String toString()
    // void addSubstitutionProperty(String key, String value)  (from PropertyContainer)

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testStatusManagerGetSet() {
        ContextBase ctx = new ContextBase();
        // default manager is a BasicStatusManager (implementation hidden)
        StatusManager defaultMgr = ctx.getStatusManager();
        assertNotNull(defaultMgr);

        // set a new manager
        StatusManager newMgr = new StatusManager() {
            private final List<ch.qos.logback.core.status.Status> list = new ArrayList<>();
            public void add(ch.qos.logback.core.status.Status status) { list.add(status); }
            public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return new ArrayList<>(list); }
            public int getCount() { return list.size(); }
            public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
            public void remove(ch.qos.logback.core.status.StatusListener listener) {}
            public void clear() { list.clear(); }
            public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        };
        ctx.setStatusManager(newMgr);
        assertSame(newMgr, ctx.getStatusManager());
    }

    @Test
    public void testSetStatusManagerNullThrows() {
        ContextBase ctx = new ContextBase();
        try {
            ctx.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting null StatusManager");
        } catch (IllegalArgumentException e) {
            assertEquals("null StatusManager not allowed", e.getMessage());
        }
    }

    @Test
    public void testPropertyMapCopyIsolation() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("key1", "value1");
        Map<String, String> copy = ctx.getCopyOfPropertyMap();
        assertEquals(1, copy.size());
        assertEquals("value1", copy.get("key1"));

        // modify copy should not affect original
        copy.put("key1", "changed");
        assertEquals("value1", ctx.getProperty("key1"));
    }

    @Test
    public void testPutAndGetProperty() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("myKey", "myVal");
        assertEquals("myVal", ctx.getProperty("myKey"));
    }

    @Test
    public void testPutPropertyHostnameSpecialHandling() {
        ContextBase ctx = new ContextBase();
        String host = "myHost";
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, host);
        // the hostname should be stored under the canonical key
        assertEquals(host, ctx.getProperty(CoreConstants.HOSTNAME_KEY));
        // second call must NOT overwrite the existing value
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, "anotherHost");
        assertEquals(host, ctx.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testLazyHostnameResolution() {
        ContextBase ctx = new ContextBase();
        // Ensure hostname not set initially
        assertNull(ctx.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));
        // Trigger lazy loading
        String hostname = ctx.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname);
        // After lazy load, map should contain the hostname
        assertEquals(hostname, ctx.getCopyOfPropertyMap().get(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testAddSubstitutionPropertyTrimsAndIgnoresNulls() {
        ContextBase ctx = new ContextBase();
        ctx.addSubstitutionProperty("trimKey", "  spaced  ");
        assertEquals("spaced", ctx.getProperty("trimKey"));

        // null key/value should be ignored
        ctx.addSubstitutionProperty(null, "value");
        ctx.addSubstitutionProperty("key", null);
        assertNull(ctx.getProperty(null));
        assertNull(ctx.getProperty("key"));
    }

    @Test
    public void testObjectMapOperations() {
        ContextBase ctx = new ContextBase();
        String objKey = "obj";
        Object obj = new Object();
        ctx.putObject(objKey, obj);
        assertSame(obj, ctx.getObject(objKey));
        ctx.removeObject(objKey);
        assertNull(ctx.getObject(objKey));
    }

    @Test
    public void testNameSettingLogic() {
        ContextBase ctx = new ContextBase();

        // First set
        ctx.setName("first");
        assertEquals("first", ctx.getName());

        // Idempotent set (same name) should be fine
        ctx.setName("first");
        assertEquals("first", ctx.getName());

        // Setting a different name after a non-default name should throw
        try {
            ctx.setName("second");
            fail("Expected IllegalStateException when renaming a non-default context");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already given a name", e.getMessage());
        }
    }

    @Test
    public void testSetNameWhenCurrentIsDefault() {
        ContextBase ctx = new ContextBase();

        // Simulate default context name
        ctx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx.getName());

        // Now set a real name – allowed because current is default
        ctx.setName("realName");
        assertEquals("realName", ctx.getName());
    }

    @Test
    public void testLifecycleStartStop() {
        ContextBase ctx = new ContextBase();
        assertFalse(ctx.isStarted());

        ctx.start();
        assertTrue(ctx.isStarted());

        ctx.stop();
        assertFalse(ctx.isStarted());
    }

    @Test
    public void testBirthTimeIsSetOnConstruction() {
        long before = System.currentTimeMillis();
        ContextBase ctx = new ContextBase();
        long after = System.currentTimeMillis();
        long birth = ctx.getBirthTime();
        assertTrue(birth >= before && birth <= after);
    }

    @Test
    public void testExecutorServiceLazyInitialization() {
        ContextBase ctx = new ContextBase();
        ExecutorService exec1 = ctx.getExecutorService();
        assertNotNull(exec1);
        ExecutorService exec2 = ctx.getExecutorService();
        assertSame(exec1, exec2);
    }

    @Test
    public void testAlternateExecutorServiceLazyInitialization() {
        ContextBase ctx = new ContextBase();
        ExecutorService alt1 = ctx.getAlternateExecutorService();
        assertNotNull(alt1);
        ExecutorService alt2 = ctx.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorServiceLazyInitialization() {
        ContextBase ctx = new ContextBase();
        ScheduledExecutorService sch1 = ctx.getScheduledExecutorService();
        assertNotNull(sch1);
        ScheduledExecutorService sch2 = ctx.getScheduledExecutorService();
        assertSame(sch1, sch2);
    }

    @Test
    public void testAddAndFireConfigurationEvent() {
        ContextBase ctx = new ContextBase();
        RecordingListener listener = new RecordingListener();
        ctx.addConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(this);
        ctx.fireConfigurationEvent(event);

        assertSame(event, listener.lastEvent);
    }

    @Test
    public void testRemoveConfigurationEventListener() {
        ContextBase ctx = new ContextBase();
        RecordingListener listener = new RecordingListener();
        ctx.addConfigurationEventListener(listener);
        ctx.removeConfigurationEventListener(listener);

        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(this);
        ctx.fireConfigurationEvent(event);

        assertNull(listener.lastEvent);
    }

    @Test
    public void testAddScheduledFutureAndCopy() throws Exception {
        ContextBase ctx = new ContextBase();
        ScheduledExecutorService ses = ctx.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        ctx.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = ctx.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // modify returned list should not affect internal list
        copy.clear();
        assertEquals(1, ctx.getCopyOfScheduledFutures().size());
    }

    @Test
    public void testSequenceNumberGeneratorSetGet() {
        ContextBase ctx = new ContextBase();
        SequenceNumberGenerator gen = new SequenceNumberGenerator() {
            public long nextSequenceNumber() { return 42; }
            public void setContext(Context context) {}
            public Context getContext() { return null; }
        };
        ctx.setSequenceNumberGenerator(gen);
        assertSame(gen, ctx.getSequenceNumberGenerator());
    }

    @Test
    public void testResetClearsPropertiesAndObjects() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("p", "v");
        ctx.putObject("o", new Object());

        // Ensure they are present before reset
        assertEquals("v", ctx.getProperty("p"));
        assertNotNull(ctx.getObject("o"));

        ctx.reset();

        // After reset, they should be gone
        assertNull(ctx.getProperty("p"));
        assertNull(ctx.getObject("o"));
    }

    /* ----------------------------------------------------------------------
     * Edge case / exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetStatusManagerRejectsNull() {
        ContextBase ctx = new ContextBase();
        try {
            ctx.setStatusManager(null);
            fail("Expected IllegalArgumentException for null StatusManager");
        } catch (IllegalArgumentException e) {
            assertEquals("null StatusManager not allowed", e.getMessage());
        }
    }

    @Test
    public void testSetNameNullIsAllowedWhenCurrentIsNullOrDefault() {
        ContextBase ctx = new ContextBase();
        // current name is null
        ctx.setName(null);
        assertNull(ctx.getName());

        // set to default and then to null again
        ctx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        ctx.setName(null);
        assertNull(ctx.getName());
    }

    @Test
    public void testAddSubstitutionPropertyDoesNothingOnNullKeyOrValue() {
        ContextBase ctx = new ContextBase();
        ctx.addSubstitutionProperty(null, "value");
        ctx.addSubstitutionProperty("key", null);
        // map should stay empty
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testPutHostnamePropertyDoesNotOverwriteExisting() {
        ContextBase ctx = new ContextBase();
        // first insertion
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, "host1");
        // second insertion with a different value should be ignored
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, "host2");
        assertEquals("host1", ctx.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    private static class RecordingListener implements ConfigurationEventListener {
        ConfigurationEvent lastEvent = null;
        @Override
        public void listen(ConfigurationEvent configurationEvent) {
            this.lastEvent = configurationEvent;
        }
    }
}
