package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderTracker_processPriorToRemoval_1_STest {

    @Test
    public void testProcessPriorToRemoval() throws Exception {
        // Create a tracker and give it a (mocked) context
        AppenderTracker<Object> tracker = new AppenderTracker<>();
        Context mockContext = Mockito.mock(Context.class);
        tracker.setContext(mockContext);

        // Create a mock appender and add it to the tracker so that it is known to the tracker
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        tracker.add(mockAppender);

        // Invoke the protected method via reflection
        java.lang.reflect.Method method = AppenderTracker.class
                .getDeclaredMethod("processPriorToRemoval", Appender.class);
        method.setAccessible(true);
        method.invoke(tracker, mockAppender);

        // Verify that the appender was stopped as part of the removal processing
        Mockito.verify(mockAppender).stop();
    }
}
