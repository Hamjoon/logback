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
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /** --------------------------------------------------------------
     *  Helper classes used only by the test suite
     *  -------------------------------------------------------------- */

    /** Minimal Context implementation – does nothing but satisfies the API */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return new DummyStatusManager(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal StatusManager – all methods are no‑ops */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public int getCount() { return 0; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1) {}
        @Override public void add(Status status, int i, String s, String s1, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, Throwable throwable) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, Throwable throwable) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, String s, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1) {}
        @Override public void add(Status status, String s, String s1, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2) {}
        @Override public void add(Status status, String s, String s1, String s2, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, Throwable throwable) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, Throwable throwable) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String[] strings) {}
        @Override public void add(Status status, String[] strings, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2) {}
        @Override public void add(Status status, String[] strings, String[] strings2, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, String[] strings7) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, String[] strings7, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, String[] strings7, String[] strings8) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, String[] strings7, String[] strings8, Throwable throwable) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, String[] strings7, String[] strings8, String[] strings9) {}
        @Override public void add(Status status, String[] strings, String[] strings2, String[] strings3, String[] strings4, String[] strings5, String[] strings6, String[] strings7, String[] strings8, String[] strings9, Throwable throwable) {}
        @Override public int size() { return 0; }
        @Override public int length() { return 0; }
        @Override public void setMaxSize(int i) {}
        @Override public int getMaxSize() { return 0; }
        @Override public void remove(Status status) {}
        @Override public void removeAll() {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, long l) {}
    }

    /** Simple concrete Appender used in tests */
    private static class SimpleAppender<E> extends AppenderBase<E> {
        @Override protected void append(E eventObject) { /* no‑op */ }
    }

    /** AppenderFactory that can be configured to succeed, return null or throw */
    private static class ConfigurableAppenderFactory<E> implements AppenderFactory<E> {
        enum Mode { SUCCESS, NULL, EXCEPTION }
        private final Mode mode;
        private final Context context;

        ConfigurableAppenderFactory(Mode mode, Context context) {
            this.mode = mode;
            this.context = context;
        }

        @Override
        public Appender<E> buildAppender(Context ctx, String discriminatingValue) throws JoranException {
            // we ignore the passed context and use the one supplied at construction
            switch (mode) {
                case SUCCESS:
                    SimpleAppender<E> app = new SimpleAppender<>();
                    app.setContext(context);
                    // do not start – tracker does not start it
                    return app;
                case NULL:
                    return null;
                case EXCEPTION:
                    throw new JoranException("Factory induced failure");
                default:
                    return null;
            }
        }
    }

    /** --------------------------------------------------------------
     *  1. List of public methods (including inherited) of AppenderTracker
     *  -------------------------------------------------------------- */
    // Inherited from AbstractComponentTracker (public):
    // int getComponentCount()
    // Appender<E> find(String key)
    // Appender<E> getOrCreate(String key, long timestamp)
    // void endOfLife(String key)
    // void removeStaleComponents(long now)
    // Set<String> allKeys()
    // Collection<Appender<E>> allComponents()
    // long getTimeout()
    // void setTimeout(long timeout)
    // int getMaxComponents()
    // void setMaxComponents(int maxComponents)

    // Declared in AppenderTracker (public):
    // AppenderTracker(Context context, AppenderFactory<E> appenderFactory)

    /** --------------------------------------------------------------
     *  2. Basic functionality tests
     *  -------------------------------------------------------------- */

    @Test
    public void testBuildComponentSuccess() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.SUCCESS, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        Appender<String> app = tracker.buildComponent("key1");
        assertNotNull("Appender should not be null", app);
        assertTrue("Should be instance of SimpleAppender", app instanceof SimpleAppender);
        // The appender returned by the factory is not started automatically
        assertFalse("Appender should not be started yet", ((LifeCycle) app).isStarted());
    }

    @Test
    public void testBuildComponentFactoryReturnsNullFallsBackToNOP() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.NULL, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        Appender<String> app = tracker.buildComponent("missingKey");
        assertNotNull("Fallback NOPAppender should be created", app);
        assertTrue("Fallback should be NOPAppender", app instanceof NOPAppender);
        assertTrue("NOPAppender should be started", ((LifeCycle) app).isStarted());

        // verify warning count incremented exactly once
        assertEquals(1, tracker.nopaWarningCount);
    }

    @Test
    public void testBuildComponentFactoryThrowsFallsBackToNOP() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.EXCEPTION, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        Appender<String> app = tracker.buildComponent("errorKey");
        assertNotNull("Fallback NOPAppender should be created after exception", app);
        assertTrue("Fallback should be NOPAppender", app instanceof NOPAppender);
        assertTrue("NOPAppender should be started", ((LifeCycle) app).isStarted());

        // warning count should be 1 (error logged + NOPAppender creation)
        assertEquals(1, tracker.nopaWarningCount);
    }

    /** --------------------------------------------------------------
     *  3. Edge case / limit tests
     *  -------------------------------------------------------------- */

    @Test
    public void testNopAppenderWarningLimit() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.EXCEPTION, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        int max = CoreConstants.MAX_ERROR_COUNT;
        // invoke buildComponent max+2 times to exceed the limit
        for (int i = 0; i < max + 2; i++) {
            tracker.buildComponent("key" + i);
        }
        // nopaWarningCount must never exceed MAX_ERROR_COUNT
        assertEquals(max, tracker.nopaWarningCount);
    }

    /** --------------------------------------------------------------
     *  4. Protected method tests (processPriorToRemoval, isComponentStale)
     *  -------------------------------------------------------------- */

    @Test
    public void testProcessPriorToRemovalStopsAppender() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.SUCCESS, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        SimpleAppender<String> app = new SimpleAppender<>();
        app.setContext(ctx);
        app.start();
        assertTrue("Appender should be started before removal", app.isStarted());

        // directly invoke the protected method (same package)
        tracker.processPriorToRemoval(app);
        assertFalse("Appender should be stopped after processPriorToRemoval", app.isStarted());
    }

    @Test
    public void testIsComponentStale() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.SUCCESS, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        SimpleAppender<String> started = new SimpleAppender<>();
        started.setContext(ctx);
        started.start();

        SimpleAppender<String> stopped = new SimpleAppender<>();
        stopped.setContext(ctx);
        // not started

        assertFalse("Started appender should not be stale", tracker.isComponentStale(started));
        assertTrue("Stopped appender should be stale", tracker.isComponentStale(stopped));
    }

    /** --------------------------------------------------------------
     *  5. Integration tests using the public API of AbstractComponentTracker
     *  -------------------------------------------------------------- */

    @Test
    public void testGetOrCreateCreatesAndFindRetrievesSameInstance() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.SUCCESS, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "myKey";
        long ts = System.currentTimeMillis();

        Appender<String> first = tracker.getOrCreate(key, ts);
        assertNotNull(first);
        assertEquals(1, tracker.getComponentCount());

        Appender<String> second = tracker.find(key);
        assertSame("find should return the same instance as getOrCreate", first, second);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testRemoveStaleComponentsPurgesStoppedAppenders() throws InterruptedException {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.SUCCESS, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "staleKey";
        long ts = System.currentTimeMillis();

        SimpleAppender<String> app = (SimpleAppender<String>) tracker.getOrCreate(key, ts);
        // start it, then stop to make it stale
        app.start();
        assertTrue(app.isStarted());
        app.stop();
        assertFalse(app.isStarted());

        // At this point componentCount is still 1 because tracker hasn't removed it yet
        assertEquals(1, tracker.getComponentCount());

        // invoke removal logic – we use current time; the tracker uses isComponentStale()
        tracker.removeStaleComponents(System.currentTimeMillis());

        // After removal, the stale component should be gone
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find(key));
    }

    /** --------------------------------------------------------------
     *  6. Edge case: null key handling (should behave like normal key, no NPE)
     *  -------------------------------------------------------------- */

    @Test
    public void testGetOrCreateWithNullKeyCreatesComponent() {
        Context ctx = new DummyContext();
        ConfigurableAppenderFactory<String> factory =
                new ConfigurableAppenderFactory<>(ConfigurableAppenderFactory.Mode.SUCCESS, ctx);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // According to AbstractComponentTracker contract, null keys are allowed (it will be stored as "null")
        Appender<String> app = tracker.getOrCreate(null, System.currentTimeMillis());
        assertNotNull("Component should be created even with null key", app);
        assertEquals(1, tracker.getComponentCount());

        // Retrieval with null key should return the same instance
        Appender<String> same = tracker.find(null);
        assertSame(app, same);
    }
}
