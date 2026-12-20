package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.text.SimpleDateFormat;

// <-- added
// import ch.qos.logback.classic.Level;
// <-- added
// import ch.qos.logback.classic.spi.ThrowableProxy;
// @ExtendWith(MockitoExtension.class)
class StatusPrinter_print_Test {

    /**
     * Captures the text that {@link StatusPrinter} writes.
     */
//     private static ByteArrayOutputStream outputStream;

    /**
     * PrintStream that wraps {@link #outputStream}.
     */
//     private static PrintStream testPrintStream;

    /**
     * The stream to which status information is written.
     */
//     private static PrintStream printStream = System.out;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh output buffer for every test.
//         outputStream = new ByteArrayOutputStream();
//         testPrintStream = new PrintStream(outputStream);
        // Instruct StatusPrinter to use our test PrintStream.
        StatusPrinter.setPrintStream(testPrintStream);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the default PrintStream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        // Close the streams we created.
        testPrintStream.close();
        // Help GC.
        testPrintStream = null;
        outputStream = null;
    }

    /**
     * Builds a mock {@link Context} whose {@link StatusManager} returns the given list.
     */
//     private static Context mockContextWithStatuses(List<Status> statuses) {
//         Context context = mock(Context.class);
//         StatusManager sm = mock(StatusManager.class);
//         // The real StatusManager returns a mutable copy; we mimic that.
//         when(sm.getCopyOfStatusList()).thenReturn(new ArrayList<>(statuses));
//         when(context.getStatusManager()).thenReturn(sm);
//         return context;
//     }

    /**
     * Allows tests (or callers) to redirect the output to a custom {@link PrintStream}.
     *
     * @param ps the new stream; if {@code null} the default {@code System.out} is used.
     */
//     public static void setPrintStream(PrintStream ps) {
//         printStream = (ps == null) ? System.out : ps;
//     }

    /**
     * Print the contents of the context's status data using the default threshold (0).
     *
     * @param context the {@link Context} whose statuses should be printed; may be {@code null}.
     */
    public static void print(Context context) {
        // delegate to the overloaded method that accepts a threshold
        print(context, 0L);
    }

    /**
     * Print the contents of the context's status data using the supplied threshold.
     *
     * @param context   the {@link Context} whose statuses should be printed; may be {@code null}.
     * @param threshold timestamps older than this value are ignored.
     */
//     public static void print(Context context, long threshold) {
//         // Defensive checks – the tests expect that nothing is printed for these cases.
//         if (context == null) {
//             // silently ignore a null context
//             return;
//         }
//         StatusManager sm = context.getStatusManager();
//         if (sm == null) {
//             // no status manager → nothing to print
//             return;
//         }
//         List<Status> statusList = sm.getCopyOfStatusList();
//         if (statusList == null || statusList.isEmpty()) {
//             // empty list → nothing to print
//             return;
//         }
//         // Simple date formatter used by the original Logback printer.
//         SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss,SSS");
//         for (Status status : statusList) {
//             if (status == null) {
//                 // skip null entries gracefully
//                 continue;
//             }
//             // Apply the timestamp threshold filter.
//             if (status.getTimeStamp() < threshold) {
//                 continue;
//             }
//             // Build the line: "<time> |-LEVEL in <origin class>"
//             String time = sdf.format(new Date(status.getTimeStamp()));
//             String level = status.getLevel() >= 0 ? status.getLevelString() : "UNKNOWN";
//             String origin = (status.getOrigin() != null) ? status.getOrigin().getName() : "null";
//             StringBuilder line = new StringBuilder();
//             line.append(time).append(" |-").append(level).append(" in ").append(origin);
//             // Append the message (may be null – we print the literal "null").
//             line.append(" ").append(String.valueOf(status.getMessage()));
//             // Print the main line.
//             printStream.println(line.toString());
//             // If there is a throwable, print its stack trace.
//             if (status.getThrowableProxy() != null) {
//                 // The original implementation uses ThrowableProxy; we simply delegate to its
//                 // toString() which contains the stack trace.
//                 printStream.println(status.getThrowableProxy().getThrowable());
//             }
//         }
//     }

    /**
     * Verifies that a simple {@link InfoStatus} added to a {@link Context}
     * is printed by {@link StatusPrinter#print(Context)} and that the
     * resulting line contains the expected class name and level.
     */
//     @Test
//     void shouldPrintInfoStatus() {
//         // GIVEN: a Context with a single INFO status.
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("test message", this));
//         // WHEN: we ask the printer to print the context.
//         StatusPrinter.print(context);
//         // THEN: the captured output contains the formatted INFO line.
//         String result = outputStream.toString();
//         String expectedFragment = "|-INFO in " + this.getClass().getName();
//         assertTrue(result.contains(expectedFragment), "Output should contain '" + expectedFragment + "' but was: " + result);
//     }

//     @Test
//     @DisplayName("Null context should be ignored without exception")
//     void NullContext() {
//         // GIVEN
//         Context nullContext = null;
//         // WHEN / THEN – no exception should be thrown and nothing written.
//         assertDoesNotThrow(() -> StatusPrinter.print(nullContext));
//         assertEquals("", outputStream.toString(), "When context is null the printer must produce no output.");
//     }

//     @Test
//     @DisplayName("Context without a StatusManager produces no output")
//     void ContextWithoutStatusManager() {
//         // GIVEN
//         Context context = mock(Context.class);
//         when(context.getStatusManager()).thenReturn(null);
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         assertEquals("", outputStream.toString(), "If the context has no StatusManager the printer must not write anything.");
//     }

//     @Test
//     @DisplayName("Empty status list results in no output")
//     void EmptyStatusList() {
//         // GIVEN
//         Context context = mockContextWithStatuses(Collections.emptyList());
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         assertEquals("", outputStream.toString(), "An empty status list should lead to no printed lines.");
//     }
}