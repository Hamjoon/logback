package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.Instant;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.util.FileSize;
import static ch.qos.logback.core.CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_capTotalSize_Test {

    // collaborators
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // methods while still exercising the real {@code capTotalSize} logic.
    TimeBasedArchiveRemover removerSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy on it.
        TimeBasedArchiveRemover realRemover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        removerSpy = Mockito.spy(realRemover);
        // suppress logging (ContextAwareBase would otherwise need a Context)
        doNothing().when(removerSpy).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    private File mockFileWithSize(long size, String name) {
        File f = mock(File.class);
        when(f.length()).thenReturn(size);
        when(f.toString()).thenReturn(name);
        return f;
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
        // -----------------------------------------------------------------
        // given
        // -----------------------------------------------------------------
        Instant now = Instant.now();
        // Configure the remover
        // only one period offset
        removerSpy.setMaxHistory(1);
        // cap = 100 bytes
        removerSpy.setTotalSizeCap(100L);
        // Stub RollingCalendar to return the same instant for any offset
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        // Mock three files with deterministic sizes
        File file30 = mock(File.class);
        File file40 = mock(File.class);
        File file50 = mock(File.class);
        when(file30.length()).thenReturn(30L);
        when(file40.length()).thenReturn(40L);
        when(file50.length()).thenReturn(50L);
        // The remover will receive these files for the period
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { file30, file40, file50 });
        // descendingSort is not relevant for the logic we are testing; stub it out.
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        removerSpy.capTotalSize(now);
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        // Verify that a deletion attempt was logged for the 50‑byte file.
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [" + file50.toString()));
        // Verify that the summary log contains the total removed size (50 bytes).
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  50 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void deletionTriggeredWhenTotalSizeExceedsCap() {
        // given
        Instant now = Instant.parse("2023-01-01T00:00:00Z");
        removerSpy.setMaxHistory(1);
        // cap = 100 bytes
        removerSpy.setTotalSizeCap(100L);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File file60 = mockFileWithSize(60L, "file60");
        File file50 = mockFileWithSize(50L, "file50");
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { file60, file50 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        // verify that a deletion attempt was logged for the 50‑byte file
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [" + file50.toString()));
        // verify that the final summary reports 50 bytes removed
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  50 bytes"));
        // ensure the method was called exactly once for the period
        verify(removerSpy, times(1)).getFilesInPeriod(eq(now));
    }

    // -----------------------------------------------------------------
    @Test
    void noDeletionWhenCapIsUnbounded() {
        // given
        Instant now = Instant.parse("2023-06-15T12:30:00Z");
        removerSpy.setMaxHistory(1);
        // effectively Long.MAX_VALUE
        removerSpy.setTotalSizeCap(UNBOUNDED_TOTAL_SIZE_CAP);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), anyInt())).thenReturn(now);
        File f1 = mockFileWithSize(1_000L, "f1");
        File f2 = mockFileWithSize(2_000L, "f2");
        when(removerSpy.getFilesInPeriod(eq(now))).thenReturn(new File[] { f1, f2 });
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        // no "Deleting" messages should appear
        verify(removerSpy, never()).addInfo(contains("Deleting ["));
        // final summary must report 0 bytes removed
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  0 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void zeroMaxHistoryResultsInNoProcessing() {
        // given
        Instant now = Instant.now();
        // loop will not execute
        removerSpy.setMaxHistory(0);
        removerSpy.setTotalSizeCap(100L);
        // when
        removerSpy.capTotalSize(now);
        // then
        // getFilesInPeriod must never be called because the outer loop is skipped
        verify(removerSpy, never()).getFilesInPeriod(any());
        // only the final summary message should be logged
        verify(removerSpy, atLeastOnce()).addInfo(contains("Removed  0 bytes"));
    }

    // -----------------------------------------------------------------
    @Test
    void deletionsAcrossMultiplePeriods() {
        // given
        Instant now = Instant.parse("2024-03-01T00:00:00Z");
        // examine two periods
        removerSpy.setMaxHistory(2);
        // cap = 80 bytes
        removerSpy.setTotalSizeCap(80L);
        // period 0 (offset 0)
        Instant period0 = Instant.parse("2024-02-29T00:00:00Z");
        // period 1 (offset -1)
        Instant period1 = Instant.parse("2024-02-28T00:00:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(period0);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(-1))).thenReturn(period1);
        // files for period 0 : 20, 30, 30
        File p0f1 = mockFileWithSize(20L, "p0f1");
        File p0f2 = mockFileWithSize(30L, "p0f2");
        File p0f3 = mockFileWithSize(30L, "p0f3");
        // files for period 1 : 10, 40
        File p1f1 = mockFileWithSize(10L, "p1f1");
        File p1f2 = mockFileWithSize(40L, "p1f2");
        when(removerSpy.getFilesInPeriod(eq(period0))).thenReturn(new File[] { p0f1, p0f2, p0f3 });
        when(removerSpy.getFilesInPeriod(eq(period1))).thenReturn(new File[] { p1f1, p1f2 });
        // descendingSort is irrelevant for the size logic – keep original order
        doNothing().when(removerSpy).descendingSort(any(File[].class), any(Instant.class));
        // when
        removerSpy.capTotalSize(now);
        // then
        // two deletions are expected (files p0f3 (30) and p1f2 (40) => total 70)
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [" + p0f3.toString()));
        verify(removerSpy, atLeastOnce()).addInfo(contains("Deleting [" + p1f2.toString()));
        // final summary must report 70 bytes removed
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
        // no deletion messages
        verify(removerSpy, never()).addInfo(contains("Deleting ["));
        // final summary reports 0 bytes removed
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
