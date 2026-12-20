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

@ExtendWith(MockitoExtension.class)
class StatusUtil_diff_Test {

    /**
     * Supplies all test cases defined in the JSON matrix.
     *
     * @return a {@link Stream} of {@link Arguments}
     */
    static Stream<Arguments> diffCases() {
        return Stream.of(// 1. All fields identical – empty diff
        arguments(mockStatus(0, 1000L, "OK"), mockStatus(0, 1000L, "OK"), "", false, "All fields are identical; diff should return an empty string."), // 2. Only level differs
        arguments(mockStatus(1, 1000L, "OK"), mockStatus(2, 1000L, "OK"), " left.level 1 != right.level 2", false, "Only the level differs; diff should contain the level comparison fragment."), // 3. Only timestamp differs
        arguments(mockStatus(1, 1000L, "OK"), mockStatus(1, 2000L, "OK"), " left.timestamp 1000 != right.timestamp 2000", false, "Only the timestamp differs; diff should contain the timestamp comparison fragment."), // 4. Only message differs
        arguments(mockStatus(1, 1000L, "Hello"), mockStatus(1, 1000L, "World"), " left.message Hello != right.message World", false, "Only the message differs; diff should contain the message comparison fragment."), // 5. All three fields differ, left message is null
        arguments(mockStatus(1, 1000L, null), mockStatus(2, 2000L, "Error"), " left.level 1 != right.level 2" + " left.timestamp 1000 != right.timestamp 2000" + " left.message null != right.message Error", false, "All three fields differ, with left message being null; diff should concatenate all three fragments in order."), // 6. Both messages null, everything else matches – empty diff
        arguments(mockStatus(3, 1500L, null), mockStatus(3, 1500L, null), "", false, "Both messages are null and all other fields match; diff should still return an empty string."), // 7. Left message null, right non‑null
        arguments(mockStatus(3, 1500L, null), mockStatus(3, 1500L, "NotNull"), " left.message null != right.message NotNull", false, "Left message is null while right message is non‑null; diff should report the message difference."), // 8. Left argument null – expect NPE
        arguments(null, mockStatus(1, 1000L, "OK"), "NullPointerException", true, "Left argument is null while right is a valid Status; diff should throw NullPointerException."), // 9. Right argument null – expect NPE
        arguments(mockStatus(1, 1000L, "OK"), null, "NullPointerException", true, "Right argument is null while left is a valid Status; diff should throw NullPointerException."), // 10. Both arguments null – expect NPE
        arguments(null, null, "NullPointerException", true, "Both arguments are null; diff should throw NullPointerException on the first dereference."));
    }

    /**
     * Helper that creates a Mockito mock of {@link Status} with the supplied properties.
     *
     * @param level     the level to be returned by {@link Status#getLevel()}
     * @param timestamp the timestamp to be returned by {@link Status#getTimestamp()}
     * @param message   the message to be returned by {@link Status#getMessage()} (may be {@code null})
     * @return a configured {@link Status} mock
     */
    private static Status mockStatus(int level, long timestamp, String message) {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(level);
        when(status.getTimestamp()).thenReturn(timestamp);
        when(status.getMessage()).thenReturn(message);
        return status;
    }

    @Test
    void diffShouldReportDifferentLevel() {
        // given
        Status left = mock(Status.class);
        Status right = mock(Status.class);
        when(left.getLevel()).thenReturn(1);
        when(right.getLevel()).thenReturn(2);
        // make the other fields equal so they do not appear in the diff
        when(left.getTimestamp()).thenReturn(1000L);
        when(right.getTimestamp()).thenReturn(1000L);
        when(left.getMessage()).thenReturn("same message");
        when(right.getMessage()).thenReturn("same message");
        // when
        String result = StatusUtil.diff(left, right);
        // then
        assertEquals(" left.level 1 != right.level 2", result);
    }

    @Test
    void diffShouldReportDifferentTimestamp() {
        // given
        Status left = mock(Status.class);
        Status right = mock(Status.class);
        // same level
        when(left.getLevel()).thenReturn(0);
        when(right.getLevel()).thenReturn(0);
        when(left.getTimestamp()).thenReturn(1234L);
        when(right.getTimestamp()).thenReturn(5678L);
        when(left.getMessage()).thenReturn("msg");
        when(right.getMessage()).thenReturn("msg");
        // when
        String result = StatusUtil.diff(left, right);
        // then
        assertEquals(" left.timestamp 1234 != right.timestamp 5678", result);
    }

    @Test
    void diffShouldReportDifferentMessage() {
        // given
        Status left = mock(Status.class);
        Status right = mock(Status.class);
        when(left.getLevel()).thenReturn(0);
        when(right.getLevel()).thenReturn(0);
        when(left.getTimestamp()).thenReturn(1000L);
        when(right.getTimestamp()).thenReturn(1000L);
        when(left.getMessage()).thenReturn("left message");
        when(right.getMessage()).thenReturn("right message");
        // when
        String result = StatusUtil.diff(left, right);
        // then
        assertEquals(" left.message left message != right.message right message", result);
    }

    @Test
    void diffShouldReturnEmptyStringWhenAllFieldsMatch() {
        // given
        Status left = mock(Status.class);
        Status right = mock(Status.class);
        when(left.getLevel()).thenReturn(3);
        when(right.getLevel()).thenReturn(3);
        when(left.getTimestamp()).thenReturn(9999L);
        when(right.getTimestamp()).thenReturn(9999L);
        when(left.getMessage()).thenReturn("identical");
        when(right.getMessage()).thenReturn("identical");
        // when
        String result = StatusUtil.diff(left, right);
        // then
        assertTrue(result.isEmpty(), "Expected empty diff when both Status objects are identical");
    }

    @Test
    void diffShouldConcatenateMultipleDifferencesInOrder() {
        // given
        Status left = mock(Status.class);
        Status right = mock(Status.class);
        when(left.getLevel()).thenReturn(1);
        when(right.getLevel()).thenReturn(2);
        when(left.getTimestamp()).thenReturn(100L);
        when(right.getTimestamp()).thenReturn(200L);
        when(left.getMessage()).thenReturn("foo");
        when(right.getMessage()).thenReturn("bar");
        // when
        String result = StatusUtil.diff(left, right);
        // then
        String expected = " left.level 1 != right.level 2" + " left.timestamp 100 != right.timestamp 200" + " left.message foo != right.message bar";
        assertEquals(expected, result);
    }

    /**
     * Parameterised test that executes every scenario described in the supplied JSON.
     *
     * @param left            the left {@link Status} argument (may be {@code null})
     * @param right           the right {@link Status} argument (may be {@code null})
     * @param expected        the expected diff string when no exception is expected
     * @param expectException {@code true} if a {@link NullPointerException} is expected
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("diffCases")
    void diffParameterizedTest(Status left, Status right, String expected, boolean expectException, String description) {
        if (expectException) {
            // The method is not defensive – it will dereference the null argument and throw NPE.
            assertThrows(NullPointerException.class, () -> StatusUtil.diff(left, right), "Expected NullPointerException for case: " + description);
        } else {
            String actual = StatusUtil.diff(left, right);
            assertEquals(expected, actual, "Diff mismatch for case: " + description);
        }
    }
}
