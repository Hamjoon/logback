package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderFactory;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderTracker_isComponentStale_3_STest {

    /**
     * Exposes the protected {@code isComponentStale} method of {@link AppenderTracker}
     * via a public wrapper so that it can be exercised from a test.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {
        TestableAppenderTracker(Context context, AppenderFactory<E> factory) {
            super(context, factory);
        }

        boolean publicIsComponentStale(Appender<E> appender) {
            return isComponentStale(appender);
        }
    }

    @Test
    public void testIsComponentStale() {
        // Set up the required constructor arguments for AppenderTracker
        Context context = new LoggerContext();
        AppenderFactory<String> factory = name -> new NOPAppender<>();

        // Create a tracker that can call the protected method
        TestableAppenderTracker<String> tracker = new TestableAppenderTracker<>(context, factory);

        // Use a NOPAppender – a concrete Appender implementation with start/stop semantics
        NOPAppender<String> appender = new NOPAppender<>();

        // 1. Appender has never been started → it is stale
        assertTrue("Appender not started should be considered stale",
                tracker.publicIsComponentStale(appender));

        // 2. Start the appender → it should no longer be stale
        appender.start();
        assertFalse("Started appender should not be considered stale",
                tracker.publicIsComponentStale(appender));

        // 3. Stop the appender again → it becomes stale once more
        appender.stop();
        assertTrue("Stopped appender should be considered stale again",
                tracker.publicIsComponentStale(appender));
    }
}
