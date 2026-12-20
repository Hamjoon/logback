package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StatusUtil_timeOfLastReset_Test {

    @Mock
    StatusManager mockStatusManager;

    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance for each test using the mocked manager
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to avoid cross‑test interference
        reset(mockStatusManager);
    }

    private static Stream<Arguments> resetStatusProvider() {
        // ----- single reset scenario -----
        List<Status> singleReset = new ArrayList<>();
        singleReset.add(mockStatus("info before", 555_555_555L));
        singleReset.add(mockStatus(CoreConstants.RESET_MSG_PREFIX, 1_234_567_890L));
        singleReset.add(mockStatus("info after", 2_222_222_222L));
        // ----- multiple resets scenario -----
        List<Status> multipleResets = new ArrayList<>();
        multipleResets.add(mockStatus("info before", 555_555_555L));
        multipleResets.add(mockStatus(CoreConstants.RESET_MSG_PREFIX, 1_111_111_111L));
        multipleResets.add(mockStatus("some other", 2_222_222_222L));
        multipleResets.add(mockStatus(CoreConstants.RESET_MSG_PREFIX, 9_876_543_210L));
        multipleResets.add(mockStatus("final info", 3_333_333_333L));
        return Stream.of(arguments(singleReset, 1_234_567_890L, "Single reset status should return its timestamp (1234567890)"), arguments(multipleResets, 9_876_543_210L, "Multiple resets should return the timestamp of the most recent reset (9876543210)"));
    }

    /**
     * Helper that creates a mocked {@link Status} with the given message and timestamp.
     */
    private static Status mockStatus(String message, long timestamp) {
        Status status = mock(Status.class);
        when(status.getMessage()).thenReturn(message);
        when(status.getTimestamp()).thenReturn(timestamp);
        return status;
    }

    @Test
    void whenStatusListIsNull_returnsMinusOne() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result);
    }

    @Test
    void whenStatusListIsEmpty_returnsMinusOne() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result);
    }

    @Test
    void whenNoResetMessage_returnsMinusOne() {
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("first message", this));
        list.add(new InfoStatus("second message", this));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        long result = statusUtil.timeOfLastReset();
        assertEquals(-1L, result, "List without reset message should result in -1");
    }

    @Test
    void whenResetMessagePresent_returnsTimestampOfLastReset() {
        // given
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("some info", this));
        // create a reset status – its timestamp is captured at construction time
        InfoStatus resetStatus = new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this);
        long expectedResetTimestamp = resetStatus.getTimestamp();
        list.add(resetStatus);
        list.add(new InfoStatus("another info", this));
        // add a later status that is *not* a reset to ensure the method picks the
        // reset status (the loop walks backwards)
        list.add(new InfoStatus("final info", this));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long actual = statusUtil.timeOfLastReset();
        // then
        assertTrue(expectedResetTimestamp <= actual, "Returned timestamp should be at least the reset status timestamp");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("resetStatusProvider")
    void whenResetStatusesExist_returnsMostRecentTimestamp(List<Status> statusList, long expectedTimestamp, String description) {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        long actual = statusUtil.timeOfLastReset();
        assertEquals(expectedTimestamp, actual, () -> "Failed scenario: " + description);
    }
}
