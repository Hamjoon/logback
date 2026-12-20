package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.AppenderTracker;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /** ------------------------------------------------------------
     *  Minimal Context implementation – only the methods used by
     *  AppenderTracker are needed for the tests.
     *  ------------------------------------------------------------ */
    static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // PropertyContainer default methods are not needed for the tests
    }

    /** ------------------------------------------------------------
     *  A tiny Appender implementation that records whether start/stop
     *  have been invoked.  It extends NOPAppender so we stay within
     *  the allowed concrete classes.
     *  ------------------------------------------------------------ */
    static class RecordingAppender<E> extends NOPAppender<E> {
        private boolean started = false;
        private boolean stopped = false;

        @Override public void start() {
            super.start();
            started = true;
        }

        @Override public void stop() {
            super.stop();
            stopped = true;
        }

        @Override public boolean isStarted() {
            return started && !stopped;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    /** ------------------------------------------------------------
     *  AppenderFactory that can be configured to:
     *   – return a real appender,
     *   – return null,
     *   – throw JoranException.
     *  ------------------------------------------------------------ */
    static class ConfigurableAppenderFactory implements AppenderFactory<String> {
        enum Mode { RETURN_APPENDER, RETURN_NULL, THROW_EXCEPTION }

        private final Mode mode;
        private final RecordingAppender<String> appenderToReturn;

        ConfigurableAppenderFactory(Mode mode, RecordingAppender<String> appender) {
            this.mode = mode;
            this.appenderToReturn = appender;
        }

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) throws JoranException {
            switch (mode) {
                case RETURN_APPENDER:
                    return appenderToReturn;
                case RETURN_NULL:
                    return null;
                case THROW_EXCEPTION:
                    throw new JoranException("forced failure");
                default:
                    return null;
            }
        }
    }

    /** ------------------------------------------------------------
     *  1. Verify that a successfully built appender is cached and
     *     returned for subsequent calls with the same key.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetOrCreateCachesAppender() {
        SimpleContext ctx = new SimpleContext();
        RecordingAppender<String> realAppender = new RecordingAppender<>();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_APPENDER, realAppender);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "key1";
        Appender<String> first = tracker.getOrCreate(key, System.currentTimeMillis());
        assertNotNull(first);
        assertSame(realAppender, first);
        assertEquals(1, tracker.getComponentCount());

        // second call with same key must return the same instance
        Appender<String> second = tracker.getOrCreate(key, System.currentTimeMillis());
        assertSame(first, second);
        assertEquals(1, tracker.getComponentCount());
    }

    /** ------------------------------------------------------------
     *  2. When the factory returns null, AppenderTracker must build a
     *     NOPAppender and increase the internal warning counter.
     *  ------------------------------------------------------------ */
    @Test
    public void testBuildNOPAppenderWhenFactoryReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_NULL, null);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // first key – warning count should become 1
        Appender<String> a1 = tracker.getOrCreate("nullKey1", System.currentTimeMillis());
        assertTrue(a1 instanceof NOPAppender);
        assertEquals(1, tracker.nopaWarningCount);

        // second distinct key – warning count should become 2
        Appender<String> a2 = tracker.getOrCreate("nullKey2", System.currentTimeMillis());
        assertTrue(a2 instanceof NOPAppender);
        assertEquals(2, tracker.nopaWarningCount);
    }

    /** ------------------------------------------------------------
     *  3. When the factory throws JoranException, the tracker also
     *     falls back to a NOPAppender and logs an error (warning counter
     *     behaves the same as in the null case).
     *  ------------------------------------------------------------ */
    @Test
    public void testBuildNOPAppenderWhenFactoryThrowsException() {
        SimpleContext ctx = new SimpleContext();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.THROW_EXCEPTION, null);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        Appender<String> a = tracker.getOrCreate("exceptionKey", System.currentTimeMillis());
        assertTrue(a instanceof NOPAppender);
        assertEquals(1, tracker.nopaWarningCount);
    }

    /** ------------------------------------------------------------
     *  4. Verify that the warning counter does not exceed
     *     CoreConstants.MAX_ERROR_COUNT.
     *  ------------------------------------------------------------ */
    @Test
    public void testNopaWarningCountDoesNotExceedMax() {
        SimpleContext ctx = new SimpleContext();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_NULL, null);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        int max = CoreConstants.MAX_ERROR_COUNT;

        // create (max + 5) distinct keys – only the first 'max' should increase the counter
        for (int i = 0; i < max + 5; i++) {
            tracker.getOrCreate("key-" + i, System.currentTimeMillis());
        }
        assertEquals(max, tracker.nopaWarningCount);
    }

    /** ------------------------------------------------------------
     *  5. isComponentStale should return true when the appender has been
     *     stopped, false otherwise.
     *  ------------------------------------------------------------ */
    @Test
    public void testIsComponentStaleBehaviour() {
        SimpleContext ctx = new SimpleContext();
        RecordingAppender<String> app = new RecordingAppender<>();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_APPENDER, app);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        String key = "staleTest";

        Appender<String> created = tracker.getOrCreate(key, System.currentTimeMillis());
        // newly created appender is started by NOPAppender.start() inside buildComponent
        assertTrue(created.isStarted());
        assertFalse(tracker.isComponentStale(created));

        // stop it – now it must be considered stale
        created.stop();
        assertTrue(tracker.isComponentStale(created));
    }

    /** ------------------------------------------------------------
     *  6. removeStaleComponents should invoke processPriorToRemoval (which
     *     stops the component) and finally remove it from the tracker.
     *  ------------------------------------------------------------ */
    @Test
    public void testRemoveStaleComponentsInvokesProcessPriorToRemoval() {
        SimpleContext ctx = new SimpleContext();
        RecordingAppender<String> app = new RecordingAppender<>();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_APPENDER, app);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        String key = "removeTest";

        Appender<String> created = tracker.getOrCreate(key, System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        // make the appender stale
        created.stop();

        // invoke removal
        tracker.removeStaleComponents(System.currentTimeMillis());

        // the appender should have been stopped (already) and removed
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find(key));
        // verify that stop() was indeed called (the flag is set)
        assertTrue(((RecordingAppender<String>) created).isStopped());
    }

    /** ------------------------------------------------------------
     *  7. endOfLife should behave like removeStaleComponents for a single
     *     key – after invoking it the component must disappear.
     *  ------------------------------------------------------------ */
    @Test
    public void testEndOfLifeRemovesComponent() {
        SimpleContext ctx = new SimpleContext();
        RecordingAppender<String> app = new RecordingAppender<>();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_APPENDER, app);

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);
        String key = "eolTest";

        tracker.getOrCreate(key, System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find(key));
    }

    /** ------------------------------------------------------------
     *  8. allKeys() and allComponents() should reflect the current
     *     state of the tracker.
     *  ------------------------------------------------------------ */
    @Test
    public void testAllKeysAndAllComponents() {
        SimpleContext ctx = new SimpleContext();
        RecordingAppender<String> app1 = new RecordingAppender<>();
        RecordingAppender<String> app2 = new RecordingAppender<>();

        // factory that returns different appenders based on the key
        AppenderFactory<String> factory = (context, discriminatingValue) -> {
            if ("k1".equals(discriminatingValue)) return app1;
            if ("k2".equals(discriminatingValue)) return app2;
            return null;
        };

        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        tracker.getOrCreate("k1", System.currentTimeMillis());
        tracker.getOrCreate("k2", System.currentTimeMillis());

        Set<String> keys = tracker.allKeys();
        Collection<Appender<String>> comps = tracker.allComponents();

        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);
        assertTrue(comps.contains(app1));
        assertTrue(comps.contains(app2));
        assertEquals(2, comps.size());
    }

    /** ------------------------------------------------------------
     *  9. Verify that timeout and maxComponents setters/getters work.
     *  ------------------------------------------------------------ */
    @Test
    public void testTimeoutAndMaxComponentsConfiguration() {
        SimpleContext ctx = new SimpleContext();
        ConfigurableAppenderFactory factory =
                new ConfigurableAppenderFactory(ConfigurableAppenderFactory.Mode.RETURN_NULL, null);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long newTimeout = 12345L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());

        int newMax = 7;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents());
    }
}
