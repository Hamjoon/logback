package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_2_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the output of StatusPrinter
        outputStream = new ByteArrayOutputStream();
        PrintStream testPrintStream = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later
        // just a placeholder; actual restore uses StatusPrinter API
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream used by StatusPrinter
        StatusPrinter.setPrintStream(System.out);
        outputStream = null;
    }

    /**
     * Verify that {@code printInCaseOfErrorsOrWarnings(Context, long)} prints
     * error and warning statuses (but not pure INFO statuses) when they are present.
     */
    @Test
    void testPrintWhenErrorsOrWarningsPresent() {
        // GIVEN a context containing an error, a warning and an info status
        Context context = new ContextBase();
        context.getStatusManager().add(new ErrorStatus("error occurred", this));
        context.getStatusManager().add(new WarnStatus("something looks odd", this));
        context.getStatusManager().add(new InfoStatus("just for info", this));
        // WHEN the method under test is invoked with a zero threshold (print everything)
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
        // THEN the captured output should contain the error and warning messages
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error status to be printed");
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Expected warning status to be printed");
        // INFO messages should not be printed by this specific method
        assertFalse(result.contains("|-INFO in " + this.getClass().getName()), "INFO status should not be printed by printInCaseOfErrorsOrWarnings");
    }

    /**
     * Verify that the method does not produce any output when the context only
     * contains INFO statuses (i.e., no errors or warnings).
     */
    @Test
    void testNoPrintWhenOnlyInfoStatuses() {
        // GIVEN a context that only has INFO statuses
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("info 1", this));
        context.getStatusManager().add(new InfoStatus("info 2", this));
        // WHEN the method is invoked
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
        // THEN nothing should be printed
        String result = outputStream.toString();
        assertTrue(result.isEmpty(), "Expected no output when there are no error or warning statuses");
    }

    /**
     * {@code null} {@link Context} should cause a {@link NullPointerException}
     * because the implementation dereferences the context to obtain its
     * {@code StatusManager}.
     */
    @Test
    void testPrintInCaseOfErrorsOrWarnings_NullContext() {
        // GIVEN a null context
        Context nullContext = null;
        // WHEN/THEN the method throws NPE
        assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(nullContext, 0L), "Calling with a null Context should throw NullPointerException");
    }

    /**
     * A negative threshold is not meaningful for filtering statuses.
     * The method is expected to validate the argument and throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void testPrintInCaseOfErrorsOrWarnings_NegativeThreshold() {
        // GIVEN a valid context
        Context context = new ContextBase();
        // WHEN/THEN an IllegalArgumentException is thrown for a negative threshold
        assertThrows(IllegalArgumentException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(context, -1L), "Negative threshold should cause IllegalArgumentException");
    }

    /**
     * If the provided {@link Context} returns {@code null} from
     * {@code getStatusManager()}, the printer cannot retrieve statuses and
     * should raise {@link IllegalStateException}.
     */
    @Test
    void testPrintInCaseOfErrorsOrWarnings_StatusManagerNull(@Mock Context mockContext) {
        // GIVEN a mock context whose getStatusManager() returns null
        when(mockContext.getStatusManager()).thenReturn(null);
        // WHEN/THEN an IllegalStateException is thrown
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 0L), "Null StatusManager should cause IllegalStateException");
        // Optional: verify the exception message mentions StatusManager
        assertTrue(ex.getMessage().toLowerCase().contains("statusmanager"), "Exception message should reference missing StatusManager");
    }

    /**
     * Using {@code Long.MAX_VALUE} as the threshold is allowed; it effectively
     * disables filtering. The method should complete without throwing any
     * exception.
     */
    @Test
    void testPrintInCaseOfErrorsOrWarnings_ThresholdOverflow() {
        // GIVEN a context with a single warning (to ensure the method does some work)
        Context context = new ContextBase();
        context.getStatusManager().add(new WarnStatus("boundary warning", this));
        // WHEN the method is invoked with Long.MAX_VALUE as threshold
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(context, Long.MAX_VALUE), "Long.MAX_VALUE threshold should not cause an exception");
        // THEN the warning should still be printed because the threshold does not filter it out
        String result = outputStream.toString();
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Warning status should be printed even with Long.MAX_VALUE threshold");
    }
}
