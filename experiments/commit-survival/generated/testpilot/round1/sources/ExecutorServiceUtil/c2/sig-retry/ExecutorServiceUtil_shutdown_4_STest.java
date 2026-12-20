package ch.qos.logback.core.util;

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
public class ExecutorServiceUtil_shutdown_4_STest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a mock ExecutorService that reports it did NOT terminate in time
        ExecutorService executor = Mockito.mock(ExecutorService.class);
        Mockito.when(executor.awaitTermination(Mockito.anyLong(), Mockito.any(TimeUnit.class)))
               .thenReturn(false);

        // Act: invoke the utility method
        ExecutorServiceUtil.shutdown(executor);

        // Assert: verify the expected interactions
        Mockito.verify(executor).shutdown(); // shutdown must be called first
        Mockito.verify(executor).awaitTermination(
                ExecutorServiceUtil.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS); // wait with the proper timeout
        Mockito.verify(executor).shutdownNow(); // because awaitTermination returned false
    }
}
