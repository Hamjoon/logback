package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderFactory;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class AppenderTracker_processPriorToRemoval_1_SBTest {

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a mock appender and the required dependencies
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        Context context = new ContextBase();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = mock(AppenderFactory.class);

        // Subclass AppenderTracker to expose the protected method
        AppenderTracker<String> tracker = new AppenderTracker<String>(context, mockFactory) {
            public void invokeProcessPriorToRemoval(Appender<String> component) {
                super.processPriorToRemoval(component);
            }
        };

        // Act: invoke the protected method via the public wrapper
        tracker.invokeProcessPriorToRemoval(mockAppender);

        // Assert: verify that stop() was called exactly once on the appender
        verify(mockAppender, times(1)).stop();
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockAppender);
    }
}
