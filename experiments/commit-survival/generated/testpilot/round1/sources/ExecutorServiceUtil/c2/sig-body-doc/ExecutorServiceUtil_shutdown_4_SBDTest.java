package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_SBDTest {

    @Test
    public void testShutdown() {
        // Scenario 1: executor is null – should not throw any exception
        ExecutorServiceUtil.shutdown(null);

        // Scenario 2: executor is a mock – shutdownNow should be invoked exactly once
        ExecutorService mockExecutor = mock(ExecutorService.class);
        ExecutorServiceUtil.shutdown(mockExecutor);
        verify(mockExecutor, times(1)).shutdownNow();

        // No further interactions should have occurred
        verifyNoMoreInteractions(mockExecutor);
    }
}
