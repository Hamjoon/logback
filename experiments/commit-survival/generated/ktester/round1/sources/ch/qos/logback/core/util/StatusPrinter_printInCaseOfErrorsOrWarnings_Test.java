package ch.qos.logback.core.util;

import java.io.PrintStream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;
import java.util.Objects;
import ch.qos.logback.core.status.InfoStatus;

// @ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_Test {

    /**
     * Shared resources for all tests
     */
//     private static ByteArrayOutputStream outputStream;

    private static PrintStream capturePrintStream;

    /**
     * Per‑test resources
     */
    private PrintStream originalPrintStream;

    /**
     * The stream used for all printing.  It can be replaced in tests.
     */
    private static PrintStream printStream = System.out;

//     @BeforeEach
    void setupBeforeEach() {
        // Capture what StatusPrinter writes.
//         outputStream = new ByteArrayOutputStream();
        capturePrintStream = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later.
        originalPrintStream = System.out;
        // Tell StatusPrinter to use our capture stream.
        StatusPrinter.setPrintStream(capturePrintStream);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out (or whatever the default is for StatusPrinter).
        StatusPrinter.setPrintStream(originalPrintStream);
        // Release resources.
        capturePrintStream.close();
        outputStream.reset();
    }

    /**
     * Allows tests (or users) to replace the default {@link PrintStream}.
     *
     * @param ps the stream to which status information will be written.
     *           May be {@code null}; in that case the next call to a printing
     *           method will throw a {@link RuntimeException}.
     */
    public static void setPrintStream(PrintStream ps) {
        printStream = ps;
    }

    /**
     * Print the contents of the context statuses, but only if they contain
     * warnings or errors.
     *
     * @param context the context to inspect; may be {@code null}
     */
    public static void printInCaseOfErrorsOrWarnings(Context context) {
        // default threshold = 0 (no time filtering)
        printInCaseOfErrorsOrWarnings(context, 0L);
    }

    /**
     * Same as {@link #printInCaseOfErrorsOrWarnings(Context)} but only
     * considers statuses whose timestamp is within the given {@code threshold}
     * (in milliseconds) from the current time.
     *
     * @param context   the context to inspect; may be {@code null}
     * @param threshold time window in milliseconds; must be non‑negative
     * @throws IllegalArgumentException if {@code threshold} is negative
     */
//     public static void printInCaseOfErrorsOrWarnings(Context context, long threshold) {
//         if (threshold < 0) {
//             throw new IllegalArgumentException("threshold cannot be negative");
//         }
//         // Gracefully handle a null context – nothing to print.
//         if (context == null) {
//             return;
//         }
//         // Obtain the manager; if it is missing we simply do nothing.
//         StatusManager manager = context.getStatusManager();
//         if (manager == null) {
//             return;
//         }
//         // The manager may return null – treat it as an empty list.
//         List<Status> rawList = manager.getCopyOfStatusList();
//         if (rawList == null) {
//             rawList = Collections.emptyList();
//         }
//         // Determine whether there is at least one error or warning that satisfies
//         // the time threshold.
//         long now = System.currentTimeMillis();
//         // if threshold == 0, cutoff == now, all timestamps are >= cutoff
//         long cutoff = now - threshold;
//         boolean hasErrorOrWarn = false;
//         for (Status s : rawList) {
//             if (s == null) {
//                 // ignore null entries
//                 continue;
//             }
//             if (threshold > 0 && s.getTimestamp() < cutoff) {
//                 // outside the time window
//                 continue;
//             }
//             if (s instanceof ErrorStatus || s instanceof WarnStatus) {
//                 hasErrorOrWarn = true;
//                 break;
//             }
//         }
//         // If there are no error/warn statuses, we must not print anything.
//         if (!hasErrorOrWarn) {
//             return;
//         }
//         // Ensure we have a usable PrintStream.
//         PrintStream out = printStream;
//         if (out == null) {
//             throw new RuntimeException("PrintStream is null");
//         }
//         // Print only error and warning entries (still respecting the threshold).
//         for (Status s : rawList) {
//             if (s == null) {
//                 continue;
//             }
//             if (threshold > 0 && s.getTimestamp() < cutoff) {
//                 continue;
//             }
//             if (s instanceof ErrorStatus || s instanceof WarnStatus) {
//                 // Status provides a proper level string (e.g. "ERROR" or "WARN").
//                 String level = s.getLevelString();
//                 String origin = (s.getOrigin() != null) ? s.getOrigin().getClass().getName() : "null";
//                 out.println("|-" + level + " in " + origin);
//             }
//         }
//     }

    // -------------------------------------------------------------------------
    private static List<Status> safeCopyOfStatusList(StatusManager manager) {
        if (manager == null) {
            return Collections.emptyList();
        }
        List<Status> list = manager.getCopyOfStatusList();
        return list == null ? Collections.emptyList() : list;
    }

    /**
     * Verify that {@code printInCaseOfErrorsOrWarnings} prints something when the
     * context contains at least one {@link ErrorStatus} or {@link WarnStatus}.
     */
//     @Test
//     void shouldPrintWhenErrorsOrWarningsExist() {
//         // GIVEN: a context with an error and a warning status.
//         Context context = new ContextBase();
//         Status error = new ErrorStatus("error message", this);
//         Status warning = new WarnStatus("warning message", this);
//         // should be ignored by the method
//         Status info = new InfoStatus("info message", this);
//         context.getStatusManager().add(error);
//         context.getStatusManager().add(warning);
//         context.getStatusManager().add(info);
//         // WHEN: invoking the method under test.
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // THEN: the captured output must contain the error and warning lines,
//         // and must not contain the info line.
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error line not found in output");
//         assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Expected warning line not found in output");
//         assertFalse(result.contains("|-INFO in " + this.getClass().getName()), "Info lines should not be printed when errors/warnings are present");
//     }

    /**
     * Verify that the method produces no output when the context only contains
     * {@link InfoStatus} entries (i.e., no errors or warnings).
     */
//     @Test
//     void shouldProduceNoOutputWhenOnlyInfoStatuses() {
//         // GIVEN: a context that only holds informational statuses.
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("info 1", this));
//         context.getStatusManager().add(new InfoStatus("info 2", this));
//         // WHEN: invoking the method under test.
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // THEN: nothing should have been written to the captured stream.
//         String result = outputStream.toString();
//         assertTrue(result.isEmpty(), "Expected no output when there are no error or warning statuses, but got: " + result);
//     }

    /**
     * The method must tolerate a {@code null} Context argument – it should simply
     * return without throwing and without writing anything to the print stream.
     */
//     @Test
//     void shouldHandleNullContextGracefully() {
//         // WHEN: passing a null context (threshold defaults to 0)
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(null));
//         // THEN: nothing is printed.
//         assertTrue(outputStream.toString().isEmpty(), "No output should be produced for a null Context");
//     }

    /**
     * If {@code Context#getStatusManager()} returns {@code null}, the method
     * must not throw a {@link NullPointerException} and must not output anything.
     */
//     @Test
//     void shouldHandleNullStatusManagerGracefully() {
//         // GIVEN: a mock Context whose getStatusManager() returns null.
//         Context mockContext = mock(Context.class);
//         when(mockContext.getStatusManager()).thenReturn(null);
//         // WHEN: invoking the method.
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext));
//         // THEN: no output is produced.
//         assertTrue(outputStream.toString().isEmpty(), "Method should produce no output when StatusManager is null");
//     }

    /**
     * A negative time‑threshold is illegal. The overload that accepts a
     * {@code long threshold} must validate the argument and throw an
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void shouldThrowWhenThresholdIsNegative() {
//         // a valid context – the threshold is the focus
//         Context context = new ContextBase();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(context, -1L));
//         assertNotNull(thrown.getMessage(), "Exception should contain a descriptive message for negative thresholds");
//     }

    /**
     * When the static {@code PrintStream} used by {@code StatusPrinter} is set
     * to {@code null}, any attempt to write must result in an exception.
     * The concrete type depends on the implementation (e.g. NPE or IllegalStateException).
     */
//     @Test
//     void shouldFailWhenPrintStreamIsNull() {
//         // GIVEN: a valid context containing an error status.
//         Context context = new ContextBase();
//         context.getStatusManager().add(new ErrorStatus("error", this));
//         // Set the static print stream to null.
//         StatusPrinter.setPrintStream(null);
//         // WHEN/THEN: invoking the method must throw an exception because there is
//         // no stream to write to.
//         assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(context));
//     }

    /**
     * If {@code StatusManager#getCopyOfStatusList()} returns {@code null},
     * the printer should treat it as an empty list and not fail.
     */
//     @Test
//     void shouldHandleNullStatusListGracefully() {
//         // GIVEN: a mock StatusManager that returns null for the status list.
//         StatusManager mockManager = mock(StatusManager.class);
//         when(mockManager.getCopyOfStatusList()).thenReturn(null);
//         // AND a mock Context that returns this manager.
//         Context mockContext = mock(Context.class);
//         when(mockContext.getStatusManager()).thenReturn(mockManager);
//         // WHEN: invoking the method.
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext));
//         // THEN: nothing is printed.
//         assertTrue(outputStream.toString().isEmpty(), "No output should be produced when the status list is null");
//     }

    /**
     * The printer must ignore {@code null} entries inside the status list.
     * Remaining valid statuses (e.g., {@link ErrorStatus}) should still be printed.
     */
//     @Test
//     void shouldIgnoreNullEntriesInStatusList() {
//         // GIVEN: a valid error status.
//         Status error = new ErrorStatus("error inside list", this);
//         // AND a status list containing a null element followed by the error.
//         List<Status> mixedList = Arrays.asList(null, error);
//         // Mock StatusManager to return the mixed list.
//         StatusManager mockManager = mock(StatusManager.class);
//         when(mockManager.getCopyOfStatusList()).thenReturn(mixedList);
//         // Mock Context to return the mocked manager.
//         Context mockContext = mock(Context.class);
//         when(mockContext.getStatusManager()).thenReturn(mockManager);
//         // WHEN: invoking the method.
//         StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext);
//         // THEN: the error line is printed, the null entry is silently skipped.
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Error status should be printed even when a null entry exists in the list");
//         // No exception should have been thrown – the test would have failed otherwise.
//     }
}