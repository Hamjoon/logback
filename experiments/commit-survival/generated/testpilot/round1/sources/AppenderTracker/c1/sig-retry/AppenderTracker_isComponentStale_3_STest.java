package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link AppenderTracker#isComponentStale(Appender)}.
 */
public class AppenderTracker_isComponentStale_3_STest {

    @Test
    public void testIsComponentStale() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a simple appender and a tracker that exposes the
        // protected method we want to test.
        // --------------------------------------------------------------------
        NOPAppender<Object> appender = new NOPAppender<>();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);
        appender.start();

        TestAppenderTracker tracker = new TestAppenderTracker(mockContext);
        // Use a short timeout (10 ms) so we can force staleness easily.
        tracker.setTimeout(10);
        // Register the appender – this records the current timestamp internally.
        tracker.addComponent(appender);

        // --------------------------------------------------------------------
        // Act & Assert – freshly added appender must NOT be stale.
        // --------------------------------------------------------------------
        assertFalse("Appender should not be stale immediately after registration",
                tracker.isStale(appender));

        // --------------------------------------------------------------------
        // Manipulate the internal timestamp to simulate an old entry.
        // --------------------------------------------------------------------
        java.lang.reflect.Field mapField = AbstractComponentTracker.class
                .getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Appender<Object>, Long> componentMap =
                (Map<Appender<Object>, Long>) mapField.get(tracker);
        // Set the stored timestamp far in the past (e.g., 1 second ago).
        componentMap.put(appender, System.currentTimeMillis() - 1000L);

        // --------------------------------------------------------------------
        // Act & Assert – now the appender must be reported as stale.
        // --------------------------------------------------------------------
        assertTrue("Appender should be considered stale after the timeout has elapsed",
                tracker.isStale(appender));
    }

    /**
     * Subclass that makes the protected {@code isComponentStale} method
     * publicly accessible for testing and also exposes the needed
     * configuration/registration methods.
     */
    private static class TestAppenderTracker extends AppenderTracker<Object> {

        TestAppenderTracker(Context context) {
            // The factory is never used in this test, so a no‑op lambda is fine.
            super(context, (c, name) -> null);
        }

        /** Expose the timeout field for the test. */
        void setTimeout(long timeoutMillis) {
            this.componentTrackerTimeout = timeoutMillis;
        }

        /** Expose the protected {@code add} method for the test. */
        void addComponent(Appender<Object> appender) {
            super.add(appender);
        }

        /** Public wrapper around the protected {@code isComponentStale}. */
        boolean isStale(Appender<Object> appender) {
            return super.isComponentStale(appender);
        }
    }
}
