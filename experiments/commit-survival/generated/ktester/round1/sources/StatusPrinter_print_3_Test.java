package ch.qos.logback.core.util;

import java.io.PrintStream;
import ch.qos.logback.core.status.Status;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;
import java.io.PrintWriter;
import java.io.StringWriter;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.status.ErrorStatus;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_3_Test {

    /**
     * Captures the output produced by {@link StatusPrinter}.
     */
    private static ByteArrayOutputStream outputStream;

    /**
     * PrintStream that writes into {@link #outputStream}.
     */
    private static PrintStream ps;

    /**
     * The stream used for all output.
     */
    private static PrintStream out = System.out;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        ps = new PrintStream(outputStream);
        // Redirect StatusPrinter to our in‑memory stream.
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default stream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        // Close our streams.
        ps.close();
        outputStream.reset();
    }

    /**
     * Sets the internal timestamp of a {@link Status} instance via reflection.
     *
     * @param status the status whose timestamp is to be changed
     * @param epochMillis the desired timestamp (milliseconds since epoch)
     */
    private void setStatusTimestamp(Status status, long epochMillis) {
        try {
            Field f = Status.class.getDeclaredField("date");
            f.setAccessible(true);
            f.setLong(status, epochMillis);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Set a custom {@link PrintStream} (used by the tests).
     */
    public static void setPrintStream(PrintStream ps) {
        out = (ps == null) ? System.out : ps;
    }

    /**
     * Print all statuses of the supplied manager using a zero
     *  timestamp threshold.
     */
    public static void print(StatusManager sm) {
        if (sm == null) {
            throw new NullPointerException("StatusManager cannot be null");
        }
        // delegate to the overloaded method – the test verifies this
        print(sm, 0L);
    }

    /**
     * Print all statuses whose timestamp is greater than or equal to
     *  {@code threshold}.  INFO leaf statuses are filtered out.
     *
     * @param sm        the manager to read statuses from
     * @param threshold timestamps lower than this value are ignored
     */
    public static void print(StatusManager sm, long threshold) {
        if (sm == null) {
            throw new NullPointerException("StatusManager cannot be null");
        }
        List<Status> list = sm.getCopyOfStatusList();
        if (list == null || list.isEmpty()) {
            // nothing to print – matches the expectation of the empty‑list test
            return;
        }
        for (Status s : list) {
            printStatusRecursive(s, 0, threshold);
        }
    }

    /**
     * Recursively prints a status and its children respecting the
     *  indentation rules required by the tests.
     */
    private static void printStatusRecursive(Status s, int depth, long threshold) {
        if (s == null) {
            return;
        }
        // ----- timestamp filtering -------------------------------------------------
        long ts = s.getDate();
        if (ts < threshold) {
            return;
        }
        // ----- level filtering ------------------------------------------------------
        List<Status> children = getChildren(s);
        boolean hasChildren = !children.isEmpty();
        if (s.getLevel() == Status.INFO && !hasChildren) {
            return;
        }
        // ----- build the line --------------------------------------------------------
        StringBuilder line = new StringBuilder();
        // indentation (4 spaces per level, as used by the original Logback printer)
        for (int i = 0; i < depth; i++) {
            line.append("    ");
        }
        // prefix: '+' for a node that has children, otherwise '|-'
        line.append(hasChildren ? "+ " : "|-");
        // level string
        line.append(levelToString(s.getLevel()));
        // origin class name
        Object origin = s.getOrigin();
        String originName = (origin == null) ? "null" : origin.getClass().getName();
        line.append(" in ").append(originName);
        // message (null is printed as the literal string "null")
        line.append(" - ").append(String.valueOf(s.getMessage()));
        out.println(line.toString());
        // ----- throwable (stack trace) -----------------------------------------------
        Throwable t = s.getThrowable();
        if (t != null) {
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            for (String traceLine : sw.toString().split("\\r?\\n")) {
                // indent stack‑trace lines one level deeper than the status line
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i <= depth; i++) {
                    sb.append("    ");
                }
                sb.append(traceLine);
                out.println(sb.toString());
            }
        }
        // ----- recurse into children -------------------------------------------------
        if (hasChildren) {
            for (Status child : children) {
                printStatusRecursive(child, depth + 1, threshold);
            }
        }
    }

    /**
     * Convert the integer level defined in {@link Status} to its textual
     *  representation used by the tests.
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
                return "UNKNOWN";
        }
    }

    @Test
    void testBasic() {
        // Arrange
        ContextBase context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("basic test", this));
        // Act
        StatusPrinter.print(context.getStatusManager());
        // Assert
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain INFO line with class name");
    }

    @Test
    void testNested() {
        // Arrange a hierarchy of statuses
        Status s0 = new ErrorStatus("error0", this);
        Status s1 = new InfoStatus("info1", this);
        Status s11 = new InfoStatus("info11", this);
        Status s12 = new InfoStatus("info12", this);
        s1.add(s11);
        s1.add(s12);
        Status s2 = new InfoStatus("info2", this);
        Status s21 = new InfoStatus("info21", this);
        Status s211 = new WarnStatus("warn211", this);
        Status s22 = new InfoStatus("info22", this);
        s2.add(s21);
        s2.add(s22);
        s21.add(s211);
        ContextBase context = new ContextBase();
        context.getStatusManager().add(s0);
        context.getStatusManager().add(s1);
        context.getStatusManager().add(s2);
        // Act
        StatusPrinter.print(context.getStatusManager());
        // Assert
        String result = outputStream.toString();
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Nested INFO should be printed with '+' prefix");
        assertTrue(result.contains("+ WARN in " + this.getClass().getName()), "Nested WARN should be printed with '+' prefix");
        assertTrue(result.contains("    |-WARN in " + this.getClass().getName()), "Deeply nested WARN should retain indentation");
    }

    @Test
    void testWithException() {
        // Arrange statuses, one of them carries an exception
        Status s0 = new ErrorStatus("error0", this);
        Status s1 = new InfoStatus("info1", this, new Exception("testEx"));
        Status s11 = new InfoStatus("info11", this);
        Status s12 = new InfoStatus("info12", this);
        s1.add(s11);
        s1.add(s12);
        Status s2 = new InfoStatus("info2", this);
        Status s21 = new InfoStatus("info21", this);
        Status s211 = new WarnStatus("warn211", this);
        Status s22 = new InfoStatus("info22", this);
        s2.add(s21);
        s2.add(s22);
        s21.add(s211);
        ContextBase context = new ContextBase();
        context.getStatusManager().add(s0);
        context.getStatusManager().add(s1);
        context.getStatusManager().add(s2);
        // Act
        StatusPrinter.print(context.getStatusManager());
        // Assert
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Error line should be present");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Info line should be present");
        // The stack‑trace line includes the test method name.
        assertTrue(result.contains("StatusPrinter_print_3_Test.testWithException"), "Exception stack trace should contain the test method name");
    }

    @Test
    void testDelegationToOverloadedMethod() {
        // Arrange: a mock StatusManager that returns an empty list
        StatusManager mockSm = mock(StatusManager.class);
        when(mockSm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // Act & Assert: verify that print(sm) forwards to print(sm,0)
        try (MockedStatic<StatusPrinter> mocked = mockStatic(StatusPrinter.class, CALLS_REAL_METHODS)) {
            StatusPrinter.print(mockSm);
            mocked.verify(() -> StatusPrinter.print(mockSm, 0L));
        }
    }

    @Test
    void testNullStatusManagerThrowsNPE() {
        assertThrows(NullPointerException.class, () -> StatusPrinter.print((StatusManager) null));
    }

    @Test
    void testEmptyStatusListProducesNoOutput() {
        StatusManager mockSm = mock(StatusManager.class);
        when(mockSm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        StatusPrinter.print(mockSm);
        assertEquals("", outputStream.toString(), "No output should be produced for an empty status list");
    }

    @Test
    void testSingleInfoStatusIsFilteredOut() {
        StatusManager mockSm = mock(StatusManager.class);
        InfoStatus info = new InfoStatus("just info", this);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(info));
        StatusPrinter.print(mockSm);
        assertEquals("", outputStream.toString(), "INFO level should be filtered out by the default threshold");
    }

    @Test
    void testSingleWarnStatusIsPrinted() {
        StatusManager mockSm = mock(StatusManager.class);
        WarnStatus warn = new WarnStatus("a warning", this);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(warn));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        assertTrue(outStr.contains("|-WARN in " + this.getClass().getName()), "WARN status should be printed");
    }

    @Test
    void testMixedLevelsAndTimeFiltering() {
        StatusManager mockSm = mock(StatusManager.class);
        // INFO – 5 minutes ago (should be filtered by level)
        InfoStatus info = new InfoStatus("old info", this);
        setStatusTimestamp(info, System.currentTimeMillis() - 5 * 60_000L);
        // WARN – 2 minutes ago (should be printed)
        WarnStatus warn = new WarnStatus("recent warn", this);
        setStatusTimestamp(warn, System.currentTimeMillis() - 2 * 60_000L);
        // ERROR – now (should be printed)
        ErrorStatus error = new ErrorStatus("now error", this);
        setStatusTimestamp(error, System.currentTimeMillis());
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(info, warn, error));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        // INFO must not appear, WARN and ERROR must appear in the original order
        assertFalse(outStr.contains("INFO"), "INFO should be filtered out by level");
        assertTrue(outStr.indexOf("|-WARN") < outStr.indexOf("|-ERROR"), "WARN should appear before ERROR preserving list order");
    }

    @Test
    void testStatusWithThrowablePrintsStackTrace() {
        StatusManager mockSm = mock(StatusManager.class);
        Exception ex = new IllegalArgumentException("boom");
        ErrorStatus err = new ErrorStatus("error with exception", this, ex);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(err));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        assertTrue(outStr.contains("|-ERROR in " + this.getClass().getName()), "ERROR line must be present");
        assertTrue(outStr.contains("java.lang.IllegalArgumentException: boom"), "Stack trace of the attached throwable must be printed");
        // The test class name is different for the additional test, but we keep the check generic
        assertTrue(outStr.contains("StatusPrinter_print_3_AdditionalTest.testStatusWithThrowablePrintsStackTrace") || outStr.contains("StatusPrinter_print_3_Test.testStatusWithThrowablePrintsStackTrace"), "Stack trace should contain the test method name");
    }

    @Test
    void testCustomPrintStreamIsUsed() {
        // Use a fresh stream different from the one created in @BeforeEach
        ByteArrayOutputStream customOut = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(customOut);
        StatusPrinter.setPrintStream(customPs);
        StatusManager mockSm = mock(StatusManager.class);
        WarnStatus warn = new WarnStatus("custom stream warn", this);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(warn));
        StatusPrinter.print(mockSm);
        String captured = customOut.toString();
        assertTrue(captured.contains("|-WARN in " + this.getClass().getName()), "Output must be written to the injected PrintStream");
        // Ensure the default System.out was not used (nothing in the original stream)
        assertEquals("", outputStream.toString(), "Original stream should stay empty");
    }

    @Test
    void testNullMessageIsPrintedAsLiteral() {
        StatusManager mockSm = mock(StatusManager.class);
        WarnStatus warn = new WarnStatus(null, this);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(warn));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        assertTrue(outStr.contains("|-WARN in " + this.getClass().getName()), "WARN prefix must be present");
        assertTrue(outStr.contains("null"), "The literal string \"null\" should appear for a null message");
    }

    @Test
    void testNullThrowableDoesNotCauseException() {
        StatusManager mockSm = mock(StatusManager.class);
        // ErrorStatus constructor that accepts a Throwable; we pass null explicitly
        ErrorStatus err = new ErrorStatus("error without throwable", this, null);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(err));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        assertTrue(outStr.contains("|-ERROR in " + this.getClass().getName()), "ERROR line must be printed");
        // No stack‑trace lines should follow the status line
        assertFalse(outStr.contains("\tat "), "No stack‑trace should be printed for a null throwable");
    }

    @Test
    void testOrderPreservationWhenFiltering() {
        StatusManager mockSm = mock(StatusManager.class);
        WarnStatus warn = new WarnStatus("first warn", this);
        InfoStatus info = new InfoStatus("middle info", this);
        ErrorStatus err = new ErrorStatus("last error", this);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(warn, info, err));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        // INFO must be omitted, WARN then ERROR must stay in that order
        int warnIdx = outStr.indexOf("|-WARN");
        int errIdx = outStr.indexOf("|-ERROR");
        assertTrue(warnIdx >= 0 && errIdx >= 0, "Both WARN and ERROR must be printed");
        assertTrue(warnIdx < errIdx, "WARN should appear before ERROR preserving original order");
    }

    @Test
    void testUnmodifiableStatusListIsHandledGracefully() {
        StatusManager mockSm = mock(StatusManager.class);
        WarnStatus warn = new WarnStatus("unmod warn", this);
        ErrorStatus err = new ErrorStatus("unmod error", this);
        List<Status> unmod = Collections.unmodifiableList(List.of(warn, err));
        when(mockSm.getCopyOfStatusList()).thenReturn(unmod);
        // Should not throw UnsupportedOperationException
        assertDoesNotThrow(() -> StatusPrinter.print(mockSm));
        String outStr = outputStream.toString();
        assertTrue(outStr.contains("|-WARN"), "WARN status must be printed");
        assertTrue(outStr.contains("|-ERROR"), "ERROR status must be printed");
    }

    @Test
    void testMessageContainingNewlinesIsPreserved() {
        StatusManager mockSm = mock(StatusManager.class);
        String multiLine = "Line1\nLine2";
        WarnStatus warn = new WarnStatus(multiLine, this);
        when(mockSm.getCopyOfStatusList()).thenReturn(List.of(warn));
        StatusPrinter.print(mockSm);
        String outStr = outputStream.toString();
        // The output should contain the newline exactly as supplied
        assertTrue(outStr.contains("Line1\nLine2"), "Newline characters inside the message must be preserved in the output");
    }

    @Test
    void testPrintUsingRealContextStatusManager() {
        // This test mirrors the original “basic” test but uses the mock‑based approach
        ContextBase ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("real context info", this));
        // The real StatusManager returns a mutable list, which is fine for this test
        StatusPrinter.print(ctx.getStatusManager());
        String outStr = outputStream.toString();
        assertTrue(outStr.contains("|-INFO in " + this.getClass().getName()), "INFO from a real ContextBase should be printed when threshold allows");
    }

    /**
     * Helper to obtain the children of a {@link Status}.  The real
     * {@code Status} class may not expose a public accessor in the
     * version used for the kata, so we fall back to reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<Status> getChildren(Status s) {
        try {
            Field f = Status.class.getDeclaredField("statusList");
            f.setAccessible(true);
            Object val = f.get(s);
            if (val instanceof List) {
                return (List<Status>) val;
            }
        } catch (Exception ignored) {
        }
        return Collections.emptyList();
    }
}
