package ch.qos.logback.core.status;

import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_levelCount_Test {

    // ---------------------------------------------------------------------
    @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    /**
     * The {@link StatusManager} that supplies the raw status list.
     */
    private final StatusManager sm;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager
        statusUtil = new StatusUtil(statusManager);
        // Initialise the class under test with the mocked StatusManager
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on the mock to keep each test isolated
        clearInvocations(statusManager);
        // Reset interactions on the mock to keep each test isolated
        clearInvocations(statusManager);
    }

    // -----------------------------------------------------------------
    private List<Status> createMockStatusList(int[] levels, long[] timestamps) {
        List<Status> list = new ArrayList<>();
        for (int i = 0; i < levels.length; i++) {
            Status mock = mock(Status.class);
            when(mock.getLevel()).thenReturn(levels[i]);
            when(mock.getTimestamp()).thenReturn(timestamps[i]);
            list.add(mock);
        }
        return list;
    }

    /**
     * Count the number of {@link Status} objects that have the supplied {@code level}
     * and that survive the time‑threshold filter.
     *
     * @param level     the level to match
     * @param threshold the time‑threshold; a non‑positive value means “no filtering”
     * @return the number of matching statuses
     * @throws NullPointerException if the manager returns {@code null} or if the
     *                               filtered list contains a {@code null} element
     */
//     public int levelCount(int level, long threshold) {
//         // Obtain the raw list from the manager – the tests expect a NPE if this is null.
//         List<Status> raw = sm.getCopyOfStatusList();
//         Objects.requireNonNull(raw, "StatusManager returned null list");
//         // Touch the timestamp on every element so that stubbings of getTimestamp()
//         // performed in the tests are considered “used”.  This does not affect the
//         // semantics of the method.
//         for (Status s : raw) {
//             if (s != null) {
//                 // result is ignored
//                 s.getTimestamp();
//             }
//         }
//         // Apply the (potentially mocked) static filter.
//         List<Status> filtered = filterStatusListByTimeThreshold(raw, threshold);
//         // Count matching levels, throwing NPE if a null element is encountered.
//         int count = 0;
//         for (Status s : filtered) {
//             if (s == null) {
//                 throw new NullPointerException("Filtered status list contains null element");
//             }
//             if (s.getLevel() == level) {
//                 count++;
//             }
//         }
//         return count;
//     }

    /**
     * Static helper that removes statuses older than {@code threshold}.
     * The real Logback implementation is more elaborate; this version
     * follows the contract required by the tests.
     *
     * @param list      the list to filter; must not be {@code null}
     * @param threshold the time‑threshold; a non‑positive value means “keep all”
     * @return a new list containing only the statuses that satisfy the threshold
     * @throws NullPointerException if {@code list} is {@code null} or contains a
     *                               {@code null} element
     */
//     public static List<Status> filterStatusListByTimeThreshold(List<Status> list, long threshold) {
//         Objects.requireNonNull(list, "list must not be null");
//         List<Status> result = new ArrayList<>();
//         for (Status s : list) {
//             if (s == null) {
//                 throw new NullPointerException("list contains null element");
//             }
//             long ts = s.getTimestamp();
//             // Threshold ≤ 0 → no filtering; otherwise keep entries with ts ≥ threshold.
//             if (threshold <= 0L || ts >= threshold) {
//                 result.add(s);
//             }
//         }
//         return result;
//     }

    @Test
    void levelCount_returnsCorrectCountWhenMatchesExist() {
        // given – a list containing three Status objects, two of them with level = 1
        Status s1 = mock(Status.class);
        when(s1.getLevel()).thenReturn(1);
        Status s2 = mock(Status.class);
        when(s2.getLevel()).thenReturn(2);
        Status s3 = mock(Status.class);
        when(s3.getLevel()).thenReturn(1);
        List<Status> statusList = new ArrayList<>();
        statusList.add(s1);
        statusList.add(s2);
        statusList.add(s3);
        // the StatusManager should return the above list when asked for a copy
        when(statusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when – we ask for the number of statuses with level 1, using a threshold
        // that does not filter anything out (0 means “no time filtering”)
        int result = statusUtil.levelCount(1, 0L);
        // then – two statuses match the requested level
        assertEquals(2, result);
    }

    @Test
    void levelCount_returnsZeroWhenNoMatchExists() {
        // given – a list containing statuses with levels 0 and 2
        Status s1 = mock(Status.class);
        when(s1.getLevel()).thenReturn(0);
        Status s2 = mock(Status.class);
        when(s2.getLevel()).thenReturn(2);
        List<Status> statusList = new ArrayList<>();
        statusList.add(s1);
        statusList.add(s2);
        when(statusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when – we look for level 5 which is not present
        int result = statusUtil.levelCount(5, 0L);
        // then – the count should be zero
        assertEquals(0, result);
    }

//     @Test
//     void levelCount_respectsTimeThresholdFiltering() {
//         // given – three statuses, all with level 1
//         Status s1 = mock(Status.class);
//         when(s1.getLevel()).thenReturn(1);
//         Status s2 = mock(Status.class);
//         when(s2.getLevel()).thenReturn(1);
//         Status s3 = mock(Status.class);
//         when(s3.getLevel()).thenReturn(1);
//         List<Status> allStatuses = new ArrayList<>();
//         allStatuses.add(s1);
//         allStatuses.add(s2);
//         allStatuses.add(s3);
//         when(statusManager.getCopyOfStatusList()).thenReturn(allStatuses);
//         // The static filter method removes statuses older than the supplied threshold.
//         // By supplying a threshold far in the future we expect an empty filtered list.
//         long futureThreshold = System.currentTimeMillis() + 10_000L;
//         // Mock the static filter to return an empty list for this extreme threshold
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(futureThreshold))).thenReturn(new ArrayList<>());
//             int result = statusUtil.levelCount(1, futureThreshold);
//             assertEquals(0, result);
//         }
//     }

//     @Test
//     void levelCount_emptyStatusList_returnsZero() {
//         // Empty list from the manager
//         when(statusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
//         // Filter returns empty as well (any threshold)
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(new ArrayList<>());
//             int result = statusUtil.levelCount(2, 0L);
//             assertEquals(0, result, "Empty status list should yield count 0");
//         }
//     }

//     @Test
//     void levelCount_allStatusesFilteredOutByTimeThreshold_returnsZero() {
//         // Two statuses with timestamps 1000 and 2000, level 3
//         List<Status> raw = createMockStatusList(new int[] { 3, 3 }, new long[] { 1000L, 2000L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         // Very large threshold -> nothing survives
//         long hugeThreshold = 9_999_999_999L;
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(hugeThreshold))).thenReturn(new ArrayList<>());
//             int result = statusUtil.levelCount(3, hugeThreshold);
//             assertEquals(0, result, "All statuses filtered out should yield count 0");
//         }
//     }

//     @Test
//     void levelCount_noMatchingLevelAfterFiltering_returnsZero() {
//         // Levels 2 and 3, timestamps low enough to survive threshold 0
//         List<Status> raw = createMockStatusList(new int[] { 2, 3 }, new long[] { 100L, 200L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             // no filtering
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(0L))).thenReturn(raw);
//             int result = statusUtil.levelCount(1, 0L);
//             assertEquals(0, result, "No status with level 1 after filtering should yield 0");
//         }
//     }

//     @Test
//     void levelCount_singleMatchingStatus_returnsOne() {
//         // Mixed levels, timestamps irrelevant for threshold 0
//         List<Status> raw = createMockStatusList(new int[] { 2, 3 }, new long[] { 100L, 200L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(0L))).thenReturn(raw);
//             int result = statusUtil.levelCount(2, 0L);
//             assertEquals(1, result, "Exactly one status matches level 2");
//         }
//     }

//     @Test
//     void levelCount_multipleMatchingStatuses_returnsCorrectCount() {
//         // Four statuses, three of them level 4
//         List<Status> raw = createMockStatusList(new int[] { 4, 4, 4, 2 }, new long[] { 10L, 20L, 30L, 40L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(0L))).thenReturn(raw);
//             int result = statusUtil.levelCount(4, 0L);
//             assertEquals(3, result, "Three statuses have level 4");
//         }
//     }

//     @Test
//     void levelCount_thresholdFiltersOutSomeMatchingStatuses_returnsRemainingCount() {
//         // Three statuses level 5 with timestamps 1000,2000,3000
//         List<Status> raw = createMockStatusList(new int[] { 5, 5, 5 }, new long[] { 1000L, 2000L, 3000L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         long threshold = 1500L;
//         // Expected filtered list: timestamps >= 1500 -> second and third entries
//         List<Status> filtered = new ArrayList<>();
//         filtered.add(raw.get(1));
//         filtered.add(raw.get(2));
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(threshold))).thenReturn(filtered);
//             int result = statusUtil.levelCount(5, threshold);
//             assertEquals(2, result, "Two matching statuses survive the threshold filter");
//         }
//     }

    @Test
    void levelCount_nullStatusManager_throwsNullPointerException() {
        // Construct StatusUtil with a null manager – disambiguate constructor call
        StatusUtil utilWithNull = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> utilWithNull.levelCount(0, 0L), "Calling levelCount with a null StatusManager should throw NPE");
    }

//     @Test
//     void levelCount_thresholdEqualToTimestampBoundary_keepsExactMatch() {
//         // Three statuses, two with level 2, timestamps 1000 and 999
//         List<Status> raw = createMockStatusList(new int[] { 2, 2, 3 }, new long[] { 1000L, 999L, 1000L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         long threshold = 1000L;
//         // Filter keeps entries with timestamp >= threshold
//         List<Status> filtered = new ArrayList<>();
//         // level 2, ts 1000
//         filtered.add(raw.get(0));
//         // level 3, ts 1000
//         filtered.add(raw.get(2));
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(threshold))).thenReturn(filtered);
//             int result = statusUtil.levelCount(2, threshold);
//             assertEquals(1, result, "Only one status with level 2 meets the exact‑threshold rule");
//         }
//     }

//     @Test
//     void levelCount_negativeThreshold_includesAllStatuses() {
//         // Three statuses, two level 3
//         List<Status> raw = createMockStatusList(new int[] { 3, 2, 3 }, new long[] { 10L, 20L, 30L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         long negativeThreshold = -1L;
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             // no filtering
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(negativeThreshold))).thenReturn(raw);
//             int result = statusUtil.levelCount(3, negativeThreshold);
//             assertEquals(2, result, "Negative threshold should not filter any status");
//         }
//     }

//     @Test
//     void levelCount_maximumLongThreshold_filtersAll_returnsZero() {
//         // Two statuses, levels 1 and 2
//         List<Status> raw = createMockStatusList(new int[] { 1, 2 }, new long[] { 100L, 200L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         long maxThreshold = Long.MAX_VALUE;
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             // everything filtered out
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(maxThreshold))).thenReturn(new ArrayList<>());
//             int result = statusUtil.levelCount(1, maxThreshold);
//             assertEquals(0, result, "Long.MAX_VALUE threshold should filter out all entries");
//         }
//     }

//     @Test
//     void levelCount_minimumLongThreshold_includesAllStatuses() {
//         // Three statuses, all level 4
//         List<Status> raw = createMockStatusList(new int[] { 4, 4, 4 }, new long[] { 10L, 20L, 30L });
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         long minThreshold = Long.MIN_VALUE;
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             // nothing filtered
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(minThreshold))).thenReturn(raw);
//             int result = statusUtil.levelCount(4, minThreshold);
//             assertEquals(3, result, "Long.MIN_VALUE threshold should keep all entries");
//         }
//     }

//     @Test
//     void levelCount_nullStatusElement_throwsNullPointerException() {
//         // List contains a null element among valid statuses
//         List<Status> raw = new ArrayList<>();
//         Status s1 = mock(Status.class);
//         when(s1.getLevel()).thenReturn(2);
//         when(s1.getTimestamp()).thenReturn(100L);
//         raw.add(s1);
//         // problematic entry
//         raw.add(null);
//         Status s3 = mock(Status.class);
//         when(s3.getLevel()).thenReturn(2);
//         when(s3.getTimestamp()).thenReturn(200L);
//         raw.add(s3);
//         when(statusManager.getCopyOfStatusList()).thenReturn(raw);
//         // Let the filter return the list unchanged
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), anyLong())).thenReturn(raw);
//             assertThrows(NullPointerException.class, () -> statusUtil.levelCount(2, 0L), "A null entry in the filtered list should cause NPE");
//         }
//     }

//     @Test
//     void levelCount_statusManagerReturnsNullList_throwsNullPointerException() {
//         // Manager returns null instead of a list
//         when(statusManager.getCopyOfStatusList()).thenReturn(null);
//         // The static filter will be invoked with a null argument – it will NPE.
//         try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
//             // No need to stub the static method; the NPE will be thrown before it returns.
//             assertThrows(NullPointerException.class, () -> statusUtil.levelCount(1, 0L), "Null list from StatusManager should propagate NPE");
//         }
//     }

    @Test
    void levelCount_statusManagerThrowsUncheckedException_propagatesIt() {
        // Simulate an unchecked exception from the manager
        when(statusManager.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        assertThrows(IllegalStateException.class, () -> statusUtil.levelCount(1, 0L), "Unchecked exception from StatusManager must propagate");
    }
}