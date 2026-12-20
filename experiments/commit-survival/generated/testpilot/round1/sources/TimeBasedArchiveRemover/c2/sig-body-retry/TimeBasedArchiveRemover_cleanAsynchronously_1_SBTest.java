package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_cleanAsynchronously_1_SBTest {

    @Test
    public void testCleanAsynchronously() throws Exception {
        // Arrange
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<?> mockFuture = mock(Future.class);

        when(mockContext.getAlternateExecutorService()).thenReturn(mockExecutor);
        when(mockExecutor.submit(any(Runnable.class))).thenReturn(mockFuture);

        // TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar
        FileNamePattern mockFileNamePattern = mock(FileNamePattern.class);
        RollingCalendar mockRollingCalendar = mock(RollingCalendar.class);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        remover.setContext(mockContext);

        Instant now = Instant.parse("2023-01-01T12:34:56Z");

        // Act
        Future<?> result = remover.cleanAsynchronously(now);

        // Assert: the returned Future is the one supplied by the mock executor
        assertSame("cleanAsynchronously should return the Future from the executor", mockFuture, result);

        // Capture the Runnable that was submitted
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor, times(1)).submit(runnableCaptor.capture());
        Runnable submittedRunnable = runnableCaptor.getValue();

        // Verify that the submitted Runnable is the expected inner class
        String expectedInnerClassName = TimeBasedArchiveRemover.class.getName() + "$ArchiveRemoverRunnable";
        assertEquals("Submitted runnable should be an instance of ArchiveRemoverRunnable",
                expectedInnerClassName, submittedRunnable.getClass().getName());

        // Use reflection to check that the runnable holds the same Instant we passed
        java.lang.reflect.Field nowField = submittedRunnable.getClass().getDeclaredField("now");
        nowField.setAccessible(true);
        Object fieldValue = nowField.get(submittedRunnable);
        assertTrue("The 'now' field should be an Instant", fieldValue instanceof Instant);
        assertEquals("The runnable should have been constructed with the supplied Instant", now, fieldValue);
    }
}
