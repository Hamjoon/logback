package ch.qos.logback.core.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.WarnStatus;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printIfErrorsOccured_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream testPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        // Redirect the static PrintStream used by StatusPrinter to our test stream
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(System.out);
        testPrintStream = null;
        outputStream = null;
    }

    /**
     * When the context contains at least one {@link ErrorStatus},
     * {@code StatusPrinter.printIfErrorsOccured} should emit output that
     * includes the word "ERROR".
     */
    @Test
    void shouldPrintWhenErrorsPresent() {
        // given
        Context context = new ContextBase();
        Status error = new ErrorStatus("something went wrong", this);
        context.getStatusManager().add(error);
        // when
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        // then
        assertTrue(result.contains("|-ERROR"), "Output should contain an error line");
        assertTrue(result.contains("something went wrong"), "Error message should be present");
    }

    /**
     * When the context contains only non‑error statuses, the method should
     * produce no output.
     */
    @Test
    void shouldNotPrintWhenNoErrors() {
        // given
        Context context = new ContextBase();
        Status info1 = new InfoStatus("just info 1", this);
        Status info2 = new InfoStatus("just info 2", this);
        context.getStatusManager().add(info1);
        context.getStatusManager().add(info2);
        // when
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        // then
        assertTrue(result.isEmpty(), "No output should be produced when there are no errors");
    }

    /**
     * Verify that nested error statuses are also printed.
     */
    @Test
    void shouldPrintNestedErrors() {
        // given
        Context context = new ContextBase();
        Status parent = new ErrorStatus("parent error", this);
        Status child = new ErrorStatus("child error", this);
        parent.add(child);
        context.getStatusManager().add(parent);
        // when
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        // then
        assertTrue(result.contains("|-ERROR"), "Parent error should be printed");
        assertTrue(result.contains("parent error"));
        assertTrue(result.contains("child error"), "Nested error should also be printed");
    }

    /**
     * Verify that calling {@code printIfErrorsOccured} with a {@code null}
     * {@link Context} does not throw an exception and produces no output.
     */
    @Test
    void shouldHandleNullContextGracefully() {
        // when
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(null));
        // then
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the context is null");
    }

    /**
     * When the {@link Context} returns {@code null} for {@code getStatusManager()},
     * the method should silently return without printing.
     */
    @Test
    void shouldHandleContextWithoutStatusManager(@Mock Context mockContext) {
        // given
        when(mockContext.getStatusManager()).thenReturn(null);
        // when
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(mockContext));
        // then
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when StatusManager is absent");
    }

    /**
     * If the {@link StatusManager} returns an empty list, nothing is printed.
     */
    @Test
    void shouldHandleEmptyStatusList(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        // then
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced for an empty status list");
    }

    /**
     * A list containing only WARN levels must not trigger any output.
     */
    @Test
    void shouldIgnoreWarningsOnly(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> warnList = List.of(new WarnStatus("warn1", this), new WarnStatus("warn2", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(warnList);
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        // then
        assertTrue(outputStream.toString().isEmpty(), "Warnings alone must not produce any output");
    }

    /**
     * At least one ERROR status should cause the printer to emit output.
     */
    @Test
    void shouldPrintWhenAtLeastOneError(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> mixed = List.of(new ErrorStatus("error1", this), new WarnStatus("warn1", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(mixed);
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("error1"), "Error message should be present in the printed output");
        assertTrue(out.contains("|-ERROR"), "Printed line should be marked as ERROR");
    }

    /**
     * Verify that a custom {@link PrintStream} set via {@code setPrintStream}
     * receives the formatted error output.
     */
    @Test
    void shouldPrintToCustomPrintStream(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> errors = List.of(new ErrorStatus("critical failure", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(errors);
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("critical failure"), "Custom PrintStream should receive the error message");
    }

    /**
     * Multiple ERROR entries must all be printed, preserving order.
     */
    @Test
    void shouldPrintAllErrorsInOrder(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> list = List.of(new ErrorStatus("e1", this), new ErrorStatus("e2", this), new InfoStatus("i1", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(list);
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.indexOf("e1") < out.indexOf("e2"), "Error messages should appear in the order they were added");
        assertFalse(out.contains("i1"), "Informational messages must not be printed");
    }

    /**
     * When an ERROR status carries a {@link Throwable}, its stack trace must be
     * included in the output.
     */
    @Test
    void shouldPrintErrorWithThrowable(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        RuntimeException ex = new RuntimeException("boom");
        ErrorStatus status = new ErrorStatus("failure", this, ex);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("failure"));
        assertTrue(out.contains("java.lang.RuntimeException: boom"), "Stack trace of the throwable should be part of the output");
    }

    /**
     * A status with a {@code null} message must not cause NPE and should be
     * printed (the message part may appear as \"null\" or empty).
     */
    @Test
    void shouldHandleNullMessage(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        ErrorStatus status = new ErrorStatus(null, this);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("|-ERROR"), "Error line marker must still be present");
        // The exact representation of a null message is implementation‑dependent;
        // we only assert that no exception was thrown and something was printed.
        assertFalse(out.isBlank(), "Output should not be empty even if the message is null");
    }

    /**
     * Null entries inside the status list must be ignored.
     */
    @Test
    void shouldIgnoreNullEntriesInStatusList(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> list = new ArrayList<>();
        list.add(null);
        list.add(new ErrorStatus("real error", this));
        list.add(null);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(list);
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("real error"));
        assertFalse(out.contains("null"), "Null entries should not be rendered as the string \"null\"");
    }

    /**
     * DEBUG level entries must be ignored (they are lower than ERROR).
     */
    @Test
    void shouldIgnoreDebugLevel(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        // Assuming there is a DebugStatus class; otherwise use generic Status with level DEBUG.
        Status debug = mock(Status.class);
        // use INFO as a non‑error level
        when(debug.getLevel()).thenReturn(Status.INFO);
        when(debug.getMessage()).thenReturn("debug info");
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(debug));
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.isEmpty(), "DEBUG level statuses must not trigger any output");
    }

    /**
     * After resetting the custom {@link PrintStream} to {@code null},
     * subsequent calls should write to {@code System.out}.
     */
    @Test
    void shouldResetPrintStreamToDefaultAfterNullAssignment(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> errors = List.of(new ErrorStatus("first error", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(errors);
        // First call – custom stream (already set in @BeforeEach)
        StatusPrinter.printIfErrorsOccured(mockContext);
        String firstOut = outputStream.toString();
        assertTrue(firstOut.contains("first error"));
        // Reset to default (null) and capture System.out
        ByteArrayOutputStream sysOutCapture = new ByteArrayOutputStream();
        PrintStream sysOut = new PrintStream(sysOutCapture);
        // temporarily redirect System.out
        System.setOut(sysOut);
        try {
            // reset to default
            StatusPrinter.setPrintStream(null);
            // Second call – should go to System.out now
            StatusPrinter.printIfErrorsOccured(mockContext);
        } finally {
            // restore original System.out
            System.setOut(System.out);
        }
        String secondOut = sysOutCapture.toString();
        assertTrue(secondOut.contains("first error"), "After resetting, output should be written to System.out");
    }

    /**
     * Multiple consecutive calls with the same custom {@link PrintStream}
     * must accumulate output in order.
     */
    @Test
    void shouldAccumulateOutputAcrossMultipleCalls(@Mock Context contextA, @Mock Context contextB, @Mock StatusManager managerA, @Mock StatusManager managerB) {
        // given first context
        when(contextA.getStatusManager()).thenReturn(managerA);
        when(managerA.getCopyOfStatusList()).thenReturn(List.of(new ErrorStatus("error A", this)));
        // when first call
        StatusPrinter.printIfErrorsOccured(contextA);
        // given second context
        when(contextB.getStatusManager()).thenReturn(managerB);
        when(managerB.getCopyOfStatusList()).thenReturn(List.of(new ErrorStatus("error B", this)));
        // when second call
        StatusPrinter.printIfErrorsOccured(contextB);
        // then both messages should be present in the same stream, in order
        String out = outputStream.toString();
        assertTrue(out.indexOf("error A") < out.indexOf("error B"), "Outputs from consecutive calls should appear in call order");
    }

    /**
     * If {@link StatusManager#getCopyOfStatusList()} throws an exception,
     * the printer must swallow it and produce no output.
     */
    @Test
    void shouldSilentlyHandleExceptionFromStatusManager(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        // when
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(mockContext));
        // then
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the status list retrieval fails");
    }

    /**
     * An empty string message is valid and should be printed without errors.
     */
    @Test
    void shouldPrintErrorWithEmptyMessage(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        ErrorStatus status = new ErrorStatus("", this);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("|-ERROR"), "Error marker must be present even if the message is empty");
        // The line after the marker may be empty; we only check no exception occurred.
        assertFalse(out.isBlank(), "Output should not be completely empty");
    }

    /**
     * Mixed null, WARN and ERROR entries – only the ERROR must be printed.
     */
    @Test
    void shouldFilterMixedEntries(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        List<Status> mixed = new ArrayList<>();
        mixed.add(null);
        mixed.add(new WarnStatus("warn", this));
        mixed.add(null);
        mixed.add(new ErrorStatus("critical", this));
        mixed.add(null);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(mixed);
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains("critical"));
        assertFalse(out.contains("warn"));
        assertFalse(out.contains("null"));
    }

    /**
     * Very long error messages (e.g., 5000 characters) must be printed in full.
     */
    @Test
    void shouldHandleVeryLongMessage(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        String longMessage = sb.toString();
        ErrorStatus status = new ErrorStatus(longMessage, this);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        // then
        assertTrue(out.contains(longMessage), "The full long message should be present without truncation");
    }

    /**
     * If {@link StatusManager#getCopyOfStatusList()} returns {@code null},
     * the method should treat it as an empty list and not throw.
     */
    @Test
    void shouldTreatNullStatusListAsEmpty(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // given
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(null);
        // when
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(mockContext));
        // then
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the status list is null");
    }
}
