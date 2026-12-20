package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import ch.qos.logback.core.spi.ComponentTracker;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderTracker}.
 *
 * <p>The test class creates a concrete {@link AppenderTracker} subclass that
 * exposes the protected methods of the original class so that they can be
 * exercised directly.  A lightweight {@link SimpleAppender} (extending
 * {@link AppenderBase}) is used as the “real” appender produced by a custom
 * {@link AppenderFactory}.  When the factory throws a {@link JoranException},
 * the tracker must fall back to a {@link NOPAppender}.  The tests cover the
 * normal path, the error path, stale‑component detection, removal of stale
 * components and the warning‑limit logic for NOPAppender creation.</p>
 */
public class AppenderTrackerTest {

    /** Simple appender that records its lifecycle state. */
    private static class SimpleAppender extends AppenderBase<String> {
        private boolean started = false;
        private boolean stopped = false;

        @Override
        public void start() {
            started = true;
            super.start();
        }

        @Override
        public void stop() {
            stopped = true;
            super.stop();
        }

        @Override
        public boolean isStarted() {
            return started && !stopped;
        }

        @Override
        protected void append(String eventObject) {
            // No‑op – we only care about lifecycle.
        }
    }

    /** Factory that creates a {@link SimpleAppender} for any key except “fail”. */
    private static class SimpleAppenderFactory implements AppenderFactory<String> {
        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue)
                throws JoranException {
            if ("fail".equals(discriminatingValue)) {
                throw new JoranException("forced failure");
            }
            SimpleAppender appender = new SimpleAppender();
            appender.setContext(context);
            appender.setName("appender-" + discriminatingValue);
            // the tracker does not start the component automatically; the test can start it when needed.
            return appender;
        }
    }

    /**
     * Subclass of {@link AppenderTracker} that makes the protected methods
     * public for direct testing.
     */
    private static class TestableAppenderTracker extends AppenderTracker<String> {

        TestableAppenderTracker(Context context, AppenderFactory<String> factory) {
            super(context, factory);
        }

        @Override
        public void processPriorToRemoval(Appender<String> component) {
            super.processPriorToRemoval(component);
        }

        @Override
        public Appender<String> buildComponent(String key) {
            return super.buildComponent(key);
        }

        public NOPAppender<String> buildNOPAppender(String key) {
            // expose the private helper via reflection
            try {
                java.lang.reflect.Method m = AppenderTracker.class.getDeclaredMethod("buildNOPAppender", String.class);
                m.setAccessible(true);
                @SuppressWarnings("unchecked")
                NOPAppender<String> nopa = (NOPAppender<String>) m.invoke(this, key);
                return nopa;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public boolean isComponentStale(Appender<String> appender) {
            return super.isComponentStale(appender);
        }
    }

    /** Helper to create a fresh tracker for each test. */
    private TestableAppenderTracker createTracker() {
        Context context = new ContextBase();
        return new TestableAppenderTracker(context, new SimpleAppenderFactory());
    }

    @Test
    public void testBuildComponentSuccess() {
        TestableAppenderTracker tracker = createTracker();
        Appender<String> appender = tracker.buildComponent("ok");
        assertNotNull("Appender should be created", appender);
        assertTrue("Should be a SimpleAppender", appender instanceof SimpleAppender);
        assertEquals("appender-ok", appender.getName());
        // the tracker does not start the component – we can start it manually
        ((LifeCycle) appender).start();
        assertTrue(appender.isStarted());
    }

    @Test
    public void testBuildComponentFailureCreatesNOPAppender() {
        TestableAppenderTracker tracker = createTracker();
        Appender<String> appender = tracker.buildComponent("fail");
        assertNotNull("Appender must not be null even on failure", appender);
        assertTrue("Should fall back to NOPAppender", appender instanceof NOPAppender);
        assertTrue("NOPAppender must be started", appender.isStarted());

        // Verify that the warning counter was increased (but not beyond limit)
        assertTrue("nopaWarningCount should be > 0", tracker.nopaWarningCount > 0);
    }

    @Test
    public void testBuildNOPAppenderWarningLimit() throws Exception {
        TestableAppenderTracker tracker = createTracker();

        // Force the warning counter to be just below the limit
        java.lang.reflect.Field field = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        field.setAccessible(true);
        field.setInt(tracker, CoreConstants.MAX_ERROR_COUNT - 1);

        // First call – warning should be logged and counter becomes MAX_ERROR_COUNT
        NOPAppender<String> nopa1 = tracker.buildNOPAppender("key1");
        assertNotNull(nopa1);
        assertTrue(nopa1.isStarted());
        assertEquals(CoreConstants.MAX_ERROR_COUNT, tracker.nopaWarningCount);

        // Second call – counter must stay at MAX_ERROR_COUNT (no further warnings)
        NOPAppender<String> nopa2 = tracker.buildNOPAppender("key2");
        assertNotNull(nopa2);
        assertTrue(nopa2.isStarted());
        assertEquals(CoreConstants.MAX_ERROR_COUNT, tracker.nopaWarningCount);
    }

    @Test
    public void testProcessPriorToRemovalStopsAppender() {
        TestableAppenderTracker tracker = createTracker();
        SimpleAppender appender = new SimpleAppender();
        appender.setContext(new ContextBase());
        appender.start();
        assertTrue("Appender should be started before removal", appender.isStarted());

        tracker.processPriorToRemoval(appender);
        assertFalse("Appender must be stopped after processPriorToRemoval", appender.isStarted());
    }

    @Test
    public void testIsComponentStale() {
        TestableAppenderTracker tracker = createTracker();

        SimpleAppender started = new SimpleAppender();
        started.setContext(new ContextBase());
        started.start();
        assertFalse(tracker.isComponentStale(started));

        SimpleAppender stopped = new SimpleAppender();
        stopped.setContext(new ContextBase());
        stopped.start();
        stopped.stop();
        assertTrue(tracker.isComponentStale(stopped));
    }

    @Test
    public void testGetOrCreateCachesComponent() {
        TestableAppenderTracker tracker = createTracker();

        Appender<String> first = tracker.getOrCreate("cachedKey", System.currentTimeMillis());
        assertNotNull(first);
        assertTrue(first instanceof SimpleAppender);

        // The second call must return the same instance (no new appender built)
        Appender<String> second = tracker.getOrCreate("cachedKey", System.currentTimeMillis());
        assertSame("Tracker must return cached instance", first, second);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testRemoveStaleComponents() {
        TestableAppenderTracker tracker = createTracker();

        // Create two appenders: one will be stopped, the other stays started
        Appender<String> alive = tracker.getOrCreate("alive", System.currentTimeMillis());
        ((LifeCycle) alive).start();

        Appender<String> dead = tracker.getOrCreate("dead", System.currentTimeMillis());
        ((LifeCycle) dead).start();
        ((LifeCycle) dead).stop(); // make it stale

        assertEquals(2, tracker.getComponentCount());
        Set<String> keysBefore = tracker.allKeys();
        assertTrue(keysBefore.contains("alive"));
        assertTrue(keysBefore.contains("dead"));

        // invoke removal of stale components
        tracker.removeStaleComponents(System.currentTimeMillis());

        // dead should be gone, alive must remain
        assertEquals(1, tracker.getComponentCount());
        Set<String> keysAfter = tracker.allKeys();
        assertTrue(keysAfter.contains("alive"));
        assertFalse(keysAfter.contains("dead"));
    }

    @Test
    public void testAllComponentsAndAllKeysReflectState() {
        TestableAppenderTracker tracker = createTracker();

        Appender<String> a1 = tracker.getOrCreate("a1", System.currentTimeMillis());
        Appender<String> a2 = tracker.getOrCreate("a2", System.currentTimeMillis());

        Collection<Appender<String>> components = tracker.allComponents();
        Set<String> keys = tracker.allKeys();

        assertEquals(2, components.size());
        assertTrue(components.contains(a1));
        assertTrue(components.contains(a2));

        assertEquals(2, keys.size());
        assertTrue(keys.contains("a1"));
        assertTrue(keys.contains("a2"));
    }
}
