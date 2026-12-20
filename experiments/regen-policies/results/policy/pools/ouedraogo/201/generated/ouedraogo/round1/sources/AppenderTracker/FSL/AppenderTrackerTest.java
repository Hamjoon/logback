package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods are no‑ops or return harmless defaults.
     */
    static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple {@link Appender} implementation that records its lifecycle
     * and name. Extends {@link AppenderBase} which already implements the
     * required interfaces.
     */
    static class SimpleAppender extends AppenderBase<String> {
        private boolean stopped = false;

        @Override protected void append(String eventObject) { /* no‑op */ }

        @Override public void start() {
            super.start();
            stopped = false;
        }

        @Override public void stop() {
            super.stop();
            stopped = true;
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    /**
     * An {@link AppenderFactory} that can be configured to either return a
     * supplied {@link Appender} or to throw a {@link JoranException}.
     */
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
                throw new JoranException("forced failure for key [" + discriminatingValue + "]");
            }
            return appenderToReturn;
        }
    }

    @Test
    public void testBuildComponentSuccess() {
        SimpleContext ctx = new SimpleContext();
        SimpleAppender realAppender = new SimpleAppender();
        TestAppenderFactory factory = new TestAppenderFactory(realAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // first call creates the component
        Appender<String> created = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertSame("Returned appender should be the one supplied by the factory", realAppender, created);
        assertTrue("Appender should be started by the tracker", created.isStarted());

        // second call with same key returns the cached instance
        Appender<String> second = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertSame("Subsequent calls must return the same instance", realAppender, second);
        assertEquals("Component count must be 1", 1, tracker.getComponentCount());
    }

    @Test
    public void testBuildComponentFailureFallsBackToNOPAppender() throws Exception {
        SimpleContext ctx = new SimpleContext();
        // factory always throws – tracker must build a NOPAppender
        TestAppenderFactory failingFactory = new TestAppenderFactory(null, true);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, failingFactory);

        // first key – expect NOPAppender
        Appender<String> a1 = tracker.getOrCreate("badKey1", System.currentTimeMillis());
        assertTrue("When factory fails, tracker must return a NOPAppender", a1 instanceof NOPAppender);
        assertTrue("NOPAppender must be started", a1.isStarted());

        // check warning counter increased (via reflection because field is package‑private)
        java.lang.reflect.Field warningField = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        warningField.setAccessible(true);
        int countAfterFirst = (int) warningField.get(tracker);
        assertEquals("Warning count should be 1 after first failure", 1, countAfterFirst);

        // second distinct key – another NOPAppender, warning count increments
        Appender<String> a2 = tracker.getOrCreate("badKey2", System.currentTimeMillis());
        assertTrue(a2 instanceof NOPAppender);
        int countAfterSecond = (int) warningField.get(tracker);
        assertEquals("Warning count should be 2 after second failure", 2, countAfterSecond);

        // same key again – tracker must reuse the previously created NOPAppender
        Appender<String> a1Again = tracker.getOrCreate("badKey1", System.currentTimeMillis());
        assertSame("Same key must return the cached NOPAppender", a1, a1Again);
        int countAfterReuse = (int) warningField.get(tracker);
        assertEquals("Warning count must not increase when re‑using an existing NOPAppender", 2, countAfterReuse);
    }

    @Test
    public void testNOPAppenderWarningLimit() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestAppenderFactory failingFactory = new TestAppenderFactory(null, true);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, failingFactory);

        // Use reflection to read the MAX_ERROR_COUNT constant
        int maxErrors = CoreConstants.MAX_ERROR_COUNT;

        // Build more NOPAppenders than the allowed warning limit
        for (int i = 0; i < maxErrors + 3; i++) {
            tracker.getOrCreate("exceed" + i, System.currentTimeMillis());
        }

        java.lang.reflect.Field warningField = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        warningField.setAccessible(true);
        int finalCount = (int) warningField.get(tracker);
        assertEquals("Warning count must never exceed CoreConstants.MAX_ERROR_COUNT",
                maxErrors, finalCount);
    }

    @Test
    public void testRemoveStaleComponentsStopsAndRemoves() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleAppender appender = new SimpleAppender();
        TestAppenderFactory factory = new TestAppenderFactory(appender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // create and start the appender
        Appender<String> created = tracker.getOrCreate("staleKey", System.currentTimeMillis());
        assertTrue(created.isStarted());

        // Simulate the appender becoming stale by stopping it
        created.stop();
        assertFalse("Appender should be stopped now", created.isStarted());

        // Invoke stale‑removal logic
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertEquals("Component count must be zero after removal of stale component", 0, tracker.getComponentCount());
        assertNull("find() must return null for removed key", tracker.find("staleKey"));
    }

    @Test
    public void testEndOfLifeRemovesComponent() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleAppender appender = new SimpleAppender();
        TestAppenderFactory factory = new TestAppenderFactory(appender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("tempKey", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        // Explicitly end of life for the key
        tracker.endOfLife("tempKey");
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find("tempKey"));
    }

    @Test
    public void testAllKeysAndAllComponentsReflectTrackerState() throws Exception {
        SimpleContext ctx = new SimpleContext();
        SimpleAppender app1 = new SimpleAppender();
        SimpleAppender app2 = new SimpleAppender();

        // Factory that returns different appenders based on key
        AppenderFactory<String> conditionalFactory = (context, key) -> {
            if ("first".equals(key)) return app1;
            if ("second".equals(key)) return app2;
            throw new JoranException("unknown key");
        };

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, conditionalFactory);
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());

        Set<String> keys = tracker.allKeys();
        assertTrue(keys.contains("first"));
        assertTrue(keys.contains("second"));
        assertEquals(2, keys.size());

        Collection<Appender<String>> comps = tracker.allComponents();
        assertTrue(comps.contains(app1));
        assertTrue(comps.contains(app2));
        assertEquals(2, comps.size());
    }
}
