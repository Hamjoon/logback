package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_STest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Scenario 1: executor terminates normally (awaitTermination returns true)
        // -------------------------------------------------
        ExecutorService execNormal = mock(ExecutorService.class);
        when(execNormal.awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN, TimeUnit.SECONDS))
                .thenReturn(true);

        ExecutorServiceUtil.shutdown(execNormal);

        // verify the proper shutdown sequence
        verify(execNormal).shutdown();
        verify(execNormal).awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN, TimeUnit.SECONDS);
        verify(execNormal, never()).shutdownNow();

        // -------------------------------------------------
        // Scenario 2: executor does NOT terminate (awaitTermination returns false)
        // -------------------------------------------------
        ExecutorService execStuck = mock(ExecutorService.class);
        when(execStuck.awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN, TimeUnit.SECONDS))
                .thenReturn(false);

        ExecutorServiceUtil.shutdown(execStuck);

        // verify the proper shutdown sequence, including forced shutdownNow()
        verify(execStuck).shutdown();
        verify(execStuck).awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN, TimeUnit.SECONDS);
        verify(execStuck).shutdownNow();
    }
}
