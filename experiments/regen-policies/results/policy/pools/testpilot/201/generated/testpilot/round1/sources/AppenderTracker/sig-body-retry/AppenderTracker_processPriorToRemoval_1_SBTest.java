package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderFactory;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the protected {@code processPriorToRemoval} method of {@link AppenderTracker}.
 * The method should invoke {@code stop()} on the supplied {@link Appender}.
 */
public class AppenderTracker_processPriorToRemoval_1_SBTest {

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a mock appender, a mock context and a mock factory.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);

        // AppenderTracker requires a Context and an AppenderFactory in its constructor.
        // Create an anonymous subclass that exposes the protected method via a public wrapper.
        AppenderTracker<Object> tracker = new AppenderTracker<Object>(mockContext, mockFactory) {
            public void invokeProcessPriorToRemoval(Appender<Object> app) {
                super.processPriorToRemoval(app);
            }
        };

        // Act: invoke the wrapper which calls the protected method.
        tracker.invokeProcessPriorToRemoval(mockAppender);

        // Assert: verify that stop() was called exactly once on the mock appender.
        Mockito.verify(mockAppender, Mockito.times(1)).stop();
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockAppender);
    }
}
