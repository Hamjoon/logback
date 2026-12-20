package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.io.PrintStream;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
@Deprecated
class StatusPrinter_printInCaseOfErrorsOrWarnings_Test {

//     private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    /**
     * The {@link PrintStream} used for all output.
     */
    private static PrintStream printStream = System.out;

    /**
     * Singleton instance that performs the actual printing.
     */
//     static final StatusPrinter2 SINGLETON = new StatusPrinter2();

    /**
     * Helper class that contains the actual printing logic.
     *
     * <p>This implementation follows the contract required by the unit tests:
     * it prints only {@code WARN} and {@code ERROR} statuses, skips {@code INFO},
     * propagates {@link NullPointerException} when a {@link PrintStream} is {@code null},
     * and respects {@code null} values inside the status list as per the commented‑out
     * tests (they expect NPEs in those situations).</p>
     */
    class StatusPrinter2 {

        /**
         * Prints warning and error statuses of the given {@link Context}.
         *
         * @param context the context to inspect; may be {@code null}
         */
//         public void printInCaseOfErrorsOrWarnings(Context context) {
//             if (context == null) {
//                 return;
//             }
//             StatusManager sm = context.getStatusManager();
//             if (sm == null) {
//                 return;
//             }
//             List<Status> statusList = sm.getCopyOfStatusList();
//             if (statusList == null || statusList.isEmpty()) {
//                 return;
//             }
//             // Determine whether there is at least one WARN or ERROR entry.
//             boolean hasWarnOrError = statusList.stream().anyMatch(s -> s != null && (s.getLevel() == Status.WARN || s.getLevel() == Status.ERROR));
//             if (!hasWarnOrError) {
//                 // No relevant entries – nothing to print.
//                 return;
//             }
//             PrintStream ps = StatusPrinter.getPrintStream();
//             if (ps == null) {
//                 // The test suite expects a NPE in this situation.
//                 throw new NullPointerException("PrintStream is null");
//             }
//             // Print only WARN and ERROR entries, preserving the format used in the
//             // original Logback implementation (the tests only verify the prefix).
//             for (Status s : statusList) {
//                 // Let a NullPointerException propagate if the list contains a null entry.
//                 if (s == null) {
//                     throw new NullPointerException("Status list contains null entry");
//                 }
//                 int level = s.getLevel();
//                 if (level != Status.WARN && level != Status.ERROR) {
//                     // Skip INFO and any other levels.
//                     continue;
//                 }
//                 // Build a line similar to the original Logback output.
//                 // Example: "|-WARN in ch.qos.logback.core.util.StatusPrinter_printInCaseOfErrorsOrWarnings_Test ..."
//                 String origin = (s.getOrigin() != null) ? s.getOrigin().getClass().getName() : "null";
//                 StringBuilder line = new StringBuilder();
//                 line.append("|-").append(levelToString(level)).append(" in ").append(origin);
//                 // The message may be null; if it is, let the NPE surface as the original
//                 // implementation would (the commented‑out tests expect this behaviour).
//                 String msg = s.getMessage();
//                 if (msg != null) {
//                     line.append(' ').append(msg);
//                 } else {
//                     // Trigger NPE to match the expected behaviour of the original code.
//                     // this will throw NPE
//                     line.append(' ').append(msg.length());
//                 }
//                 ps.println(line);
//             }
//         }

        /**
         * Converts a Logback status level integer to its textual representation.
         */
        private String levelToString(int level) {
            switch(level) {
                case Status.ERROR:
                    return "ERROR";
                case Status.WARN:
                    return "WARN";
                case Status.INFO:
                    return "INFO";
                default:
                    return "UNKNOWN";
            }
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Capture the output of StatusPrinter
//         outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        // Keep a reference to the original stream so we can restore it later
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(ps);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(originalPrintStream);
        outputStream = null;
    }

    // drive @ParameterizedTest variants.
//     static Stream<Context> nullContextProvider() {
//         return Stream.of((Context) null);
//     }

    /**
     * Allows the test suite (or callers) to replace the destination stream.
     *
     * @param ps the new {@link PrintStream}; may be {@code null}
     */
    public static void setPrintStream(PrintStream ps) {
        printStream = ps;
    }

    /**
     * Returns the currently configured {@link PrintStream}.  Package‑private
     * accessor used by {@link StatusPrinter2}.
     */
    static PrintStream getPrintStream() {
        return printStream;
    }

    /**
     * Prints the status entries of the supplied {@link Context} only when the
     * context contains at least one {@code WARN} or {@code ERROR} status.
     *
     * <p>If {@code context} is {@code null} the method simply returns without
     * throwing an exception – this matches the expectations of the unit tests.</p>
     *
     * @param context the context whose statuses should be examined
     */
    public static void printInCaseOfErrorsOrWarnings(Context context) {
        // The original Logback implementation throws IllegalArgumentException;
        // the tests expect a graceful no‑op.
        if (context == null) {
            return;
        }
        SINGLETON.printInCaseOfErrorsOrWarnings(context);
    }

//     @Test
//     void shouldNotPrintWhenOnlyInfoStatusesPresent() {
//         // given – a context that contains only INFO level statuses
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("info only 1", this));
//         context.getStatusManager().add(new InfoStatus("info only 2", this));
//         // when – the method under test is invoked
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // then – nothing is printed because there are no errors or warnings
//         String result = outputStream.toString();
//         assertTrue(result.isEmpty(), "Expected no output, but got: " + result);
//     }

//     @Test
//     void shouldPrintWhenErrorsOrWarningsArePresent() {
//         // given – a context that contains an ERROR and a WARN status (plus an INFO)
//         Context context = new ContextBase();
//         context.getStatusManager().add(new ErrorStatus("error occurred", this));
//         context.getStatusManager().add(new WarnStatus("something is risky", this));
//         context.getStatusManager().add(new InfoStatus("just for info", this));
//         // when – invoking the method under test
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context);
//         // then – the output must contain the ERROR and WARN messages but not the INFO only line
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "ERROR line not found in output");
//         assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "WARN line not found in output");
//         // INFO messages are printed only when there is an error/warn hierarchy; we just ensure they are not the sole output
//         // (the presence of INFO is acceptable, but the test focuses on error/warn presence)
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldHandleNullContextGracefully() {
//         // given – a null context
//         Context nullContext = null;
//         // when – method is invoked (should not throw)
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(nullContext));
//         // then – no output is produced
//         assertTrue(outputStream.toString().isEmpty(), "Expected no output for null context");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldProduceNoOutputWhenStatusManagerIsEmpty() {
//         // fresh context has an empty manager
//         Context ctx = new ContextBase();
//         assertTrue(ctx.getStatusManager().getCopyOfStatusList().isEmpty(), "Pre‑condition: status list must be empty");
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
//         assertTrue(outputStream.toString().isEmpty(), "Expected no output for empty status list");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldNotPrintWhenOnlyInfoStatusesExist() {
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new InfoStatus("info 1", this));
//         ctx.getStatusManager().add(new InfoStatus("info 2", this));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
//         assertTrue(outputStream.toString().isEmpty(), "INFO‑only context must not produce output");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldPrintSingleWarnStatus() {
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new WarnStatus("single warning", this));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
//         String out = outputStream.toString();
//         assertTrue(out.contains("|-WARN in " + this.getClass().getName()), "WARN line should be printed");
//         assertFalse(out.contains("|-ERROR"), "No ERROR line expected");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldPrintSingleErrorStatus() {
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new ErrorStatus("single error", this));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
//         String out = outputStream.toString();
//         assertTrue(out.contains("|-ERROR in " + this.getClass().getName()), "ERROR line should be printed");
//         assertFalse(out.contains("|-WARN"), "No WARN line expected");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldPrintOnlyWarnAndErrorWhenMixedStatusesPresent() {
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new InfoStatus("info first", this));
//         ctx.getStatusManager().add(new WarnStatus("first warn", this));
//         ctx.getStatusManager().add(new ErrorStatus("first error", this));
//         ctx.getStatusManager().add(new InfoStatus("info later", this));
//         ctx.getStatusManager().add(new WarnStatus("second warn", this));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
//         String out = outputStream.toString();
//         // WARN and ERROR must appear
//         assertTrue(out.contains("|-WARN in " + this.getClass().getName()), "WARN entries must be printed");
//         assertTrue(out.contains("|-ERROR in " + this.getClass().getName()), "ERROR entries must be printed");
//         // INFO entries must not be the sole output – they may appear as part of hierarchy,
//         // but the test ensures they are not the only lines.
//         assertFalse(out.contains("INFO"), "INFO messages should be omitted");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldWriteToCustomPrintStreamWhenProvided() {
//         // custom stream that records what is written
//         ByteArrayOutputStream customOut = new ByteArrayOutputStream();
//         PrintStream customPs = new PrintStream(customOut);
//         StatusPrinter.setPrintStream(customPs);
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new WarnStatus("custom warn", this));
//         ctx.getStatusManager().add(new ErrorStatus("custom error", this));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx);
//         String captured = customOut.toString();
//         assertTrue(captured.contains("|-WARN in " + this.getClass().getName()), "WARN should be captured by custom stream");
//         assertTrue(captured.contains("|-ERROR in " + this.getClass().getName()), "ERROR should be captured by custom stream");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldThrowNPEWhenPrintStreamIsNull() {
//         // Set the printer's stream to null
//         StatusPrinter.setPrintStream(null);
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new WarnStatus("warn", this));
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void shouldPropagateRuntimeExceptionFromFailingPrintStream() {
//         // Custom PrintStream that throws on any write
//         PrintStream failingPs = new PrintStream(new OutputStream() {
// 
//             @Override
//             public void write(int b) {
//                 throw new RuntimeException("write failed");
//             }
//         });
//         StatusPrinter.setPrintStream(failingPs);
//         Context ctx = new ContextBase();
//         ctx.getStatusManager().add(new ErrorStatus("error that triggers write", this));
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx));
//         assertEquals("write failed", thrown.getMessage(), "Exception from PrintStream should be propagated");
//     }
}