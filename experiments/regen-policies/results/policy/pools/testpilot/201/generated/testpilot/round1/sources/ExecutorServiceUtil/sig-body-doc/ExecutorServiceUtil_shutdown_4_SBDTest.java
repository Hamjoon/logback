package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.ExecutorService;

public class ExecutorServiceUtil_shutdown_4_SBDTest {

    @Test
    public void testShutdown() {
        // Verify that a non‑null executor has shutdownNow() invoked exactly once
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        ExecutorServiceUtil.shutdown(mockExecutor);
        Mockito.verify(mockExecutor, Mockito.times(1)).shutdownNow();

        // Verify that passing null does not throw any exception
        try {
            ExecutorServiceUtil.shutdown(null);
        } catch (Exception e) {
            fail("ExecutorServiceUtil.shutdown(null) should not throw, but threw: " + e);
        }
    }
}
