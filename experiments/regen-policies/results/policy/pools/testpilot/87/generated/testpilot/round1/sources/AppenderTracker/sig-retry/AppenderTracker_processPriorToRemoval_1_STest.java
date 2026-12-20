package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the protected {@code processPriorToRemoval} method of {@link AppenderTracker}.
 * The method is expected to stop the supplied appender.
 */
public class AppenderTracker_processPriorToRemoval_1_STest {

    @Test
    public void testProcessPriorToRemoval() throws Exception {
        // Arrange: create a mock appender and a tracker instance
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        // AppenderTracker requires a Context and a name; passing nulls is sufficient for this test
        AppenderTracker<String> tracker = new AppenderTracker<>(null, "test");

        // Act: invoke the protected method via reflection
        Method processMethod = AppenderTracker.class
                .getDeclaredMethod("processPriorToRemoval", Appender.class);
        processMethod.setAccessible(true);
        processMethod.invoke(tracker, mockAppender);

        // Assert: the appender's stop() method must have been called exactly once
        verify(mockAppender, times(1)).stop();
    }
}
