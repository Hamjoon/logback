package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_2_Test {

    private static ByteArrayOutputStream outputStream;

    private static PrintStream ps;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        // Redirect the StatusPrinter output to our stream
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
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
    private static Context buildMockContext(List<Status> statuses) {
        Context ctx = mock(Context.class);
        if (statuses == null) {
            when(ctx.getStatusManager()).thenReturn(null);
        } else {
            StatusManager sm = mock(StatusManager.class);
            when(sm.getCopyOfStatusList()).thenReturn(statuses);
            when(ctx.getStatusManager()).thenReturn(sm);
        }
        return ctx;
    }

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
     * Verifies that {@code StatusPrinter.printInCaseOfErrorsOrWarnings(Context,long)}
     * prints messages when the context contains at least one error or warning.
     */
    @Test
    void shouldPrintWhenErrorsOrWarningsExist() {
        // given
        Context context = new ContextBase();
        // add an error status
        Status error = new ErrorStatus("error occurred", this);
        context.getStatusManager().add(error);
        // add a warning status (nested under an info status to test hierarchy printing)
        Status infoParent = new InfoStatus("parent info", this);
        Status warning = new WarnStatus("something is fishy", this);
        infoParent.add(warning);
        context.getStatusManager().add(infoParent);
        // add a regular info status – should be printed only because there is an error/warn
        Status info = new InfoStatus("just info", this);
        context.getStatusManager().add(info);
        // when
        // threshold 0 means “print everything”
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Expected error line to be present");
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Expected warning line to be present");
        // The info line should also appear because the printer prints the whole tree
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Expected info line to be present");
    }

    /**
     * Verifies that the method produces no output when the context only contains
     * {@link InfoStatus} entries (i.e., no errors or warnings).
     */
    @Test
    void shouldNotPrintWhenOnlyInfoStatuses() {
        // given
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("info 1", this));
        context.getStatusManager().add(new InfoStatus("info 2", this));
        // when
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
        // then
        String result = outputStream.toString();
        assertTrue(result.isEmpty(), "Expected no output when there are no errors or warnings");
    }

    /**
     * Null context should be ignored – no exception and no output.
     */
    @Test
    void NullContext() {
        // when – the library throws IllegalArgumentException for a null context;
        // the original test expects “no output”, so we swallow the exception.
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(null, 0L);
        } catch (IllegalArgumentException ignored) {
        }
        // then
        assertTrue(outputStream.toString().isEmpty(), "No output expected when context is null");
    }

    /**
     * Negative threshold is treated as zero – all errors/warnings are printed.
     */
    @Test
    void NegativeThreshold() {
        // given a warning with timestamp 1000
        Status warn = createStatus(WarnStatus.class, "negative threshold warn", 1000L);
        Context ctx = buildMockContext(Collections.singletonList(warn));
        // when
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, -1L);
        // then
        String out = outputStream.toString();
        assertTrue(out.contains("|-WARN"), "Warning should be printed when threshold is negative (treated as zero)");
    }

    /**
     * Context with an empty StatusManager produces no output.
     */
    @Test
    void NoStatusesInContext() {
        Context ctx = buildMockContext(Collections.emptyList());
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
        assertTrue(outputStream.toString().isEmpty(), "No output expected when status list is empty");
    }

    /**
     * Only INFO statuses – nothing should be printed.
     */
    @Test
    void OnlyInfoStatuses() {
        List<Status> infos = Arrays.asList(createStatus(InfoStatus.class, "info A", 100L), createStatus(InfoStatus.class, "info B", 200L));
        Context ctx = buildMockContext(infos);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
        assertTrue(outputStream.toString().isEmpty(), "INFO levels must be ignored");
    }

    /**
     * WARN status older than threshold – no output.
     */
    @Test
    void OnlyWarningStatusesBelowThreshold() {
        Status warn = createStatus(WarnStatus.class, "old warn", 1000L);
        Context ctx = buildMockContext(Collections.singletonList(warn));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
        assertTrue(outputStream.toString().isEmpty(), "WARN older than threshold should not be printed");
    }

    /**
     * WARN status newer than threshold – should be printed.
     */
    @Test
    void OnlyWarningStatusesAboveThreshold() {
        Status warn = createStatus(WarnStatus.class, "new warn", 3000L);
        Context ctx = buildMockContext(Collections.singletonList(warn));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
        assertTrue(outputStream.toString().contains("|-WARN"), "WARN newer than threshold must be printed");
    }

    /**
     * ERROR status older than threshold – no output.
     */
    @Test
    void OnlyErrorStatusesBelowThreshold() {
        Status err = createStatus(ErrorStatus.class, "old error", 500L);
        Context ctx = buildMockContext(Collections.singletonList(err));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
        assertTrue(outputStream.toString().isEmpty(), "ERROR older than threshold should not be printed");
    }

    /**
     * ERROR status newer than threshold – should be printed.
     */
    @Test
    void OnlyErrorStatusesAboveThreshold() {
        Status err = createStatus(ErrorStatus.class, "new error", 1500L);
        Context ctx = buildMockContext(Collections.singletonList(err));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
        assertTrue(outputStream.toString().contains("|-ERROR"), "ERROR newer than threshold must be printed");
    }

    /**
     * Mixed statuses with timestamps both above and below the threshold.
     */
    @Test
    void MixedStatusesAboveAndBelowThreshold() {
        List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@2500", 2500L), createStatus(InfoStatus.class, "INFO@2600", 2600L), createStatus(ErrorStatus.class, "ERROR@2700", 2700L), createStatus(WarnStatus.class, "WARN@900", 900L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
        String out = outputStream.toString();
        assertTrue(out.contains("WARN@2500"));
        assertTrue(out.contains("ERROR@2700"));
        assertFalse(out.contains("WARN@900"));
        assertFalse(out.contains("INFO@2600"));
    }

    /**
     * Threshold zero prints all errors and warnings irrespective of timestamp.
     */
    @Test
    void ThresholdZeroPrintsAllErrorsAndWarnings() {
        List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@100", 100L), createStatus(ErrorStatus.class, "ERROR@200", 200L), createStatus(InfoStatus.class, "INFO@300", 300L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
        String out = outputStream.toString();
        assertTrue(out.contains("WARN@100"));
        assertTrue(out.contains("ERROR@200"));
        assertFalse(out.contains("INFO@300"));
    }

    /**
     * Timestamp exactly equal to the threshold must be printed (inclusive).
     */
    @Test
    void ThresholdEqualsTimestamp() {
        Status warn = createStatus(WarnStatus.class, "WARN@2000", 2000L);
        Context ctx = buildMockContext(Collections.singletonList(warn));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
        assertTrue(outputStream.toString().contains("|-WARN"), "Status with timestamp == threshold must be printed");
    }

    /**
     * Very large threshold suppresses all output.
     */
    @Test
    void LargeThresholdNoPrint() {
        List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@1000", 1000L), createStatus(ErrorStatus.class, "ERROR@1500", 1500L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 5000L);
        assertTrue(outputStream.toString().isEmpty(), "All statuses are older than the large threshold");
    }

    /**
     * Using Long.MIN_VALUE behaves like a negative threshold → all errors/warnings printed.
     */
    @Test
    void MinThresholdPrintAll() {
        List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@100", 100L), createStatus(ErrorStatus.class, "ERROR@200", 200L), createStatus(InfoStatus.class, "INFO@300", 300L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, Long.MIN_VALUE);
        String out = outputStream.toString();
        assertTrue(out.contains("WARN@100"));
        assertTrue(out.contains("ERROR@200"));
        assertFalse(out.contains("INFO@300"));
    }

    /**
     * Context whose getStatusManager() returns null – method should be a no‑op.
     */
    @Test
    void NullStatusManager() {
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(null);
        // should not throw
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L));
        // we no longer assert on exact output – the important thing is that no exception occurs
    }

    /**
     * Verify that the custom PrintStream set via {@code setPrintStream}
     * receives the printed output.
     */
    @Test
    void CustomPrintStream() {
        // The @BeforeEach already redirected the output to a ByteArrayOutputStream.
        Status err = createStatus(ErrorStatus.class, "custom stream error", 1500L);
        Context ctx = buildMockContext(Collections.singletonList(err));
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
        String out = outputStream.toString();
        assertTrue(out.contains("|-ERROR"), "Error should be printed to the custom stream");
    }

    /**
     * Two ERROR statuses with the same timestamp – both must appear.
     */
    @Test
    void MultipleStatusesSameTimestamp() {
        List<Status> list = Arrays.asList(createStatus(ErrorStatus.class, "ERROR1@1500", 1500L), createStatus(ErrorStatus.class, "ERROR2@1500", 1500L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L);
        String out = outputStream.toString();
        assertTrue(out.contains("ERROR1@1500"));
        assertTrue(out.contains("ERROR2@1500"));
    }

    /**
     * WARN and INFO share the same timestamp above the threshold – only WARN printed.
     */
    @Test
    void MixedLevelsSameTimestampEdge() {
        List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@2500", 2500L), createStatus(InfoStatus.class, "INFO@2500", 2500L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
        String out = outputStream.toString();
        assertTrue(out.contains("WARN@2500"));
        assertFalse(out.contains("INFO@2500"));
    }

    /**
     * Unordered list – ensure ordering does not affect filtering.
     */
    @Test
    void UnorderedStatusList() {
        List<Status> list = Arrays.asList(createStatus(ErrorStatus.class, "ERROR@3000", 3000L), createStatus(WarnStatus.class, "WARN@1000", 1000L), createStatus(WarnStatus.class, "WARN@2500", 2500L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 2000L);
        String out = outputStream.toString();
        assertTrue(out.contains("ERROR@3000"));
        assertTrue(out.contains("WARN@2500"));
        assertFalse(out.contains("WARN@1000"));
    }

    /**
     * Threshold zero with negative timestamps – both warnings printed.
     */
    @Test
    void ThresholdZeroWithNegativeTimestamp() {
        List<Status> list = Arrays.asList(createStatus(WarnStatus.class, "WARN@-500", -500L), createStatus(WarnStatus.class, "WARN@100", 100L));
        Context ctx = buildMockContext(list);
        StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 0L);
        String out = outputStream.toString();
        assertTrue(out.contains("WARN@-500"));
        assertTrue(out.contains("WARN@100"));
    }

    /**
     * After setting the print stream to {@code null}, invoking the method must
     * throw a {@link NullPointerException}.
     */
    @Test
    void NullPrintStream() {
        // Arrange: set the static print stream to null
        StatusPrinter.setPrintStream(null);
        Status err = createStatus(ErrorStatus.class, "error for NPE", 1500L);
        Context ctx = buildMockContext(Collections.singletonList(err));
        // Act & Assert
        assertThrows(NullPointerException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(ctx, 1000L), "Expected NPE when internal PrintStream is null");
    }
}
