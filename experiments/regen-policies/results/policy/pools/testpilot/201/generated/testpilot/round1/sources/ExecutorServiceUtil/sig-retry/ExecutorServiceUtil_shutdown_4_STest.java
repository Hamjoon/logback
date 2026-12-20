package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class ExecutorServiceUtil_shutdown_4_STest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Scenario 1: awaitTermination returns false -> shutdownNow should be invoked
        // -------------------------------------------------
        ExecutorService exec1 = Mockito.mock(ExecutorService.class);
        // stub awaitTermination to return false for any timeout value
        Mockito.when(exec1.awaitTermination(anyLong(), eq(TimeUnit.SECONDS))).thenReturn(false);

        ExecutorServiceUtil.shutdown(exec1);

        // verify the expected interactions
        Mockito.verify(exec1).shutdown();
        Mockito.verify(exec1).awaitTermination(anyLong(), eq(TimeUnit.SECONDS));
        Mockito.verify(exec1).shutdownNow();

        // -------------------------------------------------
        // Scenario 2: awaitTermination returns true -> shutdownNow should NOT be invoked
        // -------------------------------------------------
        ExecutorService exec2 = Mockito.mock(ExecutorService.class);
        // stub awaitTermination to return true for any timeout value
        Mockito.when(exec2.awaitTermination(anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true);

        ExecutorServiceUtil.shutdown(exec2);

        // verify the expected interactions
        Mockito.verify(exec2).shutdown();
        Mockito.verify(exec2).awaitTermination(anyLong(), eq(TimeUnit.SECONDS));
        Mockito.verify(exec2, Mockito.never()).shutdownNow();
    }
}
