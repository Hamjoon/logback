package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class ExecutorServiceUtil_shutdown_4_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock ExecutorService
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        // Simulate a timeout on awaitTermination so that shutdownNow() is invoked
        Mockito.when(mockExecutor.awaitTermination(
                CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS))
                .thenReturn(false);

        // Act: invoke the method under test
        ExecutorServiceUtil.shutdown(mockExecutor);

        // Assert: verify the correct sequence of calls
        InOrder inOrder = Mockito.inOrder(mockExecutor);
        inOrder.verify(mockExecutor).shutdown(); // first, shutdown is called
        inOrder.verify(mockExecutor).awaitTermination(
                CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS); // then we wait for termination
        inOrder.verify(mockExecutor).shutdownNow(); // finally, shutdownNow is called because await timed out

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockExecutor);
    }
}
