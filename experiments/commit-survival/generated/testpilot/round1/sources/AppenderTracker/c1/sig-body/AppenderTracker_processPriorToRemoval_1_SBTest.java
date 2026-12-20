package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the protected {@code processPriorToRemoval} method of {@link AppenderTracker}.
 * The test verifies that the method invokes {@code stop()} on the supplied appender.
 */
public class AppenderTracker_processPriorToRemoval_1_SBTest {

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a mock Context and a mock Appender
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Use a concrete subclass that exposes the protected method
        TestAppenderTracker tracker = new TestAppenderTracker(mockContext);

        // Act: invoke the method under test
        tracker.callProcessPriorToRemoval(mockAppender);

        // Assert: verify that stop() was called exactly once on the appender
        Mockito.verify(mockAppender, Mockito.times(1)).stop();
    }

    /**
     * Concrete subclass of {@link AppenderTracker} that makes the protected
     * {@code processPriorToRemoval} method publicly accessible for testing.
     */
    private static class TestAppenderTracker extends AppenderTracker<Object> {
        TestAppenderTracker(Context context) {
            super(context, "test-tracker");
        }

        /** Exposes the protected method for the test. */
        public void callProcessPriorToRemoval(Appender<Object> component) {
            super.processPriorToRemoval(component);
        }
    }
}
