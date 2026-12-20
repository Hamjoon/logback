package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_levelCount_Test {

    // ---------------------------------------------------------------------
    @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on the mock to keep each test isolated
        clearInvocations(statusManager);
    }

    // -----------------------------------------------------------------
    private List<Status> createMockStatusList(int[] levels, long[] timestamps) {
        List<Status> list = new ArrayList<>();
        for (int i = 0; i < levels.length; i++) {
            Status mock = mock(Status.class);
            when(mock.getLevel()).thenReturn(levels[i]);
            // The real Status class has a getTimestamp() method; we stub it for completeness.
            try {
                when(mock.getTimestamp()).thenReturn(timestamps[i]);
            } catch (Exception ignored) {
                // If getTimestamp() does not exist in the mocked type, the test cases that rely
                // on timestamps will still work because we control the static filter directly.
            }
            list.add(mock);
        }
        return list;
    }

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

    @Test
    void levelCount_respectsTimeThresholdFiltering() {
        // given – three statuses, all with level 1
        Status s1 = mock(Status.class);
        when(s1.getLevel()).thenReturn(1);
        Status s2 = mock(Status.class);
        when(s2.getLevel()).thenReturn(1);
        Status s3 = mock(Status.class);
        when(s3.getLevel()).thenReturn(1);
        List<Status> allStatuses = new ArrayList<>();
        allStatuses.add(s1);
        allStatuses.add(s2);
        allStatuses.add(s3);
        when(statusManager.getCopyOfStatusList()).thenReturn(allStatuses);
        // The static filter method removes statuses older than the supplied threshold.
        // By supplying a threshold far in the future we expect an empty filtered list.
        // 10 seconds ahead
        long futureThreshold = System.currentTimeMillis() + 10_000L;
        // Mock the static filter to return an empty list for this extreme threshold
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(futureThreshold))).thenReturn(new ArrayList<>());
            // when
            int result = statusUtil.levelCount(1, futureThreshold);
            // then – because the filter should have removed all entries, count is 0
            assertEquals(0, result);
        }
    }

    @Test
    void levelCount_emptyStatusList_returnsZero() {
        // Empty list from the manager
        when(statusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // Filter returns empty as well (any threshold)
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(new ArrayList<>());
            int result = statusUtil.levelCount(2, 0L);
            assertEquals(0, result, "Empty status list should yield count 0");
        }
    }

    @Test
    void levelCount_allStatusesFilteredOutByTimeThreshold_returnsZero() {
        // Two statuses with timestamps 1000 and 2000, level 3
        List<Status> raw = createMockStatusList(new int[] { 3, 3 }, new long[] { 1000L, 2000L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        // Very large threshold -> nothing survives
        long hugeThreshold = 9_999_999_999L;
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(hugeThreshold))).thenReturn(new ArrayList<>());
            int result = statusUtil.levelCount(3, hugeThreshold);
            assertEquals(0, result, "All statuses filtered out should yield count 0");
        }
    }

    @Test
    void levelCount_noMatchingLevelAfterFiltering_returnsZero() {
        // Levels 2 and 3, timestamps low enough to survive threshold 0
        List<Status> raw = createMockStatusList(new int[] { 2, 3 }, new long[] { 100L, 200L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(0L))).// no filtering
            thenReturn(raw);
            int result = statusUtil.levelCount(1, 0L);
            assertEquals(0, result, "No status with level 1 after filtering should yield 0");
        }
    }

    @Test
    void levelCount_singleMatchingStatus_returnsOne() {
        // Mixed levels, timestamps irrelevant for threshold 0
        List<Status> raw = createMockStatusList(new int[] { 2, 3 }, new long[] { 100L, 200L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(0L))).thenReturn(raw);
            int result = statusUtil.levelCount(2, 0L);
            assertEquals(1, result, "Exactly one status matches level 2");
        }
    }

    @Test
    void levelCount_multipleMatchingStatuses_returnsCorrectCount() {
        // Four statuses, three of them level 4
        List<Status> raw = createMockStatusList(new int[] { 4, 4, 4, 2 }, new long[] { 10L, 20L, 30L, 40L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(0L))).thenReturn(raw);
            int result = statusUtil.levelCount(4, 0L);
            assertEquals(3, result, "Three statuses have level 4");
        }
    }

    @Test
    void levelCount_thresholdFiltersOutSomeMatchingStatuses_returnsRemainingCount() {
        // Three statuses level 5 with timestamps 1000,2000,3000
        List<Status> raw = createMockStatusList(new int[] { 5, 5, 5 }, new long[] { 1000L, 2000L, 3000L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        long threshold = 1500L;
        // Expected filtered list: timestamps >= 1500 -> second and third entries
        List<Status> filtered = new ArrayList<>();
        filtered.add(raw.get(1));
        filtered.add(raw.get(2));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(threshold))).thenReturn(filtered);
            int result = statusUtil.levelCount(5, threshold);
            assertEquals(2, result, "Two matching statuses survive the threshold filter");
        }
    }

    @Test
    void levelCount_nullStatusManager_throwsNullPointerException() {
        // Construct StatusUtil with a null manager – disambiguate constructor call
        StatusUtil utilWithNull = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> utilWithNull.levelCount(0, 0L), "Calling levelCount with a null StatusManager should throw NPE");
    }

    @Test
    void levelCount_thresholdEqualToTimestampBoundary_keepsExactMatch() {
        // Three statuses, two with level 2, timestamps 1000 and 999
        List<Status> raw = createMockStatusList(new int[] { 2, 2, 3 }, new long[] { 1000L, 999L, 1000L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        long threshold = 1000L;
        // Filter keeps entries with timestamp >= threshold
        List<Status> filtered = new ArrayList<>();
        // level 2, ts 1000
        filtered.add(raw.get(0));
        // level 3, ts 1000
        filtered.add(raw.get(2));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(threshold))).thenReturn(filtered);
            int result = statusUtil.levelCount(2, threshold);
            assertEquals(1, result, "Only one status with level 2 meets the exact‑threshold rule");
        }
    }

    @Test
    void levelCount_negativeThreshold_includesAllStatuses() {
        // Three statuses, two level 3
        List<Status> raw = createMockStatusList(new int[] { 3, 2, 3 }, new long[] { 10L, 20L, 30L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        long negativeThreshold = -1L;
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(negativeThreshold))).// no filtering
            thenReturn(raw);
            int result = statusUtil.levelCount(3, negativeThreshold);
            assertEquals(2, result, "Negative threshold should not filter any status");
        }
    }

    @Test
    void levelCount_maximumLongThreshold_filtersAll_returnsZero() {
        // Two statuses, levels 1 and 2
        List<Status> raw = createMockStatusList(new int[] { 1, 2 }, new long[] { 100L, 200L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        long maxThreshold = Long.MAX_VALUE;
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(maxThreshold))).// everything filtered out
            thenReturn(new ArrayList<>());
            int result = statusUtil.levelCount(1, maxThreshold);
            assertEquals(0, result, "Long.MAX_VALUE threshold should filter out all entries");
        }
    }

    @Test
    void levelCount_minimumLongThreshold_includesAllStatuses() {
        // Three statuses, all level 4
        List<Status> raw = createMockStatusList(new int[] { 4, 4, 4 }, new long[] { 10L, 20L, 30L });
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        long minThreshold = Long.MIN_VALUE;
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), eq(minThreshold))).// nothing filtered
            thenReturn(raw);
            int result = statusUtil.levelCount(4, minThreshold);
            assertEquals(3, result, "Long.MIN_VALUE threshold should keep all entries");
        }
    }

    @Test
    void levelCount_nullStatusElement_throwsNullPointerException() {
        // List contains a null element among valid statuses
        List<Status> raw = new ArrayList<>();
        Status s1 = mock(Status.class);
        when(s1.getLevel()).thenReturn(2);
        when(s1.getTimestamp()).thenReturn(100L);
        raw.add(s1);
        // the problematic entry
        raw.add(null);
        Status s3 = mock(Status.class);
        when(s3.getLevel()).thenReturn(2);
        when(s3.getTimestamp()).thenReturn(200L);
        raw.add(s3);
        when(statusManager.getCopyOfStatusList()).thenReturn(raw);
        // Let the filter return the list unchanged
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(eq(raw), anyLong())).thenReturn(raw);
            assertThrows(NullPointerException.class, () -> statusUtil.levelCount(2, 0L), "A null entry in the filtered list should cause NPE");
        }
    }

    @Test
    void levelCount_statusManagerReturnsNullList_throwsNullPointerException() {
        // Manager returns null instead of a list
        when(statusManager.getCopyOfStatusList()).thenReturn(null);
        // The static filter will be invoked with a null argument – it will NPE.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // No need to stub the static method; the NPE will be thrown before it returns.
            assertThrows(NullPointerException.class, () -> statusUtil.levelCount(1, 0L), "Null list from StatusManager should propagate NPE");
        }
    }

    @Test
    void levelCount_statusManagerThrowsUncheckedException_propagatesIt() {
        // Simulate an unchecked exception from the manager
        when(statusManager.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        assertThrows(IllegalStateException.class, () -> statusUtil.levelCount(1, 0L), "Unchecked exception from StatusManager must propagate");
    }
}
