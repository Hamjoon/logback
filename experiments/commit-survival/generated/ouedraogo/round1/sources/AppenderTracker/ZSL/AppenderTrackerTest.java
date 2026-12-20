package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.ComponentTracker;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;

public class AppenderTrackerTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                               */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that just records messages. */
    static class RecordingStatusManager implements StatusManager {
        final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) {
            if (status != null && status.getLevel() == Status.ERROR) {
                errors.add(status.getMessage());
            }
        }

        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status, long l) {}
        @Override public void addInfo(Status status, long l) {}
        @Override public void addWarn(Status status, long l) {}
        @Override public void addError(Status status, long l) {}
        @Override public void add(Status status, long l, long l1) {}
        @Override public void addInfo(Status status, long l, long l1) {}
        @Override public void addWarn(Status status, long l, long l1) {}
        @Override public void addError(Status status, long l, long l1) {}
        @Override public void addOnConsoleListener(OnConsoleStatusListener listener) {}
        @Override public void removeOnConsoleListener(OnConsoleStatusListener listener) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void clear() {}
        @Override public void addInfo(String s, Throwable throwable, long l) {}
        @Override public void addWarn(String s, Throwable throwable, long l) {}
        @Override public void addError(String s, Throwable throwable, long l) {}
    }

    /** Very small {@link Context} implementation sufficient for the tests. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple concrete Appender used for testing. */
    static class TestAppender extends AppenderBase<String> {
        private final String name;

        TestAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { /* no‑op for test */ }

        @Override protected void append(String eventObject) {
            // No real work needed for the test.
        }
    }

    /** AppenderFactory that can be configured to return an appender,
     *  return null or throw a JoranException. */
    static class ConfigurableAppenderFactory implements AppenderFactory<String> {
        enum Behaviour { RETURN_APPENDER, RETURN_NULL, THROW_EXCEPTION }
        private final Behaviour behaviour;

        ConfigurableAppenderFactory(Behaviour behaviour) {
            this.behaviour = behaviour;
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            switch (behaviour) {
                case RETURN_APPENDER:
                    TestAppender app = new TestAppender(discriminatingValue);
                    app.setContext(context);
                    app.start();
                    return app;
                case RETURN_NULL:
                    return null;
                case THROW_EXCEPTION:
                    throw new JoranException("Factory failure for key [" + discriminatingValue + "]");
                default:
                    return null;
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testBuildComponentSuccess() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "myKey";
        Appender<String> appender = tracker.getOrCreate(key, System.currentTimeMillis());

        assertTrue(appender instanceof TestAppender);
        assertEquals(key, appender.getName());
        assertTrue(((LifeCycle) appender).isStarted());

        // second call should return the same instance (cached)
        Appender<String> same = tracker.getOrCreate(key, System.currentTimeMillis());
        assertSame(appender, same);
    }

    @Test
    public void testBuildComponentFactoryThrows() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.THROW_EXCEPTION);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "errorKey";
        Appender<String> appender = tracker.getOrCreate(key, System.currentTimeMillis());

        // Should fall back to NOPAppender
        assertTrue(appender instanceof NOPAppender);
        assertTrue(((LifeCycle) appender).isStarted());

        // Verify that a warning was recorded
        assertEquals(1, tracker.nopaWarningCount);
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue(sm.errors.stream().anyMatch(msg -> msg.contains("Building NOPAppender")));
    }

    @Test
    public void testBuildComponentFactoryReturnsNull() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_NULL);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "nullKey";
        Appender<String> appender = tracker.getOrCreate(key, System.currentTimeMillis());

        assertTrue(appender instanceof NOPAppender);
        assertTrue(((LifeCycle) appender).isStarted());
        assertEquals(1, tracker.nopaWarningCount);
    }

    @Test
    public void testProcessPriorToRemovalStopsAppender() throws Exception {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "toRemove";
        Appender<String> app = tracker.getOrCreate(key, System.currentTimeMillis());
        assertTrue(((LifeCycle) app).isStarted());

        // invoke protected method via reflection
        java.lang.reflect.Method m = AbstractComponentTracker.class.getDeclaredMethod("processPriorToRemoval", Object.class);
        m.setAccessible(true);
        m.invoke(tracker, app);

        assertFalse(((LifeCycle) app).isStarted());
    }

    @Test
    public void testIsComponentStale() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "staleKey";
        Appender<String> app = tracker.getOrCreate(key, System.currentTimeMillis());

        // freshly created appender is started => not stale
        assertFalse(tracker.isComponentStale(app));

        // stop it => should be stale
        ((LifeCycle) app).stop();
        assertTrue(tracker.isComponentStale(app));
    }

    @Test
    public void testRemoveStaleComponents() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        tracker.setTimeout(10L); // tiny timeout for the sake of the test

        String key = "staleRemove";
        Appender<String> app = tracker.getOrCreate(key, System.currentTimeMillis());

        // make it stale
        ((LifeCycle) app).stop();

        // invoke removal
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertNull(tracker.find(key));
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testEndOfLifeRemovesComponentEvenIfNotStale() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "endKey";
        Appender<String> app = tracker.getOrCreate(key, System.currentTimeMillis());
        assertNotNull(tracker.find(key));

        tracker.endOfLife(key);
        assertNull(tracker.find(key));
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testAllKeysAndAllComponents() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String[] keys = {"k1", "k2", "k3"};
        for (String k : keys) {
            tracker.getOrCreate(k, System.currentTimeMillis());
        }

        Set<String> keySet = tracker.allKeys();
        Collection<Appender<String>> comps = tracker.allComponents();

        assertEquals(new HashSet<>(Arrays.asList(keys)), keySet);
        assertEquals(3, comps.size());
        for (Appender<String> a : comps) {
            assertTrue(a instanceof TestAppender);
        }
    }

    @Test
    public void testNopAppenderWarningLimit() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_NULL);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        int max = CoreConstants.MAX_ERROR_COUNT;
        for (int i = 0; i < max + 5; i++) {
            String key = "nop" + i;
            tracker.getOrCreate(key, System.currentTimeMillis());
        }

        // nopaWarningCount must never exceed MAX_ERROR_COUNT
        assertEquals(max, tracker.nopaWarningCount);

        // The status manager should contain exactly max error messages about NOPAppender creation
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        long count = sm.errors.stream().filter(m -> m.contains("Building NOPAppender")).count();
        assertEquals(max, count);
    }

    @Test
    public void testTimeoutAndMaxComponentsGettersSetters() {
        Context ctx = new SimpleContext();
        ConfigurableAppenderFactory factory = new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Behaviour.RETURN_APPENDER);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long newTimeout = 5000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());

        int newMax = 7;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents());
    }
}
