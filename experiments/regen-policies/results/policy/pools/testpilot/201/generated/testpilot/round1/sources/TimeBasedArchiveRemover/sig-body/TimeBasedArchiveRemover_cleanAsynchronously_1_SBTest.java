package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedArchiveRemover#cleanAsynchronously(java.time.Instant)}.
 */
public class TimeBasedArchiveRemover_cleanAsynchronously_1_SBTest {

    @Test
    public void testCleanAsynchronously() {
        // ----- arrange -------------------------------------------------------
        // Mock the Logback Context and its alternate executor service.
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture = (Future<Object>) Mockito.mock(Future.class);

        Mockito.when(mockContext.getAlternateExecutorService()).thenReturn(mockExecutor);
        Mockito.when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(mockFuture);

        // Create the remover and inject the mocked context.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setContext(mockContext);

        Instant now = Instant.now();

        // ----- act -----------------------------------------------------------
        Future<?> result = remover.cleanAsynchronously(now);

        // ----- assert --------------------------------------------------------
        // The returned Future must be the one supplied by the mocked executor.
        assertSame("cleanAsynchronously should return the Future from the executor",
                mockFuture, result);

        // Verify that the executor's submit method was invoked with a Runnable
        // of the expected inner class type.
        Mockito.verify(mockExecutor).submit(Mockito.argThat(runnable ->
                runnable.getClass().getSimpleName().equals("ArchiveRemoverRunnable")
        ));
    }
}
