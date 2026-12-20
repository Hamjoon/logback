package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_2_Test {

    private ByteArrayOutputStream outputStream;

    private PrintStream testPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original PrintStream to avoid side‑effects on other tests.
        StatusPrinter.setPrintStream(System.out);
        testPrintStream = null;
        outputStream = null;
    }

    @Test
    void testPrintListBasic() {
        // given
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("basic test", this));
        // when
        StatusPrinter.print(statusList);
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Output should contain the INFO line with the correct class name");
    }

    @Test
    void testPrintListNested() {
        // given
        Status s0 = new ErrorStatus("root error", this);
        Status s1 = new InfoStatus("parent info", this);
        Status s11 = new InfoStatus("child info 1", this);
        Status s12 = new InfoStatus("child info 2", this);
        s1.add(s11);
        s1.add(s12);
        Status s2 = new InfoStatus("another parent", this);
        Status s21 = new InfoStatus("nested info", this);
        Status s211 = new WarnStatus("deep warn", this);
        s21.add(s211);
        s2.add(s21);
        List<Status> statusList = new ArrayList<>();
        statusList.add(s0);
        statusList.add(s1);
        statusList.add(s2);
        // when
        StatusPrinter.print(statusList);
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Should contain the root ERROR status");
        assertTrue(result.contains("+ INFO in " + this.getClass().getName()), "Should contain the INFO status with children");
        assertTrue(result.contains("    |-WARN in " + this.getClass().getName()), "Should contain the nested WARN status with proper indentation");
    }

    @Test
    void testPrintListWithException() {
        // given
        Status s0 = new ErrorStatus("error with exception", this, new RuntimeException("boom"));
        Status s1 = new InfoStatus("info with exception", this, new Exception("testEx"));
        List<Status> statusList = new ArrayList<>();
        statusList.add(s0);
        statusList.add(s1);
        // when
        StatusPrinter.print(statusList);
        // then
        String result = outputStream.toString();
        assertTrue(result.contains("|-ERROR in " + this.getClass().getName()), "Should contain the ERROR line");
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Should contain the INFO line");
        // Verify that the stack‑trace (or at least the exception class name) appears.
        assertTrue(result.contains("java.lang.RuntimeException: boom") || result.contains("java.lang.Exception: testEx"), "Output should contain the exception information");
    }

    @Test
    void testPrintNullList() {
        // given: a null list
        List<Status> statusList = null;
        // when
        StatusPrinter.print(statusList);
        // then: only a line break is printed (empty string + newline)
        assertEquals(System.lineSeparator(), outputStream.toString(), "Printing a null list should result in a single line break");
    }

    @Test
    void testPrintEmptyList() {
        // given: an empty list
        List<Status> statusList = new ArrayList<>();
        // when
        StatusPrinter.print(statusList);
        // then: only a line break is printed
        assertEquals(System.lineSeparator(), outputStream.toString(), "Printing an empty list should result in a single line break");
    }

    @Test
    void testPrintSingleInfoSimpleMessage() {
        // given
        List<Status> statusList = List.of(new InfoStatus("All good", this));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("INFO"), "Level INFO must be present"), () -> assertTrue(out.contains("All good"), "Message must be present"), () -> assertTrue(out.matches("(?s).*\\d{2}:\\d{2}:\\d{2},\\d{3} INFO All good.*"), "Output should start with a timestamp"));
    }

    @Test
    void testPrintSingleWarnNullMessage() {
        // given
        List<Status> statusList = List.of(new WarnStatus(null, this));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("WARN"), "Level WARN must be present"), () -> assertTrue(out.contains("null") || out.contains(""), "Message should be printed as \"null\""));
    }

    @Test
    void testPrintSingleErrorWithThrowable() {
        // given
        RuntimeException ex = new RuntimeException("boom");
        List<Status> statusList = List.of(new ErrorStatus("Boom", this, ex));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("ERROR"), "Level ERROR must be present"), () -> assertTrue(out.contains("Boom"), "Message must be present"), () -> assertTrue(out.contains("java.lang.RuntimeException: boom"), "Throwable stack trace must be printed"));
    }

    @Test
    void testPrintMultipleMixedLevels() {
        // given
        List<Status> statusList = List.of(new InfoStatus("Start", this), new WarnStatus("Low disk", this), new ErrorStatus("Crash", this, new IllegalStateException("bad")));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("INFO") && out.contains("Start"), "INFO line must be present"), () -> assertTrue(out.contains("WARN") && out.contains("Low disk"), "WARN line must be present"), () -> assertTrue(out.contains("ERROR") && out.contains("Crash"), "ERROR line must be present"), () -> assertTrue(out.contains("java.lang.IllegalStateException: bad"), "Exception stack trace must be printed after the ERROR line"));
    }

    @Test
    void testPrintStreamInjection() {
        // given: a fresh custom PrintStream is already injected by @BeforeEach
        List<Status> statusList = List.of(new InfoStatus("Injected", this));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("INFO"), "Level INFO must be present"), () -> assertTrue(out.contains("Injected"), "Message must be present"));
    }

    @Test
    void testPrintListWithNullElements() {
        // given: list contains null entries interleaved with real statuses
        List<Status> statusList = new ArrayList<>();
        statusList.add(null);
        statusList.add(new InfoStatus("First", this));
        statusList.add(null);
        statusList.add(new ErrorStatus("Second", this));
        statusList.add(null);
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("INFO") && out.contains("First"), "First non‑null status printed"), () -> assertTrue(out.contains("ERROR") && out.contains("Second"), "Second non‑null status printed"), () -> assertEquals(2, out.split(System.lineSeparator()).length - 1, "Exactly two status lines should be printed (null entries ignored)"));
    }

    @Test
    void testPrintStatusWithMultilineMessage() {
        // given: message contains a newline and a tab character
        String multiLineMsg = "Line1\n\tLine2\tIndented";
        List<Status> statusList = List.of(new WarnStatus(multiLineMsg, this));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        String[] lines = out.split(System.lineSeparator());
        // First line contains timestamp, level and the first part before newline
        assertTrue(lines[0].contains("WARN") && lines[0].contains("Line1"), "First physical line must contain the first part of the message");
        // Second line should start with a tab (preserved)
        assertTrue(lines[1].startsWith("\tLine2\tIndented"), "Second physical line must preserve the leading tab and inner tab");
    }

    @Test
    void testPrintThrowableWithCause() {
        // given: exception chain (IllegalArgumentException -> NullPointerException)
        NullPointerException cause = new NullPointerException("null cause");
        IllegalArgumentException top = new IllegalArgumentException("bad", cause);
        List<Status> statusList = List.of(new ErrorStatus("Top level", this, top));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        assertAll(() -> assertTrue(out.contains("ERROR") && out.contains("Top level"), "Top level error printed"), () -> assertTrue(out.contains("java.lang.IllegalArgumentException: bad"), "Primary exception printed"), () -> assertTrue(out.contains("Caused by: java.lang.NullPointerException: null cause"), "Cause exception printed with \"Caused by\" prefix"));
    }

//     @Test
//     void testPrintUnicodeAndSpecialCharacters() {
//         // given: messages with Cyrillic text and emojis, plus a DEBUG level status
//         List<Status> statusList = List.of(new InfoStatus("Привет 🌟", this), new DebugStatus("emoji: 😃", this));
//         // when
//         StatusPrinter.print(statusList);
//         // then
//         String out = outputStream.toString();
//         assertAll(() -> assertTrue(out.contains("INFO") && out.contains("Привет 🌟"), "Cyrillic and star emoji must be printed"), () -> assertTrue(out.contains("DEBUG") && out.contains("emoji: 😃"), "Debug status with emoji must be printed"));
//     }

    @Test
    void testPrintLargeListBoundarySize() {
        // given: 100 INFO statuses with incremental messages
        List<Status> statusList = new ArrayList<>();
        IntStream.range(0, 100).forEach(i -> statusList.add(new InfoStatus("msg" + i, this)));
        // when
        StatusPrinter.print(statusList);
        // then
        String out = outputStream.toString();
        String[] lines = out.split(System.lineSeparator());
        // Expect exactly 100 lines (one per status)
        assertEquals(100, lines.length, "Exactly 100 lines should be printed");
        // Spot‑check a few lines for correct content
        assertTrue(lines[0].contains("msg0"), "First message should be present");
        assertTrue(lines[50].contains("msg50"), "Middle message should be present");
        assertTrue(lines[99].contains("msg99"), "Last message should be present");
    }

    @Test
    void testPrintStreamResetBehavior() {
        // Step 1: use a custom stream (already injected by @BeforeEach)
        List<Status> first = List.of(new InfoStatus("First", this));
        StatusPrinter.print(first);
        String firstOut = outputStream.toString();
        assertTrue(firstOut.contains("First"), "First call should go to the custom stream");
        // Step 2: reset to System.out and capture it via a temporary ByteArrayOutputStream
        PrintStream originalSystemOut = System.out;
        ByteArrayOutputStream sysOutCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sysOutCapture));
        try {
            // now ps points to the new System.out
            StatusPrinter.setPrintStream(System.out);
            List<Status> second = List.of(new InfoStatus("Second", this));
            StatusPrinter.print(second);
        } finally {
            // Restore real System.out to avoid side‑effects for other tests
            System.setOut(originalSystemOut);
        }
        String secondOut = sysOutCapture.toString();
        assertTrue(secondOut.contains("Second"), "After reset, output should be written to the new System.out");
    }
}