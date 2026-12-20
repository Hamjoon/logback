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
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_Test {

    // -------------------------------------------------------------------------
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // -------------------------------------------------------------------------
    private TestableTimeBasedArchiveRemover remover;

    /**
     * Mocked DateTokenConverter used by the {@link TimeBasedArchiveRemover}.
     */
    @Mock
    DateTokenConverter mockDateTokenConverter;

    /**
     * Helper subclass that makes the protected method public for testing.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        /**
         * Exposes the protected method so the test can call it directly.
         */
        int invokeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The TimeBasedArchiveRemover constructor accesses the primary
        // DateTokenConverter via fileNamePattern.getPrimaryDateTokenConverter().
        // We therefore need to stub both the FileNamePattern and the
        // DateTokenConverter.
        when(mockFileNamePattern.getPrimaryDateTokenConverter()).thenReturn(mockDateTokenConverter);
        // The actual pattern string is irrelevant for the arithmetic we are
        // testing; any non‑null value is sufficient.
        when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy-MM-dd");
        // Create a fresh instance before each test.
        remover = new TestableTimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    /**
     * Provides the normal / boundary test data.
     *
     * <ul>
     *   <li>Default (no explicit maxHistory) → {@code UNBOUNDED_HISTORY}</li>
     *   <li>Zero, positive, and small negative values</li>
     * </ul>
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// default maxHistory (CoreConstants.UNBOUNDED_HISTORY == Integer.MAX_VALUE)
        arguments(null, -CoreConstants.UNBOUNDED_HISTORY - 1, "Default maxHistory (UNBOUNDED_HISTORY) should yield Integer.MIN_VALUE"), // explicit values
        arguments(0, -0 - 1, "maxHistory = 0 → offset = -1"), arguments(1, -1 - 1, "maxHistory = 1 → offset = -2"), arguments(5, -5 - 1, "maxHistory = 5 → offset = -6"), arguments(10, -10 - 1, "maxHistory = 10 → offset = -11"), arguments(-3, -(-3) - 1, "maxHistory = -3 → offset = 2"));
    }

    /**
     * Test data for extreme values, directly mirroring the JSON specification.
     */
    private static Stream<Arguments> extremeCasesProvider() {
        return Stream.of(// Integer.MAX_VALUE - 1
        arguments(Integer.MAX_VALUE - 1, -(Integer.MAX_VALUE - 1) - 1, "maxHistory = Integer.MAX_VALUE-1 → offset = -2147483647"), // Integer.MIN_VALUE (overflow leads to Integer.MAX_VALUE)
        arguments(Integer.MIN_VALUE, -Integer.MIN_VALUE - 1, "maxHistory = Integer.MIN_VALUE → offset = 2147483647 (overflow)"), // Small negative numbers
        arguments(-1, -(-1) - 1, "maxHistory = -1 → offset = 0"), arguments(-2, -(-2) - 1, "maxHistory = -2 → offset = 1"));
    }

    @Test
    void offsetWhenMaxHistoryIsDefaultUnbounded() {
        // The default maxHistory is CoreConstants.UNBOUNDED_HISTORY.
        int expected = -CoreConstants.UNBOUNDED_HISTORY - 1;
        int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "Offset should be (-UNBOUNDED_HISTORY) - 1 when maxHistory is left at its default value.");
    }

    @Test
    void offsetWhenMaxHistoryIsZero() {
        remover.setMaxHistory(0);
        // = -1
        int expected = -0 - 1;
        int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "Offset should be -1 when maxHistory is set to 0.");
    }

    @Test
    void offsetWhenMaxHistoryIsPositive() {
        remover.setMaxHistory(10);
        // = -11
        int expected = -10 - 1;
        int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "Offset should be (-maxHistory) - 1 for a positive maxHistory value.");
    }

    @Test
    void offsetWhenMaxHistoryIsNegative() {
        // Although a negative maxHistory does not make sense in production,
        // the method is a pure arithmetic operation, so we verify the formula.
        remover.setMaxHistory(-5);
        // = 5 - 1 = 4
        int expected = -(-5) - 1;
        int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
        assertEquals(expected, actual, "Offset should follow the formula even for a negative maxHistory.");
    }

    /**
     * Tests the arithmetic formula {@code (-maxHistory) - 1} for a variety of
     * typical and boundary inputs, including the default (unbounded) case.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    void offsetNormalAndBoundaryValues(Integer maxHistory, int expected, String description) {
        // Arrange: set maxHistory only when a concrete value is supplied.
        if (maxHistory != null) {
            remover.setMaxHistory(maxHistory);
        }
        // Act
        int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
        // Assert
        assertEquals(expected, actual, description);
    }

    /**
     * Verifies the method's behaviour when {@code maxHistory} approaches the
     * limits of the {@code int} range, ensuring that Java's two‑complement
     * arithmetic is respected.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("extremeCasesProvider")
    void offsetExtremeValues(int maxHistory, int expected, String description) {
        // Arrange
        remover.setMaxHistory(maxHistory);
        // Act
        int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
        // Assert
        assertEquals(expected, actual, description);
    }

    /**
     * After setting {@code maxHistory} to a concrete value, invoking the method
     * repeatedly must always return the same result. This confirms that internal
     * fields such as {@code callCount} or {@code lastHeartBeat} do not affect
     * the pure arithmetic computation.
     */
    @Test
    void offsetRemainsConstantAcrossMultipleCalls() {
        // Arrange
        remover.setMaxHistory(5);
        // -6
        int expected = -5 - 1;
        // Act & Assert – call three times
        for (int i = 0; i < 3; i++) {
            int actual = remover.invokeGetPeriodOffsetForDeletionTarget();
            assertEquals(expected, actual, "Call #" + (i + 1) + " should still return -6");
        }
    }
}
