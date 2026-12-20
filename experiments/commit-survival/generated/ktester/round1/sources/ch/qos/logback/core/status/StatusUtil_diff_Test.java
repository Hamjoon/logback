package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_diff_Test {

    // -----------------------------------------------------------------------
    @Mock
    Status left;

    @Mock
    Status right;

    // -----------------------------------------------------------------------
    @Mock
    Status leftMock;

    @Mock
    Status rightMock;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mocks to a clean state before each test.
        reset(leftMock, rightMock);
    }

    /**
     * Maps the textual representation of a {@link Status} level to an {@link Integer}
     * that can be returned by the mocked {@code getLevel()} method.
     *
     * The actual {@code Status} class uses int constants (e.g. {@code INFO = 0}),
     * but for the purpose of these tests any distinct object is sufficient because
     * {@code diff} only checks reference inequality (using {@code !=}).
     */
    private static Integer mapLevel(String level) {
        if (level == null) {
            // sentinel for “null” level
            return -1;
        }
        return switch(level) {
            case "TRACE" ->
                0;
            case "DEBUG" ->
                1;
            case "INFO" ->
                2;
            case "WARN" ->
                3;
            case "ERROR" ->
                4;
            default ->
                -1;
        };
    }

    /**
     * Configures a {@link Status} mock according to the supplied parameters.
     *
     * @param mock      the mock to configure
     * @param levelStr  textual level (or {@code null})
     * @param ts        timestamp value
     * @param msg       message (or {@code null})
     */
    private static void configureMock(Status mock, String levelStr, long ts, String msg) {
        when(mock.getLevel()).thenReturn(mapLevel(levelStr));
        when(mock.getTimestamp()).thenReturn(ts);
        when(mock.getMessage()).thenReturn(msg);
    }

    /**
     * Supplies the arguments for {@link #diffShouldProduceExpectedString}.
     *
     * Each {@code Arguments} entry corresponds to one JSON test case.
     */
    private static Stream<Arguments> diffTestCases() {
        return Stream.of(// identical objects – empty diff
        Arguments.of("INFO", 1000L, "All good", "INFO", 1000L, "All good", "", "Both Status objects are identical; no differences should be reported."), // level differs
        Arguments.of("ERROR", 2000L, "Same", "INFO", 2000L, "Same", " left.level 4 != right.level 2", "Levels differ while timestamp and message are equal."), // timestamp differs
        Arguments.of("DEBUG", 3000L, "Same", "DEBUG", 4000L, "Same", " left.timestamp 3000 != right.timestamp 4000", "Timestamps differ while level and message are equal."), // message differs (both non‑null)
        Arguments.of("WARN", 5000L, "Left msg", "WARN", 5000L, "Right msg", " left.message Left msg != right.message Right msg", "Messages differ while level and timestamp are equal."), // level & timestamp differ
        Arguments.of("ERROR", 6000L, "Same", "INFO", 7000L, "Same", " left.level 4 != right.level 2 left.timestamp 6000 != right.timestamp 7000", "Both level and timestamp differ; message equal."), // level & message differ
        Arguments.of("INFO", 8000L, "Left only", "DEBUG", 8000L, "Right only", " left.level 2 != right.level 1 left.message Left only != right.message Right only", "Level and message differ while timestamp is equal."), // timestamp & message differ
        Arguments.of("TRACE", 9000L, "Left ts", "TRACE", 10000L, "Right ts", " left.timestamp 9000 != right.timestamp 10000 left.message Left ts != right.message Right ts", "Timestamp and message differ; level equal."), // all three fields differ
        Arguments.of("ERROR", 11000L, "Left all", "INFO", 12000L, "Right all", " left.level 4 != right.level 2 left.timestamp 11000 != right.timestamp 12000 left.message Left all != right.message Right all", "All three fields differ."), // left message null, right non‑null
        Arguments.of("INFO", 13000L, null, "INFO", 13000L, "Not null", " left.message null != right.message Not null", "Left message is null while right message is non‑null."), // both messages null
        Arguments.of("INFO", 14000L, null, "INFO", 14000L, null, "", "Both messages are null and other fields match."), // empty string vs null message
        Arguments.of("INFO", 15000L, "", "INFO", 15000L, null, " left.message  != right.message null", "Left message empty string, right message null."), // both messages empty strings
        Arguments.of("DEBUG", 16000L, "", "DEBUG", 16000L, "", "", "Both messages empty strings; no differences."), // extreme timestamps
        Arguments.of("WARN", Long.MAX_VALUE, "Edge", "WARN", Long.MIN_VALUE, "Edge", " left.timestamp 9223372036854775807 != right.timestamp -9223372036854775808", "Timestamps at Long.MAX_VALUE and Long.MIN_VALUE."), // null level on left side
        Arguments.of(null, 17000L, "Null level", "INFO", 17000L, "Null level", " left.level -1 != right.level 2", "Left status has a null level while right has INFO."));
    }

    @Test
    void diffShouldReportDifferentLevels() {
        // given
        when(left.getLevel()).thenReturn(Status.ERROR);
        when(right.getLevel()).thenReturn(Status.INFO);
        when(left.getTimestamp()).thenReturn(1000L);
        when(right.getTimestamp()).thenReturn(1000L);
        when(left.getMessage()).thenReturn("msg");
        when(right.getMessage()).thenReturn("msg");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertTrue(diff.contains("left.level " + Status.ERROR + " != right.level " + Status.INFO), "Diff should contain level mismatch description");
    }

    @Test
    void diffShouldReportDifferentTimestamps() {
        // given
        when(left.getLevel()).thenReturn(Status.INFO);
        when(right.getLevel()).thenReturn(Status.INFO);
        when(left.getTimestamp()).thenReturn(1000L);
        when(right.getTimestamp()).thenReturn(2000L);
        when(left.getMessage()).thenReturn("msg");
        when(right.getMessage()).thenReturn("msg");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertTrue(diff.contains("left.timestamp 1000 != right.timestamp 2000"), "Diff should contain timestamp mismatch description");
    }

    @Test
    void diffShouldReportDifferentMessages() {
        // given
        when(left.getLevel()).thenReturn(Status.INFO);
        when(right.getLevel()).thenReturn(Status.INFO);
        when(left.getTimestamp()).thenReturn(1000L);
        when(right.getTimestamp()).thenReturn(1000L);
        when(left.getMessage()).thenReturn("left message");
        when(right.getMessage()).thenReturn("right message");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertTrue(diff.contains("left.message left message != right.message right message"), "Diff should contain message mismatch description");
    }

    @Test
    void diffShouldReturnEmptyStringWhenAllFieldsMatch() {
        // given
        when(left.getLevel()).thenReturn(Status.INFO);
        when(right.getLevel()).thenReturn(Status.INFO);
        when(left.getTimestamp()).thenReturn(12345L);
        when(right.getTimestamp()).thenReturn(12345L);
        when(left.getMessage()).thenReturn("same message");
        when(right.getMessage()).thenReturn("same message");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertEquals("", diff, "When all fields are equal diff should be empty");
    }

    /**
     * Parameterised test covering normal and edge diff scenarios where both
     * arguments are non‑null.
     *
     * The arguments are derived from the JSON test cases.
     *
     * @param leftLevel   level of the left status (e.g. "INFO")
     * @param leftTs      timestamp of the left status
     * @param leftMsg     message of the left status (null literal means actual null)
     * @param rightLevel  level of the right status
     * @param rightTs     timestamp of the right status
     * @param rightMsg    message of the right status (null literal means actual null)
     * @param expected    the exact string that {@code StatusUtil.diff} should return
     * @param description textual description of the test case (used as display name)
     */
    @ParameterizedTest(name = "{index}: {7}")
    @MethodSource("diffTestCases")
    void diffShouldProduceExpectedString(String leftLevel, long leftTs, String leftMsg, String rightLevel, long rightTs, String rightMsg, String expected, String description) {
        // given
        configureMock(leftMock, leftLevel, leftTs, leftMsg);
        configureMock(rightMock, rightLevel, rightTs, rightMsg);
        // when
        String actual = StatusUtil.diff(leftMock, rightMock);
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void diffShouldReturnEmptyWhenSameInstanceIsPassed() {
        // given – a single mock representing both parameters
        Status same = mock(Status.class);
        // INFO
        when(same.getLevel()).thenReturn(2);
        when(same.getTimestamp()).thenReturn(12345L);
        when(same.getMessage()).thenReturn("same");
        // when
        String diff = StatusUtil.diff(same, same);
        // then
        assertEquals("", diff, "When the same Status instance is supplied for both arguments, diff should be empty.");
    }

    @Test
    void diffShouldThrowNPEWhenLeftIsNull() {
        // given
        Status right = mock(Status.class);
        when(right.getLevel()).thenReturn(2);
        when(right.getTimestamp()).thenReturn(1L);
        when(right.getMessage()).thenReturn("msg");
        // when / then
        assertThrows(NullPointerException.class, () -> StatusUtil.diff(null, right), "Passing a null left argument should throw NullPointerException.");
    }

    @Test
    void diffShouldThrowNPEWhenRightIsNull() {
        // given
        Status left = mock(Status.class);
        when(left.getLevel()).thenReturn(2);
        when(left.getTimestamp()).thenReturn(1L);
        when(left.getMessage()).thenReturn("msg");
        // when / then
        assertThrows(NullPointerException.class, () -> StatusUtil.diff(left, null), "Passing a null right argument should throw NullPointerException.");
    }

    @Test
    void diffShouldThrowNPEWhenBothAreNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> StatusUtil.diff(null, null), "Passing null for both arguments should throw NullPointerException.");
    }
}
