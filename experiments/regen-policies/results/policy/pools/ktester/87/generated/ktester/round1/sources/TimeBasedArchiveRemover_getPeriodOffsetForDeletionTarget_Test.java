package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_Test {

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    private TimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the two arguments; the mocks are sufficient.
        remover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    /**
     * Provides test data for the parameterized test.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – a human‑readable explanation (used only for readability)</li>
     *   <li>maxHistoryToSet – the value passed to {@code setMaxHistory}. {@code null}
     *        means the default value should be used.</li>
     *   <li>expectedOffset – the expected return value of {@code getPeriodOffsetForDeletionTarget()}</li>
     * </ul>
     */
    private static Stream<Arguments> periodOffsetProvider() {
        return Stream.of(// Default maxHistory (CoreConstants.UNBOUNDED_HISTORY == Integer.MAX_VALUE)
        Arguments.of("Default maxHistory (UNBOUNDED_HISTORY)", null, Integer.MIN_VALUE), // Explicitly set values
        Arguments.of("maxHistory = 0", 0, -1), Arguments.of("maxHistory = 1", 1, -2), Arguments.of("maxHistory = 10", 10, -11), Arguments.of("maxHistory = -5 (negative value)", -5, 4), // Edge case: Integer.MIN_VALUE causes overflow
        Arguments.of("maxHistory = Integer.MIN_VALUE (overflow)", Integer.MIN_VALUE, Integer.MAX_VALUE));
    }

    @Test
    void defaultMaxHistoryReturnsZero() {
        // By default the remover uses CoreConstants.UNBOUNDED_HISTORY.
        // According to the implementation: (-UNBOUNDED_HISTORY) - 1
        // CoreConstants.UNBOUNDED_HISTORY is -1, thus the expected result is 0.
        int expected = 0;
        int actual = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "When maxHistory is the default UNBOUNDED_HISTORY the offset should be 0");
    }

    @Test
    void maxHistoryZeroReturnsMinusOne() {
        remover.setMaxHistory(0);
        // (-0) - 1
        int expected = -1;
        int actual = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "When maxHistory is 0 the offset should be -1");
    }

    @Test
    void positiveMaxHistoryReturnsNegativeMinusOne() {
        remover.setMaxHistory(5);
        // (-5) - 1
        int expected = -6;
        int actual = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "When maxHistory is 5 the offset should be -6");
    }

    @Test
    void negativeMaxHistoryHandledCorrectly() {
        // Although a negative maxHistory does not make sense in production,
        // the method is pure arithmetic, so we verify the formula still holds.
        remover.setMaxHistory(-3);
        // -(-3) - 1 = 3 - 1 = 2
        int expected = 2;
        int actual = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "When maxHistory is -3 the offset should be 2");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("periodOffsetProvider")
    void periodOffsetCalculations(String description, Integer maxHistoryToSet, int expectedOffset) {
        // Arrange: apply maxHistory if a specific value is supplied
        if (maxHistoryToSet != null) {
            remover.setMaxHistory(maxHistoryToSet);
        }
        // Act: invoke the protected method (accessible because the test resides in the same package)
        int actualOffset = remover.getPeriodOffsetForDeletionTarget();
        // Assert: verify the arithmetic matches the expectation
        assertEquals(expectedOffset, actualOffset, () -> String.format("Failed for case \"%s\": expected %d but got %d", description, expectedOffset, actualOffset));
    }

    /**
     * Verifies that changing {@code maxHistory} multiple times results in the
     * last value being used for the calculation.
     */
    @Test
    void maxHistoryChangedMultipleTimes() {
        // First set to 5, then to 2 – the final value should be 2.
        remover.setMaxHistory(5);
        remover.setMaxHistory(2);
        // -3
        int expected = (-2) - 1;
        int actual = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "When maxHistory is changed from 5 to 2, the offset should reflect the final value (-2) - 1 = -3");
    }
}
