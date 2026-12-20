package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SBDTest {

    @Test
    public void testNewExecutorService() {
        // Obtain the executor service via the deprecated method
        ExecutorService executorService = ExecutorServiceUtil.newExecutorService();

        // Basic sanity checks
        assertNotNull("ExecutorService should not be null", executorService);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executorService instanceof ThreadPoolExecutor);

        ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) executorService;

        // Verify that the executor is configured with the expected defaults
        // The core pool size is defined by CoreConstants.CPU_COUNT (e.g., 4 on a typical machine)
        assertEquals("Core pool size should match CoreConstants.CPU_COUNT",
                CoreConstants.CPU_COUNT, threadPoolExecutor.getCorePoolSize());

        // Maximum pool size should match CoreConstants.MAX_POOL_SIZE
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, threadPoolExecutor.getMaximumPoolSize());

        // The executor should be alive and not shut down immediately after creation
        assertFalse("ExecutorService should not be shut down initially", executorService.isShutdown());

        // Clean up – shut down the executor to avoid thread leakage in the test run
        executorService.shutdownNow();
        assertTrue("ExecutorService should be shut down after shutdownNow()", executorService.isShutdown());
    }
}
