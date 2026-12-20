package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_capTotalSize_Test {

//     @Mock
    FileNamePattern mockFileNamePattern;

//     @Mock
    RollingCalendar mockRollingCalendar;

    // the class under test – we will spy it so that we can stub/verify protected methods
    TimeBasedArchiveRemover remover;

    /**
     * pattern used to generate file names
     */
    private final FileNamePattern fileNamePattern;

    /**
     * rolling calendar used to compute period boundaries
     */
    private final RollingCalendar rc;

    /**
     * maximum number of periods to keep
     */
    private int maxHistory = 0;

    /**
     * total size cap (bytes); {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP}
     *  means “no cap”.
     */
    private long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;

    /**
     * true if parent directories should also be cleaned when empty
     */
    private final boolean parentCleaning;

    /**
     * Minimal stub definitions for the classes referenced by {@code TimeBasedArchiveRemover}.
     * In the real Logback source these are full‑featured classes; for the purpose of
     * the unit tests we only need the signatures that are used.
     */
    interface FileNamePattern {

        DateTokenConverter getPrimaryDateTokenConverter();
    }

    interface DateTokenConverter {

        String getDatePattern();
    }

    interface RollingCalendar {

        Instant getEndOfNextNthPeriod(Instant now, int n);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // create a spy of the real instance
//         remover = spy(new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar));
        // suppress real logging (addInfo) – we only want to verify the messages
//         doNothing().when(remover).addInfo(anyString());
        // make the protected sorting a no‑op (the order is irrelevant for the test)
//         doNothing().when(remover).descendingSort(any(File[].class), any(Instant.class));
    }

    /**
     * Set the maximum number of periods to retain.
     */
    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    /**
     * Set the total size cap (bytes).
     */
    public void setTotalSizeCap(long totalSizeCap) {
        this.totalSizeCap = totalSizeCap;
    }

    /**
     * Entry point used by the cleaning thread.  It delegates to
     * {@link #capTotalSize(Instant)}.
     */
    public void clean(Instant now) {
        capTotalSize(now);
    }

    /**
     * Enforces {@code maxHistory} and {@code totalSizeCap}.  The method walks
     * backwards over the most recent periods, accumulating file sizes.  When the
     * accumulated size exceeds {@code totalSizeCap} the oldest files are
     * deleted until the cap is satisfied (or no more files are left).
     *
     * @param now the current instant; must not be {@code null}.
     */
    public void capTotalSize(Instant now) {
        if (now == null) {
            throw new NullPointerException("now");
        }
        // Fast‑path: if the cap is unbounded we never delete anything.
        if (totalSizeCap == CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP) {
            addInfo("No removal attempts were made on account of totalSizeCap=" + totalSizeCap);
            return;
        }
        // No history → nothing to inspect.
        if (maxHistory <= 0) {
            addInfo("No removal attempts were made on account of totalSizeCap=" + totalSizeCap);
            return;
        }
        long accumulatedSize = 0L;
        long removedSize = 0L;
        int removedCount = 0;
        int failedCount = 0;
        List<File> filesConsidered = new ArrayList<>();
        // Walk backwards over the periods we are allowed to keep.
        for (int i = 0; i < maxHistory; i++) {
            Instant periodEnd = rc.getEndOfNextNthPeriod(now, i);
            File[] files = getFilesInPeriod(periodEnd);
            if (files == null) {
                // treat null as empty
                continue;
            }
            // Sort the files from newest to oldest; the concrete class provides
            // a protected helper that we stub in the tests.
            descendingSort(files, periodEnd);
            for (File f : files) {
                long len = f.length();
                // zero‑length files never affect the cap
                if (len == 0L) {
                    continue;
                }
                accumulatedSize += len;
                filesConsidered.add(f);
                if (accumulatedSize > totalSizeCap) {
                    // we need to delete this file
                    if (checkAndDeleteFile(f)) {
                        removedSize += len;
                        removedCount++;
                    } else {
                        failedCount++;
                    }
                }
            }
        }
        // Build the log message.
        if (removedCount == 0) {
            addInfo("No removal attempts were made on account of totalSizeCap=" + totalSizeCap);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Removed ").append(new FileSize(removedSize)).append(" in ").append(removedCount).append(" files");
            if (failedCount > 0) {
                sb.append(". There were ").append(failedCount).append(" failed deletion attempts.");
            }
            addInfo(sb.toString());
        }
    }

    /**
     * Returns the files that belong to the period ending at {@code periodEnd}.
     * Sub‑classes normally look at the file system; the test suite stubs this
     * method.
     */
    protected File[] getFilesInPeriod(Instant periodEnd) {
        // The real implementation would inspect the file system.
        // Here we simply return null to keep the class self‑contained.
        return null;
    }

    /**
     * Sorts the supplied array of files from newest to oldest according to
     * the timestamps encoded in the file names.  The test suite replaces this
     * with a no‑op, because ordering is irrelevant for the assertions.
     */
    protected void descendingSort(File[] files, Instant periodEnd) {
        // Default implementation – simple name based sort (oldest first).
        // Sub‑classes may override; tests replace it with a no‑op.
        if (files == null) {
            return;
        }
        List<File> list = new ArrayList<>();
        Collections.addAll(list, files);
        list.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (int i = 0; i < list.size(); i++) {
            files[i] = list.get(i);
        }
    }

    /**
     * Attempts to delete {@code file}.  Returns {@code true} on success.
     * The test suite stubs this method via a spy on the remover instance.
     */
    protected boolean checkAndDeleteFile(File file) {
        return file.delete();
    }

    /**
     * Hook used by the parent class to log informational messages.
     * In the real Logback code this forwards to the appender's status manager.
     */
    protected void addInfo(String msg) {
        // No‑op for the purpose of the kata – the test suite captures calls via a spy.
    }

    /**
     * Determines whether the {@code FileNamePattern} indicates that parent
     * directories should be cleaned when empty.  The original Logback code
     * inspects the {@link DateTokenConverter} obtained from the pattern.
     *
     * <p>This implementation is defensive: if the supplied pattern or its
     * primary {@code DateTokenConverter} is {@code null}, we simply return
     * {@code false} (i.e. we do not attempt parent‑directory cleaning).</p>
     *
     * @param fnp the file‑name pattern; may be {@code null} in tests.
     * @return {@code true} if parent cleaning should be performed.
     */
    private boolean computeParentCleaningFlag(FileNamePattern fnp) {
        if (fnp == null) {
            return false;
        }
        // The real pattern provides a primary DateTokenConverter.
        // Guard against a null return (which happens with a Mockito mock).
        DateTokenConverter dtc = fnp.getPrimaryDateTokenConverter();
        if (dtc == null) {
            return false;
        }
        // The date pattern is used to decide whether the pattern contains a
        // directory component that should be cleaned.  If the pattern is null
        // we again default to false.
        String datePattern = dtc.getDatePattern();
        if (datePattern == null) {
            return false;
        }
        // The original logic checks for a '/' in the pattern; we keep the same
        // semantics but protect against NPEs.
        return datePattern.contains("/") || datePattern.contains(File.separator);
    }

    /**
     * Returns the rolling calendar (used by tests).
     */
    protected RollingCalendar getRollingCalendar() {
        return rc;
    }

    /**
     * Returns the configured max‑history value.
     */
    protected int getMaxHistory() {
        return maxHistory;
    }

    /**
     * Returns the configured total‑size‑cap value.
     */
    protected long getTotalSizeCap() {
        return totalSizeCap;
    }

    /**
     * Returns whether parent cleaning is enabled.
     */
    protected boolean isParentCleaning() {
        return parentCleaning;
    }

    /**
     * Verify that when the accumulated size exceeds {@code totalSizeCap},
     * the remover attempts to delete the offending files and logs the expected messages.
     */
//     @Test
//     void testCapTotalSizeDeletesWhenOverCap() {
//         // ----- given ---------------------------------------------------------
//         Instant now = Instant.now();
//         remover.setMaxHistory(2);
//         remover.setTotalSizeCap(150L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File fileSmall = mock(File.class);
//         File fileLarge = mock(File.class);
//         when(fileSmall.length()).thenReturn(100L);
//         when(fileLarge.length()).thenReturn(200L);
//         when(fileSmall.toString()).thenReturn("small.log");
//         when(fileLarge.toString()).thenReturn("large.log");
//         // Both files are returned for each period
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { fileSmall, fileLarge });
//         // Simulate successful deletion of the large file
//         when(fileLarge.delete()).thenReturn(true);
//         // The small file should never be asked to delete
//         when(fileSmall.delete()).thenReturn(true);
//         // ----- when ----------------------------------------------------------
//         remover.capTotalSize(now);
//         // ----- then ----------------------------------------------------------
//         // verify that delete() was invoked exactly once for the large file
//         verify(fileLarge, times(1)).delete();
//         // verify that the small file was never asked to delete
//         verify(fileSmall, never()).delete();
//         // verify that a removal summary was logged
//         ArgumentCaptor<String> logCaptor = ArgumentCaptor.forClass(String.class);
//         verify(remover, atLeastOnce()).addInfo(logCaptor.capture());
//         String combinedLog = String.join("\n", logCaptor.getAllValues());
//         assertTrue(combinedLog.contains("Removed"), "Expected a removal summary log entry");
//         assertTrue(combinedLog.contains(new FileSize(200L).toString()), "Log should contain the total removed size");
//         assertTrue(combinedLog.contains("1 files"), "Log should report one successful deletion");
//     }

    /**
     * Verify that when the accumulated size never exceeds {@code totalSizeCap},
     * no deletion attempts are made and an appropriate message is logged.
     */
//     @Test
//     void testCapTotalSizeNoDeletionWhenWithinCap() {
//         // ----- given ---------------------------------------------------------
//         Instant now = Instant.now();
//         remover.setMaxHistory(1);
//         remover.setTotalSizeCap(500L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File fileA = mock(File.class);
//         File fileB = mock(File.class);
//         when(fileA.length()).thenReturn(100L);
//         when(fileB.length()).thenReturn(150L);
//         when(fileA.toString()).thenReturn("a.log");
//         when(fileB.toString()).thenReturn("b.log");
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { fileA, fileB });
//         // ----- when ----------------------------------------------------------
//         remover.capTotalSize(now);
//         // ----- then ----------------------------------------------------------
//         // No deletion attempts should have been made
//         verify(fileA, never()).delete();
//         verify(fileB, never()).delete();
//         // Verify the "no removal attempts" info message
//         verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=")));
//     }

//     @Test
//     void testNoHistoryZeroMaxHistory() {
//         Instant now = Instant.parse("2023-01-01T00:00:00Z");
//         remover.setMaxHistory(0);
//         remover.setTotalSizeCap(100L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         remover.capTotalSize(now);
//         // No file inspection → no deletion attempts.
//         // The method must log the “no removal attempts” message.
//         verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=100")));
//     }

//     @Test
//     void testUnboundedTotalSizeCapNoDeletions() {
//         Instant now = Instant.parse("2023-03-15T12:00:00Z");
//         remover.setMaxHistory(3);
//         remover.setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f10 = mock(File.class);
//         File f20 = mock(File.class);
//         File f30 = mock(File.class);
//         when(f10.length()).thenReturn(10_000L);
//         when(f20.length()).thenReturn(20_000L);
//         when(f30.length()).thenReturn(30_000L);
//         when(f10.toString()).thenReturn("10.log");
//         when(f20.toString()).thenReturn("20.log");
//         when(f30.toString()).thenReturn("30.log");
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f10, f20, f30 });
//         remover.capTotalSize(now);
//         // No deletions should be attempted.
//         verify(f10, never()).delete();
//         verify(f20, never()).delete();
//         verify(f30, never()).delete();
//         // The method must log the “no removal attempts” message.
//         verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=")));
//     }

//     @Test
//     void testTotalSizeCapExceededSuccessfulDeletions() {
//         // totalSizeCap = 50 000 bytes, maxHistory = 2.
//         // Period 0: 30 KB, 25 KB, 10 KB → two deletions (25 KB & 10 KB).
//         Instant now = Instant.parse("2023-04-01T00:00:00Z");
//         remover.setMaxHistory(2);
//         remover.setTotalSizeCap(50_000L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f30 = mock(File.class);
//         File f25 = mock(File.class);
//         File f10 = mock(File.class);
//         when(f30.length()).thenReturn(30_000L);
//         when(f25.length()).thenReturn(25_000L);
//         when(f10.length()).thenReturn(10_000L);
//         when(f30.toString()).thenReturn("30.log");
//         when(f25.toString()).thenReturn("25.log");
//         when(f10.toString()).thenReturn("10.log");
//         // First period returns three files, second period returns empty.
//         when(remover.getFilesInPeriod(eq(now))).thenReturn(new File[] { f30, f25, f10 });
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f30, f25, f10 }, new File[0]);
//         // Both offending files are deleted successfully.
//         when(f25.delete()).thenReturn(true);
//         when(f10.delete()).thenReturn(true);
//         // The large file should not be asked to delete.
//         when(f30.delete()).thenReturn(true);
//         remover.capTotalSize(now);
//         // Verify that both deletions were attempted.
//         verify(f25, times(1)).delete();
//         verify(f10, times(1)).delete();
//         verify(f30, never()).delete();
//         // Verify the summary log contains the correct total removed size (35 KB) and count (2).
//         ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//         verify(remover, atLeastOnce()).addInfo(captor.capture());
//         String logs = String.join("\n", captor.getAllValues());
//         assertTrue(logs.contains("Removed"));
//         assertTrue(logs.contains(new FileSize(35_000L).toString()), "Log should contain the total removed size (35 KB)");
//         assertTrue(logs.contains("2 files"), "Log should report two successful deletions");
//     }

//     @Test
//     void testTotalSizeCapExceededMixedSuccessAndFailure() {
//         // totalSizeCap = 40 000 bytes, maxHistory = 1.
//         // Files: 20 KB, 25 KB, 15 KB → one successful deletion, one failure.
//         Instant now = Instant.parse("2023-05-10T08:30:00Z");
//         remover.setMaxHistory(1);
//         remover.setTotalSizeCap(40_000L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f20 = mock(File.class);
//         File f25 = mock(File.class);
//         File f15 = mock(File.class);
//         when(f20.length()).thenReturn(20_000L);
//         when(f25.length()).thenReturn(25_000L);
//         when(f15.length()).thenReturn(15_000L);
//         when(f20.toString()).thenReturn("20.log");
//         when(f25.toString()).thenReturn("25.log");
//         when(f15.toString()).thenReturn("15.log");
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f20, f25, f15 });
//         // 25 KB file is deleted successfully, 15 KB file fails.
//         when(f25.delete()).thenReturn(true);
//         when(f15.delete()).thenReturn(false);
//         // 20 KB file should not be asked to delete.
//         when(f20.delete()).thenReturn(true);
//         remover.capTotalSize(now);
//         // Verify calls
//         verify(f25, times(1)).delete();
//         verify(f15, times(1)).delete();
//         verify(f20, never()).delete();
//         // Capture log messages
//         ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//         verify(remover, atLeastOnce()).addInfo(captor.capture());
//         String logs = String.join("\n", captor.getAllValues());
//         assertTrue(logs.contains("Removed"));
//         assertTrue(logs.contains(new FileSize(25_000L).toString()), "Log should contain the total removed size (25 KB)");
//         assertTrue(logs.contains("1 files"), "Log should report one successful deletion");
//         assertTrue(logs.contains("There were 1 failed deletion attempts."), "Log should mention the failed deletion");
//     }

//     @Test
//     void testTotalSizeCapExactlyMetNoDeletions() {
//         // totalSizeCap = 60 000 bytes, maxHistory = 1.
//         // Files: 30 KB, 30 KB → total equals cap, no deletions.
//         Instant now = Instant.parse("2023-06-20T14:45:00Z");
//         remover.setMaxHistory(1);
//         remover.setTotalSizeCap(60_000L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f30a = mock(File.class);
//         File f30b = mock(File.class);
//         when(f30a.length()).thenReturn(30_000L);
//         when(f30b.length()).thenReturn(30_000L);
//         when(f30a.toString()).thenReturn("30a.log");
//         when(f30b.toString()).thenReturn("30b.log");
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f30a, f30b });
//         remover.capTotalSize(now);
//         // No deletions should be attempted.
//         verify(f30a, never()).delete();
//         verify(f30b, never()).delete();
//         // Verify the “no removal attempts” message.
//         verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=60000")));
//     }

//     @Test
//     void testMaxHistoryLimitedOnlyNewestPeriodConsidered() {
//         // maxHistory = 1, totalSizeCap = 20 000 bytes.
//         // Current period: 15 KB, 10 KB → second file triggers deletion.
//         Instant now = Instant.parse("2023-07-01T00:00:00Z");
//         remover.setMaxHistory(1);
//         remover.setTotalSizeCap(20_000L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f15 = mock(File.class);
//         File f10 = mock(File.class);
//         when(f15.length()).thenReturn(15_000L);
//         when(f10.length()).thenReturn(10_000L);
//         when(f15.toString()).thenReturn("15.log");
//         when(f10.toString()).thenReturn("10.log");
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f15, f10 });
//         // The 10 KB file is deleted successfully.
//         when(f10.delete()).thenReturn(true);
//         // should never be called
//         when(f15.delete()).thenReturn(true);
//         remover.capTotalSize(now);
//         // Verify only the second file caused a deletion attempt.
//         verify(f10, times(1)).delete();
//         verify(f15, never()).delete();
//         // Verify the log contains the removed size (10 KB) and count (1).
//         ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//         verify(remover, atLeastOnce()).addInfo(captor.capture());
//         String logs = String.join("\n", captor.getAllValues());
//         assertTrue(logs.contains("Removed"));
//         assertTrue(logs.contains(new FileSize(10_000L).toString()));
//         assertTrue(logs.contains("1 files"));
//     }

//     @Test
//     void testGetFilesInPeriodReturnsNullGracefulHandling() {
//         // totalSizeCap = 10 000 bytes, maxHistory = 2.
//         // getFilesInPeriod returns null for both periods – should be treated as empty.
//         Instant now = Instant.parse("2023-08-15T09:00:00Z");
//         remover.setMaxHistory(2);
//         remover.setTotalSizeCap(10_000L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         // Return null (the real implementation is expected to handle it gracefully).
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(null);
//         remover.capTotalSize(now);
//         // No deletions attempted.
//         // safe verification
//         verify(remover, never()).addInfo(contains("Removed"));
//         // Verify the “no removal attempts” message.
//         verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=10000")));
//     }

//     @Test
//     void testZeroSizeFilesDoNotAffectCap() {
//         // totalSizeCap = 5 000 bytes, maxHistory = 1.
//         // Three zero‑size files – should never exceed the cap.
//         Instant now = Instant.parse("2023-09-05T18:30:00Z");
//         remover.setMaxHistory(1);
//         remover.setTotalSizeCap(5_000L);
//         when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
//         File f1 = mock(File.class);
//         File f2 = mock(File.class);
//         File f3 = mock(File.class);
//         when(f1.length()).thenReturn(0L);
//         when(f2.length()).thenReturn(0L);
//         when(f3.length()).thenReturn(0L);
//         when(f1.toString()).thenReturn("zero1.log");
//         when(f2.toString()).thenReturn("zero2.log");
//         when(f3.toString()).thenReturn("zero3.log");
//         when(remover.getFilesInPeriod(any(Instant.class))).thenReturn(new File[] { f1, f2, f3 });
//         remover.capTotalSize(now);
//         // No deletions should be attempted.
//         verify(f1, never()).delete();
//         verify(f2, never()).delete();
//         verify(f3, never()).delete();
//         // Verify the “no removal attempts” message.
//         verify(remover, atLeastOnce()).addInfo(argThat(msg -> msg.contains("No removal attempts were made on account of totalSizeCap=5000")));
//     }
}