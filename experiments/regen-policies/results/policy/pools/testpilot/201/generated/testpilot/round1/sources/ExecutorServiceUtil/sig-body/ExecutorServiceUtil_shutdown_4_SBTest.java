package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_SBTest {

    @Test
    public void testShutdown() {
        // Verify that a non‑null executor has shutdownNow() invoked exactly once
        ExecutorService mockExecutor = mock(ExecutorService.class);
        ExecutorServiceUtil.shutdown(mockExecutor);
        verify(mockExecutor, times(1)).shutdownNow();

        // Verify that passing null does not throw any exception and performs no action
        ExecutorServiceUtil.shutdown(null);
        // No verification needed for null; just ensuring no NPE is thrown
    }
}
