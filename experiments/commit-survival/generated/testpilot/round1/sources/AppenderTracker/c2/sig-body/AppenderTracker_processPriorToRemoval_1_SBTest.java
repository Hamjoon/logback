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
        AppenderTracker<String> tracker = new AppenderTracker<>(context);

        // Act: invoke the protected processPriorToRemoval method via reflection
        Method method = AppenderTracker.class.getDeclaredMethod("processPriorToRemoval", Appender.class);
        method.setAccessible(true);
        method.invoke(tracker, mockAppender);

        // Assert: verify that stop() was called exactly once on the appender
        verify(mockAppender, times(1)).stop();
    }
}
