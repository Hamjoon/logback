package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_4_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream ps;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        // Redirect StatusPrinter output to our stream
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original print stream
        StatusPrinter.setPrintStream(System.out);
        // Clean up our streams
        ps.close();
        outputStream.reset();
    }

    /**
     * Verify that {@link StatusPrinter#print(Context, long)} respects the
     * supplied time threshold: only statuses whose timestamp is greater than or
     * equal to the threshold should be printed.
     */
    @Test
    void testPrintWithThresholdFiltersOlderStatuses() throws InterruptedException {
        // GIVEN a context with two statuses, one added before the threshold and one after
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("early status", this));
        // Capture the current time – this will be used as the threshold
        long threshold = System.currentTimeMillis();
        // Ensure the next status gets a later timestamp
        Thread.sleep(10);
        context.getStatusManager().add(new ErrorStatus("late status", this));
        // WHEN printing with the captured threshold
        StatusPrinter.print(context, threshold);
        // THEN only the later status appears in the output
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Output should contain the ERROR status added after the threshold");
        assertFalse(result.contains("|-INFO in " + this.getClass().getName()), "Output should NOT contain the INFO status added before the threshold");
    }

    /**
     * Verify that a threshold of {@code 0} prints all statuses regardless of when they were added.
     */
    @Test
    void testPrintWithZeroThresholdPrintsAll() {
        // GIVEN a context with two different statuses
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("info status", this));
        context.getStatusManager().add(new ErrorStatus("error status", this));
        // WHEN printing with threshold 0 (epoch)
        StatusPrinter.print(context, 0L);
        // THEN both statuses are present in the output
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain the INFO status");
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Output should contain the ERROR status");
    }

    /**
     * {@code null} {@link Context} should cause an immediate {@link NullPointerException}.
     * The method must validate its arguments before any other processing.
     */
    @Test
    void testPrint_NullContext_ThrowsNullPointerException() {
        // GIVEN a null context and any non‑negative threshold
        Context nullContext = null;
        long threshold = 0L;
        // WHEN / THEN the call throws NPE
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(nullContext, threshold), "Calling print with a null Context must throw NullPointerException");
    }

    /**
     * Supplying a negative threshold must trigger an {@link IllegalArgumentException}
     * because thresholds are defined as non‑negative timestamps.
     */
    @Test
    void testPrint_NegativeThreshold_ThrowsIllegalArgumentException(@Mock Context mockContext) {
        // GIVEN a valid (mocked) context and a negative threshold
        long negativeThreshold = -1L;
        // WHEN / THEN the call throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> StatusPrinter.print(mockContext, negativeThreshold), "Calling print with a negative threshold must throw IllegalArgumentException");
    }
}
