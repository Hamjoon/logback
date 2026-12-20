package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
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
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /* --------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     * -------------------------------------------------------------- */

    /** A very small {@link Context} implementation that records a few
     *  properties and a simple {@link StatusManager}. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final List<Status> statusList = new ArrayList<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() {
            return new StatusManager() {
                @Override public void add(Status status) { statusList.add(status); }
                @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg) {}
                @Override public void addError(String msg, Throwable ex) {}
                @Override public void add(Status status) {}
                @Override public void addAll(List<Status> statusList) {}
                @Override public void remove(Status status) {}
                @Override public void reset() {}
                @Override public void addListener(StatusListener listener) {}
                @Override public void removeListener(StatusListener listener) {}
                @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
            };
        }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple concrete {@link Appender} that records start/stop state. */
    static class SimpleAppender<E> extends AppenderBase<E> {
        private boolean started = false;

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override protected void append(E eventObject) {
            // No‑op – we only care about lifecycle in the tests.
        }
    }

    /** An {@link AppenderFactory} that always returns a fresh {@link SimpleAppender}. */
    static class SuccessfulAppenderFactory implements AppenderFactory<String> {
        @Override public Appender<String> buildAppender(Context context, String discriminatingValue) {
            SimpleAppender<String> app = new SimpleAppender<>();
            app.setContext(context);
            app.start();               // mimic a “real” appender that is already started
            return app;
        }
    }

    /** An {@link AppenderFactory} that always throws a {@link JoranException}. */
    static class FailingAppenderFactory implements AppenderFactory<String> {
        @Override public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            throw new JoranException("forced failure for key [" + discriminatingValue + "]");
        }
    }

    /** Subclass exposing the protected methods of {@link AppenderTracker} for testing. */
    static class TestableAppenderTracker extends AppenderTracker<String> {
        TestableAppenderTracker(Context ctx, AppenderFactory<String> factory) {
            super(ctx, factory);
        }
        public void invokeProcessPriorToRemoval(Appender<String> app) {
            processPriorToRemoval(app);
        }
        public Appender<String> invokeBuildComponent(String key) {
            return buildComponent(key);
        }
        public boolean invokeIsComponentStale(Appender<String> app) {
            return isComponentStale(app);
        }
        /** Helper to read the package‑private counter for warning messages. */
        public int getNopaWarningCount() {
            return super.nopaWarningCount;
        }
    }

    /* --------------------------------------------------------------
     *  1.  List of public methods (including inherited ones)
     * -------------------------------------------------------------- */
    // AppenderTracker:
    //   public AppenderTracker(Context context, AppenderFactory<E> appenderFactory)
    // Inherited from AbstractComponentTracker:
    //   public int getComponentCount()
    //   public synchronized C find(String key)
    //   public synchronized C getOrCreate(String key, long timestamp)
    //   public void endOfLife(String key)
    //   public synchronized void removeStaleComponents(long now)
    //   public Set<String> allKeys()
    //   public Collection<C> allComponents()
    //   public long getTimeout()
    //   public void setTimeout(long timeout)
    //   public int getMaxComponents()
    //   public void setMaxComponents(int maxComponents)

    /* --------------------------------------------------------------
     *  2.  Basic test cases for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesTracker() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        assertNotNull(tracker);
        // default component count should be zero
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testGetOrCreateCreatesComponent() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "testKey";
        Appender<String> app = tracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull(app);
        assertTrue(app instanceof SimpleAppender);
        assertEquals(1, tracker.getComponentCount());
        assertSame(app, tracker.find(key));
    }

    @Test
    public void testFindReturnsNullWhenAbsent() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        assertNull(tracker.find("non‑existent"));
    }

    @Test
    public void testEndOfLifeRemovesComponent() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "to‑remove";
        tracker.getOrCreate(key, System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find(key));
    }

    @Test
    public void testSetAndGetTimeout() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long original = tracker.getTimeout();
        long newTimeout = original + 5000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }

    @Test
    public void testSetAndGetMaxComponents() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        int original = tracker.getMaxComponents();
        tracker.setMaxComponents(original + 10);
        assertEquals(original + 10, tracker.getMaxComponents());
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests (protected methods)
     * -------------------------------------------------------------- */

    @Test
    public void testBuildComponentSuccessReturnsFactoryAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        Appender<String> app = tracker.invokeBuildComponent("goodKey");
        assertTrue(app instanceof SimpleAppender);
        assertTrue(app.isStarted());
    }

    @Test
    public void testBuildComponentFailureReturnsNOPAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new FailingAppenderFactory();
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        Appender<String> app = tracker.invokeBuildComponent("badKey");
        assertTrue(app instanceof NOPAppender);
        assertTrue(app.isStarted()); // NOPAppender is started in buildNOPAppender()
        assertEquals(1, tracker.getNopaWarningCount());
    }

    @Test
    public void testBuildComponentWithNullKeyFallsBackToNOPAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new FailingAppenderFactory();
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        Appender<String> app = tracker.invokeBuildComponent(null);
        assertTrue(app instanceof NOPAppender);
        assertEquals(1, tracker.getNopaWarningCount());
    }

    @Test
    public void testBuildNOPAppenderStopsLoggingAfterMaxErrorCount() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new FailingAppenderFactory();
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        int max = CoreConstants.MAX_ERROR_COUNT;
        // trigger more failures than the allowed max
        for (int i = 0; i < max + 2; i++) {
            tracker.invokeBuildComponent("key" + i);
        }
        // The counter must never exceed MAX_ERROR_COUNT
        assertEquals(max, tracker.getNopaWarningCount());
    }

    @Test
    public void testProcessPriorToRemovalStopsAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        SimpleAppender<String> app = new SimpleAppender<>();
        app.setContext(ctx);
        app.start();
        assertTrue(app.isStarted());

        tracker.invokeProcessPriorToRemoval(app);
        assertFalse(app.isStarted());
    }

    @Test
    public void testIsComponentStaleDetectsStoppedAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        SimpleAppender<String> running = new SimpleAppender<>();
        running.setContext(ctx);
        running.start();

        SimpleAppender<String> stopped = new SimpleAppender<>();
        stopped.setContext(ctx);
        // deliberately not started

        assertFalse(tracker.invokeIsComponentStale(running));
        assertTrue(tracker.invokeIsComponentStale(stopped));
    }

    @Test
    public void testRemoveStaleComponentsStopsAndRemovesAppenders() throws InterruptedException {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SuccessfulAppenderFactory();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "staleKey";
        SimpleAppender<String> app = (SimpleAppender<String>) tracker.getOrCreate(key, System.currentTimeMillis());
        assertTrue(app.isStarted());

        // Simulate staleness by stopping the appender manually
        app.stop();
        assertFalse(app.isStarted());

        // invoke removal logic
        tracker.removeStaleComponents(System.currentTimeMillis());

        // The component must have been removed
        assertNull(tracker.find(key));
        assertEquals(0, tracker.getComponentCount());
    }

    /* --------------------------------------------------------------
     *  4.  Comprehensive test covering typical usage + edge cases
     * -------------------------------------------------------------- */

    @Test
    public void testTypicalLifecycleWithMixedSuccessAndFailure() {
        Context ctx = new SimpleContext();
        // first two keys succeed, next three fail
        AppenderFactory<String> mixedFactory = new AppenderFactory<String>() {
            private int counter = 0;
            @Override public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
                counter++;
                if (counter <= 2) {
                    SimpleAppender<String> a = new SimpleAppender<>();
                    a.setContext(context);
                    a.start();
                    return a;
                } else {
                    throw new JoranException("forced");
                }
            }
        };
        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, mixedFactory);

        // success keys
        Appender<String> a1 = tracker.invokeBuildComponent("good1");
        Appender<String> a2 = tracker.invokeBuildComponent("good2");
        assertTrue(a1 instanceof SimpleAppender);
        assertTrue(a2 instanceof SimpleAppender);
        assertEquals(0, tracker.getNopaWarningCount());

        // failure keys – should yield NOPAppender and raise warning count
        Appender<String> n1 = tracker.invokeBuildComponent("bad1");
        Appender<String> n2 = tracker.invokeBuildComponent("bad2");
        Appender<String> n3 = tracker.invokeBuildComponent("bad3");
        assertTrue(n1 instanceof NOPAppender);
        assertTrue(n2 instanceof NOPAppender);
        assertTrue(n3 instanceof NOPAppender);
        assertEquals(3, tracker.getNopaWarningCount());

        // Verify that stale removal works for the NOPAppender (which is started)
        // First stop one of the successful appenders to make it stale
        ((SimpleAppender<String>) a1).stop();
        tracker.removeStaleComponents(System.currentTimeMillis());

        // a1 should be gone, a2 should remain
        assertNull(tracker.find("good1"));
        assertNotNull(tracker.find("good2"));
        // NOPAppenders stay because they are started (isComponentStale == false)
        assertNotNull(tracker.find("bad1"));
        assertEquals(3, tracker.getComponentCount()); // good2 + 3 NOP
    }
}
