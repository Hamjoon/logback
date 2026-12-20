package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

public class AppenderTracker_processPriorToRemoval_1_SBTest {

    @Test
    public void testProcessPriorToRemoval() throws Exception {
        // Arrange: create a mock appender and a tracker instance
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Context context = new ContextBase();

        // The AppenderTracker in the version used does not have a constructor that accepts a Context.
        // Instantiate it with the default constructor and then set the context explicitly.
        @SuppressWarnings("unchecked")
        AppenderTracker<String> tracker = new AppenderTracker<>();
        tracker.setContext(context);

        // Act: invoke the protected processPriorToRemoval method via reflection
        Method method = AppenderTracker.class.getDeclaredMethod("processPriorToRemoval", Appender.class);
        method.setAccessible(true);
        method.invoke(tracker, mockAppender);

        // Assert: verify that stop() was called exactly once on the appender
        verify(mockAppender, times(1)).stop();
    }
}
