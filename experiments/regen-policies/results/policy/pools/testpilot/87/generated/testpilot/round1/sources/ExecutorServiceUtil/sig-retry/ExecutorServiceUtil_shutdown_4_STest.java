package ch.qos.logback.core.util;

import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_STest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Scenario 1: executor terminates normally (awaitTermination returns true)
        // -------------------------------------------------
        ExecutorService execNormal = mock(ExecutorService.class);
        when(execNormal.awaitTermination(anyInt(), any(TimeUnit.class))).thenReturn(true);

        ExecutorServiceUtil.shutdown(execNormal);

        // verify the proper shutdown sequence
        verify(execNormal).shutdown();
        verify(execNormal).awaitTermination(anyInt(), any(TimeUnit.class));
        verify(execNormal, never()).shutdownNow();

        // -------------------------------------------------
        // Scenario 2: executor does NOT terminate (awaitTermination returns false)
        // -------------------------------------------------
        ExecutorService execStuck = mock(ExecutorService.class);
        when(execStuck.awaitTermination(anyInt(), any(TimeUnit.class))).thenReturn(false);

        ExecutorServiceUtil.shutdown(execStuck);

        // verify the proper shutdown sequence, including forced shutdownNow()
        verify(execStuck).shutdown();
        verify(execStuck).awaitTermination(anyInt(), any(TimeUnit.class));
        verify(execStuck).shutdownNow();
    }
}
