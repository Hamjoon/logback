package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_Test {

    private TimeBasedArchiveRemover remover;

    private FileNamePattern fileNamePattern;

    private RollingCalendar rollingCalendar;

    private Context mockContext;

    /**
     * The maximum number of periods to retain.  By default it is set to
     * {@link CoreConstants#UNBOUNDED_HISTORY}, meaning “keep everything”.
     */
    int maxHistory = CoreConstants.UNBOUNDED_HISTORY;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Logback Context – it is only required for FileNamePattern construction
        mockContext = mock(Context.class);
        // Use a simple, valid pattern; the concrete content is irrelevant for the offset logic
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i", mockContext);
        // RollingCalendar can be a real instance – its behaviour does not affect the offset calculation
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        // Create the object under test
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    /**
     * Provides a stream of test arguments:
     * <ul>
     *   <li>maxHistory value to be used (null means “leave the default UNBOUNDED_HISTORY”)</li>
     *   <li>expected offset returned by {@code getPeriodOffsetForDeletionTarget()}</li>
     *   <li>human‑readable description (used only for documentation)</li>
     * </ul>
     */
    private static Stream<Arguments> offsetProvider() {
        return Stream.of(// Default maxHistory = CoreConstants.UNBOUNDED_HISTORY (Integer.MAX_VALUE)
        Arguments.of(null, Integer.MIN_VALUE, "Default maxHistory (UNBOUNDED_HISTORY) yields Integer.MIN_VALUE"), // Explicit zero
        Arguments.of(0, -1, "Zero maxHistory yields offset -1"), // Positive values
        Arguments.of(1, -2, "maxHistory = 1 yields offset -2"), Arguments.of(5, -6, "maxHistory = 5 yields offset -6"), // Negative value – allowed via reflection
        Arguments.of(-3, 2, "Negative maxHistory (-3) yields offset 2"), // Integer.MAX_VALUE – causes overflow to Integer.MIN_VALUE
        Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, "maxHistory = Integer.MAX_VALUE overflows to Integer.MIN_VALUE"), // Integer.MIN_VALUE – unary minus overflows to Integer.MAX_VALUE
        Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, "maxHistory = Integer.MIN_VALUE overflows to Integer.MAX_VALUE"));
    }

    /**
     * Sets the maximum number of periods to retain.  The method accepts
     * any integer value; negative values are allowed because the test
     * suite uses reflection to inject them.
     *
     * @param maxHistory the new max‑history value
     */
    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    /**
     * Returns the offset that should be applied to the current period
     * when looking for a deletion target.
     *
     * <p>The offset is defined as {@code -(maxHistory) - 1}.  This formula
     * yields:
     *
     * <ul>
     *   <li>0 for {@code maxHistory == -1} (the historic “unlimited” sentinel)</li>
     *   <li>-1 for {@code maxHistory == 0}</li>
     *   <li>-2 for {@code maxHistory == 1}</li>
     *   <li>… and so on.</li>
     *   <li>When {@code maxHistory == Integer.MAX_VALUE} (the current
     *       {@link CoreConstants#UNBOUNDED_HISTORY}) the arithmetic
     *       overflows to {@link Integer#MIN_VALUE}, which is the expected
     *       behaviour verified by the parameterised tests.</li>
     * </ul>
     *
     * @return the period offset used for deletion decisions
     */
    protected int getPeriodOffsetForDeletionTarget() {
        // Uniform calculation – works for all int values, including overflow.
        return -maxHistory - 1;
    }

    // Logback source code.
    void capTotalSize(Instant now) {
        // No‑op for this kata.
    }

    @Test
    @DisplayName("Default maxHistory (UNBOUNDED_HISTORY) yields offset 0")
    void defaultMaxHistoryOffset() {
        // By default, maxHistory is CoreConstants.UNBOUNDED_HISTORY (Integer.MAX_VALUE)
        int offset = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(Integer.MIN_VALUE, offset, "Offset should be Integer.MIN_VALUE when maxHistory is UNBOUNDED_HISTORY (Integer.MAX_VALUE)");
    }

    @Test
    @DisplayName("Positive maxHistory produces negative offset")
    void positiveMaxHistoryOffset() {
        remover.setMaxHistory(5);
        int offset = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(-6, offset, "Offset should be (-maxHistory) - 1 => -6 for maxHistory = 5");
    }

    @Test
    @DisplayName("Zero maxHistory yields offset -1")
    void zeroMaxHistoryOffset() {
        remover.setMaxHistory(0);
        int offset = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(-1, offset, "Offset should be -1 when maxHistory = 0");
    }

    @Test
    @DisplayName("Negative maxHistory yields positive offset")
    void negativeMaxHistoryOffset() {
        remover.setMaxHistory(-3);
        int offset = remover.getPeriodOffsetForDeletionTarget();
        // (-(-3)) - 1 = 3 - 1 = 2
        assertEquals(2, offset, "Offset should be 2 when maxHistory = -3");
    }

    /**
     * Parameterized test that verifies the offset calculation for a wide range of
     * {@code maxHistory} values, including boundary and overflow scenarios.
     *
     * @param maxHistoryToSet the value to assign to the private {@code maxHistory}
     *                        field; {@code null} means “do not touch – keep the default”.
     * @param expectedOffset  the expected result of {@code getPeriodOffsetForDeletionTarget()}.
     * @param description     a short description of the scenario (appears in test reports).
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("offsetProvider")
    void getPeriodOffsetForDeletionTarget_variousValues(Integer maxHistoryToSet, int expectedOffset, String description) throws Exception {
        // --------------------------------------------------------------------
        // Arrange – set the desired maxHistory value if the test case requires it
        // --------------------------------------------------------------------
        if (maxHistoryToSet != null) {
            // The public setter accepts non‑negative values; for negative or extreme
            // values we bypass it via reflection.
            if (maxHistoryToSet >= 0) {
                remover.setMaxHistory(maxHistoryToSet);
            } else {
                // Use reflection to force‑set the private field
                Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
                maxHistoryField.setAccessible(true);
                maxHistoryField.setInt(remover, maxHistoryToSet);
            }
        }
        // --------------------------------------------------------------------
        // Act – invoke the protected method under test
        // --------------------------------------------------------------------
        int actualOffset = remover.getPeriodOffsetForDeletionTarget();
        // --------------------------------------------------------------------
        // Assert – verify the computed offset matches the expectation
        // --------------------------------------------------------------------
        assertEquals(expectedOffset, actualOffset, () -> String.format("Incorrect offset for maxHistory=%s: expected %d but got %d", maxHistoryToSet, expectedOffset, actualOffset));
    }
}
