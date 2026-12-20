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
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;

public class AppenderTrackerTest {

    /* -------------------------------------------------------------
     *  Helper implementations used only by the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods needed by the
     *  tracker are provided.  All other methods return harmless defaults. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "test-context"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return this; }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // -----------------------------------------------------------------
        // The remaining methods are from PropertyContainer – they are not used
        // by the tracker, so we give them empty implementations.
        // -----------------------------------------------------------------
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg, Object... args) {}
    }

    /** Very small {@link StatusManager} implementation – it merely stores
     *  the statuses in a list so the test can inspect them if needed. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public void addInfo(Status status) { statuses.add(status); }
        @Override public void addWarn(Status status) { statuses.add(status); }
        @Override public void addError(Status status) { statuses.add(status); }
        @Override public void addAll(List<Status> list) { statuses.addAll(list); }
        @Override public void addAll(StatusManager other) { statuses.addAll(other.getCopyOfStatusList()); }
        @Override public void addAll(StatusManager other, int i) { statuses.addAll(other.getCopyOfStatusList()); }
        @Override public void addInfo(Status status, int i) { statuses.add(status); }
        @Override public void addWarn(Status status, int i) { statuses.add(status); }
        @Override public void addError(Status status, int i) { statuses.add(status); }
        @Override public void addInfo(Status status, int i, int j) { statuses.add(status); }
        @Override public void addWarn(Status status, int i, int j) { statuses.add(status); }
        @Override public void addError(Status status, int i, int j) { statuses.add(status); }
        @Override public void addInfo(Status status, int i, int j, int k) { statuses.add(status); }
        @Override public void addWarn(Status status, int i, int j, int k) { statuses.add(status); }
        @Override public void addError(Status status, int i, int j, int k) { statuses.add(status); }
        @Override public void addInfo(Status status, int i, int j, int k, int l) { statuses.add(status); }
        @Override public void addWarn(Status status, int i, int j, int k, int l) { statuses.add(status); }
        @Override public void addError(Status status, int i, int j, int k, int l) { statuses.add(status); }
        @Override public void addInfo(Status status, int i, int j, int k, int l, int m) { statuses.add(status); }
        @Override public void addWarn(Status status, int i, int j, int k, int l, int m) { statuses.add(status); }
        @Override public void addError(Status status, int i, int j, int k, int l, int m) { statuses.add(status); }
        @Override public void addInfo(Status status, int i, int j, int k, int l, int m, int n) { statuses.add(status); }
        @Override public void addWarn(Status status, int i, int j, int k, int l, int m, int n) { statuses.add(status); }
        @Override public void addError(Status status, int i, int j, int k, int l, int m, int n) { statuses.add(status); }
    }

    /** A simple {@link Appender} that records whether {@code start()} and
     *  {@code stop()} have been called.  It does not actually append anything. */
    static class TestAppender extends AppenderBase<String> {
        private boolean started = false;
        private boolean stopped = false;

        @Override public void start() { started = true; super.start(); }

        @Override public void stop() { stopped = true; super.stop(); }

        @Override public boolean isStarted() { return started && !stopped; }

        @Override protected void append(String eventObject) { /* no‑op */ }

        boolean wasStopped() { return stopped; }
    }

    /** {@link AppenderFactory} used by the tests.  Its behaviour is driven by
     *  the discriminating value (the key):
     *  <ul>
     *    <li>"good"      → returns a freshly created {@link TestAppender}</li>
     *    <li>"null"      → returns {@code null} (triggers NOPAppender fallback)</li>
     *    <li>"exception" → throws {@link JoranException}</li>
     *    <li>any other  → returns a {@link TestAppender}</li>
     *  </ul> */
    static class TestAppenderFactory implements AppenderFactory<String> {

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue)
                throws JoranException {
            switch (discriminatingValue) {
                case "good":
                    TestAppender a = new TestAppender();
                    a.setContext(context);
                    a.start();
                    return a;
                case "null":
                    return null;
                case "exception":
                    throw new JoranException("forced exception for key=" + discriminatingValue);
                default:
                    TestAppender d = new TestAppender();
                    d.setContext(context);
                    d.start();
                    return d;
            }
        }
    }

    /* -------------------------------------------------------------
     *  Helper to read the package‑private field nopaWarningCount
     * ------------------------------------------------------------- */
    private int getNopaWarningCount(AppenderTracker<String> tracker) throws Exception {
        java.lang.reflect.Field f = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        f.setAccessible(true);
        return f.getInt(tracker);
    }

    /* -------------------------------------------------------------
     *  The actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testGetOrCreateCreatesAndCachesAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // first call -> creates a TestAppender
        Appender<String> a1 = tracker.getOrCreate("good", System.currentTimeMillis());
        assertNotNull(a1);
        assertThat(a1, instanceOf(TestAppender.class));
        assertEquals(1, tracker.getComponentCount());

        // second call with same key -> returns the same instance, count unchanged
        Appender<String> a2 = tracker.getOrCreate("good", System.currentTimeMillis());
        assertSame(a1, a2);
        assertEquals(1, tracker.getComponentCount());

        // verify that the key is present in the key set
        assertThat(tracker.allKeys(), contains("good"));
        assertThat(tracker.allComponents(), contains(a1));
    }

    @Test
    public void testBuildComponentFallsBackToNOPAppenderWhenFactoryReturnsNull() throws Exception {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // key "null" forces the factory to return null → NOPAppender should be built
        Appender<String> a = tracker.getOrCreate("null", System.currentTimeMillis());
        assertNotNull(a);
        assertThat(a, instanceOf(NOPAppender.class));
        assertTrue(a.isStarted());

        // the warning counter must have been incremented once
        assertEquals(1, getNopaWarningCount(tracker));
    }

    @Test
    public void testBuildComponentFallsBackToNOPAppenderWhenFactoryThrowsException() throws Exception {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // key "exception" forces a JoranException → NOPAppender should be built
        Appender<String> a = tracker.getOrCreate("exception", System.currentTimeMillis());
        assertNotNull(a);
        assertThat(a, instanceOf(NOPAppender.class));
        assertTrue(a.isStarted());

        // warning counter must have been incremented (now 1)
        assertEquals(1, getNopaWarningCount(tracker));
    }

    @Test
    public void testNopaWarningCountStopsIncreasingAfterMaxErrorCount() throws Exception {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        int max = CoreConstants.MAX_ERROR_COUNT;
        // invoke a failing key (exception) max+2 times
        for (int i = 0; i < max + 2; i++) {
            String key = "exception-" + i;
            tracker.getOrCreate(key, System.currentTimeMillis());
        }

        // the internal counter must never exceed CoreConstants.MAX_ERROR_COUNT
        assertEquals(max, getNopaWarningCount(tracker));
    }

    @Test
    public void testRemoveStaleComponentsStopsAndRemovesAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // create a good appender and then stop it manually (making it stale)
        TestAppender app = (TestAppender) tracker.getOrCreate("good", System.currentTimeMillis());
        assertTrue(app.isStarted());

        // make it stale
        app.stop();
        assertFalse(app.isStarted());

        // invoke stale removal
        tracker.removeStaleComponents(System.currentTimeMillis());

        // the component must have been removed
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find("good"));
        assertThat(tracker.allKeys(), not(hasItem("good")));
    }

    @Test
    public void testEndOfLifeRemovesComponentImmediately() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("good", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        // end of life for the key
        tracker.endOfLife("good");

        // component must be gone
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find("good"));
    }

    @Test
    public void testSetAndGetTimeoutAndMaxComponents() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // default values are defined in the super‑interface; we just verify that
        // the setters actually change the stored values.
        long newTimeout = 12345L;
        int newMax = 99;

        tracker.setTimeout(newTimeout);
        tracker.setMaxComponents(newMax);

        assertEquals(newTimeout, tracker.getTimeout());
        assertEquals(newMax, tracker.getMaxComponents());
    }

    @Test
    public void testFindReturnsNullWhenKeyIsAbsent() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        assertNull(tracker.find("non‑existent"));
    }

    @Test
    public void testAllKeysAndAllComponentsReflectCurrentState() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new TestAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("good", System.currentTimeMillis());
        tracker.getOrCreate("another", System.currentTimeMillis());

        Set<String> keys = tracker.allKeys();
        Collection<Appender<String>> comps = tracker.allComponents();

        assertThat(keys, containsInAnyOrder("good", "another"));
        assertThat(comps, hasSize(2));
        for (Appender<String> a : comps) {
            assertTrue(a.isStarted());
        }
    }
}
