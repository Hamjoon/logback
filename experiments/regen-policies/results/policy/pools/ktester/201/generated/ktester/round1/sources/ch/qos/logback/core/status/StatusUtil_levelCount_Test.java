package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StatusUtil_levelCount_Test {

    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Most tests use a normal constructor that accepts a StatusManager.
        // For the "null StatusManager" case we will instantiate manually.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    /* --------------------------------------------------------------------- */
    private static Status mockStatus(int level) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(level);
        return s;
    }

    /**
     * Verify that {@code levelCount} returns the correct number of {@link Status}
     * objects that match the supplied level when the time‑threshold does not
     * filter any entries.
     */
    @Test
    void levelCount_countsMatchingLevels_withoutThresholdFiltering() {
        // GIVEN
        int wantedLevel = 1;
        long threshold = 0L;
        // create three mock Status objects: two with level 1 and one with level 2
        Status status1 = mock(Status.class);
        when(status1.getLevel()).thenReturn(1);
        Status status2 = mock(Status.class);
        when(status2.getLevel()).thenReturn(2);
        Status status3 = mock(Status.class);
        when(status3.getLevel()).thenReturn(1);
        List<Status> rawList = new ArrayList<>();
        rawList.add(status1);
        rawList.add(status2);
        rawList.add(status3);
        // The static filter method will be stubbed to return the raw list unchanged.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold)).thenReturn(rawList);
            // WHEN
            int result = statusUtil.levelCount(wantedLevel, threshold);
            // THEN
            assertEquals(2, result, "There should be exactly two statuses with level 1");
        }
    }

    /**
     * Verify that {@code levelCount} respects the time‑threshold filtering.
     * The static {@code filterStatusListByTimeThreshold} method is stubbed to
     * return a reduced list, and the count is computed on that reduced list.
     */
    @Test
    void levelCount_respectsTimeThresholdFiltering() {
        // GIVEN
        int wantedLevel = 2;
        long threshold = 12345L;
        // raw list contains three statuses, but after filtering only one remains
        Status rawStatus1 = mock(Status.class);
        when(rawStatus1.getLevel()).thenReturn(2);
        Status rawStatus2 = mock(Status.class);
        when(rawStatus2.getLevel()).thenReturn(2);
        Status rawStatus3 = mock(Status.class);
        when(rawStatus3.getLevel()).thenReturn(1);
        List<Status> rawList = new ArrayList<>();
        rawList.add(rawStatus1);
        rawList.add(rawStatus2);
        rawList.add(rawStatus3);
        // filtered list contains only the first status
        List<Status> filteredList = new ArrayList<>();
        filteredList.add(rawStatus1);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold)).thenReturn(filteredList);
            // WHEN
            int result = statusUtil.levelCount(wantedLevel, threshold);
            // THEN
            assertEquals(1, result, "Only one status with level 2 should remain after filtering");
        }
    }

    /**
     * Verify that a level with no matching {@link Status} objects yields a count of zero.
     */
    @Test
    void levelCount_returnsZeroWhenNoMatchingLevel() {
        // GIVEN
        int wantedLevel = 3;
        long threshold = 0L;
        Status s1 = mock(Status.class);
        when(s1.getLevel()).thenReturn(1);
        Status s2 = mock(Status.class);
        when(s2.getLevel()).thenReturn(2);
        List<Status> rawList = List.of(s1, s2);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold)).thenReturn(rawList);
            // WHEN
            int result = statusUtil.levelCount(wantedLevel, threshold);
            // THEN
            assertEquals(0, result, "No status with level 3 exists, count should be zero");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_emptyStatusList_returnsZero() {
        int level = 0;
        long threshold = 0L;
        List<Status> empty = List.of();
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(empty);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(empty, threshold)).thenReturn(empty);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(0, result, "Empty list should always yield count 0");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_allMatchRequestedLevel() {
        int level = 2;
        long threshold = 0L;
        List<Status> raw = List.of(mockStatus(2), mockStatus(2), mockStatus(2));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(3, result, "All three statuses have level 2");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_noMatchRequestedLevel() {
        int level = 1;
        long threshold = 0L;
        List<Status> raw = List.of(mockStatus(2), mockStatus(3), mockStatus(4));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(0, result, "No status has level 1");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_mixedMatchingAndNonMatching() {
        int level = 3;
        long threshold = 0L;
        List<Status> raw = List.of(mockStatus(3), mockStatus(1), mockStatus(3), mockStatus(2), mockStatus(5));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(2, result, "Two statuses have level 3");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_thresholdFiltersOutSomeStatuses_keepTwo() {
        int level = 4;
        long threshold = 1000L;
        List<Status> raw = List.of(mockStatus(4), mockStatus(4), mockStatus(4));
        // filtered list contains the last two entries (timestamps >= 1000)
        List<Status> filtered = raw.subList(1, 3);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(filtered);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(2, result, "After filtering two statuses with level 4 remain");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_thresholdFiltersOutAllStatuses_returnsZero() {
        int level = 2;
        long threshold = 1500L;
        List<Status> raw = List.of(mockStatus(2), mockStatus(2));
        List<Status> filtered = List.of();
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(filtered);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(0, result, "All entries filtered out, count must be zero");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_nullStatusManager_throwsNullPointerException() {
        // Create a StatusUtil with a null manager (using explicit cast to avoid ambiguity)
        StatusUtil su = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> su.levelCount(0, 0L), "Calling levelCount with a null StatusManager should NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_negativeThreshold_treatedAsNoFiltering() {
        int level = 5;
        long threshold = -1L;
        List<Status> raw = List.of(mockStatus(5), mockStatus(1), mockStatus(5));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            // Assume filter returns the original list for non‑positive thresholds
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(2, result, "Negative threshold should not filter any entry");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_thresholdEqualsBoundary_keepsEntriesAtBoundary() {
        int level = 2;
        long threshold = 2000L;
        List<Status> raw = List.of(// timestamp 1000 (irrelevant)
        mockStatus(1), // timestamp 2000
        mockStatus(2), // timestamp 2000
        mockStatus(2), // timestamp 3000
        mockStatus(3));
        // Filtered list contains the two level‑2 entries (timestamps >= 2000)
        List<Status> filtered = raw.subList(1, 3);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(filtered);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(2, result, "Two level‑2 statuses should remain after filtering");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_thresholdHigherThanAnyTimestamp_returnsZero() {
        int level = 1;
        long threshold = 1000L;
        List<Status> raw = List.of(mockStatus(1), mockStatus(2), mockStatus(3));
        // all filtered out
        List<Status> filtered = List.of();
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(filtered);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(0, result, "No entries survive the high threshold");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_nonExistentLevel_nonEmptyList_returnsZero() {
        int level = 5;
        long threshold = 0L;
        List<Status> raw = List.of(mockStatus(1), mockStatus(2), mockStatus(3));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(0, result, "Level 5 does not exist in the list");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_negativeLevelValue_returnsZero() {
        int level = -1;
        long threshold = 0L;
        List<Status> raw = List.of(mockStatus(0), mockStatus(1), mockStatus(2));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(0, result, "Negative level should never match");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_zeroThresholdZeroTimestamps_countsCorrectly() {
        int level = 1;
        long threshold = 0L;
        List<Status> raw = List.of(// timestamp 0
        mockStatus(1), // timestamp 0
        mockStatus(2), // timestamp 0
        mockStatus(1));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(raw);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(2, result, "Two statuses have level 1");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_largeMixedList_multipleMatchesAfterFiltering() {
        int level = 2;
        long threshold = 500L;
        // Build 10 statuses with timestamps 100,200,…,1000 and repeating levels 1,2,3
        List<Status> raw = new ArrayList<>();
        int[] levelPattern = { 1, 2, 3 };
        for (int i = 0; i < 10; i++) {
            raw.add(mockStatus(levelPattern[i % 3]));
        }
        // Filtered list: timestamps >=500 → indices 4..9 (6 elements)
        List<Status> filtered = raw.subList(4, 10);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(filtered);
            int result = statusUtil.levelCount(level, threshold);
            assertEquals(2, result, "Two level‑2 statuses remain after filtering");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_nullRawListFromStatusManager_throwsNullPointerException() {
        int level = 1;
        long threshold = 0L;
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
            // The static method will not be called because the NPE occurs earlier,
            // but we stub it anyway to avoid unexpected interactions.
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(null, threshold)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> statusUtil.levelCount(level, threshold), "Null raw list should cause NPE");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_filterMethodReturnsNull_throwsNullPointerException() {
        int level = 2;
        long threshold = 100L;
        List<Status> raw = List.of(mockStatus(2), mockStatus(2));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenReturn(// simulate faulty filter
            null);
            assertThrows(NullPointerException.class, () -> statusUtil.levelCount(level, threshold), "Null filtered list should cause NPE during iteration");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levelCount_filterMethodThrowsIllegalArgumentException_propagates() {
        int level = 3;
        // negative threshold triggers validation
        long threshold = -100L;
        List<Status> raw = List.of(mockStatus(3));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, threshold)).thenThrow(new IllegalArgumentException("threshold must be >= 0"));
            assertThrows(IllegalArgumentException.class, () -> statusUtil.levelCount(level, threshold), "IllegalArgumentException from filter method must propagate");
        }
    }
}
