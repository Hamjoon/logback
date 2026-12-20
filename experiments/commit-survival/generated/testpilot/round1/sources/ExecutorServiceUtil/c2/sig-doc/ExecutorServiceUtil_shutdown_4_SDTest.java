package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExecutorServiceUtil#shutdown(ExecutorService)}.
 */
public class ExecutorServiceUtil_shutdown_4_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Scenario 1: awaitTermination returns false → shutdownNow() should be invoked
        // -------------------------------------------------
        ExecutorService execTimeout = Mockito.mock(ExecutorService.class);
        // simulate a timeout
        Mockito.when(execTimeout.awaitTermination(Mockito.anyLong(), Mockito.any(TimeUnit.class)))
               .thenReturn(false);

        ExecutorServiceUtil.shutdown(execTimeout);

        // verify the normal shutdown was requested
        Mockito.verify(execTimeout).shutdown();
        // because awaitTermination timed‑out, shutdownNow must be called
        Mockito.verify(execTimeout).shutdownNow();

        // -------------------------------------------------
        // Scenario 2: awaitTermination returns true → shutdownNow() must NOT be invoked
        // -------------------------------------------------
        ExecutorService execGraceful = Mockito.mock(ExecutorService.class);
        // simulate a graceful termination
        Mockito.when(execGraceful.awaitTermination(Mockito.anyLong(), Mockito.any(TimeUnit.class)))
               .thenReturn(true);

        ExecutorServiceUtil.shutdown(execGraceful);

        // verify the normal shutdown was requested
        Mockito.verify(execGraceful).shutdown();
        // shutdownNow must never be called in this case
        Mockito.verify(execGraceful, Mockito.never()).shutdownNow();
    }
}
