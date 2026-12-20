package ch.qos.logback.core.sift;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.AppenderFactory;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /** --------------------------------------------------------------------
     *  Minimal Context implementation that records error messages.
     *  ----------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex);
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented as no‑ops or throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
    }

    /** --------------------------------------------------------------------
     *  Simple Appender implementation used for the happy‑path tests.
     *  ----------------------------------------------------------------- */
    private static class SimpleAppender<E> implements Appender<E>, LifeCycle, ContextAware, FilterAttachable<E> {

        private boolean started = false;
        private Context context;
        private String name;
        private final List<Filter<E>> filters = new ArrayList<>();

        // LifeCycle -------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // Appender ---------------------------------------------------------
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(E event) { /* no‑op */ }

        // ContextAware ----------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // FilterAttachable -------------------------------------------------
        @Override public void addFilter(Filter<E> newFilter) { filters.add(newFilter); }
        @Override public void clearAllFilters() { filters.clear(); }
        @Override public List<Filter<E>> getCopyOfAttachedFiltersList() { return new ArrayList<>(filters); }
        @Override public FilterReply getFilterChainDecision(E event) { return FilterReply.NEUTRAL; }
    }

    /** --------------------------------------------------------------------
     *  Test AppenderFactory that can be configured to:
     *   – return a concrete appender,
     *   – return null,
     *   – throw a JoranException.
     *  ----------------------------------------------------------------- */
    private static class TestAppenderFactory implements AppenderFactory<String> {

        private final Map<String, Appender<String>> appenderMap = new HashMap<>();
        private final Set<String> keysThatThrow = new HashSet<>();

        /** Register an appender that should be returned for the given key. */
        void register(String key, Appender<String> appender) {
            appenderMap.put(key, appender);
        }

        /** Register a key that will cause a JoranException to be thrown. */
        void registerExceptionKey(String key) {
            keysThatThrow.add(key);
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            if (keysThatThrow.contains(discriminatingValue)) {
                throw new JoranException("Simulated configuration error for key [" + discriminatingValue + "]");
            }
            return appenderMap.get(discriminatingValue); // may be null on purpose
        }
    }

    /** --------------------------------------------------------------------
     *  Helper to expose the protected methods of AppenderTracker for
     *  direct testing where needed.
     *  ----------------------------------------------------------------- */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context context, AppenderFactory<E> factory) {
            super(context, factory);
        }

        // expose protected methods
        void invokeProcessPriorToRemoval(Appender<E> appender) {
            super.processPriorToRemoval(appender);
        }

        boolean invokeIsComponentStale(Appender<E> appender) {
            return super.isComponentStale(appender);
        }
    }

    // -----------------------------------------------------------------
    // 1. Happy‑path: a real appender is created, becomes stale and is removed.
    // -----------------------------------------------------------------
    @Test
    public void testCreateAndRemoveStaleAppender() {
        TestContext context = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory();

        SimpleAppender<String> appender = new SimpleAppender<>();
        factory.register("goodKey", appender);

        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);

        // create (or retrieve) the component
        Appender<String> created = tracker.getOrCreate("goodKey", System.currentTimeMillis());
        assertSame("Factory should have supplied our SimpleAppender", appender, created);
        assertEquals(1, tracker.getComponentCount());

        // the appender is not started automatically – start it manually
        ((LifeCycle) created).start();
        assertTrue(created.isStarted());

        // now stop it => it becomes stale
        ((LifeCycle) created).stop();
        assertFalse(created.isStarted());

        // remove stale components; this should invoke processPriorToRemoval (stop again)
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertEquals("Stale component should have been removed", 0, tracker.getComponentCount());
        assertNull("find should return null after removal", tracker.find("goodKey"));
    }

    // -----------------------------------------------------------------
    // 2. Factory throws JoranException – tracker must create a NOPAppender
    //    and increase the warning counter only up to MAX_ERROR_COUNT.
    // -----------------------------------------------------------------
    @Test
    public void testFactoryExceptionCreatesNOPAppender() {
        TestContext context = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        factory.registerExceptionKey("badKey");

        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);

        Appender<String> created = tracker.getOrCreate("badKey", System.currentTimeMillis());

        assertTrue("When factory throws, a NOPAppender must be built",
                created instanceof NOPAppender);
        assertTrue("NOPAppender is started by the tracker", created.isStarted());

        // The warning counter should have been incremented exactly once
        assertEquals(1, tracker.nopaWarningCount);
        assertEquals(1, context.errorMessages.size());
        assertThat(context.errorMessages.get(0),
                org.hamcrest.Matchers.containsString("Building NOPAppender"));
    }

    // -----------------------------------------------------------------
    // 3. Factory returns null – also results in a NOPAppender.
    //    Verify that the warning limit (MAX_ERROR_COUNT) is respected.
    // -----------------------------------------------------------------
    @Test
    public void testFactoryReturnsNullCreatesNOPAppenderAndRespectsMaxErrorCount() {
        TestContext context = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory(); // no registration → returns null

        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);

        int max = CoreConstants.MAX_ERROR_COUNT;
        for (int i = 0; i < max + 2; i++) {
            String key = "nullKey-" + i;
            Appender<String> created = tracker.getOrCreate(key, System.currentTimeMillis());
            assertTrue(created instanceof NOPAppender);
            assertTrue(created.isStarted());
        }

        // nopaWarningCount must never exceed MAX_ERROR_COUNT
        assertEquals("Warning count must be capped at CoreConstants.MAX_ERROR_COUNT",
                max, tracker.nopaWarningCount);
        // The context should have received exactly MAX_ERROR_COUNT error messages
        assertEquals(max, context.errorMessages.size());
    }

    // -----------------------------------------------------------------
    // 4. Directly test the protected helpers via the Testable subclass.
    // -----------------------------------------------------------------
    @Test
    public void testProcessPriorToRemovalStopsAppender() {
        TestContext context = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory();

        SimpleAppender<String> appender = new SimpleAppender<>();
        appender.start(); // ensure it is started
        assertTrue(appender.isStarted());

        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);
        tracker.invokeProcessPriorToRemoval(appender);
        assertFalse("processPriorToRemoval must stop the appender", appender.isStarted());
    }

    @Test
    public void testIsComponentStaleBehaviour() {
        TestContext context = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory();

        SimpleAppender<String> startedAppender = new SimpleAppender<>();
        SimpleAppender<String> stoppedAppender = new SimpleAppender<>();

        startedAppender.start();
        stoppedAppender.stop();

        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);

        assertFalse("A started appender is not stale",
                tracker.invokeIsComponentStale(startedAppender));
        assertTrue("A stopped appender is stale",
                tracker.invokeIsComponentStale(stoppedAppender));
    }

    // -----------------------------------------------------------------
    // 5. Verify that find() works after a component has been created.
    // -----------------------------------------------------------------
    @Test
    public void testFindReturnsExistingComponent() {
        TestContext context = new TestContext();
        TestAppenderFactory factory = new TestAppenderFactory();

        SimpleAppender<String> appender = new SimpleAppender<>();
        factory.register("lookupKey", appender);

        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);

        // First call creates the component
        tracker.getOrCreate("lookupKey", System.currentTimeMillis());

        // Subsequent find should return the same instance
        Appender<String> found = tracker.find("lookupKey");
        assertSame("find must return the component previously created", appender, found);
    }
}
