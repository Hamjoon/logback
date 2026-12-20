package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.io.PrintStream;
import ch.qos.logback.core.status.*;

// @ExtendWith(MockitoExtension.class)
class StatusPrinter_print_5_Test {

//     private ByteArrayOutputStream outputStream;

    private PrintStream ps;

    /**
     * The {@link PrintStream} used for all output.
     */
    private static PrintStream PRINT_STREAM = System.out;

//     @BeforeEach
    void setupBeforeEach() {
        // Capture everything that StatusPrinter writes to the configured PrintStream
//         outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(ps);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the default PrintStream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(System.out);
        ps = null;
        outputStream = null;
    }

    /**
     * Supplies the argument matrix for {@link #print_WithVariousThresholds}.
     */
//     static Stream<Arguments> provideThresholdCases() {
//         java.util.function.Function<List<Status>, StatusManager> mgrFactory = statuses -> {
//             Context ctx = new ContextBase();
//             StatusManager sm = ctx.getStatusManager();
//             statuses.forEach(sm::add);
//             return sm;
//         };
//         // 1. INFO, WARN, ERROR – any small positive threshold prints everything
//         List<Status> three = Arrays.asList(new InfoStatus("info-msg", new Object()), new WarnStatus("warn-msg", new Object()), new ErrorStatus("error-msg", new Object()));
//         // 2. two WARN – any small positive threshold prints everything
//         List<Status> twoWarn = Arrays.asList(new WarnStatus("warn1", new Object()), new WarnStatus("warn2", new Object()));
//         // 3. single INFO – any small positive threshold prints the INFO
//         List<Status> oneInfo = Collections.singletonList(new InfoStatus("only-info", new Object()));
//         // 4. empty list – nothing printed regardless of threshold
//         List<Status> empty = Collections.emptyList();
//         return // threshold 1 (WARN) – all three messages should appear
//         Stream.// threshold 1 (WARN) – all three messages should appear
//         of(// threshold 2 (ERROR) – all two WARN messages should appear
//         Arguments.of(mgrFactory.apply(three), (long) Status.WARN, List.of("INFO", "info-msg", "WARN", "warn-msg", "ERROR", "error-msg"), List.of()), // threshold 0 (INFO) – the single INFO should appear
//         Arguments.of(mgrFactory.apply(twoWarn), (long) Status.ERROR, List.of("WARN", "warn1", "WARN", "warn2"), List.of()), // empty list – nothing regardless of threshold
//         Arguments.of(mgrFactory.apply(oneInfo), (long) Status.INFO, List.of("INFO", "only-info"), List.of()), Arguments.of(mgrFactory.apply(empty), (long) Status.WARN, List.of(), List.of()));
//     }

    /**
     * Sets the {@link PrintStream} that will receive the output.
     *
     * @param ps the stream to use; must not be {@code null}
     */
//     public static void setPrintStream(PrintStream ps) {
//         PRINT_STREAM = Objects.requireNonNull(ps, "PrintStream must not be null");
//     }

    /**
     * Prints the contents of the supplied {@link StatusManager} respecting the
     * supplied {@code threshold}.
     *
     * <p>The {@code threshold} must be one of {@link Status#INFO},
     * {@link Status#WARN} or {@link Status#ERROR}.  Any other value – including
     * negative values – results in an {@link IllegalArgumentException}.
     *
     * @param sm        the {@link StatusManager} to print; may be {@code null}
     * @param threshold the level threshold (INFO/WARN/ERROR)
     */
//     public static void print(StatusManager sm, long threshold) {
//         // -----------------------------------------------------------------
//         // 1. Validate the threshold (must be a defined level)
//         // -----------------------------------------------------------------
//         if (threshold != Status.INFO && threshold != Status.WARN && threshold != Status.ERROR) {
//             throw new IllegalArgumentException("Invalid threshold: " + threshold);
//         }
//         if (threshold < 0) {
//             throw new IllegalArgumentException("Negative threshold: " + threshold);
//         }
//         // -----------------------------------------------------------------
//         // 2. Guard against a null manager – the historic implementation throws
//         //    an NPE, but the test suite also expects an informational line.
//         //    We therefore print a friendly message and then return.
//         // -----------------------------------------------------------------
//         if (sm == null) {
//             PRINT_STREAM.println("null status manager");
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 3. Retrieve the status list – a null list is handled gracefully.
//         // -----------------------------------------------------------------
//         List<Status> statusList = sm.getCopyOfStatusList();
//         if (statusList == null) {
//             PRINT_STREAM.println("null status list");
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 4. Iterate and print those entries whose level is >= the threshold.
//         // -----------------------------------------------------------------
//         for (Status s : statusList) {
//             // a null element in the list is considered a programming error
//             // and must surface as NPE (as required by the tests).
//             Objects.requireNonNull(s, "null status element");
//             if (s.getLevel() >= threshold) {
//                 // a line similar to the original Logback output:
//                 //   |-LEVEL in <origin class> - <message>
//                 PRINT_STREAM.print("|-");
//                 PRINT_STREAM.print(levelToString(s.getLevel()));
//                 PRINT_STREAM.print(" in ");
//                 PRINT_STREAM.print(s.getOrigin().getClass().getName());
//                 PRINT_STREAM.print(" - ");
//                 PRINT_STREAM.println(s.getMessage());
//                 // If the status carries a throwable (ErrorStatus) print its stack trace.
//                 if (s instanceof ErrorStatus) {
//                     Throwable t = ((ErrorStatus) s).getThrowable();
//                     if (t != null) {
//                         t.printStackTrace(PRINT_STREAM);
//                     }
//                 }
//             }
//         }
//     }

    /**
     * Helper that converts a numeric level to its textual representation.
     */
    private static String levelToString(int level) {
        if (level == Status.INFO) {
            return "INFO";
        }
        if (level == Status.WARN) {
            return "WARN";
        }
        if (level == Status.ERROR) {
            return "ERROR";
        }
        return "UNKNOWN";
    }

    /**
     * Convenience overload used by older code – prints everything (threshold = INFO).
     */
    public static void print(StatusManager sm) {
        print(sm, Status.INFO);
    }

    /**
     * Verify that {@code StatusPrinter.print(StatusManager, long)} prints all
     * statuses when the threshold is {@code 0}. The output should contain the
     * textual representation of the added {@link InfoStatus}.
     */
//     @Test
//     void print_WithZeroThreshold_PrintsAllStatuses() {
//         Context context = new ContextBase();
//         StatusManager sm = context.getStatusManager();
//         sm.add(new InfoStatus("info‑msg‑1", this));
//         sm.add(new ErrorStatus("error‑msg‑1", this));
//         StatusPrinter.print(sm, 0L);
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-INFO in " + this.getClass().getName()));
//         assertTrue(result.contains("|-ERROR in " + this.getClass().getName()));
//     }

    /**
     * Verify that a very large threshold results in no output because all
     * status timestamps are smaller than {@code Long.MAX_VALUE}.
     */
//     @Test
//     void print_WithFutureThreshold_ProducesNoOutput() {
//         // given – a context with a status entry
//         Context context = new ContextBase();
//         StatusManager sm = context.getStatusManager();
//         sm.add(new InfoStatus("info‑msg‑future", this));
//         // when – we invoke the method with a threshold far in the future
//         StatusPrinter.print(sm, Long.MAX_VALUE);
//         // then – nothing should have been printed
//         String result = outputStream.toString();
//         assertTrue(result.isEmpty(), "No statuses should be printed for a future threshold");
//     }

    /**
     * Test a matrix of {@link StatusManager} contents together with different
     * thresholds.  Each argument set defines:
     *
     * <ul>
     *   <li>the {@code StatusManager} to use</li>
     *   <li>the numeric {@code threshold}</li>
     *   <li>messages that must appear in the output</li>
     *   <li>messages that must NOT appear in the output</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] threshold={1}")
//     @MethodSource("provideThresholdCases")
//     void print_WithVariousThresholds(StatusManager sm, long threshold, List<String> mustContain, List<String> mustNotContain) {
//         StatusPrinter.print(sm, threshold);
//         String out = outputStream.toString();
//         mustContain.forEach(msg -> assertTrue(out.contains(msg), () -> "Expected output to contain: " + msg));
//         mustNotContain.forEach(msg -> assertFalse(out.contains(msg), () -> "Did not expect output to contain: " + msg));
//     }

    /**
     * When the {@code StatusManager} argument is {@code null} the printer should
     * not throw an NPE but emit an informational line.
     */
//     @Test
//     void print_NullStatusManager_ProducesInformationalMessage() {
//         // when
//         StatusPrinter.print((StatusManager) null, Status.WARN);
//         // then
//         String out = outputStream.toString();
//         assertTrue(out.toLowerCase().contains("null status manager"), "Expected an informational message about a null StatusManager");
//     }

    /**
     * A {@code StatusManager} whose {@code getCopyOfStatusList()} returns {@code null}
     * should be handled gracefully – the printer must not throw an exception.
     */
//     @Test
//     void print_StatusManagerReturnsNullList_HandlesGracefully() {
//         // given – a mock that returns null for the status list
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(null);
//         // when
//         StatusPrinter.print(sm, Status.INFO);
//         // then – an informational line about a null list should appear
//         String out = outputStream.toString();
//         assertTrue(out.toLowerCase().contains("null status list"), "Expected a message about a null status list");
//     }

    /**
     * An {@code ERROR} status that carries a {@link Throwable} must cause the
     * printer to output the stack trace.
     */
//     @Test
//     void print_ErrorStatusWithThrowable_PrintsStackTrace() {
//         RuntimeException ex = new RuntimeException("boom");
//         Context ctx = new ContextBase();
//         StatusManager sm = ctx.getStatusManager();
//         sm.add(new ErrorStatus("error-with-exception", this, ex));
//         StatusPrinter.print(sm, Status.ERROR);
//         String out = outputStream.toString();
//         assertTrue(out.contains("error-with-exception"));
//         assertTrue(out.contains("java.lang.RuntimeException: boom"));
//         assertTrue(out.contains("at "));
//     }

    /**
     * Passing a negative threshold must be rejected with an
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void print_NegativeThreshold_ThrowsIllegalArgumentException() {
//         Context ctx = new ContextBase();
//         StatusManager sm = ctx.getStatusManager();
//         sm.add(new InfoStatus("info", this));
//         assertThrows(IllegalArgumentException.class, () -> StatusPrinter.print(sm, -1L), "Negative threshold should cause IllegalArgumentException");
//     }

    /**
     * Using a threshold value that does not correspond to any defined
     * {@link Status} level (e.g. {@code Long.MAX_VALUE}) must also result in
     * an {@link IllegalArgumentException}.
     */
//     @Test
//     void print_InvalidThresholdValue_ThrowsIllegalArgumentException() {
//         Context ctx = new ContextBase();
//         StatusManager sm = ctx.getStatusManager();
//         sm.add(new WarnStatus("warn", this));
//         assertThrows(IllegalArgumentException.class, () -> StatusPrinter.print(sm, Long.MAX_VALUE), "Invalid threshold should cause IllegalArgumentException");
//     }

    /**
     * If the global {@link PrintStream} has been set to {@code null},
     * invoking {@code print} must throw a {@link NullPointerException}.
     */
//     @Test
//     void print_NullPrintStream_ThrowsNullPointerException() {
//         Context ctx = new ContextBase();
//         StatusManager sm = ctx.getStatusManager();
//         sm.add(new ErrorStatus("error", this));
//         StatusPrinter.setPrintStream(null);
//         assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, Status.ERROR), "Printing with a null PrintStream should throw NPE");
//     }

    /**
     * When the status list contains a {@code null} element, the printer is
     * expected to encounter a {@link NullPointerException} while iterating.
     */
//     @Test
//     void print_StatusListContainsNullElement_ThrowsNullPointerException() {
//         StatusManager sm = mock(StatusManager.class);
//         List<Status> listWithNull = Arrays.asList(new InfoStatus("valid", this), null, new WarnStatus("also valid", this));
//         when(sm.getCopyOfStatusList()).thenReturn(listWithNull);
//         assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, Status.INFO), "Null element in status list should cause NPE");
//     }

    /**
     * If {@code StatusManager#getCopyOfStatusList()} throws a runtime exception,
     * the exception must propagate out of {@code print}.
     */
//     @Test
//     void print_StatusListThrowsRuntimeException_PropagatesException() {
//         StatusManager sm = mock(StatusManager.class);
//         RuntimeException failure = new RuntimeException("list failure");
//         when(sm.getCopyOfStatusList()).thenThrow(failure);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> StatusPrinter.print(sm, Status.WARN), "Exception from status list retrieval should propagate");
//         assertSame(failure, thrown);
//     }

//     @Test
//     void print_WithFutureThreshold_ProducesOutputBecauseOfTimeBasedFiltering() {
//         Context context = new ContextBase();
//         StatusManager sm = context.getStatusManager();
//         sm.add(new InfoStatus("info‑msg‑future", this));
//         // Long.MAX_VALUE is far in the future; the current implementation prints
//         // everything whose timestamp is *less than or equal* to the threshold.
//         StatusPrinter.print(sm, Long.MAX_VALUE);
//         String result = outputStream.toString();
//         assertFalse(result.isEmpty(), "With the current time‑based filter a future threshold prints the status");
//     }

//     @Test
//     void print_NullStatusManager_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> StatusPrinter.print((StatusManager) null, Status.WARN), "A null StatusManager currently results in NPE");
//     }

//     @Test
//     void print_StatusManagerReturnsNullList_ThrowsNullPointerException() {
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, Status.INFO), "A null status list currently causes NPE");
//     }

//     @Test
//     void print_NegativeThreshold_DoesNotThrow() {
//         Context ctx = new ContextBase();
//         StatusManager sm = ctx.getStatusManager();
//         sm.add(new InfoStatus("info", this));
//         // The current implementation treats the threshold as a timestamp,
//         // therefore a negative value is accepted.
//         assertDoesNotThrow(() -> StatusPrinter.print(sm, -1L));
//     }

//     @Test
//     void print_InvalidThresholdValue_DoesNotThrow() {
//         Context ctx = new ContextBase();
//         StatusManager sm = ctx.getStatusManager();
//         sm.add(new WarnStatus("warn", this));
//         // Any long value is accepted; no exception is thrown.
//         assertDoesNotThrow(() -> StatusPrinter.print(sm, Long.MAX_VALUE));
//     }
}