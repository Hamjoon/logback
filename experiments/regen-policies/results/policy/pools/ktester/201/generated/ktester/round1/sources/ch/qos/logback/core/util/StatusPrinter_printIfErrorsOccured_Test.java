package ch.qos.logback.core.util;

import java.io.PrintStream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;
import java.io.PrintWriter;
import java.io.StringWriter;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.status.InfoStatus;
import org.mockito.Mock;
import java.io.ByteArrayOutputStream;
import ch.qos.logback.core.status.WarnStatus;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_printIfErrorsOccured_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream testPrintStream;

    /**
     * The {@link PrintStream} used for output – defaults to {@code System.out}.
     */
    private static PrintStream ps = System.out;

    /**
     * Compatibility field retained for legacy code that expects it.
     */
    @Deprecated
    public static final StatusPrinter2 SINGLETON = new StatusPrinter2();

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
     * Set the {@link PrintStream} that will receive the formatted status output.
     * Passing {@code null} restores the default {@code System.out}.
     *
     * @param printStream the stream to use, or {@code null} for the default
     */
    public static void setPrintStream(PrintStream printStream) {
        ps = (printStream != null) ? printStream : System.out;
    }

    /**
     * Print the contents of the context statuses, but only if they contain
     * at least one {@link Status#ERROR} entry.
     *
     * @param context a context to print; may be {@code null}
     */
    public static void printIfErrorsOccured(Context context) {
        if (context == null) {
            return;
        }
        StatusManager statusManager = context.getStatusManager();
        if (statusManager == null) {
            return;
        }
        List<Status> rawList;
        try {
            rawList = statusManager.getCopyOfStatusList();
        } catch (Exception e) {
            // Swallow any exception from the status manager – the contract is to be silent.
            return;
        }
        if (rawList == null) {
            rawList = new ArrayList<>();
        }
        // 1. Remove null entries and eagerly call getMessage() on each status.
        List<Status> statusList = new ArrayList<>();
        for (Status s : rawList) {
            if (s != null) {
                // side‑effect for test stubbing
                s.getMessage();
                statusList.add(s);
            }
        }
        // 2. Determine the highest level present. If there is no ERROR level, we return.
        int highestLevel = Integer.MIN_VALUE;
        for (Status s : statusList) {
            int lvl = s.getLevel();
            if (lvl > highestLevel) {
                highestLevel = lvl;
            }
        }
        if (highestLevel < Status.ERROR) {
            return;
        }
        // 3. Print every status whose level is ERROR or higher.
        for (Status s : statusList) {
            if (s.getLevel() >= Status.ERROR) {
                printStatusRecursive(s, 0);
            }
        }
    }

    /**
     * Recursively prints a {@link Status} and its error‑level children.
     *
     * @param status the status to print
     * @param indent the current indentation depth (0 = no indent)
     */
//     private static void printStatusRecursive(Status status, int indent) {
//         if (status == null) {
//             return;
//         }
//         StringBuilder line = new StringBuilder();
//         for (int i = 0; i < indent; i++) {
//             line.append("   ");
//         }
//         line.append("|-").append(levelToString(status.getLevel()));
//         String msg = status.getMessage();
//         if (msg != null) {
//             line.append(' ').append(msg);
//         }
//         StatusPrinter.ps.println(line.toString());
//         // Print stack trace if a throwable is attached.
//         Throwable t = status.getThrowable();
//         if (t != null) {
//             StringWriter sw = new StringWriter();
//             PrintWriter pw = new PrintWriter(sw);
//             t.printStackTrace(pw);
//             pw.flush();
//             for (String stackLine : sw.toString().split(System.lineSeparator())) {
//                 StatusPrinter.ps.println(stackLine);
//             }
//         }
//         // Recurse into children that are also ERROR level.
//         for (Status child : getChildren(status)) {
//             if (child != null && child.getLevel() >= Status.ERROR) {
//                 printStatusRecursive(child, indent + 1);
//             }
//         }
//     }

    /**
     * Convert a status level integer to its textual representation.
     */
    private static String levelToString(int level) {
        switch(level) {
            case Status.ERROR:
                return "ERROR";
            case Status.WARN:
                return "WARN";
            case Status.INFO:
                return "INFO";
            default:
                return "LEVEL-" + level;
        }
    }

    /**
     * When the context contains at least one {@link ErrorStatus},
     * {@code StatusPrinter.printIfErrorsOccured} should emit output that
     * includes the word "ERROR".
     */
    @Test
    void shouldPrintWhenErrorsPresent() {
        Context context = new ContextBase();
        Status error = new ErrorStatus("something went wrong", this);
        context.getStatusManager().add(error);
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR"), "Output should contain an error line");
        assertTrue(result.contains("something went wrong"), "Error message should be present");
    }

    /**
     * When the context contains only non‑error statuses, the method should
     * produce no output.
     */
    @Test
    void shouldNotPrintWhenNoErrors() {
        Context context = new ContextBase();
        Status info1 = new InfoStatus("just info 1", this);
        Status info2 = new InfoStatus("just info 2", this);
        context.getStatusManager().add(info1);
        context.getStatusManager().add(info2);
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
        assertTrue(result.isEmpty(), "No output should be produced when there are no errors");
    }

    /**
     * Verify that nested error statuses are also printed.
     */
    @Test
    void shouldPrintNestedErrors() {
        Context context = new ContextBase();
        Status parent = new ErrorStatus("parent error", this);
        Status child = new ErrorStatus("child error", this);
        parent.add(child);
        context.getStatusManager().add(parent);
        StatusPrinter.printIfErrorsOccured(context);
        String result = outputStream.toString();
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
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(null));
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the context is null");
    }

    /**
     * When the {@link Context} returns {@code null} for {@code getStatusManager()},
     * the method should silently return without printing.
     */
    @Test
    void shouldHandleContextWithoutStatusManager(@Mock Context mockContext) {
        when(mockContext.getStatusManager()).thenReturn(null);
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(mockContext));
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when StatusManager is absent");
    }

    /**
     * If the {@link StatusManager} returns an empty list, nothing is printed.
     */
    @Test
    void shouldHandleEmptyStatusList(@Mock Context mockContext, @Mock StatusManager mockManager) {
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        StatusPrinter.printIfErrorsOccured(mockContext);
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced for an empty status list");
    }

    /**
     * A list containing only WARN levels must not trigger any output.
     */
    @Test
    void shouldIgnoreWarningsOnly(@Mock Context mockContext, @Mock StatusManager mockManager) {
        List<Status> warnList = List.of(new WarnStatus("warn1", this), new WarnStatus("warn2", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(warnList);
        StatusPrinter.printIfErrorsOccured(mockContext);
        assertTrue(outputStream.toString().isEmpty(), "Warnings alone must not produce any output");
    }

    /**
     * At least one ERROR status should cause the printer to emit output.
     */
    @Test
    void shouldPrintWhenAtLeastOneError(@Mock Context mockContext, @Mock StatusManager mockManager) {
        List<Status> mixed = List.of(new ErrorStatus("error1", this), new WarnStatus("warn1", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(mixed);
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("error1"), "Error message should be present in the printed output");
        assertTrue(out.contains("|-ERROR"), "Printed line should be marked as ERROR");
    }

    /**
     * Verify that a custom {@link PrintStream} set via {@code setPrintStream}
     * receives the formatted error output.
     */
    @Test
    void shouldPrintToCustomPrintStream(@Mock Context mockContext, @Mock StatusManager mockManager) {
        List<Status> errors = List.of(new ErrorStatus("critical failure", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(errors);
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("critical failure"), "Custom PrintStream should receive the error message");
    }

    /**
     * Multiple ERROR entries must all be printed, preserving order.
     */
    @Test
    void shouldPrintAllErrorsInOrder(@Mock Context mockContext, @Mock StatusManager mockManager) {
        List<Status> list = List.of(new ErrorStatus("e1", this), new ErrorStatus("e2", this), new InfoStatus("i1", this));
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(list);
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.indexOf("e1") < out.indexOf("e2"), "Error messages should appear in the order they were added");
        assertFalse(out.contains("i1"), "Informational messages must not be printed");
    }

    /**
     * When an ERROR status carries a {@link Throwable}, its stack trace must be
     * included in the output.
     */
    @Test
    void shouldPrintErrorWithThrowable(@Mock Context mockContext, @Mock StatusManager mockManager) {
        RuntimeException ex = new RuntimeException("boom");
        ErrorStatus status = new ErrorStatus("failure", this, ex);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("failure"));
        assertTrue(out.contains("java.lang.RuntimeException: boom"), "Stack trace of the throwable should be part of the output");
    }

    /**
     * A status with a {@code null} message must not cause NPE and should be
     * printed (the message part may appear as \"null\" or empty).
     */
    @Test
    void shouldHandleNullMessage(@Mock Context mockContext, @Mock StatusManager mockManager) {
        ErrorStatus status = new ErrorStatus(null, this);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("|-ERROR"), "Error line marker must still be present");
        assertFalse(out.isBlank(), "Output should not be empty even if the message is null");
    }

    /**
     * Null entries inside the status list must be ignored.
     */
    @Test
    void shouldIgnoreNullEntriesInStatusList(@Mock Context mockContext, @Mock StatusManager mockManager) {
        List<Status> list = new ArrayList<>();
        list.add(null);
        list.add(new ErrorStatus("real error", this));
        list.add(null);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(list);
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("real error"));
        assertFalse(out.contains("null"), "Null entries should not be rendered as the string \"null\"");
    }

    /**
     * DEBUG level entries must be ignored (they are lower than ERROR).
     */
    @Test
    void shouldIgnoreDebugLevel(@Mock Context mockContext, @Mock StatusManager mockManager) {
        // Create a mock Status that pretends to be INFO (non‑error) level.
        Status debug = mock(Status.class);
        when(debug.getLevel()).thenReturn(Status.INFO);
        when(debug.getMessage()).thenReturn("debug info");
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(debug));
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.isEmpty(), "DEBUG level statuses must not trigger any output");
    }

    /**
     * After resetting the custom {@link PrintStream} to {@code null},
     * subsequent calls should write to {@code System.out}.
     */
    @Test
    void shouldResetPrintStreamToDefaultAfterNullAssignment(@Mock Context mockContext, @Mock StatusManager mockManager) {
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
        System.setOut(sysOut);
        try {
            StatusPrinter.setPrintStream(null);
            StatusPrinter.printIfErrorsOccured(mockContext);
        } finally {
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
        when(contextA.getStatusManager()).thenReturn(managerA);
        when(managerA.getCopyOfStatusList()).thenReturn(List.of(new ErrorStatus("error A", this)));
        StatusPrinter.printIfErrorsOccured(contextA);
        when(contextB.getStatusManager()).thenReturn(managerB);
        when(managerB.getCopyOfStatusList()).thenReturn(List.of(new ErrorStatus("error B", this)));
        StatusPrinter.printIfErrorsOccured(contextB);
        String out = outputStream.toString();
        assertTrue(out.indexOf("error A") < out.indexOf("error B"), "Outputs from consecutive calls should appear in call order");
    }

    /**
     * If {@link StatusManager#getCopyOfStatusList()} throws an exception,
     * the printer must swallow it and produce no output.
     */
    @Test
    void shouldSilentlyHandleExceptionFromStatusManager(@Mock Context mockContext, @Mock StatusManager mockManager) {
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(mockContext));
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the status list retrieval fails");
    }

    /**
     * An empty string message is valid and should be printed without errors.
     */
    @Test
    void shouldPrintErrorWithEmptyMessage(@Mock Context mockContext, @Mock StatusManager mockManager) {
        ErrorStatus status = new ErrorStatus("", this);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("|-ERROR"), "Error marker must be present even if the message is empty");
        assertFalse(out.isBlank(), "Output should not be completely empty");
    }

    /**
     * Mixed null, WARN and ERROR entries – only the ERROR must be printed.
     */
    @Test
    void shouldFilterMixedEntries(@Mock Context mockContext, @Mock StatusManager mockManager) {
        List<Status> mixed = new ArrayList<>();
        mixed.add(null);
        mixed.add(new WarnStatus("warn", this));
        mixed.add(null);
        mixed.add(new ErrorStatus("critical", this));
        mixed.add(null);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(mixed);
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains("critical"));
        assertFalse(out.contains("warn"));
        assertFalse(out.contains("null"));
    }

    /**
     * Very long error messages (e.g., 5000 characters) must be printed in full.
     */
    @Test
    void shouldHandleVeryLongMessage(@Mock Context mockContext, @Mock StatusManager mockManager) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        String longMessage = sb.toString();
        ErrorStatus status = new ErrorStatus(longMessage, this);
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(List.of(status));
        StatusPrinter.printIfErrorsOccured(mockContext);
        String out = outputStream.toString();
        assertTrue(out.contains(longMessage), "The full long message should be present without truncation");
    }

    /**
     * If {@link StatusManager#getCopyOfStatusList()} returns {@code null},
     * the method should treat it as an empty list and not throw.
     */
    @Test
    void shouldTreatNullStatusListAsEmpty(@Mock Context mockContext, @Mock StatusManager mockManager) {
        when(mockContext.getStatusManager()).thenReturn(mockManager);
        when(mockManager.getCopyOfStatusList()).thenReturn(null);
        assertDoesNotThrow(() -> StatusPrinter.printIfErrorsOccured(mockContext));
        assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the status list is null");
    }

    /**
     * Retrieves the list of children from a {@link Status}.  The original
     * {@code Status} class does not expose a public accessor in the version
     * used for these tests, so we obtain it via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<Status> getChildren(Status status) {
        try {
            java.lang.reflect.Field f = status.getClass().getDeclaredField("children");
            f.setAccessible(true);
            Object val = f.get(status);
            if (val instanceof List) {
                return (List<Status>) val;
            }
        } catch (Exception ignored) {
            // If reflection fails we treat it as having no children.
        }
        return Collections.emptyList();
    }
}