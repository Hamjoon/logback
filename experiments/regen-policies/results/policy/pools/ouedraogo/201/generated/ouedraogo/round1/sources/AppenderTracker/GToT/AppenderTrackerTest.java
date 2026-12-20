package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderTracker}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public API inherited from {@link AbstractComponentTracker}</li>
 *   <li>Normal operation of {@code getOrCreate}, {@code find}, {@code endOfLife},
 *       {@code removeStaleComponents}, timeout / max‑component setters.</li>
 *   <li>Edge cases such as {@code null} keys, factory failures, and the NOPAppender
 *       warning‑count limit ( {@link CoreConstants#MAX_ERROR_COUNT}).</li>
 *   <li>Verification that stale components are stopped before removal.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real concrete classes from the
 * Logback core library are instantiated (e.g., {@link ContextBase},
 * {@link NOPAppender}).  Helper factories are defined as static inner classes.
 */
public class AppenderTrackerTest {

    private Context context;
    private TestAppenderFactory successFactory;
    private TestAppenderFactory failingFactory;
    private AppenderTracker<Object> tracker;

    @Before
    public void setUp() {
        // ContextBase is a concrete implementation of Context (part of Logback core)
        context = new ContextBase();
        successFactory = new TestAppenderFactory(true);
        failingFactory = new TestAppenderFactory(false);
        tracker = new AppenderTracker<>(context, successFactory);
    }

    /** --------------------------------------------------------------------
     *  Helper classes used throughout the test suite
     *  --------------------------------------------------------------------
     */

    /** Simple factory that either returns a started NOPAppender or throws. */
    private static class TestAppenderFactory implements AppenderFactory<Object> {
        private final boolean succeed;

        TestAppenderFactory(boolean succeed) {
            this.succeed = succeed;
        }

        @Override
        public Appender<Object> buildAppender(Context ctx, String discriminatingValue) throws JoranException {
            if (succeed) {
                NOPAppender<Object> appender = new NOPAppender<>();
                appender.setContext(ctx);
                appender.start();
                return appender;
            } else {
                throw new JoranException("forced failure for key [" + discriminatingValue + "]");
            }
        }
    }

    /** --------------------------------------------------------------------
     *  1. Basic public API – constructor / initial state
     *  --------------------------------------------------------------------
     */
    @Test
    public void testInitialState() {
        assertEquals("Tracker should start with zero components", 0, tracker.getComponentCount());
        assertTrue("Default timeout must be positive", tracker.getTimeout() > 0);
        assertEquals("Default max components must be positive", ComponentTracker.DEFAULT_MAX_COMPONENTS,
                tracker.getMaxComponents());
    }

    /** --------------------------------------------------------------------
     *  2. getOrCreate – normal creation and idempotence
     *  --------------------------------------------------------------------
     */
    @Test
    public void testGetOrCreateCreatesAndReturnsStartedAppender() {
        String key = "testKey";
        long ts = System.currentTimeMillis();

        Appender<Object> appender = tracker.getOrCreate(key, ts);
        assertNotNull("Appender must be created", appender);
        assertTrue("Created appender must be started", appender.isStarted());

        // Subsequent calls with the same key must return the *same* instance
        Appender<Object> same = tracker.getOrCreate(key, ts);
        assertSame("Repeated getOrCreate must return the same instance", appender, same);

        assertEquals("Component count must be 1 after creation", 1, tracker.getComponentCount());
    }

    /** --------------------------------------------------------------------
     *  3. find – lookup after creation and after removal
     *  --------------------------------------------------------------------
     */
    @Test
    public void testFindReturnsAppenderOrNull() {
        String key = "findKey";
        long ts = System.currentTimeMillis();
        tracker.getOrCreate(key, ts);

        Appender<Object> found = tracker.find(key);
        assertNotNull("find should locate existing appender", found);
        assertSame("find must return the exact stored instance", found, tracker.getOrCreate(key, ts));

        // After endOfLife the appender should disappear
        tracker.endOfLife(key);
        assertNull("find must return null after endOfLife", tracker.find(key));
    }

    /** --------------------------------------------------------------------
     *  4. endOfLife – explicit removal
     *  --------------------------------------------------------------------
     */
    @Test
    public void testEndOfLifeRemovesComponent() {
        String key = "eolKey";
        tracker.getOrCreate(key, System.currentTimeMillis());

        assertEquals(1, tracker.getComponentCount());
        tracker.endOfLife(key);
        assertNull("Component should be gone after endOfLife", tracker.find(key));
        assertEquals("Component count should be zero after removal", 0, tracker.getComponentCount());
    }

    /** --------------------------------------------------------------------
     *  5. removeStaleComponents – stale detection and processing
     *  --------------------------------------------------------------------
     */
    @Test
    public void testRemoveStaleComponentsStopsAndRemoves() throws Exception {
        String key = "staleKey";
        Appender<Object> app = tracker.getOrCreate(key, System.currentTimeMillis());

        // Manually stop the appender to make it stale
        app.stop();
        assertFalse("Appender must be stopped to be considered stale", app.isStarted());

        // Trigger stale‑removal logic
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertNull("Appender should be removed after being stale", tracker.find(key));
        assertEquals("Component count should be zero after stale removal", 0, tracker.getComponentCount());
    }

    /** --------------------------------------------------------------------
     *  6. buildComponent – factory throws JoranException → NOPAppender fallback
     *  --------------------------------------------------------------------
     */
    @Test
    public void testBuildComponentFallbackToNOPAppenderWhenFactoryFails() {
        // Use a tracker whose factory always throws
        AppenderTracker<Object> failingTracker = new AppenderTracker<>(context, failingFactory);

        String key = "fallbackKey";
        Appender<Object> appender = failingTracker.getOrCreate(key, System.currentTimeMillis());

        assertNotNull("Fallback NOPAppender must be returned", appender);
        assertTrue("Fallback NOPAppender must be started", appender.isStarted());
        assertTrue("Returned appender must be instance of NOPAppender",
                appender instanceof NOPAppender);
    }

    /** --------------------------------------------------------------------
     *  7. NOPAppender warning‑count limit (MAX_ERROR_COUNT)
     *  --------------------------------------------------------------------
     */
    @Test
    public void testNOPAppenderWarningCountIsLimited() throws Exception {
        // Use a fresh tracker with a failing factory
        AppenderTracker<Object> failingTracker = new AppenderTracker<>(context, failingFactory);
        int max = CoreConstants.MAX_ERROR_COUNT;

        // Invoke getOrCreate enough times to exceed the limit
        for (int i = 0; i < max + 5; i++) {
            failingTracker.getOrCreate("key" + i, System.currentTimeMillis());
        }

        // Access the private field 'nopaWarningCount' via reflection
        Field f = AppenderTracker.class.getDeclaredField("nopaWarningCount");
        f.setAccessible(true);
        int warningCount = (int) f.get(failingTracker);

        assertEquals("Warning count must not exceed MAX_ERROR_COUNT", max, warningCount);
    }

    /** --------------------------------------------------------------------
     *  8. Timeout and max‑components setters / getters
     *  --------------------------------------------------------------------
     */
    @Test
    public void testSetGetTimeoutAndMaxComponents() {
        long newTimeout = 12345L;
        int newMax = 7;

        tracker.setTimeout(newTimeout);
        tracker.setMaxComponents(newMax);

        assertEquals("Timeout getter must return the value previously set", newTimeout, tracker.getTimeout());
        assertEquals("Max components getter must return the value previously set", newMax, tracker.getMaxComponents());
    }

    /** --------------------------------------------------------------------
     *  9. allKeys and allComponents – collection view correctness
     *  --------------------------------------------------------------------
     */
    @Test
    public void testAllKeysAndAllComponentsReflectCurrentState() {
        String k1 = "k1";
        String k2 = "k2";
        tracker.getOrCreate(k1, System.currentTimeMillis());
        tracker.getOrCreate(k2, System.currentTimeMillis());

        Set<String> keys = tracker.allKeys();
        Collection<Appender<Object>> components = tracker.allComponents();

        assertTrue("allKeys must contain first key", keys.contains(k1));
        assertTrue("allKeys must contain second key", keys.contains(k2));
        assertEquals("allComponents size must equal component count", tracker.getComponentCount(),
                components.size());

        // Remove one key and verify the collections shrink accordingly
        tracker.endOfLife(k1);
        assertFalse("allKeys must not contain removed key", tracker.allKeys().contains(k1));
        assertEquals("Component count must be 1 after removal", 1, tracker.getComponentCount());
    }

    /** --------------------------------------------------------------------
     * 10. Edge case – null key handling
     * --------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testGetOrCreateWithNullKeyThrowsNPE() {
        tracker.getOrCreate(null, System.currentTimeMillis());
    }

    /** --------------------------------------------------------------------
     * 11. Edge case – duplicate endOfLife calls are safe
     * --------------------------------------------------------------------
     */
    @Test
    public void testEndOfLifeIdempotent() {
        String key = "dupEndKey";
        tracker.getOrCreate(key, System.currentTimeMillis());

        // First call removes it
        tracker.endOfLife(key);
        assertNull(tracker.find(key));

        // Second call must not throw and must leave state unchanged
        tracker.endOfLife(key);
        assertNull(tracker.find(key));
        assertEquals(0, tracker.getComponentCount());
    }
}
