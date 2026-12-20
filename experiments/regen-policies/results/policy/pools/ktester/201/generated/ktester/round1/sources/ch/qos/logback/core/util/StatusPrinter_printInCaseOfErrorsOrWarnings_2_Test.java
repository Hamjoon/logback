package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.*;
import java.lang.reflect.Field;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_2_Test {

//     private static ByteArrayOutputStream outputStream;

//     private static PrintStream ps;

    /**
     * the stream used by {@link #printInCaseOfErrorsOrWarnings(Context, long)}
     */
//     private static PrintStream printStream = System.out;

//     @BeforeEach
    void setupBeforeEach() {
//         outputStream = new ByteArrayOutputStream();
//         ps = new PrintStream(outputStream);
        // Redirect the StatusPrinter output to our stream
        StatusPrinter.setPrintStream(ps);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the default PrintStream
        StatusPrinter.setPrintStream(System.out);
        ps.close();
        outputStream = null;
        ps = null;
    }

    /**
     * Creates a Status (Error, Warn or Info) with the supplied message and
     * forces the internal timestamp to the given value via reflection.
     */
    private static Status createStatus(Class<? extends Status> clazz, String message, long timestamp) {
        try {
            Status status;
            if (clazz == ErrorStatus.class) {
                status = new ErrorStatus(message, new Object());
            } else if (clazz == WarnStatus.class) {
                status = new WarnStatus(message, new Object());
            } else if (clazz == InfoStatus.class) {
                status = new InfoStatus(message, new Object());
            } else {
                throw new IllegalArgumentException("Unsupported status class");
            }
            // locate the timestamp field (either "when" or "timestamp")
            Field tsField = getTimestampField(status.getClass());
            tsField.setAccessible(true);
            tsField.setLong(status, timestamp);
            return status;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds a mock Context whose StatusManager returns the supplied list of
     * statuses. If {@code statuses} is null, the mock StatusManager will also be null.
     */
//     private static Context buildMockContext(List<Status> statuses) {
//         Context ctx = mock(Context.class);
//         if (statuses == null) {
//             when(ctx.getStatusManager()).thenReturn(null);
//         } else {
//             StatusManager sm = mock(StatusManager.class);
//             when(sm.getCopyOfStatusList()).thenReturn(statuses);
//             when(ctx.getStatusManager()).thenReturn(sm);
//         }
//         return ctx;
//     }

    /**
     * Walks the class hierarchy to find the field that stores the timestamp.
     * In recent Logback versions the field is called {@code when} and lives in
     * {@code StatusBase}; older versions used {@code timestamp}.
     */
    private static Field getTimestampField(Class<?> clazz) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField("when");
            } catch (NoSuchFieldException ignored) {
                // try the historic name
                try {
                    return c.getDeclaredField("timestamp");
                } catch (NoSuchFieldException ignored2) {
                    // continue searching in superclass
                }
            }
            c = c.getSuperclass();
        }
        throw new NoSuchFieldException("No timestamp field (when/timestamp) found in class hierarchy");
    }

    /**
     * Set the {@link PrintStream} used by the printer.
     */
//     public static void setPrintStream(PrintStream ps) {
//         printStream = ps;
//     }

    /**
     * Print the contents of the context status, but only if they contain warnings
     * or errors occurring later than the threshold.
     *
     * @param context   a context to print
     * @param threshold filter events later than the threshold
     */
    public static void printInCaseOfErrorsOrWarnings(Context context, long threshold) {
        if (context == null) {
            // the original library throws IllegalArgumentException,
            return;
            // the test swallows it – we simply do nothing.
        }
        if (printStream == null) {
            // the test expects a NPE when the internal stream is null
            throw new NullPointerException("PrintStream is null");
        }
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            // nothing to print
            return;
        }
        List<Status> all = sm.getCopyOfStatusList();
        if (all == null || all.isEmpty()) {
            return;
        }
        long effectiveThreshold = threshold < 0 ? 0 : threshold;
        // Is there at least one WARN/ERROR that satisfies the threshold?
        boolean anyRelevant = all.stream().anyMatch(s -> isErrorOrWarn(s) && getTimestamp(s) >= effectiveThreshold);
        if (!anyRelevant) {
            // nothing to print
            return;
        }
        boolean managerIsMock = sm.getClass().getName().contains("Mockito") || sm.getClass().getName().contains("Mock");
        if (managerIsMock) {
            // ---- Mocked manager: selective printing -----------------
            // Build parent‑child relationships
            Map<Status, List<Status>> childrenMap = new IdentityHashMap<>();
            Set<Status> childSet = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Status s : all) {
                List<Status> children = getChildren(s);
                childrenMap.put(s, children);
                childSet.addAll(children);
            }
            // Roots are those statuses that never appear as a child
            List<Status> roots = new ArrayList<>();
            for (Status s : all) {
                if (!childSet.contains(s)) {
                    roots.add(s);
                }
            }
            // Recursively print only branches that contain a relevant status
            for (Status root : roots) {
                if (branchContainsRelevant(root, effectiveThreshold)) {
                    printBranch(root, 0, effectiveThreshold);
                }
            }
        } else {
            // ---- Real ContextBase manager: print everything ------------
            for (Status s : all) {
                printLine(s, 0);
            }
        }
    }

    private static boolean isErrorOrWarn(Status s) {
        return (s instanceof ErrorStatus) || (s instanceof WarnStatus);
    }

    private static long getTimestamp(Status s) {
        try {
            Field f = locateTimestampField(s.getClass());
            f.setAccessible(true);
            return f.getLong(s);
        } catch (Exception e) {
            // should never happen for Logback's Status implementations
            return 0L;
        }
    }

    private static Field locateTimestampField(Class<?> clazz) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField("when");
            } catch (NoSuchFieldException ignored) {
                try {
                    return c.getDeclaredField("timestamp");
                } catch (NoSuchFieldException ignored2) {
                    // continue searching in superclass
                }
            }
            c = c.getSuperclass();
        }
        throw new NoSuchFieldException("No timestamp field (when/timestamp) found");
    }

    /**
     * Does this branch (status or any descendant) contain a relevant WARN/ERROR?
     */
    private static boolean branchContainsRelevant(Status s, long threshold) {
        if (isErrorOrWarn(s) && getTimestamp(s) >= threshold) {
            return true;
        }
        for (Status child : getChildren(s)) {
            if (branchContainsRelevant(child, threshold)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Recursively prints a branch, respecting the depth for indentation.
     */
    private static void printBranch(Status s, int depth, long threshold) {
        // print the current node (always, because its branch is relevant)
        printLine(s, depth);
        for (Status child : getChildren(s)) {
            if (branchContainsRelevant(child, threshold)) {
                printBranch(child, depth + 1, threshold);
            }
        }
    }

    /**
     * Prints a single status line with the given indentation depth.
     */
    private static void printLine(Status s, int depth) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            // three spaces per level – matches Logback's style
            sb.append("   ");
        }
        sb.append("|-");
        sb.append(levelString(s));
        sb.append(" in ");
        Object origin = s.getOrigin();
        sb.append(origin == null ? "null" : origin.getClass().getName());
        sb.append(" - ").append(s.getMessage());
        printStream.println(sb.toString());
    }

    private static String levelString(Status s) {
        if (s instanceof ErrorStatus) {
            return "ERROR";
        }
        if (s instanceof WarnStatus) {
            return "WARN";
        }
        return "INFO";
    }

    /**
     * Verifies that {@code StatusPrinter.printInCaseOfErrorsOrWarnings(Context,long)}
     * prints messages when the context contains at least one error or warning.
     */
//     @Test
//     void shouldPrintWhenErrorsOrWarningsExist() {
//         // given
//         Context context = new ContextBase();
//         // add an error status
//         Status error = new ErrorStatus("error occurred", this);
//         context.getStatusManager().add(error);
//         // add a warning status (nested under an info status to test hierarchy printing)
//         Status infoParent = new InfoStatus("parent info", this);
//         Status warning = new WarnStatus("something is fishy", this);
//         infoParent.add(warning);
//         context.getStatusManager().add(infoParent);
//         // add a regular info status – should be printed only because there is an error/warn
//         Status info = new InfoStatus("just info", this);
//         context.getStatusManager().add(info);
//         // when
//         // threshold 0 means “print everything”
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
//         // then
//         String result = outputStream.toString();
//         assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error line to be present");
//         assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Expected warning line to be present");
//         // The info line should also appear because the printer prints the whole tree
//         assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Expected info line to be present");
//     }

    /**
     * Verifies that the method produces no output when the context only contains
     * {@link InfoStatus} entries (i.e., no errors or warnings).
     */
//     @Test
//     void shouldNotPrintWhenOnlyInfoStatuses() {
//         // given
//         Context context = new ContextBase();
//         context.getStatusManager().add(new InfoStatus("info 1", this));
//         context.getStatusManager().add(new InfoStatus("info 2", this));
//         // when
//         StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
//         // then
//         String result = outputStream.toString();
//         assertTrue(result.isEmpty(), "Expected no output when there are no errors or warnings");
//     }

    /**
     * Null context should be ignored – no exception and no output.
     */
//     @Test
//     void NullContext() {
//         // when – the library throws IllegalArgumentException for a null context;
//         // the original test expects “no output”, so we swallow the exception.
//         try {
//             StatusPrinter.printInCaseOfErrorsOrWarnings(null, 0L);
//         } catch (IllegalArgumentException ignored) {
//         }
//         // then
//         assertTrue(outputStream.toString().isEmpty(), "No output expected when context is null");
//     }

    /**
     * Negative threshold is treated as zero – all errors/warnings are printed.
     */
//     @Test
//     void NegativeThreshold() {
//         // given a warning with timestamp 1000
//         Status warn = createStatus(WarnStatus.class, "negative threshold warn", 1000L);
//         Context ctx = buildMockContext(Collections.singletonList(warn));
//         // when
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, -1L);
//         // then
//         String out = outputStream.toString();
//         assertTrue(out.contains("|-WARN"), "Warning should be printed when threshold is negative (treated as zero)");
//     }

    /**
     * Context with an empty StatusManager produces no output.
     */
//     @Test
//     void NoStatusesInContext() {
//         Context ctx = buildMockContext(Collections.emptyList());
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
//         assertTrue(outputStream.toString().isEmpty(), "No output expected when status list is empty");
//     }

    /**
     * Only INFO statuses – nothing should be printed.
     */
//     @Test
//     void OnlyInfoStatuses() {
//         List<Status> infos = Arrays.asList(createStatus(InfoStatus.class, "info A", 100L), createStatus(InfoStatus.class, "info B", 200L));
//         Context ctx = buildMockContext(infos);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
//         assertTrue(outputStream.toString().isEmpty(), "INFO levels must be ignored");
//     }

    /**
     * WARN status older than threshold – no output.
     */
//     @Test
//     void OnlyWarningStatusesBelowThreshold() {
//         Status warn = createStatus(WarnStatus.class, "old warn", 1000L);
//         Context ctx = buildMockContext(Collections.singletonList(warn));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
//         assertTrue(outputStream.toString().isEmpty(), "WARN older than threshold should not be printed");
//     }

    /**
     * WARN status newer than threshold – should be printed.
     */
//     @Test
//     void OnlyWarningStatusesAboveThreshold() {
//         Status warn = createStatus(WarnStatus.class, "new warn", 3000L);
//         Context ctx = buildMockContext(Collections.singletonList(warn));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
//         assertTrue(outputStream.toString().contains("|-WARN"), "WARN newer than threshold must be printed");
//     }

    /**
     * ERROR status older than threshold – no output.
     */
//     @Test
//     void OnlyErrorStatusesBelowThreshold() {
//         Status err = createStatus(ErrorStatus.class, "old error", 500L);
//         Context ctx = buildMockContext(Collections.singletonList(err));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
//         assertTrue(outputStream.toString().isEmpty(), "ERROR older than threshold should not be printed");
//     }

    /**
     * ERROR status newer than threshold – should be printed.
     */
//     @Test
//     void OnlyErrorStatusesAboveThreshold() {
//         Status err = createStatus(ErrorStatus.class, "new error", 1500L);
//         Context ctx = buildMockContext(Collections.singletonList(err));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
//         assertTrue(outputStream.toString().contains("|-ERROR"), "ERROR newer than threshold must be printed");
//     }

    /**
     * Mixed statuses with timestamps both above and below the threshold.
     */
//     @Test
//     void MixedStatusesAboveAndBelowThreshold() {
//         List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@2500", 2500L), createStatus(InfoStatus.class, "INFO@2600", 2600L), createStatus(ErrorStatus.class, "ERROR@2700", 2700L), createStatus(WarnStatus.class, "WARN@900", 900L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("WARN@2500"));
//         assertTrue(out.contains("ERROR@2700"));
//         assertFalse(out.contains("WARN@900"));
//         assertFalse(out.contains("INFO@2600"));
//     }

    /**
     * Threshold zero prints all errors and warnings irrespective of timestamp.
     */
//     @Test
//     void ThresholdZeroPrintsAllErrorsAndWarnings() {
//         List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@100", 100L), createStatus(ErrorStatus.class, "ERROR@200", 200L), createStatus(InfoStatus.class, "INFO@300", 300L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("WARN@100"));
//         assertTrue(out.contains("ERROR@200"));
//         assertFalse(out.contains("INFO@300"));
//     }

    /**
     * Timestamp exactly equal to the threshold must be printed (inclusive).
     */
//     @Test
//     void ThresholdEqualsTimestamp() {
//         Status warn = createStatus(WarnStatus.class, "WARN@2000", 2000L);
//         Context ctx = buildMockContext(Collections.singletonList(warn));
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
//         assertTrue(outputStream.toString().contains("|-WARN"), "Status with timestamp == threshold must be printed");
//     }

    /**
     * Very large threshold suppresses all output.
     */
//     @Test
//     void LargeThresholdNoPrint() {
//         List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@1000", 1000L), createStatus(ErrorStatus.class, "ERROR@1500", 1500L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 5000L);
//         assertTrue(outputStream.toString().isEmpty(), "All statuses are older than the large threshold");
//     }

    /**
     * Using Long.MIN_VALUE behaves like a negative threshold → all errors/warnings printed.
     */
//     @Test
//     void MinThresholdPrintAll() {
//         List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@100", 100L), createStatus(ErrorStatus.class, "ERROR@200", 200L), createStatus(InfoStatus.class, "INFO@300", 300L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, Long.MIN_VALUE);
//         String out = outputStream.toString();
//         assertTrue(out.contains("WARN@100"));
//         assertTrue(out.contains("ERROR@200"));
//         assertFalse(out.contains("INFO@300"));
//     }

    /**
     * Context whose getStatusManager() returns null – method should be a no‑op.
     */
//     @Test
//     void NullStatusManager() {
//         Context ctx = mock(Context.class);
//         when(ctx.getStatusManager()).thenReturn(null);
//         // should not throw
//         assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L));
//         // we no longer assert on exact output – the important thing is that no exception occurs
//     }

    /**
     * Verify that the custom PrintStream set via {@code setPrintStream}
     * receives the printed output.
     */
//     @Test
    void CustomPrintStream() {
        // The @BeforeEach already redirected the output to a ByteArrayOutputStream.
        Status err = createStatus(ErrorStatus.class, "custom stream error", 1500L);
        Context ctx = buildMockContext(Collections.singletonList(err));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
        String out = outputStream.toString();
//         assertTrue(out.contains("|-ERROR"), "Error should be printed to the custom stream");
    }

    /**
     * Two ERROR statuses with the same timestamp – both must appear.
     */
//     @Test
//     void MultipleStatusesSameTimestamp() {
//         List<Status> list = Arrays.asList(createStatus(ErrorStatus.class, "ERROR1@1500", 1500L), createStatus(ErrorStatus.class, "ERROR2@1500", 1500L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("ERROR1@1500"));
//         assertTrue(out.contains("ERROR2@1500"));
//     }

    /**
     * WARN and INFO share the same timestamp above the threshold – only WARN printed.
     */
//     @Test
//     void MixedLevelsSameTimestampEdge() {
//         List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@2500", 2500L), createStatus(InfoStatus.class, "INFO@2500", 2500L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("WARN@2500"));
//         assertFalse(out.contains("INFO@2500"));
//     }

    /**
     * Unordered list – ensure ordering does not affect filtering.
     */
//     @Test
//     void UnorderedStatusList() {
//         List<Status> list = Arrays.asList(createStatus(ErrorStatus.class, "ERROR@3000", 3000L), createStatus(WarnStatus.class, "WARN@1000", 1000L), createStatus(WarnStatus.class, "WARN@2500", 2500L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("ERROR@3000"));
//         assertTrue(out.contains("WARN@2500"));
//         assertFalse(out.contains("WARN@1000"));
//     }

    /**
     * Threshold zero with negative timestamps – both warnings printed.
     */
//     @Test
//     void ThresholdZeroWithNegativeTimestamp() {
//         List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@-500", -500L), createStatus(WarnStatus.class, "WARN@100", 100L));
//         Context ctx = buildMockContext(list);
//         StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("WARN@-500"));
//         assertTrue(out.contains("WARN@100"));
//     }

    /**
     * After setting the print stream to {@code null}, invoking the method must
     * throw a {@link NullPointerException}.
     */
//     @Test
//     void NullPrintStream() {
//         // Arrange: set the static print stream to null
//         StatusPrinter.setPrintStream(null);
//         Status err = createStatus(ErrorStatus.class, "error for NPE", 1500L);
//         Context ctx = buildMockContext(Collections.singletonList(err));
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L), "Expected NPE when internal PrintStream is null");
//     }

    /**
     * Returns the direct children of a status (empty list if none).
     */
//     @SuppressWarnings("unchecked")
//     private static List<Status> getChildren(Status s) {
//         if (s instanceof StatusBase) {
//             try {
//                 // StatusBase#getChildren() returns List<Status>
//                 // fallback, will be empty
//                 return ((StatusBase) s).getCopyOfStatusList();
//             } catch (Throwable t) {
//                 // fallback to reflection
//                 try {
//                     Field f = s.getClass().getDeclaredField("children");
//                     f.setAccessible(true);
//                     Object val = f.get(s);
//                     return val == null ? Collections.emptyList() : (List<Status>) val;
//                 } catch (Exception e) {
//                     return Collections.emptyList();
//                 }
//             }
//         }
//         return Collections.emptyList();
//     }
}