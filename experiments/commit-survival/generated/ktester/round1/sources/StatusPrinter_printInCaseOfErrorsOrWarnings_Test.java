package ch.qos.logback.core.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_Test {

    /**
     * Shared resources for all tests
     */
    private static ByteArrayOutputStream outputStream;

    private static PrintStream capturePrintStream;

    /**
     * Per‑test resources
     */
    private PrintStream originalPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Capture what StatusPrinter writes.
        outputStream = new ByteArrayOutputStream();
        capturePrintStream = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later.
        originalPrintStream = System.out;
        // Tell StatusPrinter to use our capture stream.
        StatusPrinter.setPrintStream(capturePrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out (or whatever the default is for StatusPrinter).
        StatusPrinter.setPrintStream(originalPrintStream);
        // Release resources.
        capturePrintStream.close();
        outputStream.reset();
    }

    /**
     * Verify that {@code printInCaseOfErrorsOrWarnings} prints something when the
     * context contains at least one {@link ErrorStatus} or {@link WarnStatus}.
     */
    @Test
    void shouldPrintWhenErrorsOrWarningsExist() {
        // GIVEN: a context with an error and a warning status.
        Context context = new ContextBase();
        Status error = new ErrorStatus("error message", this);
        Status warning = new WarnStatus("warning message", this);
        // should be ignored by the method
        Status info = new InfoStatus("info message", this);
        context.getStatusManager().add(error);
        context.getStatusManager().add(warning);
        context.getStatusManager().add(info);
        // WHEN: invoking the method under test.
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        // THEN: the captured output must contain the error and warning lines,
        // and must not contain the info line.
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error line not found in output");
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Expected warning line not found in output");
        assertFalse(result.contains("|-INFO in " + this.getClass().getName()), "Info lines should not be printed when errors/warnings are present");
    }

    /**
     * Verify that the method produces no output when the context only contains
     * {@link InfoStatus} entries (i.e., no errors or warnings).
     */
    @Test
    void shouldProduceNoOutputWhenOnlyInfoStatuses() {
        // GIVEN: a context that only holds informational statuses.
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("info 1", this));
        context.getStatusManager().add(new InfoStatus("info 2", this));
        // WHEN: invoking the method under test.
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        // THEN: nothing should have been written to the captured stream.
        String result = outputStream.toString();
        assertTrue(result.isEmpty(), "Expected no output when there are no error or warning statuses, but got: " + result);
    }

    /**
     * The method must tolerate a {@code null} Context argument – it should simply
     * return without throwing and without writing anything to the print stream.
     */
    @Test
    void shouldHandleNullContextGracefully() {
        // WHEN: passing a null context (threshold defaults to 0)
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(null));
        // THEN: nothing is printed.
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced for a null Context");
    }

    /**
     * If {@code Context#getStatusManager()} returns {@code null}, the method
     * must not throw a {@link NullPointerException} and must not output anything.
     */
    @Test
    void shouldHandleNullStatusManagerGracefully() {
        // GIVEN: a mock Context whose getStatusManager() returns null.
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(null);
        // WHEN: invoking the method.
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext));
        // THEN: no output is produced.
        assertTrue(outputStream.toString().isEmpty(), "Method should produce no output when StatusManager is null");
    }

    /**
     * A negative time‑threshold is illegal. The overload that accepts a
     * {@code long threshold} must validate the argument and throw an
     * {@link IllegalArgumentException}.
     */
    @Test
    void shouldThrowWhenThresholdIsNegative() {
        // a valid context – the threshold is the focus
        Context context = new ContextBase();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(context, -1L));
        assertNotNull(thrown.getMessage(), "Exception should contain a descriptive message for negative thresholds");
    }

    /**
     * When the static {@code PrintStream} used by {@code StatusPrinter} is set
     * to {@code null}, any attempt to write must result in an exception.
     * The concrete type depends on the implementation (e.g. NPE or IllegalStateException).
     */
    @Test
    void shouldFailWhenPrintStreamIsNull() {
        // GIVEN: a valid context containing an error status.
        Context context = new ContextBase();
        context.getStatusManager().add(new ErrorStatus("error", this));
        // Set the static print stream to null.
        StatusPrinter.setPrintStream(null);
        // WHEN/THEN: invoking the method must throw an exception because there is
        // no stream to write to.
        assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(context));
    }

    /**
     * If {@code StatusManager#getCopyOfStatusList()} returns {@code null},
     * the printer should treat it as an empty list and not fail.
     */
    @Test
    void shouldHandleNullStatusListGracefully() {
        // GIVEN: a mock StatusManager that returns null for the status list.
        StatusManager mockManager = mock(StatusManager.class);
        when(mockManager.getCopyOfStatusList()).thenReturn(null);
        // AND a mock Context that returns this manager.
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        // WHEN: invoking the method.
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext));
        // THEN: nothing is printed.
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the status list is null");
    }

    /**
     * The printer must ignore {@code null} entries inside the status list.
     * Remaining valid statuses (e.g., {@link ErrorStatus}) should still be printed.
     */
    @Test
    void shouldIgnoreNullEntriesInStatusList() {
        // GIVEN: a valid error status.
        Status error = new ErrorStatus("error inside list", this);
        // AND a status list containing a null element followed by the error.
        List<Status> mixedList = Arrays.asList(null, error);
        // Mock StatusManager to return the mixed list.
        StatusManager mockManager = mock(StatusManager.class);
        when(mockManager.getCopyOfStatusList()).thenReturn(mixedList);
        // Mock Context to return the mocked manager.
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        // WHEN: invoking the method.
        StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext);
        // THEN: the error line is printed, the null entry is silently skipped.
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Error status should be printed even when a null entry exists in the list");
        // No exception should have been thrown – the test would have failed otherwise.
    }
}
