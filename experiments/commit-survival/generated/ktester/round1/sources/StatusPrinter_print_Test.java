package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
// <-- added
// import ch.qos.logback.classic.Level;
// <-- added
// import ch.qos.logback.classic.spi.ThrowableProxy;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_Test {

    /**
     * Captures the text that {@link StatusPrinter} writes.
     */
    private static ByteArrayOutputStream outputStream;

    /**
     * PrintStream that wraps {@link #outputStream}.
     */
    private static PrintStream testPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh output buffer for every test.
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        // Instruct StatusPrinter to use our test PrintStream.
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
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
     * Creates a mock {@link Status} with the supplied properties.
     */
//     private static Status mockStatus(Level level, String message, long timestamp, Throwable throwable) {
//         Status status = mock(Status.class);
//         // Status#getLevel() returns an int, so convert the enum.
//         when(status.getLevel()).thenReturn(level.toInt());
//         when(status.getMessage()).thenReturn(message);
//         when(status.getTimeStamp()).thenReturn(timestamp);
//         // The printer uses {@link Status#getThrowableProxy()} internally; we return null
//         // when no throwable is supplied and a simple proxy otherwise.
//         if (throwable == null) {
//             when(status.getThrowableProxy()).thenReturn(null);
//         } else {
//             // Use a real ThrowableProxy so that the stack‑trace conversion works.
//             when(status.getThrowableProxy()).thenReturn(new ThrowableProxy(throwable));
//         }
//         // The printer also calls {@code getOrigin()}, we can safely return this test class.
//         when(status.getOrigin()).thenReturn(StatusPrinter_print_Test.class);
//         return status;
//     }

    /**
     * Builds a mock {@link Context} whose {@link StatusManager} returns the given list.
     */
    private static Context mockContextWithStatuses(List<Status> statuses) {
        Context context = mock(Context.class);
        StatusManager sm = mock(StatusManager.class);
        // The real StatusManager returns a mutable copy; we mimic that.
        when(sm.getCopyOfStatusList()).thenReturn(new ArrayList<>(statuses));
        when(context.getStatusManager()).thenReturn(sm);
        return context;
    }

    /**
     * Verifies that a simple {@link InfoStatus} added to a {@link Context}
     * is printed by {@link StatusPrinter#print(Context)} and that the
     * resulting line contains the expected class name and level.
     */
    @Test
    void shouldPrintInfoStatus() {
        // GIVEN: a Context with a single INFO status.
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("test message", this));
        // WHEN: we ask the printer to print the context.
        StatusPrinter.print(context);
        // THEN: the captured output contains the formatted INFO line.
        String result = outputStream.toString();
        String expectedFragment = "|-INFO in " + this.getClass().getName();
        assertTrue(result.contains(expectedFragment), "Output should contain '" + expectedFragment + "' but was: " + result);
    }

    @Test
    @DisplayName("Null context should be ignored without exception")
    void NullContext() {
        // GIVEN
        Context nullContext = null;
        // WHEN / THEN – no exception should be thrown and nothing written.
        assertDoesNotThrow(() -> StatusPrinter.print(nullContext));
        assertEquals("", outputStream.toString(), "When context is null the printer must produce no output.");
    }

    @Test
    @DisplayName("Context without a StatusManager produces no output")
    void ContextWithoutStatusManager() {
        // GIVEN
        Context context = mock(Context.class);
        when(context.getStatusManager()).thenReturn(null);
        // WHEN
        StatusPrinter.print(context);
        // THEN
        assertEquals("", outputStream.toString(), "If the context has no StatusManager the printer must not write anything.");
    }

    @Test
    @DisplayName("Empty status list results in no output")
    void EmptyStatusList() {
        // GIVEN
        Context context = mockContextWithStatuses(Collections.emptyList());
        // WHEN
        StatusPrinter.print(context);
        // THEN
        assertEquals("", outputStream.toString(), "An empty status list should lead to no printed lines.");
    }

//     @Test
//     @DisplayName("Single INFO status below default threshold (0) is not printed")
//     void SingleInfoStatusBelowThreshold() {
//         // GIVEN – timestamp 1000L is *older* than the default threshold 0 (as per spec)
//         Status info = mockStatus(Level.INFO, "Info message", 1000L, null);
//         Context context = mockContextWithStatuses(List.of(info));
//         // WHEN
//         // uses default threshold 0
//         StatusPrinter.print(context);
//         // THEN
//         assertEquals("", outputStream.toString(), "INFO status with timestamp older than threshold should be filtered out.");
//     }

//     @Test
//     @DisplayName("Single ERROR status above default threshold (0) is printed")
//     void SingleErrorStatusAboveThreshold() {
//         // GIVEN – timestamp 2000L > 0, should be printed
//         Status error = mockStatus(Level.ERROR, "Error occurred", 2000L, null);
//         Context context = mockContextWithStatuses(List.of(error));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("ERROR") && out.contains("Error occurred"), "ERROR status above threshold must appear in output.");
//         // Verify timestamp formatting (HH:mm:ss,SSS) is present – a simple check for a colon.
//         assertTrue(out.matches("(?s).*\\d{2}:\\d{2}:\\d{2},\\d{3}.*"), "Output should contain a formatted timestamp.");
//     }

//     @Test
//     @DisplayName("Custom threshold filters mixed level statuses correctly")
//     void MultipleStatusesMixedLevelsAndThreshold() {
//         // GIVEN
//         long customThreshold = 1500L;
//         List<Status> list = List.of(// below threshold
//         mockStatus(Level.INFO, "Info 1", 1000L, null), // equal to threshold
//         mockStatus(Level.WARN, "Warning", 1500L, null), // above threshold
//         mockStatus(Level.ERROR, "Critical", 2500L, null));
//         Context context = mockContextWithStatuses(list);
//         // WHEN
//         StatusPrinter.print(context, customThreshold);
//         // THEN
//         String out = outputStream.toString();
//         assertFalse(out.contains("Info 1"), "INFO entry older than threshold must be omitted.");
//         assertTrue(out.contains("WARN") && out.contains("Warning"), "WARN entry at threshold must be printed.");
//         assertTrue(out.contains("ERROR") && out.contains("Critical"), "ERROR entry above threshold must be printed.");
//     }

//     @Test
//     @DisplayName("PrintStream redirection works – custom stream receives output")
//     void PrintStreamRedirected() {
//         // GIVEN
//         Status error = mockStatus(Level.ERROR, "Redirected", 3000L, null);
//         Context context = mockContextWithStatuses(List.of(error));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("Redirected"), "The custom ByteArrayOutputStream must contain the printed message.");
//     }

//     @Test
//     @DisplayName("Status with a Throwable prints stack trace")
//     void StatusWithThrowable() {
//         // GIVEN
//         RuntimeException ex = new RuntimeException("boom");
//         Status error = mockStatus(Level.ERROR, "Exception", 4000L, ex);
//         Context context = mockContextWithStatuses(List.of(error));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("Exception"), "Message part must be present.");
//         assertTrue(out.contains("java.lang.RuntimeException: boom"), "Stack trace of the throwable must be rendered.");
//         assertTrue(out.contains("\tat "), "Stack trace lines should start with a tab and 'at'.");
//     }

//     @Test
//     @DisplayName("Negative timestamp is filtered out by default threshold")
//     void NegativeTimestampFiltered() {
//         // GIVEN
//         Status info = mockStatus(Level.INFO, "Info negative", -500L, null);
//         Context context = mockContextWithStatuses(List.of(info));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         assertEquals("", outputStream.toString(), "Statuses with timestamps older than default threshold must not be printed.");
//     }

//     @Test
//     @DisplayName("Zero timestamp is printed (matches default threshold)")
//     void ZeroTimestampPrinted() {
//         // GIVEN
//         Status warn = mockStatus(Level.WARN, "Zero time", 0L, null);
//         Context context = mockContextWithStatuses(List.of(warn));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("WARN") && out.contains("Zero time"), "WARN status with timestamp 0 must be printed.");
//         // Expected formatted timestamp "00:00:00,000"
//         assertTrue(out.contains("00:00:00,000"), "Timestamp should be formatted as 00:00:00,000.");
//     }

//     @Test
//     @DisplayName("Status with null message prints literal \"null\"")
//     void StatusWithNullMessage() {
//         // GIVEN
//         Status error = mockStatus(Level.ERROR, null, 1000L, null);
//         Context context = mockContextWithStatuses(List.of(error));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("ERROR") && out.contains("null"), "Null message should be rendered as the string \"null\".");
//     }

//     @Test
//     @DisplayName("Status with null throwable prints only the line")
//     void StatusWithNullThrowable() {
//         // GIVEN
//         Status error = mockStatus(Level.ERROR, "Error no throwable", 2000L, null);
//         Context context = mockContextWithStatuses(List.of(error));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("ERROR") && out.contains("Error no throwable"), "Message must be printed.");
//         assertFalse(out.contains("java.lang."), "No stack‑trace should appear when throwable is null.");
//     }

//     @Test
//     @DisplayName("Status list containing a null entry skips it gracefully")
//     void StatusListContainingNullEntry() {
//         // GIVEN
//         Status first = mockStatus(Level.INFO, "First", 1000L, null);
//         Status third = mockStatus(Level.ERROR, "Third", 3000L, null);
//         List<Status> list = new ArrayList<>(Arrays.asList(first, null, third));
//         Context context = mockContextWithStatuses(list);
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("First") && out.contains("Third"), "Both non‑null statuses must be printed.");
//         // Ensure only two lines (simple count of newline characters)
//         long lineCount = out.lines().count();
//         assertEquals(2, lineCount, "Null entry must be ignored, resulting in two lines.");
//     }

//     @Test
//     @DisplayName("Multiple statuses with same timestamp preserve original order")
//     void MultipleStatusesSameTimestampOrderPreserved() {
//         // GIVEN – three statuses with identical timestamps
//         List<Status> list = List.of(mockStatus(Level.WARN, "First", 1500L, null), mockStatus(Level.ERROR, "Second", 1500L, null), mockStatus(Level.INFO, "Third", 1500L, null));
//         Context context = mockContextWithStatuses(list);
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         List<String> lines = out.lines().toList();
//         assertEquals(3, lines.size(), "Exactly three lines must be printed.");
//         assertTrue(lines.get(0).contains("WARN") && lines.get(0).contains("First"), "First line should be WARN First.");
//         assertTrue(lines.get(1).contains("ERROR") && lines.get(1).contains("Second"), "Second line should be ERROR Second.");
//         assertTrue(lines.get(2).contains("INFO") && lines.get(2).contains("Third"), "Third line should be INFO Third.");
//     }

//     @Test
//     @DisplayName("Very large timestamp is formatted without overflow")
//     void VeryLargeTimestampFormatting() {
//         // GIVEN – a timestamp far in the future (approx 115 days)
//         long futureTs = 9_999_999_999L;
//         Status error = mockStatus(Level.ERROR, "Future", futureTs, null);
//         Context context = mockContextWithStatuses(List.of(error));
//         // WHEN
//         StatusPrinter.print(context);
//         // THEN
//         String out = outputStream.toString();
//         assertTrue(out.contains("Future") && out.contains("ERROR"), "Message and level must appear.");
//         // Verify that a timestamp with three groups and a comma exists.
//         assertTrue(out.matches("(?s).*\\d{2}:\\d{2}:\\d{2},\\d{3}.*"), "Timestamp should be correctly formatted even for large values.");
//     }

//     @Test
//     @DisplayName("Default PrintStream is System.out when not overridden")
//     void DefaultPrintStreamIsSystemOut() throws IOException {
//         // Restore the default stream before this test.
//         StatusPrinter.setPrintStream(System.out);
//         // Capture System.out temporarily.
//         PrintStream originalOut = System.out;
//         ByteArrayOutputStream sysOutCapture = new ByteArrayOutputStream();
//         System.setOut(new PrintStream(sysOutCapture));
//         try {
//             // GIVEN
//             Status info = mockStatus(Level.INFO, "StdOut", 1000L, null);
//             Context context = mockContextWithStatuses(List.of(info));
//             // WHEN
//             // uses the default System.out
//             StatusPrinter.print(context);
//             // THEN
//             String captured = sysOutCapture.toString();
//             assertTrue(captured.contains("StdOut"), "When no custom PrintStream is set, output must go to System.out.");
//         } finally {
//             // Restore original System.out to avoid side‑effects.
//             System.setOut(originalOut);
//         }
//     }
}