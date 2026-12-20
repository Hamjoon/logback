package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_SBTest {

    @Test
    public void testShutdown() {
        // Arrange: create a mock ExecutorService
        ExecutorService mockExecutor = mock(ExecutorService.class);

        // Act: shutdown the non‑null executor
        ExecutorServiceUtil.shutdown(mockExecutor);

        // Assert: verify that shutdownNow() was invoked exactly once
        verify(mockExecutor, times(1)).shutdownNow();

        // Act & Assert: calling shutdown with null must not throw and must not interact with the mock
        ExecutorServiceUtil.shutdown(null);
        // No additional interactions should have occurred
        verifyNoMoreInteractions(mockExecutor);
    }
}
