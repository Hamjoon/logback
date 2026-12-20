package ch.qos.logback.core.sift;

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
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link AppenderTracker}.
 *
 * The tests use simple concrete implementations of {@link Context},
 * {@link AppenderFactory} and {@link Appender} that are defined as inner
 * classes. No external mocking frameworks are used, complying with the
 * requirement to construct real objects only.
 */
public class AppenderTrackerTest {

    /* -------------------------------------------------------------
     * Helper / stub implementations
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation that satisfies the
     * contract required by {@link AppenderTracker}. Most methods return
     * dummy values; the only interesting part is a {@link TestStatusManager}
     * that records error messages for potential inspection.
     */
    static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configLock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // Methods from PropertyContainer (inherited by Context) – not needed for tests
        @Override public void setProperty(String key, String value) { putProperty(key, value); }
        @Override public String getProperty(String key, String defaultValue) { return propertyMap.getOrDefault(key, defaultValue); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(msg, ex)); }
    }

    /** Simple {@link Status} implementation used by {@link TestContext}. */
    static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        SimpleStatus(String message) { this(message, null); }
        SimpleStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
    }

    /** Minimal {@link StatusManager} that just records statuses. */
    static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();
        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, String s) { add(status); }
        @Override public void add(Status status, Throwable throwable) { add(status); }
        @Override public void add(Status status, String s, Throwable throwable) { add(status); }
        @Override public void addInfo(String s) { add(new SimpleStatus(s)); }
        @Override public void addInfo(String s, Throwable throwable) { add(new SimpleStatus(s, throwable)); }
        @Override public void addWarn(String s) { add(new SimpleStatus(s)); }
        @Override public void addWarn(String s, Throwable throwable) { add(new SimpleStatus(s, throwable)); }
        @Override public void addError(String s) { add(new SimpleStatus(s)); }
        @Override public void addError(String s, Throwable throwable) { add(new SimpleStatus(s, throwable)); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void addInfo(Status status, int i) { add(status); }
        @Override public void addWarn(Status status, int i) { add(status); }
        @Override public void addError(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, int i1) { add(status); }
        @Override public void add(Status status, String s, int i) { add(status); }
        @Override public void add(Status status, Throwable throwable, int i) { add(status); }
        @Override public void add(Status status, String s, Throwable throwable, int i) { add(status); }
        @Override public void addInfo(Status status, String s) { add(status); }
        @Override public void addInfo(Status status, String s, Throwable throwable) { add(status); }
        @Override public void addWarn(Status status, String s) { add(status); }
        @Override public void addWarn(Status status, String s, Throwable throwable) { add(status); }
        @Override public void addError(Status status, String s) { add(status); }
        @Override public void addError(Status status, String s, Throwable throwable) { add(status); }
        @Override public void addInfo(Status status, String s, int i) { add(status); }
        @Override public void addWarn(Status status, String s, int i) { add(status); }
        @Override public void addError(Status status, String s, int i) { add(status); }
        @Override public void addInfo(Status status, String s, Throwable throwable, int i) { add(status); }
        @Override public void addWarn(Status status, String s, Throwable throwable, int i) { add(status); }
        @Override public void addError(Status status, String s, Throwable throwable, int i) { add(status); }
        @Override public void addInfo(Status status, String s, Throwable throwable, int i, int i1) { add(status); }
        @Override public void addWarn(Status status, String s, Throwable throwable, int i, int i1) { add(status); }
        @Override public void addError(Status status, String s, Throwable throwable, int i, int i1) { add(status); }
        @Override public List<Status> getCopyOfStatusList(int i) { return getCopyOfStatusList(); }
        @Override public void clear() { statuses.clear(); }
        @Override public void add(Status status, int i, int i1, int i2) { add(status); }
        @Override public void add(Status status, String s, int i, int i1) { add(status); }
        @Override public void add(Status status, Throwable throwable, int i, int i1) { add(status); }
        @Override public void add(Status status, String s, Throwable throwable, int i, int i1) { add(status); }
    }

    /** Simple {@link AppenderFactory} used to control the behaviour of the tracker. */
    static class TestAppenderFactory implements AppenderFactory<String> {
        private final Appender<String> appenderToReturn;
        private final boolean shouldThrow;

        TestAppenderFactory(Appender<String> appenderToReturn, boolean shouldThrow) {
            this.appenderToReturn = appenderToReturn;
            this.shouldThrow = shouldThrow;
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            if (shouldThrow) {
                throw new JoranException("forced exception");
            }
            return appenderToReturn;
        }
    }

    /** Minimal concrete {@link Appender} that records start/stop calls. */
    static class TestAppender extends AppenderBase<String> {
        private boolean stopped = false;

        @Override
        protected void append(String eventObject) {
            // no‑op – this appender does nothing
        }

        @Override
        public void start() {
            super.start(); // sets started flag in AppenderBase
        }

        @Override
        public void stop() {
            stopped = true;
            super.stop();
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    /* -------------------------------------------------------------
     * 1. List of public methods (including inherited ones)
     * ------------------------------------------------------------- */
    // Constructor:
    // public AppenderTracker(Context context, AppenderFactory<E> appenderFactory)

    // Inherited from ComponentTracker / AbstractComponentTracker:
    // public int getComponentCount()
    // public Appender<E> find(String key)
    // public Appender<E> getOrCreate(String key, long timestamp)
    // public void endOfLife(String key)
    // public void removeStaleComponents(long now)
    // public Set<String> allKeys()
    // public Collection<Appender<E>> allComponents()
    // public long getTimeout()
    // public void setTimeout(long timeout)
    // public int getMaxComponents()
    // public void setMaxComponents(int maxComponents)

    /* -------------------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorInitialisesFields() throws Exception {
        TestContext ctx = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // Verify that the private fields are correctly set using reflection
        Field contextField = AppenderTracker.class.getDeclaredField("context");
        contextField.setAccessible(true);
        assertSame(ctx, contextField.get(tracker));

        Field factoryField = AppenderTracker.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        assertSame(factory, factoryField.get(tracker));
    }

    @Test
    public void testGetOrCreateCreatesAndStartsAppender() {
        TestContext ctx = new TestContext();
        TestAppender testAppender = new TestAppender();
        TestAppenderFactory factory = new TestAppenderFactory(testAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long ts = System.currentTimeMillis();
        Appender<String> app = tracker.getOrCreate("key1", ts);
        assertNotNull(app);
        assertTrue(app.isStarted());
        assertEquals(1, tracker.getComponentCount());

        // Subsequent call with same key returns the same instance
        Appender<String> same = tracker.getOrCreate("key1", ts);
        assertSame(app, same);
    }

    @Test
    public void testFindReturnsAppenderIfPresent() {
        TestContext ctx = new TestContext();
        TestAppender testAppender = new TestAppender();
        TestAppenderFactory factory = new TestAppenderFactory(testAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("myKey", System.currentTimeMillis());
        Appender<String> found = tracker.find("myKey");
        assertNotNull(found);
        assertSame(testAppender, found);
    }

    @Test
    public void testFindReturnsNullWhenAbsent() {
        TestContext ctx = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        assertNull(tracker.find("nonexistent"));
    }

    @Test
    public void testEndOfLifeRemovesAppender() {
        TestContext ctx = new TestContext();
        TestAppender testAppender = new TestAppender();
        TestAppenderFactory factory = new TestAppenderFactory(testAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("toRemove", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife("toRemove");
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.allKeys().isEmpty());
    }

    @Test
    public void testRemoveStaleComponentsStopsAndRemoves() throws Exception {
        TestContext ctx = new TestContext();
        TestAppender testAppender = new TestAppender();
        TestAppenderFactory factory = new TestAppenderFactory(testAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("staleKey", System.currentTimeMillis());
        // Manually stop the appender to make it stale
        testAppender.stop();

        // invoke protected removeStaleComponents via the public method
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.allKeys().isEmpty());
        assertTrue(testAppender.isStopped());
    }

    @Test
    public void testSetAndGetTimeout() {
        TestContext ctx = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long newTimeout = 12345L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }

    @Test
    public void testSetAndGetMaxComponents() {
        TestContext ctx = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        int max = 7;
        tracker.setMaxComponents(max);
        assertEquals(max, tracker.getMaxComponents());
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testBuildComponentWhenFactoryThrowsCreatesNOPAppender() throws Exception {
        TestContext ctx = new TestContext();
        TestAppenderFactory throwingFactory = new TestAppenderFactory(null, true);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, throwingFactory);

        Appender<String> app = tracker.getOrCreate("badKey", System.currentTimeMillis());
        assertNotNull(app);
        assertTrue(app instanceof NOPAppender);
        // Verify that the NOPAppender is started
        assertTrue(app.isStarted());

        // nopaWarningCount should have been increased once
        Field warningField = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        warningField.setAccessible(true);
        int count = (int) warningField.get(tracker);
        assertEquals(1, count);
    }

    @Test
    public void testBuildComponentWhenFactoryReturnsNullCreatesNOPAppender() throws Exception {
        TestContext ctx = new TestContext();
        TestAppenderFactory nullFactory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, nullFactory);

        Appender<String> app = tracker.getOrCreate("nullKey", System.currentTimeMillis());
        assertNotNull(app);
        assertTrue(app instanceof NOPAppender);
        assertTrue(app.isStarted());

        Field warningField = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        warningField.setAccessible(true);
        int count = (int) warningField.get(tracker);
        assertEquals(1, count);
    }

    @Test
    public void testNopAppenderWarningCountStopsAfterMaxErrorCount() throws Exception {
        TestContext ctx = new TestContext();
        TestAppenderFactory nullFactory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, nullFactory);

        int max = CoreConstants.MAX_ERROR_COUNT;
        for (int i = 0; i < max + 5; i++) {
            tracker.getOrCreate("key-" + i, System.currentTimeMillis());
        }

        Field warningField = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        warningField.setAccessible(true);
        int count = (int) warningField.get(tracker);
        assertEquals(max, count);
    }

    @Test
    public void testProcessPriorToRemovalStopsAppender() throws Exception {
        TestContext ctx = new TestContext();
        TestAppender testAppender = new TestAppender();
        TestAppenderFactory factory = new TestAppenderFactory(testAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // Obtain a reference to the protected method via reflection
        java.lang.reflect.Method method = AppenderTracker.class.getDeclaredMethod("processPriorToRemoval", Appender.class);
        method.setAccessible(true);
        method.invoke(tracker, testAppender);

        assertTrue(testAppender.isStopped());
    }

    @Test
    public void testIsComponentStaleReturnsTrueWhenAppenderNotStarted() throws Exception {
        TestContext ctx = new TestContext();
        // Create an appender that we never start
        TestAppender testAppender = new TestAppender();
        // Ensure it is not started
        assertFalse(testAppender.isStarted());

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, null);

        java.lang.reflect.Method method = AppenderTracker.class.getDeclaredMethod("isComponentStale", Appender.class);
        method.setAccessible(true);
        boolean stale = (boolean) method.invoke(tracker, testAppender);
        assertTrue(stale);
    }

    @Test
    public void testAllKeysAndAllComponentsReflectCurrentState() {
        TestContext ctx = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(new TestAppender(), false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("k1", System.currentTimeMillis());
        tracker.getOrCreate("k2", System.currentTimeMillis());

        Set<String> keys = tracker.allKeys();
        Collection<Appender<String>> comps = tracker.allComponents();

        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("k1", "k2")));
        assertEquals(2, comps.size());
    }

    @Test
    public void testGetOrCreateWithNullKeyDoesNotThrow() {
        // The underlying AbstractComponentTracker does not explicitly forbid null,
        // but we verify that the tracker handles it gracefully (returns null).
        TestContext ctx = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(null, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        assertNull(tracker.find(null));
        assertNull(tracker.getOrCreate(null, System.currentTimeMillis()));
    }
}
