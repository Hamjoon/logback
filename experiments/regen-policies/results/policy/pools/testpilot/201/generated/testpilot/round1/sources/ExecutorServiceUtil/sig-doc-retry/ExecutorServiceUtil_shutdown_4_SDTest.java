package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ExecutorServiceUtil_shutdown_4_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock ExecutorService that will report that it did NOT terminate in time
        ExecutorService mockExecutor = mock(ExecutorService.class);
        // Use the timeout constant defined in ExecutorServiceUtil (the implementation under test)
        when(mockExecutor.awaitTermination(ExecutorServiceUtil.SHUTDOWN_TIMEOUT, TimeUnit.SECONDS))
                .thenReturn(false);

        // Act: invoke the method under test
        ExecutorServiceUtil.shutdown(mockExecutor);

        // Assert: verify the expected interaction sequence
        InOrder inOrder = inOrder(mockExecutor);
        // 1. shutdown() should be called first
        inOrder.verify(mockExecutor).shutdown();
        // 2. awaitTermination should be called with the proper timeout values
        inOrder.verify(mockExecutor).awaitTermination(ExecutorServiceUtil.SHUTDOWN_TIMEOUT, TimeUnit.SECONDS);
        // 3. Because awaitTermination returned false, shutdownNow() must be invoked
        inOrder.verify(mockExecutor).shutdownNow();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mockExecutor);
    }
}
