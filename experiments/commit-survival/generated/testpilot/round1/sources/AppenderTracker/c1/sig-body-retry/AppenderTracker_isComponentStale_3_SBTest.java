package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderTracker_isComponentStale_3_SBTest {

    /**
     * A thin subclass that supplies the required constructor arguments to
     * {@link AppenderTracker} and exposes the protected {@code isComponentStale}
     * method as a public one so that the test can invoke it.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        /** Construct the tracker with a dummy {@link AppenderFactory}. */
        TestableAppenderTracker() {
            // The real {@link AppenderTracker} needs a Context and an AppenderFactory.
            // For the purpose of this test the factory is never used, so we can safely
            // provide a lambda that returns {@code null}.
            super(new ContextBase(), (c, name) -> null);
        }

        /** Expose the protected method for testing. */
        public boolean isStale(Appender<E> appender) {
            return super.isComponentStale(appender);
        }
    }

    @Test
    public void testIsComponentStale() {
        // Arrange: create a tracker and a NOP appender (initially not started)
        TestableAppenderTracker<Object> tracker = new TestableAppenderTracker<>();
        NOPAppender<Object> appender = new NOPAppender<>();
        appender.setContext(new ContextBase());

        // Act & Assert: not started → stale
        assertTrue("Appender not started should be considered stale", tracker.isStale(appender));

        // Start the appender
        appender.start();

        // Act & Assert: started → not stale
        assertFalse("Appender started should not be considered stale", tracker.isStale(appender));

        // Stop the appender again
        appender.stop();

        // Act & Assert: stopped again → stale
        assertTrue("Appender stopped should be considered stale again", tracker.isStale(appender));
    }
}
