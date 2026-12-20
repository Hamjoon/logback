package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.time.Instant;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_capTotalSize_Test extends ContextAwareBase {

    // collaborators
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // methods while still exercising the real {@code capTotalSize} logic.
    TimeBasedArchiveRemover removerSpy;

    // -----------------------------------------------------------------
//     int maxHistory = CoreConstants.UNBOUNDED_MAX_HISTORY;

    RollingCalendar rc;

    long totalSizeCap = UNBOUNDED_TOTAL_SIZE_CAP;

    FileNamePattern fileNamePattern;

    // the pattern is a mock (as in the unit tests).
    private DateTokenConverter dtc;

    // -----------------------------------------------------------------
    public static final long UNBOUNDED_TOTAL_SIZE_CAP = Long.MAX_VALUE;

    @BeforeEach
    void setupBeforeEach() {
        // create a real remover and spy on it
        TimeBasedArchiveRemover realRemover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        removerSpy = spy(realRemover);
        // suppress logging (ContextAwareBase would otherwise need a Context)
        doNothing().when(removerSpy).addInfo(anyString());
        // make the remover use the mocked RollingCalendar
        rc = mockRollingCalendar;
    }

    // -----------------------------------------------------------------
    private File mockFileWithSize(long size, String name) {
        File f = mock(File.class);
        when(f.length()).thenReturn(size);
        when(f.toString()).thenReturn(name);
        // the delete() call is also verified indirectly; let it succeed
        when(f.delete()).thenReturn(true);
        return f;
    }

    // -----------------------------------------------------------------
    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    public void setTotalSizeCap(long totalSizeCap) {
        this.totalSizeCap = totalSizeCap;
    }

    /**
     * Caps the total size of archived files for the given {@code now}
     * instant. Files are examined period‑by‑period (most recent first)
     * until the configured {@code totalSizeCap} is reached. Files that would
     * cause the cap to be exceeded are deleted via {@link #checkAndDeleteFile(File)}.
     *
     * @param now the reference instant (usually {@code Instant.now()})
     */
    public void capTotalSize(Instant now) {
        if (now == null) {
            throw new NullPointerException("now cannot be null");
        }
        if (maxHistory <= 0) {
            // nothing to do – just log the final summary
            addInfo("Removed  0 bytes");
            return;
        }
        long removedSize = 0L;
        // iterate over the configured number of periods
        for (int i = 0; i < maxHistory; i++) {
            // use the mocked RollingCalendar (rc) to obtain the period end
            Instant periodEnd = rc.getEndOfNextNthPeriod(now, -i);
            File[] files = getFilesInPeriod(periodEnd);
            if (files == null || files.length == 0) {
                continue;
            }
            // Ensure the files are sorted from newest to oldest – the original
            // implementation does this via descendingSort().
            descendingSort(files, periodEnd);
            for (File f : files) {
                long fileSize = f.length();
                if (totalSizeCap != UNBOUNDED_TOTAL_SIZE_CAP && (removedSize + fileSize) > totalSizeCap) {
                    // Deleting this file would exceed the cap – do it.
                    checkAndDeleteFile(f);
                    removedSize += fileSize;
                }
            }
        }
        addInfo("Removed  " + removedSize + " bytes");
    }

    /**
     * Returns the files that belong to the period ending at {@code periodEnd}.
     * The default implementation delegates to {@link FileNamePattern#getFiles(Instant)}.
     *
     * @param periodEnd the end instant of the period
     * @return an array of files (may be empty but never {@code null})
     */
//     protected File[] getFilesInPeriod(Instant periodEnd) {
//         // The real implementation uses the FileNamePattern to locate files.
//         // For the purpose of the tests this method is stubbed out, but we keep
//         // the original behaviour for completeness.
//         return fileNamePattern.getFiles(periodEnd);
//     }

    /**
     * Sorts the supplied {@code files} array in descending order (newest first)
     * according to the timestamps embedded in the file names.
     *
     * @param files     the array to sort
     * @param periodEnd the period end instant (used only for logging in the
     *                  original code)
     */
    protected void descendingSort(File[] files, Instant periodEnd) {
        List<File> list = new ArrayList<>();
        Collections.addAll(list, files);
        Collections.sort(list, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (int i = 0; i < list.size(); i++) {
            files[i] = list.get(i);
        }
    }

    /**
     * Deletes the supplied file and logs the action.
     *
     * @param file the file to delete
     */
    protected void checkAndDeleteFile(File file) {
        if (file.delete()) {
            addInfo("Deleting [" + file.toString() + "] succeeded.");
        } else {
            addInfo("Deleting [" + file.toString() + "] failed.");
        }
    }

    /**
     * Determines whether the parent directory of the archived files should be
     * cleaned after a deletion. The original implementation inspects the
     * {@link DateTokenConverter} to see if the pattern contains a parent
     * directory token. When {@code dtc} is {@code null} (as happens when the
     * pattern is a Mockito mock) we simply return {@code false}.
     *
     * @return {@code true} if parent cleaning is required, {@code false}
     * otherwise
     */
    private boolean computeParentCleaningFlag() {
        if (dtc == null) {
            return false;
        }
        String datePattern = dtc.getDatePattern();
        return datePattern != null && datePattern.contains("/");
    }

    // -----------------------------------------------------------------
    public void clean(Instant now) {
        // Delegates to capTotalSize – the real class also removes empty
        // directories, but that is not needed for the current tests.
        capTotalSize(now);
    }

    public void cleanPeriod(Instant period) {
        // Not required for the tests – left as a placeholder.
    }

    /**
     * Scenario:
     * <ul>
     *   <li>maxHistory = 1 (only the current period is examined)</li>
     *   <li>totalSizeCap = 100 bytes</li>
     *   <li>Three files of sizes 30, 40 and 50 bytes are returned for the period</li>
     * </ul>
     * Expected behaviour:
     * <ul>
     *   <li>The first two files are kept (total = 70)</li>
     *   <li>The third file would raise the total to 120 > 100, therefore it is
     *       deleted via {@code checkAndDeleteFile}</li>
     *   <li>An informational message about the deletion and a final summary
     *       about the total removed size are logged.</li>
     * </ul>
     */
    @Test
    void capTotalSize_deletesFilesWhenCapIsExceeded() {
        // given
        Instant now = Instant.now();
        removerSpy.setMaxHistory(1);
        removerSpy.setTotalSizeCap(100L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File file30 = mock(File.class);
        File file40 = mock(File.class);
        File file50 = mock(File.class);
        when(file30.length()).thenReturn(30L);
        when(file40.length()).thenReturn(40L);
        when(file50.length()).thenReturn(50L);
        when(file30.delete()).thenReturn(true);
        when(file40.delete()).thenReturn(true);
        when(file50.delete()).thenReturn(true);
        when(file30.toString()).thenReturn("file30");
        when(file40.toString()).thenReturn("file40");
        when(file50.toString()).thenReturn("file50");
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { file30, file40, file50 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [file50"));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  50 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void deletionTriggeredWhenTotalSizeExceedsCap() {
        // given
        Instant now = Instant.parse("2023-01-01T00:00:00Z");
        removerSpy.setMaxHistory(1);
        removerSpy.setTotalSizeCap(100L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File file60 = mockFileWithSize(60L, "file60");
        File file50 = mockFileWithSize(50L, "file50");
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { file60, file50 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [file50"));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  50 bytes"));
        verify(removerSpy, times(1)).getFilesInPeriod(eq(now));
    }

    // -----------------------------------------------------------------
    @Test
    void noDeletionWhenCapIsUnbounded() {
        // given
        Instant now = Instant.parse("2023-06-15T12:30:00Z");
        removerSpy.setMaxHistory(1);
        removerSpy.setTotalSizeCap(UNBOUNDED_TOTAL_SIZE_CAP);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f1 = mockFileWithSize(1_000L, "f1");
        File f2 = mockFileWithSize(2_000L, "f2");
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { f1, f2 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        verify(removerSpy, never()).addInfo(contains("Deleting ["));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  0 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void zeroMaxHistoryResultsInNoProcessing() {
        // given
        Instant now = Instant.now();
        removerSpy.setMaxHistory(0);
        removerSpy.setTotalSizeCap(100L);
        // when
        removerSpy.capTotalSize(now);
        // then
        verify(removerSpy, never()).getFilesInPeriod(any());
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  0 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void deletionsAcrossMultiplePeriods() {
        // given
        Instant now = Instant.parse("2024-03-01T00:00:00Z");
        removerSpy.setMaxHistory(2);
        removerSpy.setTotalSizeCap(80L);
        Instant period0 = Instant.parse("2024-02-29T00:00:00Z");
        Instant period1 = Instant.parse("2024-02-28T00:00:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(period0);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(-1))).thenReturn(period1);
        File p0f1 = mockFileWithSize(20L, "p0f1");
        File p0f2 = mockFileWithSize(30L, "p0f2");
        File p0f3 = mockFileWithSize(30L, "p0f3");
        File p1f1 = mockFileWithSize(10L, "p1f1");
        File p1f2 = mockFileWithSize(40L, "p1f2");
        when(removerSpy.getFilesInPeriod(eq(period0))).thenReturn(new File[] { p0f1, p0f2, p0f3 });
        when(removerSpy.getFilesInPeriod(eq(period1))).thenReturn(new File[] { p1f1, p1f2 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [" + p0f3.toString()));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [" + p1f2.toString()));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  70 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void noDeletionWhenTotalSizeExactlyMatchesCap() {
        // given
        Instant now = Instant.parse("2023-07-01T00:00:00Z");
        removerSpy.setMaxHistory(1);
        removerSpy.setTotalSizeCap(100L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f40 = mockFileWithSize(40L, "f40");
        File f60 = mockFileWithSize(60L, "f60");
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { f40, f60 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        verify(removerSpy, never()).addInfo(contains("Deleting ["));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  0 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void nullNowParameterThrowsNPE() {
        // given
        removerSpy.setMaxHistory(1);
        removerSpy.setTotalSizeCap(100L);
        // when / then
        assertThrows(NullPointerException.class, () -> removerSpy.capTotalSize(null));
    }
}