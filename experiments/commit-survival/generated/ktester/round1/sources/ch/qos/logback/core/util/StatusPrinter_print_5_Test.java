package ch.qos.logback.core.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.ErrorStatus;
// import ch.qos.logback.core.status.StatusLevel;
// import ch.qos.logback.core.status.ThrowableProxy;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_print_5_Test {

    private static ByteArrayOutputStream outputStream;

    private static PrintStream originalPrintStream;

    @BeforeAll
    static void setupBeforeAll() {
        // Keep a reference to the original System.out PrintStream so we can restore it later.
        originalPrintStream = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Capture everything that StatusPrinter writes to its internal PrintStream.
        outputStream = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(outputStream);
        StatusPrinter.setPrintStream(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default PrintStream used by StatusPrinter.
        StatusPrinter.setPrintStream(originalPrintStream);
        outputStream = null;
    }

    /**
     * Helper to create a mock {@link Status} with the supplied properties.
     */
//     private static Status mockStatus(long timestamp, StatusLevel level, String message, Throwable throwable) {
//         Status status = mock(Status.class);
//         when(status.getTimestamp()).thenReturn(timestamp);
//         when(status.getLevel()).thenReturn(level);
//         when(status.getMessage()).thenReturn(message);
//         // Logback wraps a throwable in an IThrowableProxy; for our purposes returning the raw
//         // throwable is sufficient because the printer ultimately calls ThrowableToStringArray.
//         when(status.getThrowableProxy()).thenReturn(throwable == null ? null : new ThrowableProxy(throwable));
//         return status;
//     }

    /**
     * Verify that {@code print(StatusManager, 0)} prints every status that has been added
     * to the manager.
     */
    @Test
    void testPrintAllStatusesWhenThresholdZero() {
        // GIVEN a context with a few statuses
        Context context = new ContextBase();
        StatusManager sm = context.getStatusManager();
        sm.add(new InfoStatus("first message", this));
        sm.add(new InfoStatus("second message", this));
        // WHEN we invoke the focal method with a zero threshold
        StatusPrinter.print(sm, 0L);
        // THEN both messages appear in the captured output
        String result = outputStream.toString();
        Assertions.assertTrue(result.contains("first message"));
        Assertions.assertTrue(result.contains("second message"));
    }

    /**
     * Verify that the time‑threshold correctly filters out older statuses.
     *
     * The test creates two statuses separated by a short pause, records the timestamp
     * after the first status, uses that timestamp as the threshold and expects only
     * the second status to be printed.
     */
    @Test
    void testPrintFiltersOlderStatusesByThreshold() throws InterruptedException {
        // GIVEN a context and its status manager
        Context context = new ContextBase();
        StatusManager sm = context.getStatusManager();
        // add an old status
        sm.add(new InfoStatus("old status", this));
        // capture the current time – this will be used as the threshold
        long threshold = System.currentTimeMillis();
        // ensure the second status has a later timestamp
        // small delay to guarantee a newer timestamp
        Thread.sleep(10);
        sm.add(new InfoStatus("new status", this));
        // WHEN we print using the recorded threshold
        StatusPrinter.print(sm, threshold);
        // THEN only the newer status should be present in the output
        String result = outputStream.toString();
        Assertions.assertFalse(result.contains("old status"), "Output should not contain the old status when a threshold is applied");
        Assertions.assertTrue(result.contains("new status"), "Output should contain the new status that is newer than the threshold");
    }

    @Test
    void testPrintEmptyStatusManager() {
        // Empty manager – returns empty list
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        StatusPrinter.print(sm, 0L);
        // Expect exactly one line break (println) with an empty string
        assertEquals(System.lineSeparator(), outputStream.toString(), "Empty manager should result in an empty line");
    }

//     @Test
//     void testPrintAllOldStatusesFilteredOut() {
//         // All statuses have timestamps far before the threshold
//         Status old1 = mockStatus(100L, StatusLevel.INFO, "old1", null);
//         Status old2 = mockStatus(200L, StatusLevel.WARN, "old2", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(old1, old2));
//         // threshold far in the future
//         StatusPrinter.print(sm, 1_000L);
//         assertEquals(System.lineSeparator(), outputStream.toString(), "All old statuses should be filtered out, leaving an empty line");
//     }

//     @Test
//     void testPrintAllRecentStatuses() {
//         // All timestamps >= 0
//         Status s1 = mockStatus(10L, StatusLevel.INFO, "msg1", null);
//         Status s2 = mockStatus(20L, StatusLevel.ERROR, "msg2", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
//         StatusPrinter.print(sm, 0L);
//         String out = outputStream.toString();
//         assertAll(() -> assertTrue(out.contains("INFO"), "INFO level should be present"), () -> assertTrue(out.contains("ERROR"), "ERROR level should be present"), () -> assertTrue(out.contains("msg1")), () -> assertTrue(out.contains("msg2")));
//     }

//     @Test
//     void testPrintMixedStatusesWithThreshold() {
//         // Mix of old and recent statuses
//         Status old = mockStatus(100L, StatusLevel.INFO, "old", null);
//         Status recent = mockStatus(6000L, StatusLevel.WARN, "recent", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(old, recent));
//         // threshold = 5000 => only recent stays
//         StatusPrinter.print(sm, 5000L);
//         String out = outputStream.toString();
//         assertAll(() -> assertFalse(out.contains("old")), () -> assertTrue(out.contains("recent")));
//     }

//     @Test
//     void testPrintStatusWithThrowable() {
//         Exception ex = new IllegalArgumentException("boom");
//         Status status = mockStatus(10L, StatusLevel.ERROR, "failed", ex);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
//         StatusPrinter.print(sm, 0L);
//         String out = outputStream.toString();
//         assertAll(() -> assertTrue(out.contains("ERROR")), () -> assertTrue(out.contains("failed")), () -> assertTrue(out.contains("IllegalArgumentException")), () -> assertTrue(out.contains("boom")));
//     }

    @Test
    void testPrintNullStatusManagerThrowsNPE() {
        assertThrows(NullPointerException.class, () -> StatusPrinter.print((StatusManager) null, 0L));
    }

//     @Test
//     void testPrintNegativeThresholdBehavesAsNoFiltering() {
//         // Two recent statuses
//         Status s1 = mockStatus(10L, StatusLevel.INFO, "msg1", null);
//         Status s2 = mockStatus(20L, StatusLevel.WARN, "msg2", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
//         // negative threshold
//         StatusPrinter.print(sm, -1L);
//         String out = outputStream.toString();
//         assertAll(() -> assertTrue(out.contains("msg1")), () -> assertTrue(out.contains("msg2")));
//     }

//     @Test
//     void testPrintStatusExactlyOnThresholdIsKept() {
//         Status s = mockStatus(5000L, StatusLevel.INFO, "Boundary test", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
//         StatusPrinter.print(sm, 5000L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("Boundary test"), "Status whose timestamp equals the threshold must be printed");
//     }

//     @Test
//     void testPrintStatusJustBeforeThresholdIsFiltered() {
//         Status s = mockStatus(4999L, StatusLevel.INFO, "Just before threshold", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
//         StatusPrinter.print(sm, 5000L);
//         assertEquals(System.lineSeparator(), outputStream.toString(), "Status just before the threshold should be filtered out");
//     }

//     @Test
//     void testPrintStatusJustAfterThresholdIsKept() {
//         Status s = mockStatus(5001L, StatusLevel.INFO, "Just after threshold", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
//         StatusPrinter.print(sm, 5000L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("Just after threshold"), "Status just after the threshold must be printed");
//     }

//     @Test
//     void testPrintWithLongMaxThresholdFiltersAll() {
//         Status s1 = mockStatus(100L, StatusLevel.INFO, "a", null);
//         Status s2 = mockStatus(200L, StatusLevel.WARN, "b", null);
//         Status s3 = mockStatus(300L, StatusLevel.ERROR, "c", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
//         StatusPrinter.print(sm, Long.MAX_VALUE);
//         assertEquals(System.lineSeparator(), outputStream.toString(), "Long.MAX_VALUE should filter out every status");
//     }

//     @Test
//     void testPrintWithLongMinThresholdPrintsAll() {
//         Status s1 = mockStatus(100L, StatusLevel.INFO, "a", null);
//         Status s2 = mockStatus(200L, StatusLevel.WARN, "b", null);
//         Status s3 = mockStatus(300L, StatusLevel.ERROR, "c", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
//         StatusPrinter.print(sm, Long.MIN_VALUE);
//         String out = outputStream.toString();
//         assertAll(() -> assertTrue(out.contains("a")), () -> assertTrue(out.contains("b")), () -> assertTrue(out.contains("c")));
//     }

    @Test
    void testCustomPrintStreamReceivesFormattedOutput() {
        // custom stream already installed in @BeforeEach
//         Status s1 = mockStatus(10L, StatusLevel.INFO, "First", null);
//         Status s2 = mockStatus(20L, StatusLevel.WARN, "Second", null);
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
        StatusPrinter.print(sm, 0L);
        String out = outputStream.toString();
        // verify that each line starts with the level and contains a timestamp matching the pattern
        assertAll(() -> assertTrue(out.contains("INFO"), "INFO level should be present"), () -> assertTrue(out.contains("WARN"), "WARN level should be present"), () -> assertTrue(out.contains("First")), () -> assertTrue(out.contains("Second")), () -> assertTrue(out.matches("(?s).*INFO\\s+\\d{2}:\\d{2}:\\d{2},\\d{3} - First.*"), "Timestamp format should follow HH:mm:ss,SSS"));
    }

//     @Test
//     void testStatusWithNullMessageAndThrowable() {
//         Status s = mockStatus(0L, StatusLevel.ERROR, null, null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
//         StatusPrinter.print(sm, 0L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("ERROR"));
//         // literal "null" for the missing message
//         assertTrue(out.contains("null"));
//         // no stack‑trace lines should appear
//         assertFalse(out.matches("(?s).*\\tat .*"), "No stack trace should be printed");
//     }

//     @Test
//     void testStatusWithNullThrowableOnly() {
//         Status s = mockStatus(0L, StatusLevel.DEBUG, "No throwable", null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
//         StatusPrinter.print(sm, 0L);
//         String out = outputStream.toString();
//         assertTrue(out.contains("DEBUG"));
//         assertTrue(out.contains("No throwable"));
//         // ensure no extra lines after the message
//         assertFalse(out.matches("(?s).*\\tat .*"), "No stack trace should be printed");
//     }

    @Test
    void testStatusManagerReturningNullListThrowsNPE() {
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L));
    }

    @Test
    void testStatusManagerThrowingOnGetCopyPropagatesException() {
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StatusPrinter.print(sm, 0L));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testPrintWithNullPrintStreamThrowsNPE() {
        // set the static PrintStream to null deliberately
        StatusPrinter.setPrintStream(null);
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L));
    }

    @Test
    void testStatusListContainingNullElementThrowsNPE() {
        StatusManager sm = mock(StatusManager.class);
        when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList((Status) null));
        assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L));
    }

//     @Test
//     void testStatusWithNullLevelThrowsNPE() {
//         Status s = mock(Status.class);
//         when(s.getTimestamp()).thenReturn(10L);
//         // null level
//         when(s.getLevel()).thenReturn(null);
//         when(s.getMessage()).thenReturn("msg");
//         when(s.getThrowableProxy()).thenReturn(null);
//         StatusManager sm = mock(StatusManager.class);
//         when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
//         assertThrows(NullPointerException.class, () -> StatusPrinter.print(sm, 0L));
//     }
}