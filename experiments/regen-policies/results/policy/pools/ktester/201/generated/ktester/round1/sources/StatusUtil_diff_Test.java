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
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
/**
 * Use lenient strictness for Mockito to avoid UnnecessaryStubbingException.
 * Some tests deliberately create stubs that are not exercised because the
 * method under test throws an exception (e.g., NPE) before the stubbed
 * getters are accessed.
 */
@MockitoSettings(strictness = Strictness.LENIENT)
class StatusUtil_diff_Test {

    // -------------------------------------------------------------------------
    private Status mockStatus(int level, long timestamp, String message) {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(level);
        when(status.getTimestamp()).thenReturn(timestamp);
        when(status.getMessage()).thenReturn(message);
        return status;
    }

    /**
     * Creates a mock {@link Status} that throws a given exception when a specific getter is invoked.
     *
     * @param level          level value (used if {@code getLevel()} is *not* the throwing method)
     * @param timestamp      timestamp value (used if {@code getTimestamp()} is *not* the throwing method)
     * @param message        message value (used if {@code getMessage()} is *not* the throwing method)
     * @param methodToThrow  name of the method that should throw (\"getLevel\", \"getTimestamp\" or \"getMessage\")
     * @param exception      the exception to be thrown
     * @return a Mockito mock configured accordingly
     */
    private Status mockStatusWithException(int level, long timestamp, String message, String methodToThrow, RuntimeException exception) {
        Status status = mock(Status.class);
        // Default behaviour
        when(status.getLevel()).thenReturn(level);
        when(status.getTimestamp()).thenReturn(timestamp);
        when(status.getMessage()).thenReturn(message);
        // Override the method that should throw
        switch(methodToThrow) {
            case "getLevel" ->
                when(status.getLevel()).thenThrow(exception);
            case "getTimestamp" ->
                when(status.getTimestamp()).thenThrow(exception);
            case "getMessage" ->
                when(status.getMessage()).thenThrow(exception);
            default ->
                throw new IllegalArgumentException("Unsupported method to throw: " + methodToThrow);
        }
        return status;
    }

    private static Stream<Arguments> provideNormalDiffCases() {
        return Stream.of(// All fields equal → empty string
        arguments(mockStaticStatus(2, 1000L, "All good"), mockStaticStatus(2, 1000L, "All good"), "", "All fields are identical; diff should return an empty string"), // Only level differs
        arguments(mockStaticStatus(1, 2000L, "Same"), mockStaticStatus(3, 2000L, "Same"), " left.level 1 != right.level 3", "Only the level differs"), // Only timestamp differs
        arguments(mockStaticStatus(4, 1500L, "Same"), mockStaticStatus(4, 2500L, "Same"), " left.timestamp 1500 != right.timestamp 2500", "Only the timestamp differs"), // Only message differs
        arguments(mockStaticStatus(2, 3000L, "Message A"), mockStaticStatus(2, 3000L, "Message B"), " left.message Message A != right.message Message B", "Only the message differs"), // All three fields differ
        arguments(mockStaticStatus(0, 1234L, "Left"), mockStaticStatus(5, 5678L, "Right"), " left.level 0 != right.level 5 left.timestamp 1234 != right.timestamp 5678 left.message Left != right.message Right", "All three fields differ"), // Both messages null
        arguments(mockStaticStatus(3, 4000L, null), mockStaticStatus(3, 4000L, null), "", "Both messages are null and other fields are equal"), // Left null, right non‑null message
        arguments(mockStaticStatus(3, 4000L, null), mockStaticStatus(3, 4000L, "Not null"), " left.message null != right.message Not null", "Left message null, right non‑null"), // Left non‑null, right null message
        arguments(mockStaticStatus(2, 1000L, "Hello"), mockStaticStatus(2, 1000L, null), " left.message Hello != right.message null", "Left message non‑null, right null"), // Level & timestamp differ, message same
        arguments(mockStaticStatus(1, 100L, "Same"), mockStaticStatus(2, 200L, "Same"), " left.level 1 != right.level 2 left.timestamp 100 != right.timestamp 200", "Level and timestamp differ, message identical"), // Level & message differ, timestamp same
        arguments(mockStaticStatus(1, 1000L, "A"), mockStaticStatus(2, 1000L, "B"), " left.level 1 != right.level 2 left.message A != right.message B", "Level and message differ, timestamp equal"), // Timestamp & message differ, level same
        arguments(mockStaticStatus(3, 500L, "X"), mockStaticStatus(3, 600L, "Y"), " left.timestamp 500 != right.timestamp 600 left.message X != right.message Y", "Timestamp and message differ, level equal"), // Empty string vs null message
        arguments(mockStaticStatus(4, 1234L, ""), mockStaticStatus(4, 1234L, null), " left.message  != right.message null", "Empty string vs null message"), // Both messages empty strings
        arguments(mockStaticStatus(5, 7777L, ""), mockStaticStatus(5, 7777L, ""), "", "Both messages empty strings"), // Extreme numeric values, identical messages
        arguments(mockStaticStatus(Integer.MAX_VALUE, Long.MAX_VALUE, "max"), mockStaticStatus(Integer.MAX_VALUE, Long.MAX_VALUE, "max"), "", "Extreme integer/long values with identical messages"), // Negative level values differ
        arguments(mockStaticStatus(-1, 5000L, "neg"), mockStaticStatus(-2, 5000L, "neg"), " left.level -1 != right.level -2", "Negative level values differ"));
    }

    // Helper to create static mocks inside the static provider method
    private static Status mockStaticStatus(int level, long timestamp, String message) {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(level);
        when(status.getTimestamp()).thenReturn(timestamp);
        when(status.getMessage()).thenReturn(message);
        return status;
    }

    @Test
    void diffWhenAllFieldsEqualShouldReturnEmptyString() {
        // given
        Status left = mockStatus(1, 123456789L, "same message");
        Status right = mockStatus(1, 123456789L, "same message");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertEquals("", diff);
    }

    @Test
    void diffWhenLevelDiffersShouldReportLevelDifference() {
        // given
        Status left = mockStatus(1, 1000L, "msg");
        Status right = mockStatus(2, 1000L, "msg");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertTrue(diff.contains(" left.level 1 != right.level 2"));
        // No other differences should be present
        assertFalse(diff.contains("timestamp"));
        assertFalse(diff.contains("message"));
    }

    @Test
    void diffWhenTimestampDiffersShouldReportTimestampDifference() {
        // given
        Status left = mockStatus(1, 1000L, "msg");
        Status right = mockStatus(1, 2000L, "msg");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertTrue(diff.contains(" left.timestamp 1000 != right.timestamp 2000"));
        assertFalse(diff.contains("level"));
        assertFalse(diff.contains("message"));
    }

    @Test
    void diffWhenMessageDiffersShouldReportMessageDifference() {
        // given
        Status left = mockStatus(1, 1000L, "left");
        Status right = mockStatus(1, 1000L, "right");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertTrue(diff.contains(" left.message left != right.message right"));
        assertFalse(diff.contains("level"));
        assertFalse(diff.contains("timestamp"));
    }

    @Test
    void diffWhenMultipleFieldsDifferShouldConcatenateAllDifferences() {
        // given
        Status left = mockStatus(1, 1000L, "left");
        Status right = mockStatus(2, 2000L, "right");
        // when
        String diff = StatusUtil.diff(left, right);
        // then
        assertAll(() -> assertTrue(diff.contains(" left.level 1 != right.level 2")), () -> assertTrue(diff.contains(" left.timestamp 1000 != right.timestamp 2000")), () -> assertTrue(diff.contains(" left.message left != right.message right")));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNormalDiffCases")
    void diffNormalScenarios(Status left, Status right, String expectedDiff, String description) {
        // When
        String actual = StatusUtil.diff(left, right);
        // Then
        assertEquals(expectedDiff, actual, description);
    }

    @Test
    void diffWhenLeftIsNullShouldThrowNPE() {
        Status right = mockStatus(1, 1000L, "Any");
        assertThrows(NullPointerException.class, () -> StatusUtil.diff(null, right), "Left argument is null – should throw NullPointerException");
    }

    @Test
    void diffWhenRightIsNullShouldThrowNPE() {
        Status left = mockStatus(1, 1000L, "Any");
        assertThrows(NullPointerException.class, () -> StatusUtil.diff(left, null), "Right argument is null – should throw NullPointerException");
    }

    @Test
    void diffPropagatesExceptionFromLeftGetLevel() {
        RuntimeException ex = new IllegalArgumentException("level not available");
        Status left = mockStatusWithException(0, 0L, "OK", "getLevel", ex);
        Status right = mockStatus(1, 1000L, "OK");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StatusUtil.diff(left, right), "Exception from left.getLevel() should be propagated");
        assertEquals("level not available", thrown.getMessage());
    }

    @Test
    void diffPropagatesExceptionFromRightGetTimestamp() {
        RuntimeException ex = new IllegalStateException("timestamp unavailable");
        Status left = mockStatus(2, 2000L, "Left");
        Status right = mockStatusWithException(1, 0L, "OK", "getTimestamp", ex);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> StatusUtil.diff(left, right), "Exception from right.getTimestamp() should be propagated");
        assertEquals("timestamp unavailable", thrown.getMessage());
    }

    @Test
    void diffPropagatesExceptionFromLeftGetMessage() {
        RuntimeException ex = new RuntimeException("message retrieval failed");
        Status left = mockStatusWithException(3, 3000L, null, "getMessage", ex);
        Status right = mockStatus(3, 3000L, "Right");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> StatusUtil.diff(left, right), "Exception from left.getMessage() should be propagated");
        assertEquals("message retrieval failed", thrown.getMessage());
    }

    @Test
    void diffPropagatesExceptionFromRightGetMessage() {
        RuntimeException ex = new RuntimeException("right message error");
        Status left = mockStatus(4, 4000L, "Left");
        Status right = mockStatusWithException(4, 4000L, "Right", "getMessage", ex);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> StatusUtil.diff(left, right), "Exception from right.getMessage() should be propagated");
        assertEquals("right message error", thrown.getMessage());
    }
}
