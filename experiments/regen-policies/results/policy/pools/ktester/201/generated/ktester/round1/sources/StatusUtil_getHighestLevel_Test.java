package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_getHighestLevel_Test {

    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // create the object under test with the mocked StatusManager
        statusUtil = new StatusUtil(mockStatusManager);
    }

    /* --------------------------------------------------------------
     * Helper methods to build mock Status objects with a given level.
     * -------------------------------------------------------------- */
    private static Status mockStatusWithLevel(int level) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(level);
        return s;
    }

    /**
     * Data provider for {@link #getHighestLevel_variousThresholds}.
     */
    private static Stream<Arguments> provideThresholdScenarios() {
        return Stream.of(// threshold 0 → all entries kept → highest level = ERROR (2)
        Arguments.of(0L, Status.ERROR, "All three levels present, threshold 0 includes all entries."), // threshold 1000 → filter removes everything → default INFO (0)
        Arguments.of(1000L, Status.INFO, "All entries filtered out, should fall back to INFO."), // threshold -1 → negative means no filtering → highest = ERROR (2)
        Arguments.of(-1L, Status.ERROR, "Negative threshold, no filtering, highest level is ERROR."), // threshold 500 → INFO (0) and WARN (1) remain → highest = WARN (1)
        Arguments.of(500L, Status.WARN, "Only INFO and WARN survive the threshold filter."));
    }

    /* --------------------------------------------------------------
     * Helper method to create a concrete Status with the given level.
     * -------------------------------------------------------------- */
    private static Status statusWithLevel(int level) {
        // The message is irrelevant for the tests; we just need a mock that returns the level.
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(level);
        return s;
    }

    /**
     * When the status list is empty the method should return {@link Status#INFO}
     * because the initial value of {@code maxLevel} is {@code Status.INFO}.
     */
    @Test
    void getHighestLevel_returnsInfoWhenNoStatuses() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // the static filter method should simply return the list it receives
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            int result = statusUtil.getHighestLevel(0L);
            // then
            assertEquals(Status.INFO, result);
        }
    }

    /**
     * Verify that the method returns the highest level present in the list.
     */
    @Test
    void getHighestLevel_returnsHighestLevelAmongStatuses() {
        // given
        Status infoStatus = statusWithLevel(Status.INFO);
        Status warnStatus = statusWithLevel(Status.WARN);
        Status errorStatus = statusWithLevel(Status.ERROR);
        List<Status> rawList = Arrays.asList(infoStatus, warnStatus, errorStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
        // make the static filter method return the whole list (no filtering)
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            int result = statusUtil.getHighestLevel(0L);
            // then
            assertEquals(Status.ERROR, result);
        }
    }

    /**
     * Simulate a time‑threshold filter that removes the highest‑level status.
     * The method should then return the next highest level.
     */
    @Test
    void getHighestLevel_respectsTimeThresholdFiltering() {
        // given
        Status infoStatus = statusWithLevel(Status.INFO);
        Status warnStatus = statusWithLevel(Status.WARN);
        Status errorStatus = statusWithLevel(Status.ERROR);
        // raw list contains all three levels
        List<Status> rawList = Arrays.asList(infoStatus, warnStatus, errorStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
        // the filter method pretends that the ERROR status is newer than the threshold
        // and therefore filters it out, returning only INFO and WARN
        List<Status> filteredList = Arrays.asList(infoStatus, warnStatus);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(filteredList);
            // when
            int result = statusUtil.getHighestLevel(0L);
            // then
            assertEquals(Status.WARN, result);
        }
    }

    /* --------------------------------------------------------------
     * Parameterized test covering the first four JSON scenarios where the
     * underlying list contains INFO, WARN and ERROR entries.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: threshold={0}, expected={1} – {2}")
    @MethodSource("provideThresholdScenarios")
    void getHighestLevel_variousThresholds(long threshold, int expected, String description) {
        // GIVEN – three status objects with distinct levels
        Status info = statusWithLevel(Status.INFO);
        Status warn = statusWithLevel(Status.WARN);
        Status error = statusWithLevel(Status.ERROR);
        List<Status> rawList = Arrays.asList(info, warn, error);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
        // WHEN – static filter method is mocked to behave according to the threshold
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> {
                long th = invocation.getArgument(1);
                // Simulate the filtering logic described in the JSON cases
                if (th == 0L || th < 0L) {
                    // no filtering
                    return rawList;
                } else if (th == 1000L) {
                    // all entries filtered out
                    return Collections.emptyList();
                } else if (th == 500L) {
                    // keep INFO and WARN only
                    return Arrays.asList(info, warn);
                }
                // default fallback – return the raw list
                return rawList;
            });
            // ACT
            int result = statusUtil.getHighestLevel(threshold);
            // THEN
            assertEquals(expected, result, () -> "Failed for threshold=" + threshold + ". " + description);
        }
    }

    /* --------------------------------------------------------------
     * Scenario: the status list contains only WARN entries.
     * Expected result is WARN (1) regardless of threshold because the
     * filter is mocked to return the whole list.
     * -------------------------------------------------------------- */
    @Test
    void getHighestLevel_onlyWarnEntries() {
        // GIVEN – two WARN status objects
        Status warn1 = statusWithLevel(Status.WARN);
        Status warn2 = statusWithLevel(Status.WARN);
        List<Status> rawList = Arrays.asList(warn1, warn2);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // No filtering – return the list as‑is
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // WHEN
            int result = statusUtil.getHighestLevel(0L);
            // THEN
            assertEquals(Status.WARN, result, "When only WARN entries exist, the highest level should be WARN.");
        }
    }

    /* --------------------------------------------------------------
     * Scenario: the status list contains only INFO entries.
     * Expected result is INFO (0) because it is both the only level and
     * the initial value of maxLevel.
     * -------------------------------------------------------------- */
    @Test
    void getHighestLevel_onlyInfoEntries() {
        // GIVEN – three INFO status objects
        Status info1 = statusWithLevel(Status.INFO);
        Status info2 = statusWithLevel(Status.INFO);
        Status info3 = statusWithLevel(Status.INFO);
        List<Status> rawList = Arrays.asList(info1, info2, info3);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawList);
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            // No filtering – return the list as‑is
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // WHEN
            int result = statusUtil.getHighestLevel(0L);
            // THEN
            assertEquals(Status.INFO, result, "When only INFO entries exist, the method should return INFO.");
        }
    }
}
