package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_cleanAsynchronously_1_SBTest {

    @Test
    public void testCleanAsynchronously() {
        // Arrange
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<?> mockFuture = mock(Future.class);

        when(mockContext.getAlternateExecutorService()).thenReturn(mockExecutor);
        when(mockExecutor.submit(any(Runnable.class))).thenReturn(mockFuture);

        // TimeBasedArchiveRemover needs a FileNamePattern and a RollingCalendar.
        // We can provide simple mocks for those dependencies.
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        RollingCalendar mockCalendar = mock(RollingCalendar.class);

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, mockCalendar);
        remover.setContext(mockContext);

        Instant now = Instant.now();

        // Act
        Future<?> result = remover.cleanAsynchronously(now);

        // Assert that the returned Future is the one supplied by the mock executor
        assertSame("cleanAsynchronously should return the Future from the executor", mockFuture, result);

        // Capture the Runnable that was submitted to the executor
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor, times(1)).submit(runnableCaptor.capture());

        Runnable submittedRunnable = runnableCaptor.getValue();
        assertNotNull("A Runnable must be submitted to the executor", submittedRunnable);

        // The runnable should be an instance of the private inner class ArchiveRemoverRunnable.
        // We cannot reference the class directly, but we can check its name pattern.
        String runnableClassName = submittedRunnable.getClass().getSimpleName();
        assertTrue("Submitted runnable should be an ArchiveRemoverRunnable",
                runnableClassName.contains("ArchiveRemoverRunnable"));
    }
}
