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
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /* --------------------------------------------------------------
     * Minimal concrete implementations required for the tests
     * -------------------------------------------------------------- */

    /** Simple StatusManager that records the statuses it receives. */
    static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        public int getErrorCount() {
            // All statuses added via ContextAwareImpl.addError are of type ErrorStatus,
            // but we cannot depend on that concrete class.  We simply count every status
            // added because the test only cares about the number of calls.
            return statuses.size();
        }

        // The remaining methods are not used by the tests.
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void detachAndStopAll() {}
        @Override public void reset() {}
        @Override public void addOnConsoleListener(ch.qos.logback.core.spi.OnConsoleListener listener) {}
        @Override public void removeOnConsoleListener(ch.qos.logback.core.spi.OnConsoleListener listener) {}
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void addListener(StatusListener listener, int level) {}
        @Override public void removeListener(StatusListener listener, int level) {}
    }

    /** Very small Context implementation that only supplies a StatusManager. */
    static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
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

    /** Simple Appender that records start/stop state. */
    static class SimpleAppender extends AppenderBase<String> {
        private final String name;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }

        @Override protected void append(String eventObject) {
            // No-op for tests
        }
    }

    /** AppenderFactory used in tests – can be instructed to succeed or to throw. */
    static class TestAppenderFactory implements AppenderFactory<String> {
        private final Map<String, Appender<String>> appenderByKey = new HashMap<>();
        private final Set<String> keysThatThrow = new HashSet<>();

        /** Register a concrete appender that will be returned for the given key. */
        void register(String key, Appender<String> appender) {
            appenderByKey.put(key, appender);
        }

        /** Declare that building the appender for the given key must throw JoranException. */
        void makeThrow(String key) {
            keysThatThrow.add(key);
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            if (keysThatThrow.contains(discriminatingValue)) {
                throw new JoranException("Simulated factory failure for key: " + discriminatingValue);
            }
            Appender<String> a = appenderByKey.get(discriminatingValue);
            if (a != null) {
                // Ensure the appender uses the supplied context (as real factories would)
                if (a instanceof ContextAware) {
                    ((ContextAware) a).setContext(context);
                }
                return a;
            }
            // Return null to trigger NOPAppender creation
            return null;
        }
    }

    /* --------------------------------------------------------------
     * Helper to expose protected methods of AppenderTracker
     * -------------------------------------------------------------- */
    private static class TestableAppenderTracker extends AppenderTracker<String> {
        TestableAppenderTracker(Context context, AppenderFactory<String> factory) {
            super(context, factory);
        }

        // expose protected methods for direct testing
        void invokeProcessPriorToRemoval(Appender<String> component) {
            super.processPriorToRemoval(component);
        }

        boolean invokeIsComponentStale(Appender<String> component) {
            return super.isComponentStale(component);
        }
    }

    /* --------------------------------------------------------------
     * Test Cases
     * -------------------------------------------------------------- */

    @Test
    public void testBuildComponentSuccess() {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        SimpleAppender app = new SimpleAppender("myAppender");
        factory.register("key1", app);

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        // Trigger creation via getOrCreate (which internally calls buildComponent)
        Appender<String> created = tracker.getOrCreate("key1", System.currentTimeMillis());

        assertSame("Factory should return the registered appender", app, created);
        assertEquals("No NOP warning should have been emitted", 0, tracker.nopaWarningCount);
        // The appender returned should still be not started (factory does not start it)
        assertFalse("Appender should not be started yet", created.isStarted());
    }

    @Test
    public void testBuildComponentFactoryThrowsFallsBackToNOPAppender() {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        factory.makeThrow("badKey");

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);

        // The call should handle the exception and return a NOPAppender
        Appender<String> created = tracker.getOrCreate("badKey", System.currentTimeMillis());

        assertTrue("Returned component should be a NOPAppender", created instanceof NOPAppender);
        assertTrue("NOPAppender must be started", created.isStarted());
        assertEquals("One warning about NOPAppender should have been recorded", 1, tracker.nopaWarningCount);
        assertEquals("Context should have received exactly one error status", 1,
                ((RecordingStatusManager) ctx.getStatusManager()).getErrorCount());
    }

    @Test
    public void testBuildNOPAppenderWarningLimit() {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        factory.makeThrow("keyA");
        factory.makeThrow("keyB");

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);
        int maxWarnings = CoreConstants.MAX_ERROR_COUNT;

        // Invoke the failing creation more times than the maximum allowed warnings
        for (int i = 0; i < maxWarnings + 3; i++) {
            tracker.getOrCreate("keyA", System.currentTimeMillis() + i);
        }

        assertEquals("nopaWarningCount must not exceed MAX_ERROR_COUNT",
                maxWarnings, tracker.nopaWarningCount);
        assertEquals("Error status count must not exceed MAX_ERROR_COUNT",
                maxWarnings, ((RecordingStatusManager) ctx.getStatusManager()).getErrorCount());
    }

    @Test
    public void testProcessPriorToRemovalStopsAppender() {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        SimpleAppender app = new SimpleAppender("toStop");
        factory.register("stopKey", app);

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);
        // Start the appender manually
        app.setContext(ctx);
        app.start();
        assertTrue("Appender must be started before removal", app.isStarted());

        // Invoke the protected processPriorToRemoval
        tracker.invokeProcessPriorToRemoval(app);
        assertFalse("Appender must be stopped after processPriorToRemoval", app.isStarted());
    }

    @Test
    public void testIsComponentStaleReflectsStartedState() {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        SimpleAppender app = new SimpleAppender("staleCheck");
        factory.register("checkKey", app);

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);
        app.setContext(ctx);
        app.start();

        assertFalse("Started appender should not be stale", tracker.invokeIsComponentStale(app));
        app.stop();
        assertTrue("Stopped appender should be stale", tracker.invokeIsComponentStale(app));
    }

    @Test
    public void testTrackerLifecycleFindGetOrCreateAndRemoval() throws InterruptedException {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        SimpleAppender app = new SimpleAppender("lifecycle");
        factory.register("lifeKey", app);

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);
        long now = System.currentTimeMillis();

        // First call creates the component
        Appender<String> first = tracker.getOrCreate("lifeKey", now);
        assertSame("First getOrCreate should return the same instance", first, app);

        // find should locate the same component
        Appender<String> found = tracker.find("lifeKey");
        assertSame("find should return the previously created component", app, found);

        // component count should be 1
        assertEquals("Component count must be 1", 1, tracker.getComponentCount());

        // All keys should contain the single key
        Set<String> keys = tracker.allKeys();
        assertEquals("All keys size", 1, keys.size());
        assertTrue("All keys must contain 'lifeKey'", keys.contains("lifeKey"));

        // Mark component as stale by stopping it
        app.stop();
        assertTrue("Component must be stale now", tracker.invokeIsComponentStale(app));

        // Remove stale components (timestamp does not matter for staleness check)
        tracker.removeStaleComponents(System.currentTimeMillis());

        // After removal the component count should be 0 and find should return null
        assertEquals("Component count after removal must be 0", 0, tracker.getComponentCount());
        assertNull("find after removal should return null", tracker.find("lifeKey"));
    }

    @Test
    public void testEndOfLifeTriggersRemovalOnNextCleanup() {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory factory = new TestAppenderFactory();
        SimpleAppender app = new SimpleAppender("eolAppender");
        factory.register("eolKey", app);

        TestableAppenderTracker tracker = new TestableAppenderTracker(ctx, factory);
        tracker.getOrCreate("eolKey", System.currentTimeMillis());

        // End of life – component will be marked for removal
        tracker.endOfLife("eolKey");

        // The component is still present until removeStaleComponents is called
        assertEquals("Component still present before cleanup", 1, tracker.getComponentCount());

        // Stopping the appender makes it stale; now cleanup should delete it
        app.stop();
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertEquals("Component should be removed after cleanup", 0, tracker.getComponentCount());
        assertNull("find after endOfLife and cleanup returns null", tracker.find("eolKey"));
    }
}
