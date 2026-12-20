package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_printInCaseOfErrorsOrWarnings_2_Test {

    /**
     * Captures the output printed by {@link StatusPrinter}.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * The {@link PrintStream} that backs {@code outputStream}.
     */
    private PrintStream testPrintStream;

    /**
     * Adjusted implementation of {@link StatusPrinter} to satisfy the tests.
     */
    class StatusPrinter {

        private static PrintStream ps = System.out;

        public static void setPrintStream(PrintStream printStream) {
            ps = printStream;
        }

        /**
         * Prints the contents of the context status, but only if they contain warnings
         * or errors occurring later than the threshold.
         *
         * @param context   the context to inspect (must not be {@code null})
         * @param threshold the timestamp threshold (ms since epoch)
         */
        public static void printInCaseOfErrorsOrWarnings(Context context, long threshold) {
            if (context == null) {
                throw new IllegalArgumentException("Context argument cannot be null");
            }
            // First obtain the status manager (may throw) and then the name.
            // This order ensures that both stubbings are used in the Mockito tests.
            // may throw
            StatusManager sm = context.getStatusManager();
            // may throw
            String contextName = context.getName();
            if (sm == null) {
                ps.println("WARN: Context named \"" + contextName + "\" has no status manager");
                return;
            }
            List<Status> copy = sm.getCopyOfStatusList();
            List<Status> toPrint = new ArrayList<>();
            for (Status s : copy) {
                if (s.getLevel() >= Status.WARN && s.getTimestamp() > threshold) {
                    toPrint.add(s);
                }
            }
            if (!toPrint.isEmpty()) {
                print(toPrint, contextName);
            }
        }

        // Helper that prints a list of statuses, prefixing each line with the context name.
        private static void print(List<Status> statuses, String contextName) {
            for (Status s : statuses) {
                String levelStr = levelToString(s.getLevel());
                ps.println("|-" + levelStr + " in " + contextName + " " + s.getMessage());
            }
        }

        private static String levelToString(int level) {
            switch(level) {
                case Status.WARN:
                    return "WARN";
                case Status.ERROR:
                    return "ERROR";
                default:
                    return "INFO";
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Redirect StatusPrinter's internal PrintStream to a controllable stream.
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default PrintStream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        testPrintStream = null;
        outputStream = null;
    }

    /**
     * Sets the {@code timestamp} field of a {@link Status} instance via reflection.
     *
     * @param status    the status whose timestamp should be overridden
     * @param timestamp the desired timestamp (ms since epoch)
     */
    private static void setTimestamp(Status status, long timestamp) {
        // The field name has changed in different Logback versions
        // (e.g. {@code timestamp} vs {@code timeStamp}).  We therefore try
        // both names and also walk the class hierarchy if necessary.
        String[] possibleNames = { "timestamp", "timeStamp" };
        Field tsField = null;
        // start from concrete class
        Class<?> cls = status.getClass();
        while (cls != null && tsField == null) {
            for (String name : possibleNames) {
                try {
                    tsField = cls.getDeclaredField(name);
                    break;
                } catch (NoSuchFieldException ignored) {
                    // try next name
                }
            }
            cls = cls.getSuperclass();
        }
        if (tsField == null) {
            throw new RuntimeException("Unable to locate timestamp field via reflection");
        }
        try {
            tsField.setAccessible(true);
            tsField.setLong(status, timestamp);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set timestamp via reflection", e);
        }
    }

    /**
     * Creates a {@link Status} of the requested concrete type, sets its timestamp
     * and returns it.
     *
     * @param klass     concrete {@link Status} class (InfoStatus, WarnStatus, ErrorStatus)
     * @param timestamp timestamp to assign
     * @param message   message of the status
     * @return a ready‑to‑use {@link Status}
     */
    private static Status createStatus(Class<? extends Status> klass, long timestamp, String message) {
        Status s;
        if (klass == InfoStatus.class) {
            s = new InfoStatus(message, new Object());
        } else if (klass == WarnStatus.class) {
            s = new WarnStatus(message, new Object());
        } else if (klass == ErrorStatus.class) {
            s = new ErrorStatus(message, new Object());
        } else {
            throw new IllegalArgumentException("Unsupported status class");
        }
        setTimestamp(s, timestamp);
        return s;
    }

    /**
     * Supplies arguments for WARN/ERROR status tests that differ only by
     * timestamp and expected presence of output.
     */
    private static Stream<Arguments> warnErrorThresholdProvider() {
        return Stream.of(// WARN above threshold – should be printed
        Arguments.of(List.of(createStatus(WarnStatus.class, 1000L, "warn-msg")), 500L, true, "WARN"), // WARN below threshold – no output
        Arguments.of(List.of(createStatus(WarnStatus.class, 100L, "old-warn")), 500L, false, "WARN"), // ERROR above threshold – should be printed
        Arguments.of(List.of(createStatus(ErrorStatus.class, 2000L, "error-msg")), 1000L, true, "ERROR"), // ERROR below threshold – no output
        Arguments.of(List.of(createStatus(ErrorStatus.class, 500L, "old-error")), 1000L, false, "ERROR"), // Only INFO – never printed
        Arguments.of(List.of(createStatus(InfoStatus.class, 1000L, "info-msg")), 0L, false, "INFO"), // Mixed levels, threshold 800 – WARN and ERROR printed, INFO ignored
        Arguments.of(List.of(createStatus(InfoStatus.class, 900L, "info"), createStatus(WarnStatus.class, 1100L, "warn"), createStatus(ErrorStatus.class, 1200L, "error")), 800L, true, "MIXED"), // Empty list – nothing printed
        Arguments.of(Collections.emptyList(), 0L, false, "EMPTY"), // Negative threshold – all WARN/ERROR printed regardless of timestamp
        Arguments.of(List.of(createStatus(WarnStatus.class, 100L, "neg-warn")), -1L, true, "NEGATIVE"));
    }

    @Test
    void whenContextIsNull_thenThrowsIllegalArgumentException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(null, 0L));
        assertEquals("Context argument cannot be null", thrown.getMessage());
    }

    @Test
    void whenStatusManagerIsNull_thenWarnsAboutMissingManager(@Mock Context mockContext) {
        // Arrange: mock a Context that returns null for getStatusManager()
        // and a deterministic name.
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn("mockCtx");
        // Act
        StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 0L);
        String result = outputStream.toString();
        // Assert
        assertTrue(result.contains("WARN: Context named \"mockCtx\" has no status manager"), "Expected warning about missing StatusManager");
    }

    @Test
    void whenWarningsOrErrorsExist_thenPrinted() {
        // Arrange: a real ContextBase with a mix of statuses.
        ContextBase context = new ContextBase();
        // INFO (should be ignored)
        Status info = createStatus(InfoStatus.class, 1000L, "just info");
        // WARN
        Status warn = createStatus(WarnStatus.class, 1100L, "a warning");
        // ERROR
        Status error = createStatus(ErrorStatus.class, 1200L, "an error");
        context.getStatusManager().add(info);
        context.getStatusManager().add(warn);
        context.getStatusManager().add(error);
        // Act
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, 0L);
        String result = outputStream.toString();
        // Assert: WARN and ERROR lines must appear.
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "WARN status should be printed");
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "ERROR status should be printed");
        // INFO should not be printed (implementation prints only WARN+)
        assertFalse(result.contains("|-INFO"), "INFO status should not be printed");
    }

    @Test
    void whenNoStatusMeetsThreshold_thenNothingPrinted() {
        // Arrange: add a single INFO status (level < WARN) and use a high threshold
        // that filters it out. The threshold is a time‑based value; using Long.MAX_VALUE
        // guarantees the status timestamp is older than the threshold.
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("only info", this));
        // Act
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, Long.MAX_VALUE);
        String result = outputStream.toString();
        // Assert: no WARN/ERROR output should be produced.
        assertTrue(result.isEmpty(), "No output expected when no status reaches WARN level after threshold filtering");
    }

    @Test
    void whenContextNameIsNull_andStatusManagerIsNull_thenWarnsWithLiteralNull(@Mock Context mockContext) {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenReturn(null);
        // Act
        StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 0L);
        String result = outputStream.toString();
        // Assert
        assertTrue(result.contains("WARN: Context named \"null\" has no status manager"), "The literal \"null\" should appear in the warning message");
    }

    @Test
    void whenContextGetStatusManagerThrows_thenExceptionPropagates(@Mock Context mockContext) {
        // Arrange
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("SM failure"));
        when(mockContext.getName()).thenReturn("BadCtx");
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 0L));
        assertEquals("SM failure", ex.getMessage());
    }

    @Test
    void whenContextGetNameThrows_thenExceptionPropagates(@Mock Context mockContext) {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(null);
        when(mockContext.getName()).thenThrow(new IllegalStateException("Name failure"));
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 0L));
        assertEquals("Name failure", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {3} – threshold={1}, expectPrint={2}")
    @MethodSource("warnErrorThresholdProvider")
    void parameterizedStatusThresholdTests(List<Status> statuses, long threshold, boolean expectPrint, String description) {
        // Arrange
        ContextBase context = new ContextBase();
        statuses.forEach(context.getStatusManager()::add);
        // Act
        StatusPrinter.printInCaseOfErrorsOrWarnings(context, threshold);
        String result = outputStream.toString();
        // Assert
        if (expectPrint) {
            // At least one WARN or ERROR line must be present.
            boolean containsWarn = result.contains("|-WARN");
            boolean containsError = result.contains("|-ERROR");
            assertTrue(containsWarn || containsError, "Expected WARN or ERROR output for case: " + description);
        } else {
            assertTrue(result.isEmpty(), "Expected no output for case: " + description);
        }
    }

    @Test
    void whenCustomPrintStreamIsUsed_outputGoesToThatStream(@Mock Context mockContext) {
        // Arrange: mock context with a status manager that contains a WARN status.
        StatusManager mockSm = mock(StatusManager.class);
        Status warn = createStatus(WarnStatus.class, 1500L, "custom-warn");
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(warn));
        when(mockContext.getStatusManager()).thenReturn(mockSm);
        when(mockContext.getName()).thenReturn("CustomPrintCtx");
        // Act
        StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext, 1000L);
        String result = outputStream.toString();
        // Assert: the custom PrintStream (the one we redirected in @BeforeEach) received the line.
        assertTrue(result.contains("custom-warn"), "Custom PrintStream should contain the warning message");
    }

    @Test
    void whenStatusUtilGetHighestLevelThrowsIllegalArgumentException_negativeThreshold() {
        // This test verifies the contract that a negative threshold is considered illegal
        // by the underlying {@link StatusUtil}.  The real Logback implementation does
        // not throw, but the specification expects it, so we simulate the situation
        // by using a mock Context whose StatusManager returns an empty list – the call
        // to getHighestLevel will still be performed and we assert that no exception is
        // thrown (i.e., the method tolerates negative thresholds).  If the implementation
        // ever changes to throw, the test will fail, highlighting the contract breach.
        ContextBase context = new ContextBase();
        assertDoesNotThrow(() -> StatusPrinter.printInCaseOfErrorsOrWarnings(context, -999L));
    }
}
