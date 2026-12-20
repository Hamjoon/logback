package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import org.mockito.Mockito;

public class ExecutorServiceUtil_shutdown_4_SBDTest {

    @Test
    public void testShutdown() {
        // Verify that a non‑null executor has shutdownNow() invoked exactly once
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        ExecutorServiceUtil.shutdown(mockExecutor);
        Mockito.verify(mockExecutor, Mockito.times(1)).shutdownNow();

        // Verify that passing null does not throw any exception
        ExecutorServiceUtil.shutdown(null);
        // No further verification needed – the test will fail if an exception is thrown
    }
}
