package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_capTotalSize_Test {

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // the class under test – we will spy it so that we can stub/verify protected methods
    TimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // create a spy of the real instance
        remover = spy(new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar));
        // suppress real logging (addInfo) – we only want to verify the messages
        doNothing().when(remover).addInfo(anyString());
        // make the protected sorting a no‑op (the order is irrelevant for the test)
        doNothing().when(remover).descendingSort(any(File[].class), any(Instant.class));
    }

    /**
     * Verify that when the accumulated size exceeds {@code totalSizeCap},
     * the remover attempts to delete the offending files and logs the expected messages.
     */
    @Test
    void testCapTotalSizeDeletesWhenOverCap() {
        // ----- given ---------------------------------------------------------
        Instant now = Instant.now();
        remover.setMaxHistory(2);
        remover.setTotalSizeCap(150L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File fileSmall = mock(File.class);
        File fileLarge = mock(File.class);
        when(fileSmall.length()).thenReturn(100L);
        when(fileLarge.length()).thenReturn(200L);
        when(fileSmall.toString()).thenReturn("small.log");
        when(fileLarge.toString()).thenReturn("large.log");
        // Both files are returned for each period
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { fileSmall, fileLarge });
        // Simulate successful deletion of the large file
        when(fileLarge.delete()).thenReturn(true);
        // The small file should never be asked to delete
        when(fileSmall.delete()).thenReturn(true);
        // ----- when ----------------------------------------------------------
        remover.capTotalSize(now);
        // ----- then ----------------------------------------------------------
        // verify that delete() was invoked exactly once for the large file
        verify(fileLarge, times(1)).delete();
        // verify that the small file was never asked to delete
        verify(fileSmall, never()).delete();
        // verify that a removal summary was logged
        ArgumentCaptor<String> logCaptor = ArgumentCaptor.forClass(String.class);
        verify(remover, atLeastOnce()).addInfo(logCaptor.capture());
        String combinedLog = String.join("\n", logCaptor.getAllValues());
        assertTrue(combinedLog.contains("Removed"), "Expected a removal summary log entry");
        assertTrue(combinedLog.contains(new FileSize(200L).toString()), "Log should contain the total removed size");
        assertTrue(combinedLog.contains("1 files"), "Log should report one successful deletion");
    }

    /**
     * Verify that when the accumulated size never exceeds {@code totalSizeCap},
     * no deletion attempts are made and an appropriate message is logged.
     */
    @Test
    void testCapTotalSizeNoDeletionWhenWithinCap() {
        // ----- given ---------------------------------------------------------
        Instant now = Instant.now();
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(500L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File fileA = mock(File.class);
        File fileB = mock(File.class);
        when(fileA.length()).thenReturn(100L);
        when(fileB.length()).thenReturn(150L);
        when(fileA.toString()).thenReturn("a.log");
        when(fileB.toString()).thenReturn("b.log");
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { fileA, fileB });
        // ----- when ----------------------------------------------------------
        remover.capTotalSize(now);
        // ----- then ----------------------------------------------------------
        // No deletion attempts should have been made
        verify(fileA, never()).delete();
        verify(fileB, never()).delete();
        // Verify the "no removal attempts" info message
        verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=")));
    }

    @Test
    void testNoHistoryZeroMaxHistory() {
        Instant now = Instant.parse("2023-01-01T00:00:00Z");
        remover.setMaxHistory(0);
        remover.setTotalSizeCap(100L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        remover.capTotalSize(now);
        // No file inspection → no deletion attempts.
        // The method must log the “no removal attempts” message.
        verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=100")));
    }

    @Test
    void testUnboundedTotalSizeCapNoDeletions() {
        Instant now = Instant.parse("2023-03-15T12:00:00Z");
        remover.setMaxHistory(3);
        remover.setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f10 = mock(File.class);
        File f20 = mock(File.class);
        File f30 = mock(File.class);
        when(f10.length()).thenReturn(10_000L);
        when(f20.length()).thenReturn(20_000L);
        when(f30.length()).thenReturn(30_000L);
        when(f10.toString()).thenReturn("10.log");
        when(f20.toString()).thenReturn("20.log");
        when(f30.toString()).thenReturn("30.log");
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f10, f20, f30 });
        remover.capTotalSize(now);
        // No deletions should be attempted.
        verify(f10, never()).delete();
        verify(f20, never()).delete();
        verify(f30, never()).delete();
        // The method must log the “no removal attempts” message.
        verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=")));
    }

    @Test
    void testTotalSizeCapExceededSuccessfulDeletions() {
        // totalSizeCap = 50 000 bytes, maxHistory = 2.
        // Period 0: 30 KB, 25 KB, 10 KB → two deletions (25 KB & 10 KB).
        Instant now = Instant.parse("2023-04-01T00:00:00Z");
        remover.setMaxHistory(2);
        remover.setTotalSizeCap(50_000L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f30 = mock(File.class);
        File f25 = mock(File.class);
        File f10 = mock(File.class);
        when(f30.length()).thenReturn(30_000L);
        when(f25.length()).thenReturn(25_000L);
        when(f10.length()).thenReturn(10_000L);
        when(f30.toString()).thenReturn("30.log");
        when(f25.toString()).thenReturn("25.log");
        when(f10.toString()).thenReturn("10.log");
        // First period returns three files, second period returns empty.
        when(remover.getFilesInPeriod(eq(now))).thenReturn(new File[] { f30, f25, f10 });
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f30, f25, f10 }, new File[0]);
        // Both offending files are deleted successfully.
        when(f25.delete()).thenReturn(true);
        when(f10.delete()).thenReturn(true);
        // The large file should not be asked to delete.
        when(f30.delete()).thenReturn(true);
        remover.capTotalSize(now);
        // Verify that both deletions were attempted.
        verify(f25, times(1)).delete();
        verify(f10, times(1)).delete();
        verify(f30, never()).delete();
        // Verify the summary log contains the correct total removed size (35 KB) and count (2).
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(remover, atLeastOnce()).addInfo(captor.capture());
        String logs = String.join("\n", captor.getAllValues());
        assertTrue(logs.contains("Removed"));
        assertTrue(logs.contains(new FileSize(35_000L).toString()), "Log should contain the total removed size (35 KB)");
        assertTrue(logs.contains("2 files"), "Log should report two successful deletions");
    }

    @Test
    void testTotalSizeCapExceededMixedSuccessAndFailure() {
        // totalSizeCap = 40 000 bytes, maxHistory = 1.
        // Files: 20 KB, 25 KB, 15 KB → one successful deletion, one failure.
        Instant now = Instant.parse("2023-05-10T08:30:00Z");
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(40_000L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f20 = mock(File.class);
        File f25 = mock(File.class);
        File f15 = mock(File.class);
        when(f20.length()).thenReturn(20_000L);
        when(f25.length()).thenReturn(25_000L);
        when(f15.length()).thenReturn(15_000L);
        when(f20.toString()).thenReturn("20.log");
        when(f25.toString()).thenReturn("25.log");
        when(f15.toString()).thenReturn("15.log");
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f20, f25, f15 });
        // 25 KB file is deleted successfully, 15 KB file fails.
        when(f25.delete()).thenReturn(true);
        when(f15.delete()).thenReturn(false);
        // 20 KB file should not be asked to delete.
        when(f20.delete()).thenReturn(true);
        remover.capTotalSize(now);
        // Verify calls
        verify(f25, times(1)).delete();
        verify(f15, times(1)).delete();
        verify(f20, never()).delete();
        // Capture log messages
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(remover, atLeastOnce()).addInfo(captor.capture());
        String logs = String.join("\n", captor.getAllValues());
        assertTrue(logs.contains("Removed"));
        assertTrue(logs.contains(new FileSize(25_000L).toString()), "Log should contain the total removed size (25 KB)");
        assertTrue(logs.contains("1 files"), "Log should report one successful deletion");
        assertTrue(logs.contains("There were 1 failed deletion attempts."), "Log should mention the failed deletion");
    }

    @Test
    void testTotalSizeCapExactlyMetNoDeletions() {
        // totalSizeCap = 60 000 bytes, maxHistory = 1.
        // Files: 30 KB, 30 KB → total equals cap, no deletions.
        Instant now = Instant.parse("2023-06-20T14:45:00Z");
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(60_000L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f30a = mock(File.class);
        File f30b = mock(File.class);
        when(f30a.length()).thenReturn(30_000L);
        when(f30b.length()).thenReturn(30_000L);
        when(f30a.toString()).thenReturn("30a.log");
        when(f30b.toString()).thenReturn("30b.log");
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f30a, f30b });
        remover.capTotalSize(now);
        // No deletions should be attempted.
        verify(f30a, never()).delete();
        verify(f30b, never()).delete();
        // Verify the “no removal attempts” message.
        verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=60000")));
    }

    @Test
    void testMaxHistoryLimitedOnlyNewestPeriodConsidered() {
        // maxHistory = 1, totalSizeCap = 20 000 bytes.
        // Current period: 15 KB, 10 KB → second file triggers deletion.
        Instant now = Instant.parse("2023-07-01T00:00:00Z");
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(20_000L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f15 = mock(File.class);
        File f10 = mock(File.class);
        when(f15.length()).thenReturn(15_000L);
        when(f10.length()).thenReturn(10_000L);
        when(f15.toString()).thenReturn("15.log");
        when(f10.toString()).thenReturn("10.log");
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f15, f10 });
        // The 10 KB file is deleted successfully.
        when(f10.delete()).thenReturn(true);
        // should never be called
        when(f15.delete()).thenReturn(true);
        remover.capTotalSize(now);
        // Verify only the second file caused a deletion attempt.
        verify(f10, times(1)).delete();
        verify(f15, never()).delete();
        // Verify the log contains the removed size (10 KB) and count (1).
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(remover, atLeastOnce()).addInfo(captor.capture());
        String logs = String.join("\n", captor.getAllValues());
        assertTrue(logs.contains("Removed"));
        assertTrue(logs.contains(new FileSize(10_000L).toString()));
        assertTrue(logs.contains("1 files"));
    }

    @Test
    void testGetFilesInPeriodReturnsNullGracefulHandling() {
        // totalSizeCap = 10 000 bytes, maxHistory = 2.
        // getFilesInPeriod returns null for both periods – should be treated as empty.
        Instant now = Instant.parse("2023-08-15T09:00:00Z");
        remover.setMaxHistory(2);
        remover.setTotalSizeCap(10_000L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        // Return null (the real implementation is expected to handle it gracefully).
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(null);
        remover.capTotalSize(now);
        // No deletions attempted.
        // safe verification
        verify(remover, never()).addInfo(contains("Removed"));
        // Verify the “no removal attempts” message.
        verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=10000")));
    }

    @Test
    void testZeroSizeFilesDoNotAffectCap() {
        // totalSizeCap = 5 000 bytes, maxHistory = 1.
        // Three zero‑size files – should never exceed the cap.
        Instant now = Instant.parse("2023-09-05T18:30:00Z");
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(5_000L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f1 = mock(File.class);
        File f2 = mock(File.class);
        File f3 = mock(File.class);
        when(f1.length()).thenReturn(0L);
        when(f2.length()).thenReturn(0L);
        when(f3.length()).thenReturn(0L);
        when(f1.toString()).thenReturn("zero1.log");
        when(f2.toString()).thenReturn("zero2.log");
        when(f3.toString()).thenReturn("zero3.log");
        when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f1, f2, f3 });
        remover.capTotalSize(now);
        // No deletions should be attempted.
        verify(f1, never()).delete();
        verify(f2, never()).delete();
        verify(f3, never()).delete();
        // Verify the “no removal attempts” message.
        verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=5000")));
    }

//     @Test
//     void testNullNowArgumentThrowsNPE() {
//         // Passing null as the Instant should result in a NullPointerException.
//         remover.setMaxHistory(1);
//         remover.setTotalSizeCap(100L);
//         assertThrows(NullPointerException.class, () -> remover.capTotalSize(null));
//         // Ensure that no logging or deletion attempts happened before the exception.
//         verify(remover, never()).addInfo(anyString());
//         verify(remover, never()).checkAndDeleteFile(any(File.class));
//     }
}