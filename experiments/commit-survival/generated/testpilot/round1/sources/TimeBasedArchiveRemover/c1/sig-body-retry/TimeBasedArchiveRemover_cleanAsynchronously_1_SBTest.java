package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests the {@code cleanAsynchronously(Instant)} method of {@link TimeBasedArchiveRemover}.
 * The test verifies that the method:
 * <ul>
 *   <li>retrieves the alternate {@link ExecutorService} from the context,</li>
 *   <li>submits an {@code ArchiveRemoverRunnable} containing the supplied {@code Instant},</li>
 *   <li>returns the {@link Future} produced by the executor.</li>
 * </ul>
 */
public class TimeBasedArchiveRemover_cleanAsynchronously_1_SBTest {

    @Test
    public void testCleanAsynchronously() {
        // ----- arrange -------------------------------------------------------
        // Mock Logback context and its executor service
        Context contextMock = Mockito.mock(Context.class);
        ExecutorService executorMock = Mockito.mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<Object> futureMock = (Future<Object>) Mockito.mock(Future.class);

        // Configure the context to return the mocked executor
        Mockito.when(contextMock.getAlternateExecutorService()).thenReturn(executorMock);
        // Configure the executor to return the mocked future for any Runnable
        Mockito.<Future<Object>>when(executorMock.submit(Mockito.<Runnable>any()))
               .thenReturn(futureMock);

        // Mock the required constructor arguments for TimeBasedArchiveRemover
        FileNamePattern fileNamePatternMock = Mockito.mock(FileNamePattern.class);
        RollingCalendar rollingCalendarMock = Mockito.mock(RollingCalendar.class);

        // Create the remover and inject the mocked context
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePatternMock,
                                                                      rollingCalendarMock);
        remover.setContext(contextMock);

        // The instant we will pass to cleanAsynchronously
        Instant now = Instant.now();

        // ----- act -----------------------------------------------------------
        Future<?> resultFuture = remover.cleanAsynchronously(now);

        // ----- assert --------------------------------------------------------
        // The returned Future must be the one supplied by the executor
        assertSame("Returned Future should be the one from the executor", futureMock, resultFuture);

        // Verify that the executor's submit method was called exactly once with a
        // runnable that is an ArchiveRemoverRunnable and holds the same Instant.
        Mockito.verify(executorMock, Mockito.times(1)).submit(Mockito.argThat((Runnable runnable) -> {
            // The runnable must be the inner class ArchiveRemoverRunnable
            Class<?> archiveRunnableClass;
            try {
                archiveRunnableClass = Class.forName(
                        "ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover$ArchiveRemoverRunnable");
            } catch (ClassNotFoundException e) {
                return false;
            }
            if (!archiveRunnableClass.isInstance(runnable)) {
                return false;
            }
            // Use reflection to inspect the private 'now' field
            try {
                java.lang.reflect.Field nowField = archiveRunnableClass.getDeclaredField("now");
                nowField.setAccessible(true);
                Object fieldValue = nowField.get(runnable);
                return now.equals(fieldValue);
            } catch (Exception e) {
                // Any reflection problem means the matcher fails
                return false;
            }
        }));
    }
}
