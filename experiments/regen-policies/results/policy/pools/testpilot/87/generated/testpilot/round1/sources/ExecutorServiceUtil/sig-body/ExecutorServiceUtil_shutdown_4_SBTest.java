package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.util.concurrent.ExecutorService;
import org.mockito.Mockito;

public class ExecutorServiceUtil_shutdown_4_SBTest {

    @Test
    public void testShutdown() {
        // Verify that a non‑null executor has shutdownNow() invoked exactly once
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        ExecutorServiceUtil.shutdown(mockExecutor);
        Mockito.verify(mockExecutor, Mockito.times(1)).shutdownNow();

        // Verify that passing null does not throw and does not interact with the mock
        try {
            ExecutorServiceUtil.shutdown(null);
        } catch (Exception e) {
            fail("shutdown(null) should not throw any exception");
        }
        // No further interactions should have occurred on the mock
        Mockito.verifyNoMoreInteractions(mockExecutor);
    }
}
