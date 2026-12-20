package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsMatch_Test {

    @Mock
    StatusManager // mocked dependency injected into StatusUtil
    statusManagerMock;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh StatusUtil that uses the mocked StatusManager.
        // The real StatusUtil class provides a constructor that accepts a StatusManager.
        statusUtil = new StatusUtil(statusManagerMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test contamination.
        clearInvocations(statusManagerMock);
    }

    private static Status mockStatus(int level, String message) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(level);
        // message may be unused in some tests → lenient stub
        lenient().when(s.getMessage()).thenReturn(message);
        return s;
    }

    static Stream<Arguments> emptyStatusListProvider() {
        return Stream.of(Arguments.of(0L, 1, ".*error.*"));
    }

    static Stream<Arguments> statusOlderThanThresholdProvider() {
        return Stream.of(Arguments.of(1000L, 2, "Critical.*"));
    }

    static Stream<Arguments> levelMismatchProvider() {
        return Stream.of(Arguments.of(0L, 3, "Started.*"));
    }

    static Stream<Arguments> messageMatchesRegexProvider() {
        return Stream.of(Arguments.of(0L, 1, "Init.*"));
    }

    static Stream<Arguments> regexLaterPartProvider() {
        return Stream.of(Arguments.of(0L, 1, "error"));
    }

    static Stream<Arguments> emptyRegexProvider() {
        return Stream.of(Arguments.of(0L, 0, ""));
    }

    static Stream<Arguments> negativeThresholdProvider() {
        return Stream.of(Arguments.of(-1L, 1, "Start.*"));
    }

    /**
     * Verify that a status whose level matches the requested level and whose
     * message matches the supplied regular expression causes the method to
     * return {@code true}.
     */
    @Test
    void containsMatch_returnsTrueWhenLevelAndRegexMatch() {
        // given
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(Status.ERROR);
        when(status.getMessage()).thenReturn("XML parsing failed at line 10");
        List<Status> rawList = Collections.singletonList(status);
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(rawList);
        // when
        boolean result = statusUtil.containsMatch(0L, Status.ERROR, "XML parsing.*");
        // then
        assertTrue(result, "Expected true when a matching status is present");
        verify(statusManagerMock).getCopyOfStatusList();
    }

    /**
     * Verify that a status with a different level does not satisfy the predicate.
     */
    @Test
    void containsMatch_returnsFalseWhenLevelDoesNotMatch() {
        // given
        Status status = mock(Status.class);
        // different level
        when(status.getLevel()).thenReturn(Status.WARN);
        // message stub is not needed for this scenario → lenient
        lenient().when(status.getMessage()).thenReturn("XML parsing failed");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // The real filter would drop the status for a threshold of 0, making the
        // stubs appear unused. We therefore mock the static filter to return the
        // list unchanged.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(0L))).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            boolean result = statusUtil.containsMatch(0L, Status.ERROR, "XML parsing.*");
            // then
            assertFalse(result, "Expected false when the level does not match");
        }
    }

    /**
     * Verify that a status with a matching level but a non‑matching message
     * results in {@code false}.
     */
    @Test
    void containsMatch_returnsFalseWhenRegexDoesNotMatch() {
        // given
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(Status.ERROR);
        when(status.getMessage()).thenReturn("some unrelated message");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Ensure the filter does not remove the status.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(0L))).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            boolean result = statusUtil.containsMatch(0L, Status.ERROR, "XML parsing.*");
            // then
            assertFalse(result, "Expected false when the message does not match the regex");
        }
    }

    /**
     * Verify that the {@code threshold} argument is honoured.  The static helper
     * {@code filterStatusListByTimeThreshold} is mocked to return an empty list,
     * simulating a situation where all statuses are filtered out because they are
     * older than the supplied threshold.
     */
    @Test
    void containsMatch_respectsTimeThreshold() {
        // given
        // a status that would normally match
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(Status.ERROR);
        when(status.getMessage()).thenReturn("XML parsing failed");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Mock the static filtering method to return an empty list regardless of input
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenReturn(Collections.emptyList());
            // when
            boolean result = statusUtil.containsMatch(12345L, Status.ERROR, "XML parsing.*");
            // then
            assertFalse(result, "Expected false because the filtered list is empty");
            mockedStatic.verify(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(12345L)));
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("emptyStatusListProvider")
    void testContainsMatch_EmptyStatusList_ReturnsFalse(long threshold, int level, String regex) {
        // given: StatusManager returns an empty list
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        // then
        assertFalse(result, "Expected false when the status list is empty");
        verify(statusManagerMock).getCopyOfStatusList();
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("statusOlderThanThresholdProvider")
    void testContainsMatch_StatusOlderThanThreshold_Ignored(long threshold, int level, String regex) {
        // given: a status that would match if not filtered
        // No need to stub its methods because the static filter will discard it.
        Status status = mock(Status.class);
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Mock static filtering to return an empty list, simulating all statuses being older.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenReturn(Collections.emptyList());
            // when
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            // then
            assertFalse(result, "Expected false because all statuses are filtered out by the threshold");
            mockedStatic.verify(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold)));
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("levelMismatchProvider")
    void testContainsMatch_LevelMismatch_ReturnsFalse(long threshold, int level, String regex) {
        // given: a status with matching message but different level
        Status status = mockStatus(level + 1, "Started processing");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Ensure the filter does not discard the status.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            // then
            assertFalse(result, "Expected false when the status level does not match the requested level");
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("messageMatchesRegexProvider")
    void testContainsMatch_MessageMatchesRegex_ReturnsTrue(long threshold, int level, String regex) {
        // given: a status whose message starts with the regex pattern
        Status status = mockStatus(level, "Init system components");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Ensure the filter does not discard the status.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            // then
            assertTrue(result, "Expected true when a status message matches the regex at the start");
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("regexLaterPartProvider")
    void testContainsMatch_RegexMatchesLaterPart_ReturnsFalse(long threshold, int level, String regex) {
        // given: a status whose message contains the pattern but not at the start
        Status status = mockStatus(level, "Something went wrong error");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Ensure the filter does not discard the status.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            // then
            assertFalse(result, "Expected false because Pattern.lookingAt() requires a match at index 0");
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("emptyRegexProvider")
    void testContainsMatch_EmptyRegex_MatchesAnyMessage_ReturnsTrue(long threshold, int level, String regex) {
        // given: any non‑null message; empty regex matches at the start of any string
        Status status = mockStatus(level, "Any message here");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Ensure the filter does not discard the status.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
            // when
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            // then
            assertTrue(result, "Empty regex should match the start of any message, returning true");
        }
    }

    // --------------------------------------------------------------------- //
    @Test
    void testContainsMatch_NullRegex_ThrowsNullPointerException() {
        // given: a status list (its content will never be consulted because the NPE occurs earlier)
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(mock(Status.class)));
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(0L, 1, null), "Pattern.compile(null) should throw NullPointerException");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testContainsMatch_StatusMessageNull_ThrowsNullPointerException() {
        // given: status returns null from getMessage()
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        when(status.getMessage()).thenReturn(null);
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // Ensure the filter does not discard the status.
        try (MockedStatic<StatusUtil> mockedStatic = mockStatic(StatusUtil.class)) {
            mockedStatic.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), anyLong())).thenAnswer(invocation -> invocation.getArgument(0));
            // when / then
            assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(0L, 2, ".*"), "Matcher.matcher(null) should throw NullPointerException");
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] threshold={0}, level={1}, regex={2}")
    @MethodSource("negativeThresholdProvider")
    void testContainsMatch_NegativeThreshold_IncludesAllStatuses(long threshold, int level, String regex) {
        // given: a matching status; we let the real filter method run (it will return the list unchanged)
        Status status = mockStatus(level, "Start of processing");
        when(statusManagerMock.getCopyOfStatusList()).thenReturn(Collections.singletonList(status));
        // when
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        // then
        assertTrue(result, "Negative threshold should not filter out any status, resulting in true");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testContainsMatch_NullStatusManager_ThrowsNullPointerException() throws Exception {
        // Construct a StatusUtil with a mock StatusManager, then null out the internal field.
        StatusUtil utilWithNullSM = new StatusUtil(statusManagerMock);
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(utilWithNullSM, null);
        // No need to mock anything else – the NPE occurs before any interaction.
        assertThrows(NullPointerException.class, () -> utilWithNullSM.containsMatch(0L, 1, ".*"), "Calling containsMatch with a null StatusManager should throw NullPointerException");
    }
}
