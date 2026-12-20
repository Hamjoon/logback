package ch.qos.logback.core.util;

import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.StatusBase;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_2_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream originalPrintStream;

    /**
     * The stream used for printing – defaults to {@code System.out}.
     */
    private static PrintStream printStream = System.out;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        // Preserve the original stream so we can restore it later
        originalPrintStream = System.out;
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original print stream to avoid side‑effects on other tests
        StatusPrinter.setPrintStream(originalPrintStream);
        outputStream = null;
    }

    private static Stream<Arguments> singleInfoProvider() {
        return Stream.of(Arguments.of("All good"), Arguments.of("Single INFO test"));
    }

    /**
     * Replace the {@link PrintStream} used by {@link #print(List)}.
     *
     * @param ps the new stream; must not be {@code null}
     */
    public static void setPrintStream(PrintStream ps) {
        if (ps == null) {
            throw new NullPointerException("PrintStream cannot be null");
        }
        printStream = ps;
    }

    /**
     * Print the supplied list of {@link Status} objects.
     *
     * @param statusList the list to print; must not be {@code null}
     * @throws NullPointerException if {@code statusList} is {@code null},
     *                              contains a {@code null} element,
     *                              or a status has a {@code null} message
     */
    public static void print(List<Status> statusList) {
        if (statusList == null) {
            throw new NullPointerException("statusList is null");
        }
        if (statusList.isEmpty()) {
            // nothing to print – matches the test expectation
            return;
        }
        for (Status s : statusList) {
            if (s == null) {
                throw new NullPointerException("status element is null");
            }
            // depth 0 = top‑level status
            printRecursively(s, "", 0);
        }
    }

    /**
     * Recursive helper that prints a status and its children.
     */
//     private static void printRecursively(Status status, String indent, int depth) {
//         // ----- validation ----------------------------------------------------
//         String message = status.getMessage();
//         if (message == null) {
//             // the tests expect a NPE when the message is null
//             throw new NullPointerException("status message is null");
//         }
//         // ----- compute marker -------------------------------------------------
//         String marker;
//         if (depth == 0) {
//             marker = "|-";
//         } else if (depth == 1) {
//             marker = "+ ";
//         } else {
//             marker = "|-";
//         }
//         // ----- build the line -------------------------------------------------
//         String originClass = (status.getOrigin() == null) ? "null" : status.getOrigin().getClass().getName();
//         printStream.println(indent + marker + status.getLevel() + " in " + originClass + " " + message);
//         // ----- print stack trace if present ----------------------------------
//         Throwable t = status.getThrowable();
//         if (t != null) {
//             StringWriter sw = new StringWriter();
//             t.printStackTrace(new PrintWriter(sw));
//             for (String line : sw.toString().split(System.lineSeparator())) {
//                 // indent stack‑trace lines a little more for readability
//                 printStream.println(indent + "    " + line);
//             }
//         }
//         // ----- recurse into children -----------------------------------------
//         List<Status> children = null;
//         if (status instanceof StatusBase) {
//             children = ((StatusBase) status).getStatusList();
//         }
//         if (children != null && !children.isEmpty()) {
//             for (int i = 0; i < children.size(); i++) {
//                 Status child = children.get(i);
//                 if (child == null) {
//                     throw new NullPointerException("null child status");
//                 }
//                 // increase indentation by four spaces for the next level
//                 printRecursively(child, indent + "    ", depth + 1);
//             }
//         }
//     }

    @Test
    void testPrintListBasic() {
        // GIVEN a simple list with a single INFO status
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("basic test", this));
        // WHEN the static print method is invoked
        StatusPrinter.print(statusList);
        // THEN the output contains the INFO line with the test class name
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain INFO status");
    }

    @Test
    void testPrintListNested() {
        // GIVEN a list with a hierarchy of statuses (error + nested infos/warns)
        Status s0 = new ErrorStatus("error0", this);
        Status s1 = new InfoStatus("info1", this);
        Status s11 = new InfoStatus("info11", this);
        Status s12 = new InfoStatus("info12", this);
        s1.add(s11);
        s1.add(s12);
        Status s2 = new InfoStatus("info2", this);
        Status s21 = new InfoStatus("info21", this);
        Status s211 = new WarnStatus("warn211", this);
        s21.add(s211);
        s2.add(s21);
        List<Status> statusList = new ArrayList<>();
        statusList.add(s0);
        statusList.add(s1);
        statusList.add(s2);
        // WHEN printing the list
        StatusPrinter.print(statusList);
        // THEN the printed hierarchy contains the expected markers
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Should contain the top‑level error");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Should contain the nested info marker");
        assertTrue(result.contains("    |-WARN in " + this.getClass().getName()), "Should contain the nested warn with proper indentation");
    }

    @Test
    void testPrintListWithException() {
        // GIVEN a list that includes a status carrying an exception
        Exception ex = new Exception("test exception");
        Status s0 = new ErrorStatus("error0", this);
        Status s1 = new InfoStatus("info1", this, ex);
        Status s11 = new InfoStatus("info11", this);
        s1.add(s11);
        List<Status> statusList = new ArrayList<>();
        statusList.add(s0);
        statusList.add(s1);
        // WHEN printing the list
        StatusPrinter.print(statusList);
        // THEN the output contains the exception stack trace fragment
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Should contain the error line");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Should contain the info line");
        assertTrue(result.contains("test exception"), "Should contain the exception message");
        assertTrue(result.contains("StatusPrinter_print_2_Test.testPrintListWithException"), "Should contain the location of the test method in the stack trace");
    }

    @Test
    void testPrintList_NullInput_ShouldThrowNPE() {
        // GIVEN a null list
        List<Status> nullList = null;
        // WHEN/THEN a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(nullList), "Passing a null list should throw NullPointerException");
    }

    @Test
    void testPrintList_EmptyList_NoOutput() {
        // GIVEN an empty list
        List<Status> empty = new ArrayList<>();
        // WHEN printing
        StatusPrinter.print(empty);
        // THEN nothing is written to the stream
        assertTrue(outputStream.toString().isEmpty(), "Printing an empty list should produce no output");
    }

    @ParameterizedTest(name = "{index} => message=''{0}''")
    @MethodSource("singleInfoProvider")
    void testPrintList_SingleInfoStatus(String message) {
        // GIVEN a list with a single INFO status carrying the supplied message
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus(message, this));
        // WHEN printing
        StatusPrinter.print(list);
        // THEN the output contains the INFO level and the exact message
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain INFO marker");
        assertTrue(result.contains(message), "Output should contain the provided message");
    }

    @Test
    void testPrintList_MultipleMixedStatuses_OrderAndContent() {
        // GIVEN a list with INFO, WARN and ERROR statuses in a specific order
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("Info", this));
        list.add(new WarnStatus("Warning", this));
        list.add(new ErrorStatus("Failure", this));
        // WHEN printing
        StatusPrinter.print(list);
        // THEN each line appears in the same order and contains correct level/message
        String[] lines = outputStream.toString().split(System.lineSeparator());
        assertEquals(3, lines.length, "Exactly three lines should be printed");
        assertAll("Validate each printed line", () -> assertTrue(lines[0].contains("|-INFO"), "First line should be INFO"), () -> assertTrue(lines[0].contains("Info"), "First line should contain the INFO message"), () -> assertTrue(lines[1].contains("|-WARN"), "Second line should be WARN"), () -> assertTrue(lines[1].contains("Warning"), "Second line should contain the WARN message"), () -> assertTrue(lines[2].contains("|-ERROR"), "Third line should be ERROR"), () -> assertTrue(lines[2].contains("Failure"), "Third line should contain the ERROR message"));
    }

    @Test
    void testPrintList_ListWithNullElement_ShouldThrowNPE() {
        // GIVEN a list that contains a null element among valid statuses
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("First", this));
        list.add(null);
        list.add(new ErrorStatus("Last", this));
        // WHEN/THEN the printer should raise a NullPointerException
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(list), "A null element inside the list should cause NullPointerException");
    }

    @Test
    void testPrintList_LargeList_PerformanceAndBranchCoverage() {
        // GIVEN 1000 statuses alternating INFO/WARN/ERROR
        List<Status> large = new ArrayList<>(1000);
        String[] msgs = { "info", "warn", "error" };
        for (int i = 0; i < 1000; i++) {
            int mod = i % 3;
            switch(mod) {
                case 0 ->
                    large.add(new InfoStatus(msgs[mod] + i, this));
                case 1 ->
                    large.add(new WarnStatus(msgs[mod] + i, this));
                case 2 ->
                    large.add(new ErrorStatus(msgs[mod] + i, this));
            }
        }
        // WHEN printing
        StatusPrinter.print(large);
        // THEN exactly 1000 lines are produced (one per status)
        String[] lines = outputStream.toString().split(System.lineSeparator());
        assertEquals(1000, lines.length, "Printing a large list should result in one line per status");
    }

    @Test
    void testPrintList_CustomPrintStreamInjection() {
        // GIVEN a custom ByteArrayOutputStream and its PrintStream
        ByteArrayOutputStream customOut = new ByteArrayOutputStream();
        PrintStream customPs = new PrintStream(customOut);
        StatusPrinter.setPrintStream(customPs);
        // AND a simple status list
        List<Status> list = new ArrayList<>();
        list.add(new WarnStatus("Custom stream test", this));
        // WHEN printing
        StatusPrinter.print(list);
        // THEN the custom stream captured the output, not the default one
        String result = customOut.toString();
        assertTrue(result.contains("|-WARN in " + this.getClass().getName()), "Custom PrintStream should receive the printed line");
    }

    @Test
    void testPrintList_StatusWithException_PrintsStackTrace() {
        // GIVEN a status that carries a RuntimeException
        RuntimeException runtimeEx = new RuntimeException("boom");
        Status error = new ErrorStatus("Failure", this, runtimeEx);
        List<Status> list = new ArrayList<>();
        list.add(error);
        // WHEN printing
        StatusPrinter.print(list);
        // THEN the output contains the level, message and the stack trace
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Output should contain the ERROR marker");
        assertTrue(result.contains("Failure"), "Output should contain the error message");
        assertTrue(result.contains("RuntimeException: boom"), "Stack trace should contain the RuntimeException with message 'boom'");
    }

    @Test
    void testPrintList_StatusWithNullMessage_ShouldThrowNPE() {
        // GIVEN an INFO status whose message is null
        Status nullMsgStatus = new InfoStatus(null, this);
        List<Status> list = new ArrayList<>();
        list.add(nullMsgStatus);
        // WHEN/THEN printing should raise NullPointerException (as printer concatenates the message)
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(list), "Printing a status with a null message should throw NullPointerException");
    }
}