package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_levelCount_Test {

    /**
     * Mocked dependency
     */
    private StatusManager mockStatusManager;

    /**
     * Class under test
     */
    private StatusUtil statusUtil;

    /**
     * Mocked static methods of {@link StatusUtil}
     */
    private MockedStatic<StatusUtil> statusUtilStaticMock;

    /**
     * Common test data
     */
    private final long threshold = 12345L;

    private List<Status> rawStatusList;

    private List<Status> filteredStatusList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock StatusManager and inject it into the SUT.
        mockStatusManager = mock(StatusManager.class);
        statusUtil = new StatusUtil(mockStatusManager);
        // Initialise the lists used by the manager and the static filter.
        rawStatusList = new ArrayList<>();
        filteredStatusList = new ArrayList<>();
        // The manager returns the raw list (its content is irrelevant for the tests).
        // Mark the stubbing as lenient because some tests (e.g. the null‑manager test)
        // do not use this stub.
        lenient().when(mockStatusManager.getCopyOfStatusList()).thenReturn(rawStatusList);
        // Mock the static filter method – it will return whatever we have put into
        // {@code filteredStatusList} for the supplied {@code threshold}.
        statusUtilStaticMock = Mockito.mockStatic(StatusUtil.class);
        statusUtilStaticMock.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> {
            // In these tests the threshold does not affect the returned list;
            // the list is prepared beforehand according to the test case.
            return filteredStatusList;
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests
        if (statusUtilStaticMock != null) {
            statusUtilStaticMock.close();
        }
    }

    /**
     * Provides arguments for the generic {@code levelCount} group.
     *
     * Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the level to query</li>
     *   <li>the threshold value (used only to make the test description clearer)</li>
     *   <li>the expected count</li>
     *   <li>a list of levels that the mocked, filtered {@link Status} objects should have</li>
     * </ul>
     */
    private static Stream<Arguments> provideLevelCountCases() {
        return Stream.of(// Two recent Status objects have level 2, one older filtered out → expect 2
        Arguments.of(2, 1000L, 2, List.of(2, 2, 3)), // No status with level 0 → expect 0
        Arguments.of(0, 5000L, 0, List.of(1, 2, 3)), // Threshold 0 includes everything, two with level 1 → expect 2
        Arguments.of(1, 0L, 2, List.of(1, 1, 2, 3)), // Large threshold filters everything away → expect 0
        Arguments.of(3, 9999L, 0, List.of()), // Negative level never occurs → expect 0
        Arguments.of(-1, 0L, 0, List.of(0, 1, 2, 3)));
    }

    /**
     * Provides arguments for the {@code thresholdBoundary} subgroup.
     */
    private static Stream<Arguments> provideThresholdBoundaryCases() {
        return Stream.of(// Threshold 150 excludes one of the two timestamps → only one status with level 2 remains
        Arguments.of(2, 150L, 1, List.of(2)), // Negative threshold includes all, exactly one status with level 3 → 1
        Arguments.of(3, -1L, 1, List.of(1, 3, 2)));
    }

    @Test
    void levelCountReturnsZeroWhenNoStatusMatchesLevel() {
        // Arrange: one status with a different level
        Status status = mock(Status.class);
        // level we will NOT query for
        when(status.getLevel()).thenReturn(5);
        filteredStatusList.add(status);
        // Act
        // query for level 2
        int count = statusUtil.levelCount(2, threshold);
        // Assert
        assertEquals(0, count, "Expected zero matches when no status has the queried level");
    }

    @Test
    void levelCountReturnsCorrectCountForMatchingLevels() {
        // Arrange: three statuses, two of them have level 2
        Status status1 = mock(Status.class);
        when(status1.getLevel()).thenReturn(2);
        Status status2 = mock(Status.class);
        when(status2.getLevel()).thenReturn(2);
        Status status3 = mock(Status.class);
        when(status3.getLevel()).thenReturn(3);
        filteredStatusList.add(status1);
        filteredStatusList.add(status2);
        filteredStatusList.add(status3);
        // Act
        // query for level 2
        int count = statusUtil.levelCount(2, threshold);
        // Assert
        assertEquals(2, count, "Expected two statuses with level 2");
    }

    @Test
    void levelCountWorksWithEmptyFilteredList() {
        // Arrange: filtered list stays empty (raw list may contain elements,
        // but the static filter method returns an empty list)
        // No need to add anything to {@code filteredStatusList}
        // Act
        int count = statusUtil.levelCount(1, threshold);
        // Assert
        assertEquals(0, count, "Empty filtered list should yield count 0");
    }

    @ParameterizedTest(name = "[{index}] level={0}, threshold={1} → expected={2}")
    @MethodSource("provideLevelCountCases")
    void levelCount_genericCases(int level, long threshold, int expected, List<Integer> filteredLevels) {
        // Build the filtered list according to the test data.
        filteredStatusList.clear();
        for (Integer lvl : filteredLevels) {
            Status s = mock(Status.class);
            when(s.getLevel()).thenReturn(lvl);
            filteredStatusList.add(s);
        }
        // Act
        int actual = statusUtil.levelCount(level, threshold);
        // Assert
        assertEquals(expected, actual, () -> String.format("levelCount(%d, %d) should return %d", level, threshold, expected));
    }

    @ParameterizedTest(name = "[{index}] level={0}, threshold={1} → expected={2}")
    @MethodSource("provideThresholdBoundaryCases")
    void levelCount_thresholdBoundaryCases(int level, long threshold, int expected, List<Integer> filteredLevels) {
        // Prepare the filtered list – the actual timestamps are irrelevant because the
        // static filter is mocked; we only need the correct levels.
        filteredStatusList.clear();
        for (Integer lvl : filteredLevels) {
            Status s = mock(Status.class);
            when(s.getLevel()).thenReturn(lvl);
            filteredStatusList.add(s);
        }
        int actual = statusUtil.levelCount(level, threshold);
        assertEquals(expected, actual, () -> String.format("Boundary test: levelCount(%d, %d) should be %d", level, threshold, expected));
    }

    @Test
    void levelCount_nullStatusManager_throwsNPE() {
        // Create a StatusUtil instance with a null manager.
        // Cast null to StatusManager to disambiguate the constructor overload.
        StatusUtil suWithNull = new StatusUtil((StatusManager) null);
        // The static filter mock is still active; it will return an empty list.
        // The NPE is expected before the static method is consulted.
        assertThrows(NullPointerException.class, () -> suWithNull.levelCount(1, 0L), "Calling levelCount with a null StatusManager should throw NullPointerException");
    }
}
