package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ExecutorServiceUtil#shutdown(ExecutorService)}.
 *
 * The current implementation of {@code ExecutorServiceUtil.shutdown} invokes
 * {@code shutdownNow()} only when {@code awaitTermination(...)} returns {@code false}.
 * It does **not** invoke {@code shutdown()} beforehand. This test reflects that
 * behaviour.
 */
public class ExecutorServiceUtil_shutdown_4_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Scenario 1: awaitTermination returns false → shutdownNow() should be invoked
        // -------------------------------------------------
        ExecutorService execTimeout = mock(ExecutorService.class);
        // simulate a timeout
        when(execTimeout.awaitTermination(anyLong(), any(TimeUnit.class)))
                .thenReturn(false);

        ExecutorServiceUtil.shutdown(execTimeout);

        // shutdownNow must be called because awaitTermination timed‑out
        verify(execTimeout).shutdownNow();

        // -------------------------------------------------
        // Scenario 2: awaitTermination returns true → shutdownNow() must NOT be invoked
        // -------------------------------------------------
        ExecutorService execGraceful = mock(ExecutorService.class);
        // simulate a graceful termination
        when(execGraceful.awaitTermination(anyLong(), any(TimeUnit.class)))
                .thenReturn(true);

        ExecutorServiceUtil.shutdown(execGraceful);

        // shutdownNow must never be called in this case
        verify(execGraceful, never()).shutdownNow();
    }
}
