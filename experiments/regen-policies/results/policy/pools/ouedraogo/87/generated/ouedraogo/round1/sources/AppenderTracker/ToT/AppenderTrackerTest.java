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
import ch.qos.logback.core.sift.AppenderFactory;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderTracker}.
 *
 * The tests use only the public API that is listed in the problem statement.
 * No external mocking framework is used – concrete test doubles are provided
 * for {@link Context} and {@link AppenderFactory}.
 */
public class AppenderTrackerTest {

    /* --------------------------------------------------------------
     * Minimal concrete implementations required for the tests
     * -------------------------------------------------------------- */

    /** A very small {@link Context} implementation – only the methods that
     *  are exercised by {@link AppenderTracker} are given a concrete behaviour.
     *  All other methods return harmless defaults. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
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

    /** A simple {@link Appender} that records whether {@code start()} and
     *  {@code stop()} have been called. */
    static class TrackingAppender<E> extends AppenderBase<E> {
        private boolean started = false;
        private boolean stopped = false;

        @Override public void start() {
            started = true;
            super.start();
        }

        @Override public void stop() {
            stopped = true;
            super.stop();
        }

        @Override public boolean isStarted() {
            return started && !stopped;
        }

        public boolean isStopped() {
            return stopped;
        }

        @Override protected void append(E eventObject) {
            // no‑op – we never actually log anything in the tests
        }
    }

    /** An {@link AppenderFactory} that can be configured to either
     *  return a supplied appender or throw a {@link JoranException}. */
    static class ConfigurableFactory<E> implements AppenderFactory<E> {
        private final Appender<E> appenderToReturn;
        private final boolean shouldThrow;

        ConfigurableFactory(Appender<E> appenderToReturn, boolean shouldThrow) {
            this.appenderToReturn = appenderToReturn;
            this.shouldThrow = shouldThrow;
        }

        @Override
        public Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException {
            if (shouldThrow) {
                throw new JoranException("forced failure");
            }
            return appenderToReturn;
        }
    }

    /* --------------------------------------------------------------
     * Test cases – one for each public / protected behaviour of
     * AppenderTracker
     * -------------------------------------------------------------- */

    /** 1️⃣  Verify that {@code buildComponent} returns the appender supplied
     *      by the factory when no exception occurs. */
    @Test
    public void testBuildComponentReturnsFactoryAppender() {
        SimpleContext ctx = new SimpleContext();
        TrackingAppender<String> realAppender = new TrackingAppender<>();
        realAppender.start(); // make it started

        AppenderFactory<String> factory = new ConfigurableFactory<>(realAppender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // use the public {@code getOrCreate} which internally calls {@code buildComponent}
        Appender<String> created = tracker.getOrCreate("key1", System.currentTimeMillis());

        assertSame("Factory‑provided appender should be returned", realAppender, created);
        assertTrue("Returned appender must be started", created.isStarted());
        assertEquals("Only one component should be tracked", 1, tracker.getComponentCount());
    }

    /** 2️⃣  When the factory throws {@link JoranException} the tracker must
     *      fall back to a {@link NOPAppender} and increase the warning counter. */
    @Test
    public void testBuildComponentFallsBackToNOPAppenderOnException() {
        SimpleContext ctx = new SimpleContext();
        AppenderFactory<String> failingFactory = new ConfigurableFactory<>(null, true);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, failingFactory);

        // first call – NOPAppender should be created and warning count become 1
        Appender<String> created1 = tracker.getOrCreate("badKey", System.currentTimeMillis());
        assertNotNull("A fallback NOPAppender must be created", created1);
        assertTrue("Fallback must be a NOPAppender", created1 instanceof NOPAppender);
        assertEquals("Warning count should be 1 after first failure", 1, tracker.nopaWarningCount);

        // second call with a *different* key – still under MAX_ERROR_COUNT, count becomes 2
        Appender<String> created2 = tracker.getOrCreate("anotherBadKey", System.currentTimeMillis());
        assertTrue(created2 instanceof NOPAppender);
        assertEquals(2, tracker.nopaWarningCount);
    }

    /** 3️⃣  {@code processPriorToRemoval} must stop the supplied appender. */
    @Test
    public void testProcessPriorToRemovalStopsAppender() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TrackingAppender<String> appender = new TrackingAppender<>();
        appender.start();

        AppenderFactory<String> factory = new ConfigurableFactory<>(appender, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // invoke the protected method via reflection
        java.lang.reflect.Method m = AppenderTracker.class.getDeclaredMethod("processPriorToRemoval", Appender.class);
        m.setAccessible(true);
        m.invoke(tracker, appender);

        assertTrue("Appender must be stopped by processPriorToRemoval", appender.isStopped());
        assertFalse("Stopped appender must report !isStarted()", appender.isStarted());
    }

    /** 4️⃣  {@code isComponentStale} returns {@code true} when the appender
     *      is not started (i.e. stopped). */
    @Test
    public void testIsComponentStaleBehaviour() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TrackingAppender<String> startedAppender = new TrackingAppender<>();
        startedAppender.start();

        TrackingAppender<String> stoppedAppender = new TrackingAppender<>();
        stoppedAppender.start();
        stoppedAppender.stop(); // now it is stale

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx,
                new ConfigurableFactory<>(startedAppender, false));

        java.lang.reflect.Method isStaleMethod = AppenderTracker.class
                .getDeclaredMethod("isComponentStale", Appender.class);
        isStaleMethod.setAccessible(true);

        boolean startedStale = (boolean) isStaleMethod.invoke(tracker, startedAppender);
        boolean stoppedStale = (boolean) isStaleMethod.invoke(tracker, stoppedAppender);

        assertFalse("A started appender must not be stale", startedStale);
        assertTrue("A stopped appender must be stale", stoppedStale);
    }

    /** 5️⃣  End‑of‑life removes the component from the tracker. */
    @Test
    public void testEndOfLifeRemovesComponent() {
        SimpleContext ctx = new SimpleContext();
        TrackingAppender<String> app = new TrackingAppender<>();
        app.start();

        AppenderFactory<String> factory = new ConfigurableFactory<>(app, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // create the component
        tracker.getOrCreate("toBeRemoved", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        // invoke endOfLife – component should disappear
        tracker.endOfLife("toBeRemoved");
        assertEquals("Component count must be zero after endOfLife", 0, tracker.getComponentCount());
        assertNull("find must return null after removal", tracker.find("toBeRemoved"));
    }

    /** 6️⃣  Verify that {@code allKeys} and {@code allComponents} reflect the current state. */
    @Test
    public void testAllKeysAndAllComponents() {
        SimpleContext ctx = new SimpleContext();
        TrackingAppender<String> app1 = new TrackingAppender<>();
        TrackingAppender<String> app2 = new TrackingAppender<>();
        app1.start();
        app2.start();

        // factory that returns a different appender depending on the key
        AppenderFactory<String> factory = (c, key) -> "first".equals(key) ? app1 : app2;
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());

        assertEquals(2, tracker.getComponentCount());
        assertThat(tracker.allKeys(), Matchers.containsInAnyOrder("first", "second"));
        assertThat(tracker.allComponents(), Matchers.containsInAnyOrder(app1, app2));
    }

    /** 7️⃣  Timeout and max‑component limits are mutable via the public setters. */
    @Test
    public void testTimeoutAndMaxComponentsMutability() {
        SimpleContext ctx = new SimpleContext();
        AppenderFactory<String> factory = (c, k) -> new NOPAppender<>();
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long newTimeout = 12345L;
        int newMax = 7;

        tracker.setTimeout(newTimeout);
        tracker.setMaxComponents(newMax);

        assertEquals("Timeout must be updated", newTimeout, tracker.getTimeout());
        assertEquals("Max components must be updated", newMax, tracker.getMaxComponents());
    }
}
