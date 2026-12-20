package ch.qos.logback.core.sift;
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
import ch.qos.logback.core.AppenderBase;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /** -----------------------------------------------------------------
     *  Minimal in‑memory implementation of {@link Context}. Only the
     *  methods required by the tests are implemented.
     *  ----------------------------------------------------------------- */
    static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private String name = "simple";
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newCachedThreadPool(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // The remaining Context methods are not used by the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg, Throwable ex, int level) {}
        @Override public void addWarn(String msg, Throwable ex, int level) {}
        @Override public void addError(String msg, Throwable ex, int level) {}
    }

    /** -----------------------------------------------------------------
     *  Very small {@link StatusManager} implementation – all methods are
     *  no‑ops.  It exists only so that {@link ContextAwareImpl} can call
     *  {@code addError(...)} without throwing NPE.
     *  ----------------------------------------------------------------- */
    static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int level) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int skip) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void clear() {}
    }

    /** -----------------------------------------------------------------
     *  Simple concrete {@link Appender} used by the tests.
     *  ----------------------------------------------------------------- */
    static class TestAppender<E> extends AppenderBase<E> {
        private String name;

        @Override public void start() { super.start(); }
        @Override public void stop() { super.stop(); }
        @Override public boolean isStarted() { return super.isStarted(); }
        @Override protected void append(E eventObject) { /* no‑op */ }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
    }

    /** -----------------------------------------------------------------
     *  Factory that can be instructed to either return a real appender
     *  or to throw a {@link JoranException}.
     *  ----------------------------------------------------------------- */
    static class SwitchableAppenderFactory<E> implements AppenderFactory<E> {
        private final boolean shouldFail;
        private final TestAppender<E> appenderToReturn;

        SwitchableAppenderFactory(boolean shouldFail, TestAppender<E> appender) {
            this.shouldFail = shouldFail;
            this.appenderToReturn = appender;
        }

        @Override
        public Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException {
            if (shouldFail) {
                throw new JoranException("factory failure");
            }
            if (appenderToReturn != null) {
                appenderToReturn.setContext(context);
                appenderToReturn.setName(discriminatingValue);
                appenderToReturn.start();
                return appenderToReturn;
            }
            return null;
        }
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    /** ---------------------------------------------------------------
     *  1. Successful creation – the factory returns a real appender.
     *  --------------------------------------------------------------- */
    @Test
    public void testBuildComponentSuccess() {
        TestAppender<String> realAppender = new TestAppender<>();
        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, realAppender);
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        String key = "goodKey";
        Appender<String> obtained = tracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull("Appender should be created", obtained);
        assertTrue("Returned instance must be the real TestAppender", obtained instanceof TestAppender);
        assertEquals("Appender name must match the key", key, obtained.getName());

        // No NOPAppender was needed, therefore the warning counter stays at 0.
        assertEquals(0, tracker.nopaWarningCount);
    }

    /** ---------------------------------------------------------------
     *  2. Factory throws → fallback to NOPAppender, warning counter
     *     increments (but never exceeds CoreConstants.MAX_ERROR_COUNT).
     *  --------------------------------------------------------------- */
    @Test
    public void testBuildComponentFailureFallsBackToNOP() {
        SwitchableAppenderFactory<String> failingFactory = new SwitchableAppenderFactory<>(true, null);
        AppenderTracker<String> tracker = new AppenderTracker<>(context, failingFactory);

        String key = "badKey";
        Appender<String> obtained = tracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull("Fallback NOPAppender must be returned", obtained);
        assertTrue("Returned instance must be a NOPAppender", obtained instanceof NOPAppender);
        assertTrue("NOPAppender must be started", ((LifeCycle) obtained).isStarted());

        // The warning counter must have been incremented exactly once.
        assertEquals(1, tracker.nopaWarningCount);
    }

    /** ---------------------------------------------------------------
     *  3. Verify that the warning counter never exceeds the global limit.
     *  --------------------------------------------------------------- */
    @Test
    public void testNopWarningLimit() {
        SwitchableAppenderFactory<String> failingFactory = new SwitchableAppenderFactory<>(true, null);
        AppenderTracker<String> tracker = new AppenderTracker<>(context, failingFactory);

        int limit = CoreConstants.MAX_ERROR_COUNT;
        for (int i = 0; i < limit + 3; i++) {
            tracker.getOrCreate("key-" + i, System.currentTimeMillis());
        }

        assertEquals("Warning counter must not exceed MAX_ERROR_COUNT",
                limit, tracker.nopaWarningCount);
    }

    /** ---------------------------------------------------------------
     *  4. isComponentStale returns true when the appender is stopped.
     *  --------------------------------------------------------------- */
    @Test
    public void testIsComponentStale() {
        TestAppender<String> app = new TestAppender<>();
        app.setContext(context);
        app.setName("staleTest");
        app.start();

        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, app);
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        // freshly created – not stale
        assertFalse("Freshly started appender must not be stale", tracker.isComponentStale(app));

        // stop it – now it should be considered stale
        app.stop();
        assertTrue("Stopped appender must be regarded as stale", tracker.isComponentStale(app));
    }

    /** ---------------------------------------------------------------
     *  5. removeStaleComponents must stop the appender (processPriorToRemoval)
     *     and erase it from the map.
     *  --------------------------------------------------------------- */
    @Test
    public void testRemoveStaleComponentsStopsAndRemoves() {
        TestAppender<String> app = new TestAppender<>();
        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, app);
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        String key = "toBeRemoved";
        tracker.getOrCreate(key, System.currentTimeMillis());

        // make the component stale
        Appender<String> stored = tracker.find(key);
        assertNotNull(stored);
        ((LifeCycle) stored).stop(); // now stale

        tracker.removeStaleComponents(System.currentTimeMillis());

        assertNull("Component should be removed after being stale", tracker.find(key));
        assertEquals("Component count must be zero after removal", 0, tracker.getComponentCount());
        assertTrue("processPriorToRemoval must have stopped the appender",
                ((LifeCycle) stored).isStarted() == false);
    }

    /** ---------------------------------------------------------------
     *  6. endOfLife must remove the component immediately.
     *  --------------------------------------------------------------- */
    @Test
    public void testEndOfLifeRemovesComponent() {
        TestAppender<String> app = new TestAppender<>();
        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, app);
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        String key = "endOfLifeKey";
        tracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull("Component must exist before endOfLife", tracker.find(key));
        tracker.endOfLife(key);
        assertNull("Component must be gone after endOfLife", tracker.find(key));
    }

    /** ---------------------------------------------------------------
     *  7. allKeys / allComponents reflect the current registry state.
     *  --------------------------------------------------------------- */
    @Test
    public void testAllKeysAndAllComponents() {
        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, new TestAppender<>());
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        String[] keys = {"k1", "k2", "k3"};
        for (String k : keys) {
            tracker.getOrCreate(k, System.currentTimeMillis());
        }

        Set<String> keySet = tracker.allKeys();
        Collection<Appender<String>> comps = tracker.allComponents();

        assertEquals("All created keys must be reported", new HashSet<>(Arrays.asList(keys)), keySet);
        assertEquals("Number of components must match number of keys", keys.length, comps.size());
        for (Appender<String> a : comps) {
            assertTrue("Each component must be started", ((LifeCycle) a).isStarted());
        }
    }

    /** ---------------------------------------------------------------
     *  8. Getter / setter for timeout and maxComponents work.
     *  --------------------------------------------------------------- */
    @Test
    public void testTimeoutAndMaxComponentsAccessors() {
        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, new TestAppender<>());
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        long newTimeout = 12345L;
        int newMax = 7;

        tracker.setTimeout(newTimeout);
        tracker.setMaxComponents(newMax);

        assertEquals("Timeout getter must return the value set", newTimeout, tracker.getTimeout());
        assertEquals("MaxComponents getter must return the value set", newMax, tracker.getMaxComponents());
    }

    /** ---------------------------------------------------------------
     *  9. Verify that find returns null for unknown keys.
     *  --------------------------------------------------------------- */
    @Test
    public void testFindUnknownKeyReturnsNull() {
        SwitchableAppenderFactory<String> factory = new SwitchableAppenderFactory<>(false, new TestAppender<>());
        AppenderTracker<String> tracker = new AppenderTracker<>(context, factory);

        assertNull("Finding a never‑created key must return null", tracker.find("nonexistent"));
    }
}
