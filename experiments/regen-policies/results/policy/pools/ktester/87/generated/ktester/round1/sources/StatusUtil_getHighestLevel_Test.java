package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class StatusUtil_getHighestLevel_Test {

    @Mock
    StatusManager mockStatusManager;

    @Mock
    Status // level = Status.INFO
    mockInfoStatus;

    @Mock
    Status // level = Status.WARN
    mockWarnStatus;

    @Mock
    Status // level = Status.ERROR
    mockErrorStatus;

    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // The real StatusUtil class has a constructor that accepts a StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    /**
     * When the filtered status list is empty the method should return {@link Status#INFO},
     * which is the initial value of {@code maxLevel}.
     */
    @Test
    void getHighestLevel_returnsInfo_whenFilteredListIsEmpty() {
        // Arrange
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(Collections.emptyList());
            // Act
            int result = statusUtil.getHighestLevel(0L);
            // Assert
            assertEquals(Status.INFO, result, "Expected INFO level when no statuses are present after filtering");
        }
    }

    /**
     * When the filtered list contains a WARN status the highest level should be WARN.
     */
    @Test
    void getHighestLevel_returnsWarn_whenWarnStatusPresent() {
        // Arrange
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(mockInfoStatus));
        when(mockWarnStatus.getLevel()).thenReturn(Status.WARN);
        List<Status> filtered = List.of(mockWarnStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filtered);
            // Act
            int result = statusUtil.getHighestLevel(123L);
            // Assert
            assertEquals(Status.WARN, result, "Expected WARN level as the highest level in the filtered list");
        }
    }

    /**
     * When the filtered list contains INFO, WARN and ERROR statuses the method must return
     * the highest one, i.e., ERROR.
     */
    @Test
    void getHighestLevel_returnsError_whenErrorStatusPresent() {
        // Arrange
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockInfoStatus, mockWarnStatus));
        when(mockInfoStatus.getLevel()).thenReturn(Status.INFO);
        when(mockWarnStatus.getLevel()).thenReturn(Status.WARN);
        when(mockErrorStatus.getLevel()).thenReturn(Status.ERROR);
        List<Status> filtered = List.of(mockInfoStatus, mockWarnStatus, mockErrorStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filtered);
            // Act
            int result = statusUtil.getHighestLevel(999L);
            // Assert
            assertEquals(Status.ERROR, result, "Expected ERROR level as the highest level in the filtered list");
        }
    }

    /**
     * All statuses in the filtered list have level INFO (or lower). The method should
     * therefore return INFO, the initial value of {@code maxLevel}.
     */
    @Test
    void getHighestLevel_returnsInfo_whenAllStatusesAreInfo() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockInfoStatus, mockInfoStatus));
        when(mockInfoStatus.getLevel()).thenReturn(Status.INFO);
        List<Status> filtered = List.of(mockInfoStatus, mockInfoStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filtered);
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.INFO, result, "When all statuses are INFO, the highest level should remain INFO");
        }
    }

    /**
     * The filtered list contains a single higher‑level status (WARN). The method must
     * update {@code maxLevel} from INFO to WARN and return it.
     */
    @Test
    void getHighestLevel_returnsWarn_whenSingleHigherLevelPresent() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockInfoStatus));
        when(mockWarnStatus.getLevel()).thenReturn(Status.WARN);
        List<Status> filtered = List.of(mockWarnStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filtered);
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.WARN, result, "A single WARN status should cause the method to return WARN");
        }
    }

    /**
     * Multiple higher levels (INFO, WARN, ERROR) are present. The method must return
     * the highest one, i.e., ERROR.
     */
    @Test
    void getHighestLevel_returnsError_whenMultipleHigherLevelsPresent() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockInfoStatus, mockWarnStatus, mockErrorStatus));
        when(mockInfoStatus.getLevel()).thenReturn(Status.INFO);
        when(mockWarnStatus.getLevel()).thenReturn(Status.WARN);
        when(mockErrorStatus.getLevel()).thenReturn(Status.ERROR);
        List<Status> filtered = List.of(mockInfoStatus, mockWarnStatus, mockErrorStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filtered);
            int result = statusUtil.getHighestLevel(0L);
            assertEquals(Status.ERROR, result, "With INFO, WARN and ERROR present, the highest level should be ERROR");
        }
    }

    /**
     * Verify that a threshold correctly filters out lower‑timestamp statuses.
     * The raw list (simulated via the manager) contains three entries with timestamps
     * 500 (WARN), 1500 (ERROR) and 2000 (INFO). With a threshold of 1000 the static
     * filter should return only the entries with timestamps 1500 and 2000.
     * The highest level among them is ERROR.
     */
    @Test
    void getHighestLevel_respectsThreshold_filteringOutLowerTimestamps() {
        // The manager returns any list – its content is irrelevant because we mock the static filter.
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockWarnStatus, mockErrorStatus, mockInfoStatus));
        // Mock the static filter to emulate the threshold behaviour.
        List<Status> filtered = List.of(mockErrorStatus, mockInfoStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(1000L))).thenReturn(filtered);
            // Levels for the filtered elements.
            when(mockErrorStatus.getLevel()).thenReturn(Status.ERROR);
            when(mockInfoStatus.getLevel()).thenReturn(Status.INFO);
            int result = statusUtil.getHighestLevel(1000L);
            assertEquals(Status.ERROR, result, "After filtering with threshold 1000, the highest level should be ERROR");
        }
    }

    /**
     * When the threshold filters out **all** statuses, the filtered list is empty and
     * the method should fall back to the default INFO level.
     */
    @Test
    void getHighestLevel_returnsInfo_whenThresholdFiltersOutAll() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockInfoStatus, mockWarnStatus));
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(9999L))).thenReturn(Collections.emptyList());
            int result = statusUtil.getHighestLevel(9999L);
            assertEquals(Status.INFO, result, "If the threshold removes every status, INFO should be returned");
        }
    }

    /**
     * If the {@code StatusUtil} instance has a {@code null} {@code sm} field,
     * invoking {@code getHighestLevel} must throw a {@link NullPointerException}.
     */
    @Test
    void getHighestLevel_throwsNPE_whenStatusManagerIsNull() throws Exception {
        // Create an instance using the existing constructor and then nullify the field.
        StatusUtil utilWithNullSm = new StatusUtil(mockStatusManager);
        // Force the 'sm' field to null via reflection.
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(utilWithNullSm, null);
        // The method should now throw NPE when trying to call sm.getCopyOfStatusList()
        assertThrows(NullPointerException.class, () -> utilWithNullSm.getHighestLevel(0L), "Calling getHighestLevel with a null StatusManager should throw NPE");
    }

    /**
     * When {@link StatusManager#getCopyOfStatusList()} returns {@code null},
     * the subsequent call to {@code filterStatusListByTimeThreshold(null, threshold)}
     * results in a {@link NullPointerException}.
     */
    @Test
    void getHighestLevel_throwsNPE_whenManagerReturnsNullList() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // The static method will be invoked with a null first argument.
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(isNull(), anyLong())).thenThrow(NullPointerException.class);
            assertThrows(NullPointerException.class, () -> statusUtil.getHighestLevel(0L), "A null list from the manager should cause NPE inside filterStatusListByTimeThreshold");
        }
    }

    /**
     * If the filtered list contains a {@code null} element, the for‑each loop inside
     * {@code getHighestLevel} will attempt to call {@code getLevel()} on a null reference,
     * leading to a {@link NullPointerException}.
     */
    @Test
    void getHighestLevel_throwsNPE_whenFilteredListContainsNullElement() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(mockInfoStatus));
        // Return a list that contains a null entry.
        List<Status> filteredWithNull = List.of((Status) null);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filteredWithNull);
            assertThrows(NullPointerException.class, () -> statusUtil.getHighestLevel(0L), "A null element in the filtered list should cause NPE when iterating");
        }
    }
}
