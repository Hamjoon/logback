package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderFactory;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderTracker#isComponentStale(Appender)}.
 */
public class AppenderTracker_isComponentStale_3_STest {

    /**
     * A concrete subclass that exposes the protected {@code isComponentStale} method.
     */
    private static class TestableAppenderTracker extends AppenderTracker<Object> {
        TestableAppenderTracker(Context context, AppenderFactory<Object> factory) {
            super(context, factory);
        }

        boolean isStale(Appender<Object> appender) {
            return super.isComponentStale(appender);
        }
    }

    @Test
    public void testIsComponentStale() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);
        NOPAppender<Object> appender = new NOPAppender<>();
        appender.setContext(mockContext);

        TestableAppenderTracker tracker = new TestableAppenderTracker(mockContext, mockFactory);

        // 1. Appender not started → stale
        assertTrue("Appender not started should be considered stale", tracker.isStale(appender));

        // 2. Start the appender → not stale
        appender.start();
        assertFalse("Started appender should not be considered stale", tracker.isStale(appender));

        // 3. Stop the appender → stale again
        appender.stop();
        assertTrue("Stopped appender should be considered stale", tracker.isStale(appender));
    }
}
