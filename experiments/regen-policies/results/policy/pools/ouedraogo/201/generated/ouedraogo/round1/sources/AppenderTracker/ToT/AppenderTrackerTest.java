package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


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
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderTracker}.
 *
 * The tests are written without any external mocking framework – every
 * required collaborator is a tiny concrete implementation that lives inside
 * this test class.  The only “dynamic” implementation is a {@link Proxy}
 * based {@link StatusManager} stub that safely accepts any method call.
 */
public class AppenderTrackerTest {

    /* -------------------------------------------------------------
     * Helper concrete classes required for the test harness
     * ------------------------------------------------------------- */

    /** Very small {@link Appender} implementation that records its lifecycle. */
    private static class TestAppender extends AppenderBase<String> {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
            super.start();
        }

        @Override
        public void stop() {
            started = false;
            super.stop();
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        protected void append(String eventObject) {
            // no‑op – we never actually log anything in the tests
        }
    }

    /**
     * A {@link AppenderFactory} that can be instructed to return a concrete
     * {@link Appender}, to return {@code null} or to throw a {@link JoranException}.
     */
    private static class ControllableAppenderFactory implements AppenderFactory<String> {
        enum Behaviour { RETURN_APPENDER, RETURN_NULL, THROW_EXCEPTION }

        private final Behaviour behaviour;
        private final Appender<String> appenderToReturn; // used when behaviour == RETURN_APPENDER

        ControllableAppenderFactory(Behaviour behaviour, Appender<String> appender) {
            this.behaviour = behaviour;
            this.appenderToReturn = appender;
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            switch (behaviour) {
                case RETURN_APPENDER:
                    return appenderToReturn;
                case RETURN_NULL:
                    return null;
                case THROW_EXCEPTION:
                    throw new JoranException("simulated factory failure");
                default:
                    throw new IllegalStateException("unknown behaviour");
            }
        }
    }

    /**
     * Minimal {@link Context} implementation required by {@link AppenderTracker}.
     * All methods return harmless defaults except {@link #getStatusManager()},
     * which returns a dynamic proxy that safely swallows any method call.
     */
    private static class SimpleContext implements Context {

        private final StatusManager statusManager = (StatusManager) Proxy.newProxyInstance(
                StatusManager.class.getClassLoader(),
                new Class[]{StatusManager.class},
                (proxy, method, args) -> {
                    // All StatusManager methods are no‑ops for the purpose of the test.
                    return null;
                });

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Sub‑class of {@link AppenderTracker} that exposes the protected
     * {@code processPriorToRemoval} method for direct testing.
     */
    private static class ExposedAppenderTracker extends AppenderTracker<String> {
        ExposedAppenderTracker(Context context, AppenderFactory<String> factory) {
            super(context, factory);
        }

        /** expose the protected method */
        void invokeProcessPriorToRemoval(Appender<String> appender) {
            super.processPriorToRemoval(appender);
        }
    }

    /* -------------------------------------------------------------
     * 1. processPriorToRemoval – must stop the supplied appender
     * ------------------------------------------------------------- */
    @Test
    public void processPriorToRemovalStopsAppender() {
        SimpleContext ctx = new SimpleContext();
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.RETURN_APPENDER,
                new TestAppender());

        ExposedAppenderTracker tracker = new ExposedAppenderTracker(ctx, factory);
        TestAppender appender = new TestAppender();
        appender.start();                      // make sure it is started
        assertTrue(appender.isStarted());

        tracker.invokeProcessPriorToRemoval(appender);
        assertFalse("Appender should be stopped by processPriorToRemoval()", appender.isStarted());
    }

    /* -------------------------------------------------------------
     * 2. buildComponent – happy path (factory returns a real appender)
     * ------------------------------------------------------------- */
    @Test
    public void buildComponentReturnsFactoryAppender() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestAppender realAppender = new TestAppender();   // not started on purpose
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.RETURN_APPENDER,
                realAppender);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        Appender<String> built = tracker.buildComponent("key1");

        assertSame("Factory supplied appender must be returned unchanged", realAppender, built);
        assertFalse("Returned appender should NOT be started automatically", built.isStarted());
    }

    /* -------------------------------------------------------------
     * 3. buildComponent – fallback to NOPAppender (factory returns null)
     * ------------------------------------------------------------- */
    @Test
    public void buildComponentFallsBackToNOPAppenderAndIncrementsWarning() {
        SimpleContext ctx = new SimpleContext();
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.RETURN_NULL,
                null);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // first call – warning count should become 1
        Appender<String> first = tracker.buildComponent("first");
        assertTrue(first instanceof NOPAppender);
        assertTrue(first.isStarted());
        assertEquals(1, tracker.nopaWarningCount);

        // second call – warning count should become 2
        Appender<String> second = tracker.buildComponent("second");
        assertTrue(second instanceof NOPAppender);
        assertEquals(2, tracker.nopaWarningCount);
    }

    /* -------------------------------------------------------------
     * 4. buildComponent – fallback when factory throws JoranException
     * ------------------------------------------------------------- */
    @Test
    public void buildComponentHandlesFactoryException() {
        SimpleContext ctx = new SimpleContext();
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.THROW_EXCEPTION,
                null);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        Appender<String> result = tracker.buildComponent("exceptionKey");

        assertTrue("When factory throws, a NOPAppender must be returned",
                result instanceof NOPAppender);
        assertTrue(result.isStarted());
        // warning counter must have been incremented exactly once
        assertEquals(1, tracker.nopaWarningCount);
    }

    /* -------------------------------------------------------------
     * 5. isComponentStale – true when appender is stopped, false otherwise
     * ------------------------------------------------------------- */
    @Test
    public void isComponentStaleReflectsAppenderLifecycle() {
        SimpleContext ctx = new SimpleContext();
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.RETURN_APPENDER,
                new TestAppender());

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        TestAppender app = new TestAppender();

        // not started -> stale
        assertTrue(tracker.isComponentStale(app));

        // started -> not stale
        app.start();
        assertFalse(tracker.isComponentStale(app));

        // stopped again -> stale
        app.stop();
        assertTrue(tracker.isComponentStale(app));
    }

    /* -------------------------------------------------------------
     * 6. Integration test – getOrCreate, find, allKeys, allComponents,
     *    component count and removal via endOfLife / removeStaleComponents
     * ------------------------------------------------------------- */
    @Test
    public void fullLifecycleIntegration() {
        SimpleContext ctx = new SimpleContext();
        TestAppender testAppender = new TestAppender();
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.RETURN_APPENDER,
                testAppender);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // --- create a component via getOrCreate()
        String key = "myKey";
        long ts = System.currentTimeMillis();
        Appender<String> created = tracker.getOrCreate(key, ts);
        assertSame("Returned appender must be the one produced by the factory", testAppender, created);
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.allKeys().contains(key));
        assertTrue(tracker.allComponents().contains(testAppender));

        // --- find() must locate the same component
        assertSame("find() should return the previously created appender", testAppender, tracker.find(key));

        // --- endOfLife() removes the component
        tracker.endOfLife(key);
        assertEquals("Component count must be zero after endOfLife()", 0, tracker.getComponentCount());
        assertNull("find() must return null after removal", tracker.find(key));

        // --- recreate and then test stale‑removal logic
        Appender<String> second = tracker.getOrCreate(key, System.currentTimeMillis());
        assertSame(testAppender, second);
        // stop the appender so that it becomes stale
        testAppender.stop();
        assertTrue("Component must be stale after stop()", tracker.isComponentStale(testAppender));

        // remove stale components
        tracker.removeStaleComponents(System.currentTimeMillis());
        assertEquals("Stale component must be removed", 0, tracker.getComponentCount());
        assertNull(tracker.find(key));
    }

    /* -------------------------------------------------------------
     * 7. nopaWarningCount never exceeds CoreConstants.MAX_ERROR_COUNT
     * ------------------------------------------------------------- */
    @Test
    public void nopaWarningCountIsBoundedByMaxErrorCount() {
        SimpleContext ctx = new SimpleContext();
        ControllableAppenderFactory factory = new ControllableAppenderFactory(
                ControllableAppenderFactory.Behaviour.RETURN_NULL,
                null);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        int max = CoreConstants.MAX_ERROR_COUNT;

        // invoke buildComponent more times than the allowed max
        for (int i = 0; i < max + 5; i++) {
            tracker.buildComponent("key-" + i);
        }

        assertEquals("nopaWarningCount must never exceed MAX_ERROR_COUNT",
                max, tracker.nopaWarningCount);
    }
}
