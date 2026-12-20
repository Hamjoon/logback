package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_SBTest {

    @Test
    public void testShutdown() {
        // Verify that shutdownNow() is invoked on a non‑null executor
        ExecutorService mockExecutor = mock(ExecutorService.class);
        ExecutorServiceUtil.shutdown(mockExecutor);
        verify(mockExecutor, times(1)).shutdownNow();

        // Verify that passing null does not throw any exception
        ExecutorServiceUtil.shutdown(null);
        // No further verification needed – the test will fail if a NullPointerException is thrown
    }
}
