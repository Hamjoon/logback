package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_getHighestLevel_Test {

    @Mock
    StatusManager // dependency of StatusUtil
    mockStatusManager;

    // The class under test – created per test so that the mock is fresh.
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    /**
     * When the underlying {@link StatusManager} returns an empty list,
     * {@code getHighestLevel} should return {@link Status#INFO}.
     */
    @Test
    void getHighestLevel_returnsInfo_whenStatusListIsEmpty() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            int highest = statusUtil.getHighestLevel(0L);
            assertEquals(Status.INFO, highest, "With an empty status list the highest level must be INFO");
            mockedStatic.verify(() -> StatusUtil.filterStatusListByTimeThreshold(Collections.emptyList(), 0L));
        }
    }

    /**
     * Verify that the method returns the maximum level among the supplied
     * {@link Status} objects.
     */
    @Test
    void getHighestLevel_returnsMaximumLevel_ofMixedStatuses() {
        // given
        Status infoStatus = mock(Status.class);
        when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Status warnStatus = mock(Status.class);
        when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Status errorStatus = mock(Status.class);
        when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        List<Status> mixed = Arrays.asList(infoStatus, warnStatus, errorStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(mixed);
        // The static filter method is mocked to simply return the list it receives,
        // allowing us to focus on the level‑selection logic.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            int highest = statusUtil.getHighestLevel(0L);
            // then
            assertEquals(Status.ERROR, highest, "The highest level among INFO, WARN and ERROR must be ERROR");
            // Verify that the static helper was indeed called.
            mockedStatic.verify(() -> StatusUtil.filterStatusListByTimeThreshold(mixed, 0L), times(1));
        }
    }

    /**
     * When the list contains only INFO and WARN levels, the method should return WARN.
     */
    @Test
    void getHighestLevel_returnsWarn_whenOnlyInfoAndWarnPresent() {
        // given
        Status info = mock(Status.class);
        when(info.getLevel()).thenReturn(Status.INFO);
        Status warn = mock(Status.class);
        when(warn.getLevel()).thenReturn(Status.WARN);
        List<Status> list = Arrays.asList(info, warn);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        // static filter returns the list unchanged
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            int highest = statusUtil.getHighestLevel(0L);
            // then
            assertEquals(Status.WARN, highest, "With INFO and WARN present the highest level must be WARN");
        }
    }

    /**
     * Group: Empty filtered status list
     * The raw list is empty; after filtering it stays empty, so the default
     * {@link Status#INFO} must be returned.
     */
    @Test
    void emptyFilteredStatusList_returnsInfo() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // Simulate filter returning an empty list irrespective of threshold.
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(new ArrayList<>());
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.INFO, result);
        }
    }

    /**
     * Group: All statuses have level <= INFO
     * List contains INFO and DEBUG (DEBUG < INFO). The method should keep the
     * initial INFO level.
     */
    @Test
    void allStatusesAtOrBelowInfo_returnsInfo() {
        Status info = mock(Status.class);
        when(info.getLevel()).thenReturn(Status.INFO);
        Status debug = mock(Status.class);
        // Use a level lower than INFO (INFO - 1) to simulate DEBUG.
        when(debug.getLevel()).thenReturn(Status.INFO - 1);
        List<Status> list = Arrays.asList(info, debug);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            int result = statusUtil.getHighestLevel(1000L);
            assertEquals(Status.INFO, result);
        }
    }

    /**
     * Group: Single status higher than INFO
     * List contains only a WARN status; the method must return WARN.
     */
    @Test
    void singleHigherThanInfo_returnsWarn() {
        Status warn = mock(Status.class);
        when(warn.getLevel()).thenReturn(Status.WARN);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(warn));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.WARN, result);
        }
    }

    /**
     * Group: Multiple statuses with increasing levels
     * List contains INFO, WARN, ERROR – expect ERROR.
     */
    @Test
    void multipleIncreasingLevels_returnsError() {
        Status info = mock(Status.class);
        when(info.getLevel()).thenReturn(Status.INFO);
        Status warn = mock(Status.class);
        when(warn.getLevel()).thenReturn(Status.WARN);
        Status error = mock(Status.class);
        when(error.getLevel()).thenReturn(Status.ERROR);
        List<Status> list = Arrays.asList(info, warn, error);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.ERROR, result);
        }
    }

    /**
     * Group: Threshold filters out higher‑level statuses
     * Raw list: INFO@1000, WARN@3000, ERROR@7000.
     * Threshold 5000 removes the ERROR, leaving INFO and WARN → highest = WARN.
     */
    @Test
    void thresholdFiltersOutHigherLevel_returnsWarn() {
        // Create mock statuses; the actual timestamp is irrelevant because we
        // control the static filter's return value.
        Status info = mock(Status.class);
        when(info.getLevel()).thenReturn(Status.INFO);
        Status warn = mock(Status.class);
        when(warn.getLevel()).thenReturn(Status.WARN);
        // The ERROR status will be filtered out, so its level stub is unnecessary.
        Status error = mock(Status.class);
        List<Status> raw = Arrays.asList(info, warn, error);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // Simulate filtering: remove the ERROR element for threshold 5000L.
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, 5000L)).thenReturn(Arrays.asList(info, warn));
            int result = statusUtil.getHighestLevel(5000L);
            assertEquals(Status.WARN, result);
        }
    }

    /**
     * Group: Threshold filters out all statuses
     * All timestamps are below the threshold → filtered list empty → INFO.
     */
    @Test
    void thresholdFiltersOutAll_returnsInfo() {
        Status info = mock(Status.class);
        // The level of INFO is never consulted because the filtered list will be empty.
        Status warn = mock(Status.class);
        // Same for WARN.
        List<Status> raw = Arrays.asList(info, warn);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(raw);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(raw, 10000L)).thenReturn(new ArrayList<>());
            int result = statusUtil.getHighestLevel(10000L);
            assertEquals(Status.INFO, result);
        }
    }

    /**
     * Group: Only DEBUG level statuses
     * DEBUG is defined to be lower than INFO, therefore the method should
     * return the default INFO.
     */
    @Test
    void onlyDebugStatuses_returnsInfo() {
        Status debug1 = mock(Status.class);
        when(debug1.getLevel()).thenReturn(Status.INFO - 1);
        Status debug2 = mock(Status.class);
        when(debug2.getLevel()).thenReturn(Status.INFO - 1);
        List<Status> list = Arrays.asList(debug1, debug2);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.INFO, result);
        }
    }

    /**
     * Group: Null StatusManager
     * Construct {@code StatusUtil} with a null manager and expect a
     * {@link NullPointerException} when the method tries to call
     * {@code sm.getCopyOfStatusList()}.
     */
    @Test
    void nullStatusManager_throwsNPE() {
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> utilWithNullSm.getHighestLevel(0L), "Calling getHighestLevel with a null StatusManager should throw NPE");
    }

    /**
     * Group: StatusManager returns null list
     * The manager returns {@code null}; the static filter receives {@code null}
     * and the subsequent iteration causes a {@link NullPointerException}.
     */
    @Test
    void statusManagerReturnsNullList_throwsNPE() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // Let the static method behave normally (it will receive null).
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(isNull(), anyLong())).thenCallRealMethod();
            assertThrows(NullPointerException.class, () -> statusUtil.getHighestLevel(0L), "Null list from StatusManager should lead to NPE");
        }
    }

    /**
     * Group: filterStatusListByTimeThreshold throws IllegalArgumentException for negative threshold
     */
    @Test
    void negativeThreshold_causesIllegalArgumentException() {
        // The manager can return any list – it will never be used because the
        // static method throws first.
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(-1L))).thenThrow(new IllegalArgumentException("Negative threshold"));
            assertThrows(IllegalArgumentException.class, () -> statusUtil.getHighestLevel(-1L), "Negative threshold must trigger IllegalArgumentException");
        }
    }

    /**
     * Group: filterStatusListByTimeThreshold returns null
     * Simulate an internal error where the static filter returns {@code null}.
     * The subsequent for‑each loop should throw {@link NullPointerException}.
     */
    @Test
    void staticFilterReturnsNull_throwsNPE() {
        // No need to stub the level of this status because the static filter will
        // return null before the loop is entered.
        Status info = mock(Status.class);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(info));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(null);
            assertThrows(NullPointerException.class, () -> statusUtil.getHighestLevel(0L), "Null from filterStatusListByTimeThreshold should cause NPE");
        }
    }

    /**
     * Group: List contains null Status element
     * After filtering, the list includes a {@code null} entry. Accessing
     * {@code s.getLevel()} must raise {@link NullPointerException}.
     */
    @Test
    void filteredListContainsNullElement_throwsNPE() {
        Status info = mock(Status.class);
        when(info.getLevel()).thenReturn(Status.INFO);
        List<Status> listWithNull = Arrays.asList(info, null);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(listWithNull);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // Return the list unchanged so the null element reaches the loop.
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            assertThrows(NullPointerException.class, () -> statusUtil.getHighestLevel(0L), "Null element inside filtered list should cause NPE");
        }
    }
}
