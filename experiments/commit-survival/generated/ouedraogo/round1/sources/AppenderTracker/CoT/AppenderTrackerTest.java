package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.sift.AppenderFactory;
import org.junit.Test;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class AppenderTrackerTest {

    /** ----------------------------------------------------------------------
     *  Minimal stub implementation of the Context interface required by
     *  AppenderTracker. All methods return harmless defaults – the tracker
     *  does not rely on any sophisticated Context behaviour for the tests
     *  we run.
     * ---------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** ----------------------------------------------------------------------
     *  Simple AppenderFactory used by the tests.
     *  - When `shouldThrow` is true it throws a JoranException.
     *  - When `returnNull` is true it returns null.
     *  - Otherwise it returns a freshly created and started NOPAppender.
     * ---------------------------------------------------------------------- */
    private static class SimpleAppenderFactory<E> implements AppenderFactory<E> {

        private final boolean shouldThrow;
        private final boolean returnNull;

        SimpleAppenderFactory(boolean shouldThrow, boolean returnNull) {
            this.shouldThrow = shouldThrow;
            this.returnNull = returnNull;
        }

        @Override
        public Appender<E> buildAppender(Context context, String discriminatingValue) throws JoranException {
            if (shouldThrow) {
                throw new JoranException("simulated factory failure");
            }
            if (returnNull) {
                return null;
            }
            NOPAppender<E> appender = new NOPAppender<>();
            appender.setContext(context);
            appender.start();               // make it started so that it is not stale
            appender.setName(discriminatingValue);
            return appender;
        }
    }

    /** ----------------------------------------------------------------------
     *  Helper to set the package‑private field `nopaWarningCount` to a desired
     *  value via reflection. This is needed to silence the `addError` calls
     *  inside `buildNOPAppender` for the edge‑case tests.
     * ---------------------------------------------------------------------- */
    private void setNopaWarningCount(AppenderTracker<?> tracker, int value) throws Exception {
        java.lang.reflect.Field f = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        f.setAccessible(true);
        f.setInt(tracker, value);
    }

    /** ----------------------------------------------------------------------
     *  1. Verify that a newly constructed tracker reports zero components.
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndInitialState() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        assertNotNull(tracker);
        assertEquals(0, tracker.getComponentCount());
    }

    /** ----------------------------------------------------------------------
     *  2. `getOrCreate` should create a new appender when the key is unknown,
     *     start it, and store it.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetOrCreateCreatesAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "myKey";
        long ts = System.currentTimeMillis();

        Appender<String> appender = tracker.getOrCreate(key, ts);
        assertNotNull(appender);
        assertTrue(appender.isStarted());
        assertEquals(1, tracker.getComponentCount());

        // subsequent call with same key returns the same instance
        Appender<String> sameAppender = tracker.getOrCreate(key, ts);
        assertSame(appender, sameAppender);
        assertEquals(1, tracker.getComponentCount());
    }

    /** ----------------------------------------------------------------------
     *  3. When an appender becomes stale (not started), `removeStaleComponents`
     *     must stop it and remove it from the tracker.
     * ---------------------------------------------------------------------- */
    @Test
    public void testStaleRemovalStopsAndRemovesAppender() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "staleKey";
        Appender<String> appender = tracker.getOrCreate(key, System.currentTimeMillis());

        // make the appender stale
        ((LifeCycle) appender).stop();
        assertFalse(appender.isStarted());

        // invoke removal
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find(key));
    }

    /** ----------------------------------------------------------------------
     *  4. `endOfLife` should explicitly remove the component associated with a key.
     * ---------------------------------------------------------------------- */
    @Test
    public void testEndOfLifeRemovesComponent() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key = "endKey";
        tracker.getOrCreate(key, System.currentTimeMillis());

        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);
        assertEquals(0, tracker.getComponentCount());
        assertNull(tracker.find(key));
    }

    /** ----------------------------------------------------------------------
     *  5. If the factory throws a JoranException, the tracker must fall back
     *     to a NOPAppender. The test silences the internal `addError` call by
     *     pre‑setting `nopaWarningCount` to the maximum allowed.
     * ---------------------------------------------------------------------- */
    @Test
    public void testFactoryExceptionFallsBackToNOPAppender() throws Exception {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(true, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        // silence the addError call inside buildNOPAppender
        setNopaWarningCount(tracker, CoreConstants.MAX_ERROR_COUNT);

        String key = "exceptionKey";
        Appender<String> appender = tracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull(appender);
        assertTrue(appender instanceof NOPAppender);
        assertTrue(appender.isStarted());
        assertEquals(1, tracker.getComponentCount());
    }

    /** ----------------------------------------------------------------------
     *  6. If the factory returns null, the tracker must also fall back to a
     *     NOPAppender. Again we silence the `addError` call.
     * ---------------------------------------------------------------------- */
    @Test
    public void testFactoryReturnsNullFallsBackToNOPAppender() throws Exception {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, true);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        setNopaWarningCount(tracker, CoreConstants.MAX_ERROR_COUNT);

        String key = "nullKey";
        Appender<String> appender = tracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull(appender);
        assertTrue(appender instanceof NOPAppender);
        assertTrue(appender.isStarted());
        assertEquals(1, tracker.getComponentCount());
    }

    /** ----------------------------------------------------------------------
     *  7. Verify that `allKeys` and `allComponents` reflect the current state.
     * ---------------------------------------------------------------------- */
    @Test
    public void testAllKeysAndAllComponents() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        String key1 = "k1";
        String key2 = "k2";

        tracker.getOrCreate(key1, System.currentTimeMillis());
        tracker.getOrCreate(key2, System.currentTimeMillis());

        Set<String> keys = tracker.allKeys();
        Collection<Appender<String>> components = tracker.allComponents();

        assertEquals(2, keys.size());
        assertTrue(keys.contains(key1));
        assertTrue(keys.contains(key2));

        assertEquals(2, components.size());
        for (Appender<String> a : components) {
            assertTrue(a.isStarted());
        }
    }

    /** ----------------------------------------------------------------------
     *  8. Verify timeout related getters / setters do not interfere with basic
     *     functionality (they are delegated to the superclass).
     * ---------------------------------------------------------------------- */
    @Test
    public void testTimeoutAndMaxComponentsAccessors() {
        Context ctx = new SimpleContext();
        AppenderFactory<String> factory = new SimpleAppenderFactory<>(false, false);
        AppenderTracker<String> tracker = new AppenderTracker<>(ctx, factory);

        long originalTimeout = tracker.getTimeout();
        tracker.setTimeout(originalTimeout + 1000);
        assertEquals(originalTimeout + 1000, tracker.getTimeout());

        int originalMax = tracker.getMaxComponents();
        tracker.setMaxComponents(originalMax + 5);
        assertEquals(originalMax + 5, tracker.getMaxComponents());
    }
}
