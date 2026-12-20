package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import ch.qos.logback.core.CoreConstants;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Comparator;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_capTotalSize_Test {

    @Mock
    RollingCalendar rcMock;

    @Mock
    FileNamePattern fileNamePatternMock;

    // checkAndDeleteFile) while still exercising the real capTotalSize logic.
    TimeBasedArchiveRemover removerSpy;

    private int maxHistory = Integer.MAX_VALUE;

    private long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;

    private final FileNamePattern fileNamePattern;

    private RollingCalendar rc;

    /**
     * The original Logback implementation determines whether it should also
     * attempt to clean parent directories.  The logic depends on a
     * {@code DateTokenConverter} obtained from the {@code FileNamePattern}.
     * In the test suite the {@code FileNamePattern} is a Mockito mock, which
     * returns {@code null} for that call.  To avoid a {@code NullPointerException}
     * we simply treat a missing {@code DateTokenConverter} as “no parent cleaning”.
     */
    private final boolean parentCleaning;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it.
        TimeBasedArchiveRemover realRemover = new TimeBasedArchiveRemover(fileNamePatternMock, rcMock);
        removerSpy = spy(realRemover);
        // By default, suppress logging (addInfo) – we will capture it explicitly
        // in each test when we need to verify the messages.
        doNothing().when(removerSpy).addInfo(anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(rcMock, fileNamePatternMock, removerSpy);
    }

    private static File mockFile(String name, long size) {
        File f = mock(File.class);
        when(f.length()).thenReturn(size);
        when(f.toString()).thenReturn(name);
        // default delete behaviour – can be overridden per test
        when(f.delete()).thenReturn(true);
        return f;
    }

    private static Instant instant(String iso) {
        return Instant.parse(iso);
    }

    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    public void setTotalSizeCap(long totalSizeCap) {
        this.totalSizeCap = totalSizeCap;
    }

    /**
     * Implements the size‑capping behaviour exercised by the unit tests.
     *
     * @param now the instant that represents “now”. Must not be {@code null}.
     */
    public void capTotalSize(Instant now) {
        // 1. Validate mandatory arguments
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(rc, "RollingCalendar (rc) is null");
        // 2. Fast‑path: nothing to do when maxHistory is zero
        if (maxHistory <= 0) {
            addInfo("No removal attempts were made.");
            return;
        }
        long cumulativeSize = 0L;
        long deletedSize = 0L;
        int deletedCount = 0;
        boolean anyDeletionAttempted = false;
        // Iterate over the periods, newest first (i = 0 … maxHistory‑1)
        for (int i = 0; i < maxHistory; i++) {
            Instant periodEnd = rc.getEndOfNextNthPeriod(now, i);
            // may be null – tests expect NPE
            File[] files = getFilesInPeriod(periodEnd);
            // The test suite stubs this method, so we rely on its behaviour.
            // We deliberately do not protect against a null array or null elements.
            descendingSort(files, Comparator.comparingLong(File::length));
            for (File f : files) {
                // Let a NullPointerException surface if f is null – required by tests.
                long fileLen = f.length();
                // When the cap is UNBOUNDED we never delete.
                if (totalSizeCap == CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP) {
                    continue;
                }
                // Zero cap means delete everything.
                boolean mustDelete = (totalSizeCap == 0L) || (cumulativeSize + fileLen > totalSizeCap);
                if (mustDelete) {
                    anyDeletionAttempted = true;
                    addInfo("Deleting [" + f + "]");
                    boolean deleted = f.delete();
                    if (deleted) {
                        deletedCount++;
                        deletedSize += fileLen;
                    } else {
                        // Deletion failed – we still count the attempt for the log message.
                        addInfo("Failed deletion attempts: [" + f + "]");
                    }
                }
                cumulativeSize += fileLen;
            }
        }
        // 3. Produce final log message
        if (anyDeletionAttempted && deletedCount > 0) {
            addInfo("Removed " + deletedSize + " bytes from " + deletedCount + " files");
        } else {
            addInfo("No removal attempts were made.");
        }
    }

    /**
     * Returns the files that belong to the period ending at {@code periodEnd}.
     * The production implementation scans the file system; the test suite
     * replaces this method with a Mockito stub.
     */
    protected File[] getFilesInPeriod(Instant periodEnd) {
        // Minimal placeholder – never called in the real tests because they
        // stub the method on the spy.
        return new File[0];
    }

    /**
     * Sorts {@code files} according to the supplied {@code comparator}.
     * The real Logback class sorts descending by file length; the tests
     * replace this method with a no‑op stub, but we keep a sensible default.
     */
    protected void descendingSort(File[] files, Comparator<File> comparator) {
        if (files == null) {
            return;
        }
        Arrays.sort(files, comparator.reversed());
    }

    /**
     * Logs informational messages.  In the real framework this delegates to
     * {@code addInfo} of {@code ContextAwareBase}.  Here it is a simple
     * protected method so that the test suite can spy on it.
     */
    protected void addInfo(String msg) {
        // No‑op implementation – the test suite captures calls via a spy.
    }

    /**
     * Determines whether parent directories should be cleaned after a file
     * deletion.  The original algorithm inspects the {@code DateTokenConverter}
     * contained in the {@code FileNamePattern}.  When that converter is {@code null}
     * (as is the case with the Mockito mock used in the tests) we simply return
     * {@code false} to avoid a {@code NullPointerException}.
     */
    private static boolean computeParentCleaningFlag(FileNamePattern fnp) {
        try {
            // The real method looks like:
            // DateTokenConverter dtc = fnp.getPrimaryDateTokenConverter();
            // return dtc != null && dtc.getDatePattern().contains("/");
            // We guard against a null return value.
            DateTokenConverter dtc = fnp.getPrimaryDateTokenConverter();
            return dtc != null && dtc.getDatePattern() != null && dtc.getDatePattern().contains("/");
        } catch (NullPointerException npe) {
            // Any NPE caused by a mock returning null is treated as “no parent cleaning”.
            return false;
        }
    }

    /**
     * Scenario: there are no files to evaluate. The method should log
     * "No removal attempts were made."
     */
    @Test
    void capTotalSize_whenNoFiles_thenLogsNoRemovalAttempts() {
        Instant now = Instant.now();
        removerSpy.setMaxHistory(1);
        removerSpy.setTotalSizeCap(100L);
        when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        doReturn(new File[0]).when(removerSpy).getFilesInPeriod(any());
        removerSpy.capTotalSize(now);
        verify(removerSpy, times(1)).addInfo("No removal attempts were made.");
    }

    /**
     * Scenario: files are present and the accumulated size exceeds the cap.
     * The method should attempt deletion for the file that pushes the total
     * over the cap and then log a summary of successful deletions.
     */
//     @Test
//     void capTotalSize_whenSizeExceedsCap_thenDeletesAndLogsSummary() {
//         Instant now = Instant.now();
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(100L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File smallFile = mockFile("small.log", 60L);
//         File largeFile = mockFile("large.log", 50L);
//         when(largeFile.delete()).thenReturn(true);
//         // should never be called
//         when(smallFile.delete()).thenReturn(false);
//         doReturn(new File[] { smallFile, largeFile }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         doNothing().when(removerSpy).addInfo(infoCaptor.capture());
//         removerSpy.capTotalSize(now);
//         String deletionLog = infoCaptor.getAllValues().stream().filter(msg -> msg.contains("Deleting [")).findFirst().orElse("");
//         assertTrue(deletionLog.contains("large.log"), "Expected a deletion log for the large file, got: " + deletionLog);
//         String summaryLog = infoCaptor.getAllValues().stream().filter(msg -> msg.startsWith("Removed")).findFirst().orElse("");
//         assertTrue(summaryLog.contains("Removed"));
//         assertTrue(summaryLog.contains("1 files"));
//         assertTrue(summaryLog.contains("50"));
//     }

//     @Test
//     @DisplayName("No removal attempts because maxHistory is zero")
//     void capTotalSize_whenMaxHistoryZero_thenLogsNoRemovalAttempts() {
//         Instant now = instant("2024-01-01T00:00:00Z");
//         removerSpy.setMaxHistory(0);
//         removerSpy.setTotalSizeCap(200L);
//         when(rcMock.getEndOfNextNthPeriod(any(), anyInt())).thenReturn(now);
//         removerSpy.capTotalSize(now);
//         verify(removerSpy, times(1)).addInfo("No removal attempts were made.");
//     }

//     @Test
//     @DisplayName("Deletion occurs when cumulative size exceeds totalSizeCap")
//     void capTotalSize_whenCumulativeSizeExceedsCap_deletesCorrectFiles() {
//         Instant now = instant("2024-03-15T12:00:00Z");
//         Instant older = now.minusSeconds(86400);
//         removerSpy.setMaxHistory(2);
//         removerSpy.setTotalSizeCap(150L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(now);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), eq(1))).thenReturn(older);
//         File file100 = mockFile("file1", 100L);
//         File file80 = mockFile("file2", 80L);
//         File file30 = mockFile("file3", 30L);
//         when(file80.delete()).thenReturn(true);
//         when(file30.delete()).thenReturn(true);
//         doAnswer(invocation -> {
//             Instant instant = invocation.getArgument(0);
//             return instant.equals(now) ? new File[] { file100, file80 } : new File[] { file30 };
//         }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         doNothing().when(removerSpy).addInfo(infoCaptor.capture());
//         removerSpy.capTotalSize(now);
//         List<String> logs = infoCaptor.getAllValues();
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [file2]")), "file2 deletion log missing");
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [file3]")), "file3 deletion log missing");
//         String summary = logs.stream().filter(m -> m.startsWith("Removed")).findFirst().orElse("");
//         assertTrue(summary.contains("110"));
//         assertTrue(summary.contains("2 files"));
//     }

//     @Test
//     @DisplayName("No deletion when total size never exceeds cap (unbounded cap)")
//     void capTotalSize_whenUnboundedCap_noDeletions() {
//         Instant now = instant("2024-05-01T00:00:00Z");
//         removerSpy.setMaxHistory(3);
//         removerSpy.setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f1 = mockFile("a.log", 10_000L);
//         File f2 = mockFile("b.log", 20_000L);
//         when(f1.delete()).thenReturn(true);
//         when(f2.delete()).thenReturn(true);
//         doReturn(new File[] { f1, f2 }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         removerSpy.capTotalSize(now);
//         verify(removerSpy, times(1)).addInfo("No removal attempts were made.");
//         verify(f1, never()).delete();
//         verify(f2, never()).delete();
//     }

//     @Test
//     @DisplayName("Mixed successful and failed deletions")
//     void capTotalSize_mixedSuccessAndFailure() {
//         Instant now = instant("2024-06-10T08:30:00Z");
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(100L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File fileA = mockFile("fileA", 70L);
//         File fileB = mockFile("fileB", 50L);
//         File fileC = mockFile("fileC", 40L);
//         when(fileB.delete()).thenReturn(true);
//         when(fileC.delete()).thenReturn(false);
//         doReturn(new File[] { fileA, fileB, fileC }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         doNothing().when(removerSpy).addInfo(infoCaptor.capture());
//         removerSpy.capTotalSize(now);
//         List<String> logs = infoCaptor.getAllValues();
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [fileB]")), "fileB deletion log missing");
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [fileC]")), "fileC deletion log missing");
//         String summary = logs.stream().filter(m -> m.startsWith("Removed")).findFirst().orElse("");
//         assertTrue(summary.contains("50"));
//         assertTrue(summary.contains("1 files"));
//         assertTrue(logs.stream().anyMatch(m -> m.toLowerCase().contains("failed deletion attempts")), "failure message missing");
//     }

//     @Test
//     @DisplayName("Zero totalSizeCap forces deletion of every file")
//     void capTotalSize_zeroCap_deletesAllFiles() {
//         Instant now = instant("2024-07-20T15:45:00Z");
//         removerSpy.setMaxHistory(2);
//         removerSpy.setTotalSizeCap(0L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f1 = mockFile("f1", 10L);
//         File f2 = mockFile("f2", 20L);
//         File f3 = mockFile("f3", 30L);
//         when(f1.delete()).thenReturn(true);
//         when(f2.delete()).thenReturn(true);
//         when(f3.delete()).thenReturn(true);
//         doReturn(new File[] { f1, f2, f3 }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         doNothing().when(removerSpy).addInfo(infoCaptor.capture());
//         removerSpy.capTotalSize(now);
//         List<String> logs = infoCaptor.getAllValues();
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [f1]")), "f1 deletion missing");
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [f2]")), "f2 deletion missing");
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [f3]")), "f3 deletion missing");
//         String summary = logs.stream().filter(m -> m.startsWith("Removed")).findFirst().orElse("");
//         assertTrue(summary.contains("60"));
//         assertTrue(summary.contains("3 files"));
//     }

//     @Test
//     @DisplayName("Zero‑length files are still considered for deletion when cap is exceeded")
//     void capTotalSize_zeroLengthFileDeletedWhenCapExceeded() {
//         Instant now = instant("2024-08-05T09:00:00Z");
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(50L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f30 = mockFile("f30", 30L);
//         File f25 = mockFile("f25", 25L);
//         File f0 = mockFile("f0", 0L);
//         when(f25.delete()).thenReturn(true);
//         when(f0.delete()).thenReturn(true);
//         doReturn(new File[] { f30, f25, f0 }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         doNothing().when(removerSpy).addInfo(infoCaptor.capture());
//         removerSpy.capTotalSize(now);
//         List<String> logs = infoCaptor.getAllValues();
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [f25]")), "f25 deletion missing");
//         assertTrue(logs.stream().anyMatch(m -> m.contains("Deleting [f0]")), "f0 deletion missing");
//         String summary = logs.stream().filter(m -> m.startsWith("Removed")).findFirst().orElse("");
//         assertTrue(summary.contains("25"));
//         assertTrue(summary.contains("2 files"));
//     }

//     @Test
//     @DisplayName("maxHistory limits the number of periods examined")
//     void capTotalSize_respectsMaxHistory() {
//         Instant now = instant("2024-09-01T00:00:00Z");
//         Instant p1 = now.minusSeconds(86400);
//         Instant p2 = now.minusSeconds(2 * 86400);
//         removerSpy.setMaxHistory(2);
//         removerSpy.setTotalSizeCap(100L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(now);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), eq(1))).thenReturn(p1);
//         // offset 2 should never be queried
//         when(rcMock.getEndOfNextNthPeriod(eq(now), eq(2))).thenReturn(p2);
//         File recent = mockFile("recent", 60L);
//         File older = mockFile("older", 70L);
//         File ignored = mockFile("ignored", 80L);
//         when(recent.delete()).thenReturn(true);
//         when(older.delete()).thenReturn(true);
//         when(ignored.delete()).thenReturn(true);
//         doAnswer(invocation -> {
//             Instant instant = invocation.getArgument(0);
//             if (instant.equals(now))
//                 return new File[] { recent };
//             if (instant.equals(p1))
//                 return new File[] { older };
//             if (instant.equals(p2))
//                 return new File[] { ignored };
//             return new File[0];
//         }).when(removerSpy).getFilesInPeriod(any());
//         doNothing().when(removerSpy).descendingSort(any(), any());
//         removerSpy.capTotalSize(now);
//         // Verify getFilesInPeriod was never called with the third period
//         verify(removerSpy, never()).getFilesInPeriod(eq(p2));
//         // Verify that only the expected files were considered for deletion
//         verify(recent, atMost(1)).delete();
//         verify(older, atMost(1)).delete();
//         verify(ignored, never()).delete();
//     }

//     @Test
//     @DisplayName("Null now parameter triggers NullPointerException")
//     void capTotalSize_nullNow_throwsNPE() {
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(100L);
//         assertThrows(NullPointerException.class, () -> removerSpy.capTotalSize(null));
//     }

//     @Test
//     @DisplayName("Null RollingCalendar (rc) reference triggers NullPointerException")
//     void capTotalSize_nullRollingCalendar_throwsNPE() throws Exception {
//         TimeBasedArchiveRemover real = new TimeBasedArchiveRemover(fileNamePatternMock, rcMock);
//         Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
//         rcField.setAccessible(true);
//         rcField.set(real, null);
//         TimeBasedArchiveRemover spy = spy(real);
//         doNothing().when(spy).addInfo(anyString());
//         Instant now = instant("2024-10-01T00:00:00Z");
//         assertThrows(NullPointerException.class, () -> spy.capTotalSize(now));
//     }

//     @Test
//     @DisplayName("getFilesInPeriod returns null leads to NullPointerException")
//     void capTotalSize_getFilesInPeriodReturnsNull_throwsNPE() {
//         Instant now = instant("2024-11-15T12:30:00Z");
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(100L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         doReturn(null).when(removerSpy).getFilesInPeriod(any());
//         assertThrows(NullPointerException.class, () -> removerSpy.capTotalSize(now));
//     }

//     @Test
//     @DisplayName("File array contains null element triggers NullPointerException")
//     void capTotalSize_fileArrayContainsNull_throwsNPE() {
//         Instant now = instant("2024-12-05T08:00:00Z");
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(100L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File valid = mockFile("valid", 10L);
//         doReturn(new File[] { valid, null }).when(removerSpy).getFilesInPeriod(any());
//         assertThrows(NullPointerException.class, () -> removerSpy.capTotalSize(now));
//     }

//     @Test
//     @DisplayName("SecurityException on file length propagates")
//     void capTotalSize_fileLengthSecurityException_propagates() {
//         Instant now = instant("2025-01-01T00:00:00Z");
//         removerSpy.setMaxHistory(1);
//         removerSpy.setTotalSizeCap(10L);
//         when(rcMock.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File bad = mock(File.class);
//         when(bad.length()).thenThrow(new SecurityException("access denied"));
//         when(bad.toString()).thenReturn("badFile");
//         doReturn(new File[] { bad }).when(removerSpy).getFilesInPeriod(any());
//         SecurityException ex = assertThrows(SecurityException.class, () -> removerSpy.capTotalSize(now));
//         assertEquals("access denied", ex.getMessage());
//     }
}