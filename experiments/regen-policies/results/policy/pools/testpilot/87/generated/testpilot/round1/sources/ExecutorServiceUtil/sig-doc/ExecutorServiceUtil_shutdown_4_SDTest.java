package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_SDTest {

    @Test
    public void testShutdown() {
        // Scenario 1: awaitTermination returns false → shutdownNow should be invoked
        ExecutorService execTimeout = mock(ExecutorService.class);
        when(execTimeout.awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN, TimeUnit.SECONDS))
                .thenReturn(false);

        ExecutorServiceUtil.shutdown(execTimeout);

        // verify the proper sequence of calls
        verify(execTimeout).shutdown();                                   // shutdown() must be called
        verify(execTimeout).awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS);                                         // awaitTermination called with the expected timeout
        verify(execTimeout).shutdownNow();                               // because awaitTermination returned false

        // Scenario 2: awaitTermination returns true → shutdownNow must NOT be invoked
        ExecutorService execGraceful = mock(ExecutorService.class);
        when(execGraceful.awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN, TimeUnit.SECONDS))
                .thenReturn(true);

        ExecutorServiceUtil.shutdown(execGraceful);

        verify(execGraceful).shutdown();                                 // shutdown() must be called
        verify(execGraceful).awaitTermination(CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS);                                         // awaitTermination called
        verify(execGraceful, never()).shutdownNow();                     // shutdownNow must NOT be called

        // Null argument should be ignored without throwing an exception
        ExecutorServiceUtil.shutdown(null);
    }
}
