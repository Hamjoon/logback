package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_Test {

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    private TimeBasedArchiveRemover remover;

    /**
     * Pattern used to generate file names (contains a {@link DateTokenConverter}).
     */
    private FileNamePattern fileNamePattern;

    /**
     * Calendar used to compute rolling periods.
     */
    private RollingCalendar rollingCalendar;

    // default = -1
    private int maxHistory = CoreConstants.UNBOUNDED_HISTORY;

    /**
     * Flag indicating whether parent directories must also be cleaned.
     */
    private boolean parentCleaningFlag;

    /**
     * Mock for the {@link DateTokenConverter} used inside {@link TimeBasedArchiveRemover}.
     */
    @Mock
    DateTokenConverter mockDateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * The real {@link TimeBasedArchiveRemover} constructor invokes
         * {@code computeParentCleaningFlag()}, which inspects the
         * {@link DateTokenConverter} obtained from the supplied
         * {@link FileNamePattern}.  Because we are using mocks, the default
         * behaviour would be to return {@code null}, leading to an NPE.
         *
         * To avoid that, we stub the mock hierarchy so that
         * {@code mockFileNamePattern.getDateTokenConverter()} returns a
         * non‑null mock whose {@code getDatePattern()} returns a harmless
         * pattern (no '/' character).  This mirrors the behaviour of a
         * typical real pattern and satisfies the internal null‑checks.
         */
//         when(mockFileNamePattern.getDateTokenConverter()).thenReturn(mockDateTokenConverter);
        // no '/' -> parentCleaningFlag = false
        when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy-MM-dd");
        // The constructor only stores the two arguments; the above stubbing prevents NPE.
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
        return Stream.of(Arguments.of("Default maxHistory (UNBOUNDED_HISTORY)", null, Integer.MIN_VALUE), Arguments.of("maxHistory = 0", 0, -1), Arguments.of("maxHistory = 1", 1, -2), Arguments.of("maxHistory = 10", 10, -11), Arguments.of("maxHistory = -5 (negative value)", -5, 4), Arguments.of("maxHistory = Integer.MIN_VALUE (overflow)", Integer.MIN_VALUE, Integer.MAX_VALUE));
    }

    /**
     * Sets the maximum number of periods to retain.
     *
     * @param maxHistory the new value; may be any integer (including negative
     *                   or {@link CoreConstants#UNBOUNDED_HISTORY})
     */
    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    /**
     * Returns the offset (in periods) that identifies the oldest file that
     * should be deleted.  The calculation is purely arithmetic and does not
     * depend on any external state.
     *
     * <pre>
     *   offset = -maxHistory - 1
     * </pre>
     *
     * For the default {@code UNBOUNDED_HISTORY} (value {@code -1}) the
     * result is {@code 0}.
     *
     * @return the period offset for the deletion target
     */
//     protected int getPeriodOffsetForDeletionTarget() {
//         // The expression is deliberately written in a way that matches the
//         // original Logback implementation.
//         return -remover.getMaxHistory() - 1;
//     }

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
        // Act: invoke the method under test
        int actualOffset = remover.getPeriodOffsetForDeletionTarget();
        // Assert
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
        // -2 - 1 = -3
        int expected = (-2) - 1;
        int actual = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "When maxHistory is changed from 5 to 2, the offset should reflect the final value (-2) - 1 = -3");
    }
}