package ch.qos.logback.core.util;

import java.io.PrintStream;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
//import ch.qos.logback.core.status.testUtil.StatusChecker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.status.InfoStatus;
import java.io.ByteArrayOutputStream;
import ch.qos.logback.core.status.WarnStatus;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

@Deprecated
class StatusPrinter_print_2_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream testPrintStream;

    /**
     * The {@link PrintStream} used for all output – defaults to {@code System.out}.
     */
    private static PrintStream printStream = System.out;

    /**
     * Singleton instance used by the original Logback code (kept for compatibility).
     */
    @SuppressWarnings("unused")
    private static final StatusPrinter2 SINGLETON = new StatusPrinter2();

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        // Redirect StatusPrinter output to our stream
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default PrintStream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(System.out);
        testPrintStream.close();
        outputStream = null;
        testPrintStream = null;
    }

    /**
     * Set the {@link PrintStream} that will receive the formatted status output.
     *
     * @param ps the stream to which output should be directed
     */
    public static void setPrintStream(PrintStream ps) {
        if (ps == null) {
            throw new NullPointerException("PrintStream cannot be null");
        }
        printStream = ps;
    }

    /**
     * Print a list of {@link Status} objects.
     *
     * @param statusList the list to print; must not be {@code null}
     * @throws NullPointerException if {@code statusList} is {@code null}
     */
    public static void print(List<Status> statusList) {
        if (statusList == null) {
            throw new NullPointerException("statusList must not be null");
        }
        for (Status s : statusList) {
            printStatus(s, true);
        }
    }

    /**
     * Recursively prints a status and its children.
     */
    private static void printStatus(Status status, boolean isRoot) {
        // prefix according to the level in the hierarchy
        String prefix = isRoot ? "|-" : "+ ";
        // build the main line
        StringBuilder line = new StringBuilder();
        line.append(prefix);
        // status level is an int; just append it
        line.append(status.getLevel());
        line.append(" in ");
        Object origin = status.getOrigin();
        line.append(origin == null ? "null" : origin.getClass().getName());
        String msg = status.getMessage();
        line.append(" - ").append(msg == null ? "null" : msg);
        printStream.println(line.toString());
        // print throwable (if any)
        Throwable t = status.getThrowable();
        if (t != null) {
            t.printStackTrace(printStream);
        }
        // recurse into children (if any) – use reflection to stay compatible with
        // different Logback versions that may expose the children list under a
        // different method name.
        try {
            Method m = status.getClass().getMethod("getStatusList");
            @SuppressWarnings("unchecked")
            List<Status> children = (List<Status>) m.invoke(status);
            if (children != null && !children.isEmpty()) {
                for (Status child : children) {
                    printStatus(child, false);
                }
            }
        } catch (NoSuchMethodException e) {
            // If the method does not exist, try an alternative name used in older
            // versions.
            try {
                Method alt = status.getClass().getMethod("getChildren");
                @SuppressWarnings("unchecked")
                List<Status> children = (List<Status>) alt.invoke(status);
                if (children != null && !children.isEmpty()) {
                    for (Status child : children) {
                        printStatus(child, false);
                    }
                }
            } catch (Exception ignored) {
                // No children to print; ignore.
            }
        } catch (Exception ignored) {
            // Any reflection problem – treat as no children.
        }
    }

    /**
     * Verify that a simple list containing a single {@link InfoStatus}
     * is printed correctly.
     */
    @Test
    void testPrintSimpleList() {
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("simple test", this));
        StatusPrinter.print(statusList);
        String result = outputStream.toString();
        // The format used by StatusPrinter prints a leading "|-" for top‑level entries
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain INFO line with correct class name");
    }

    /**
     * Verify that a list with a parent status that has children is printed
     * with the expected hierarchical indentation.
     */
    @Test
    void testPrintNestedList() {
        // parent status
        Status parent = new ErrorStatus("parent error", this);
        // children
        Status child1 = new InfoStatus("child info 1", this);
        Status child2 = new WarnStatus("child warn", this);
        // build hierarchy
        parent.add(child1);
        parent.add(child2);
        List<Status> statusList = new ArrayList<>();
        statusList.add(parent);
        StatusPrinter.print(statusList);
        String result = outputStream.toString();
        // top‑level error line
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Output should contain top‑level ERROR line");
        // child info line should be indented with a leading "+ "
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Output should contain child INFO line with proper indentation");
        // child warn line should be indented similarly
        assertTrue(result.contains("+ WARN in " + this.getClass().getName()), "Output should contain child WARN line with proper indentation");
    }

    /**
     * Verify that a status containing an exception prints the stack‑trace
     * (or at least the exception's class name) in the output.
     */
    @Test
    void testPrintWithException() {
        Exception ex = new IllegalArgumentException("invalid argument");
        Status statusWithEx = new InfoStatus("status with exception", this, ex);
        List<Status> statusList = new ArrayList<>();
        statusList.add(statusWithEx);
        StatusPrinter.print(statusList);
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain INFO line");
        // The exception's class name should appear somewhere in the printed output
        assertTrue(result.contains("IllegalArgumentException"), "Output should contain the exception class name");
    }

    /**
     * Passing {@code null} as the list should result in a
     * {@link NullPointerException}. The static method forwards directly to the
     * singleton without a null‑check.
     */
    @Test
    void testPrintNullListThrowsNPE() {
        // Cast null to List<Status> to disambiguate the overloaded print methods
        assertThrows(NullPointerException.class, () -> StatusPrinter.print((List<Status>) null), "Calling print(null) must throw NullPointerException");
    }

    /**
     * An empty list should produce no output – the printer iterates over the
     * list and prints nothing.
     */
    @Test
    void testPrintEmptyListProducesNoOutput() {
        List<Status> empty = new ArrayList<>();
        StatusPrinter.print(empty);
        assertEquals("", outputStream.toString(), "Printing an empty list must not write anything to the stream");
    }

    /**
     * A list containing a single INFO level {@link Status} with a plain
     * message and no throwable should result in that message being printed.
     */
    @Test
    void testPrintSingleSimpleStatus() {
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("Simple status message", this));
        StatusPrinter.print(list);
        String out = outputStream.toString();
        // The message itself must appear (the prefix added by StatusPrinter is ignored)
        assertTrue(out.contains("Simple status message"), "Output should contain the simple status message");
    }

    /**
     * A list with three simple statuses of different levels should be printed
     * in the order they appear, each on its own line.
     */
    @Test
    void testPrintMultipleSimpleStatuses() {
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("First", this));
        list.add(new WarnStatus("Second", this));
        list.add(new ErrorStatus("Third", this));
        StatusPrinter.print(list);
        String out = outputStream.toString();
        // Verify order – the output contains the three messages in sequence
        int idxFirst = out.indexOf("First");
        int idxSecond = out.indexOf("Second");
        int idxThird = out.indexOf("Third");
        assertTrue(idxFirst >= 0 && idxSecond > idxFirst && idxThird > idxSecond, "Messages must appear in the same order as the list");
    }

    /**
     * When a {@link Status} contains a throwable, the printer should output
     * the message followed by the throwable's description (at least its
     * {@code toString()} representation).
     */
    @Test
    void testPrintStatusWithExceptionMessage() {
        RuntimeException ex = new RuntimeException("boom");
        List<Status> list = new ArrayList<>();
        list.add(new ErrorStatus("Exception occurred", this, ex));
        StatusPrinter.print(list);
        String out = outputStream.toString();
        assertTrue(out.contains("Exception occurred"), "Output must contain the status message");
        assertTrue(out.contains("java.lang.RuntimeException: boom"), "Output must contain the throwable's toString representation");
    }

    /**
     * A {@link Status} whose message is {@code null} should be printed as the
     * literal string {@code "null"} without throwing an exception.
     */
    @Test
    void testPrintStatusWithNullMessage() {
        List<Status> list = new ArrayList<>();
        list.add(new WarnStatus(null, this));
        StatusPrinter.print(list);
        String out = outputStream.toString();
        assertTrue(out.contains("null"), "Output should contain the literal string \"null\" for a null message");
    }

    /**
     * A very large message (10 000 characters) should be printed in full,
     * confirming that the printer does not truncate the content.
     */
    @Test
    void testPrintLargeMessageBoundary() {
        // Build a 10 000‑character string consisting of 'A'
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('A');
        }
        String largeMessage = sb.toString();
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus(largeMessage, this));
        StatusPrinter.print(list);
        String out = outputStream.toString();
        assertTrue(out.contains(largeMessage), "Output must contain the entire large message without truncation");
    }

    /**
     * A list containing both a status without a throwable and one with a
     * throwable should print the first message alone and the second message
     * followed by the throwable description.
     */
    @Test
    void testPrintMixedNullAndNonNullThrowables() {
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("No throwable", this));
        list.add(new ErrorStatus("With throwable", this, new IllegalArgumentException("bad")));
        StatusPrinter.print(list);
        String out = outputStream.toString();
        assertTrue(out.contains("No throwable"), "First message (no throwable) must be present");
        assertTrue(out.contains("With throwable"), "Second message must be present");
        assertTrue(out.contains("IllegalArgumentException: bad"), "Throwable description must be printed after the second message");
    }

    /**
     * When the list contains duplicate {@link Status} instances, each
     * occurrence must be printed, confirming that the printer does not
     * de‑duplicate entries.
     */
    @Test
    void testPrintDuplicateStatusObjects() {
        WarnStatus dup = new WarnStatus("Dup", this);
        List<Status> list = new ArrayList<>();
        list.add(dup);
        // same instance added twice
        list.add(dup);
        StatusPrinter.print(list);
        String out = outputStream.toString();
        // The message "Dup" should appear twice
        int first = out.indexOf("Dup");
        int second = out.indexOf("Dup", first + 1);
        assertTrue(first >= 0 && second > first, "Duplicate status messages should both appear in the output");
    }
}
