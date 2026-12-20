package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class TimeBasedArchiveRemover_setTotalSizeCap_Test {

    private TimeBasedArchiveRemover remover;

    /**
     * Creates a real {@link FileNamePattern} and {@link RollingCalendar} that are
     * sufficient for constructing a {@link TimeBasedArchiveRemover}. The pattern
     * and date pattern are deliberately simple – they are not used by the
     * {@code setTotalSizeCap} tests, they only need to be valid so that the
     * constructor does not throw.
     */
    @BeforeEach
    void setupBeforeEach() {
        // a minimal (but valid) context – we do not need any behaviour from it
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        // simple pattern that the real FileNamePattern can parse
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        // a RollingCalendar that can be instantiated with a date pattern
        RollingCalendar rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        remover = null;
    }

    /**
     * Supplies the arguments for {@link #setTotalSizeCap_variousValues(long, long)}.
     *
     * <ul>
     *   <li>0 – edge case of “no allowed size”.</li>
     *   <li>123 456 789 – a typical positive cap.</li>
     *   <li>-1 – a negative value distinct from the sentinel {@code UNINITIALIZED}.</li>
     *   <li>Long.MIN_VALUE – the most negative {@code long} value.</li>
     *   <li>Long.MAX_VALUE – the most positive {@code long} value.</li>
     *   <li>{@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP} – the special constant.</li>
     * </ul>
     */
    private static Stream<Arguments> provideTotalSizeCapValues() {
        return Stream.of(arguments(0L, 0L), arguments(123_456_789L, 123_456_789L), arguments(-1L, -1L), arguments(Long.MIN_VALUE, Long.MIN_VALUE), arguments(Long.MAX_VALUE, Long.MAX_VALUE), arguments(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP));
    }

    /**
     * Verifies that the default value of {@code totalSizeCap} is the constant
     * {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP}.
     */
    @Test
    void defaultTotalSizeCapIsUnbounded() throws Exception {
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long currentValue = (long) totalSizeCapField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, currentValue, "Default totalSizeCap should be UNBOUNDED_TOTAL_SIZE_CAP");
    }

    /**
     * After invoking {@code setTotalSizeCap} the internal field must reflect the
     * supplied value.
     */
    @Test
    void setTotalSizeCapUpdatesField() throws Exception {
        // 10 MB
        long newCap = 10_485_760L;
        remover.setTotalSizeCap(newCap);
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actual = (long) totalSizeCapField.get(remover);
        assertEquals(newCap, actual, "totalSizeCap should be updated to the value passed to setTotalSizeCap");
    }

    /**
     * The method must accept the special constant {@code UNBOUNDED_TOTAL_SIZE_CAP}
     * without altering the internal state incorrectly.
     */
    @Test
    void setTotalSizeCapAcceptsUnboundedConstant() throws Exception {
        remover.setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actual = (long) totalSizeCapField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, actual, "totalSizeCap should be set to UNBOUNDED_TOTAL_SIZE_CAP when that constant is supplied");
    }

    /**
     * Setting a negative value (other than the special {@code UNBOUNDED_TOTAL_SIZE_CAP})
     * should still store the value – the class does not guard against it.
     */
    @Test
    void setTotalSizeCapAllowsNegativeValues() throws Exception {
        long negativeCap = -500L;
        remover.setTotalSizeCap(negativeCap);
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actual = (long) totalSizeCapField.get(remover);
        assertEquals(negativeCap, actual, "totalSizeCap should store negative values as‑is (no validation performed)");
    }

    /**
     * Parameterized test that covers the exhaustive set of cases supplied in the
     * JSON test description: zero, typical positive, various negative extremes,
     * Long.MAX_VALUE and the special unbounded constant.
     *
     * Each argument consists of the value passed to {@code setTotalSizeCap}
     * and the expected value stored in the private {@code totalSizeCap} field.
     */
    @ParameterizedTest(name = "[{index}] setTotalSizeCap({0}) → expect field = {1}")
    @MethodSource("provideTotalSizeCapValues")
    void setTotalSizeCap_variousValues(long input, long expected) throws Exception {
        // Act
        remover.setTotalSizeCap(input);
        // Assert – read the private field via reflection
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actual = (long) totalSizeCapField.get(remover);
        assertEquals(expected, actual, () -> "After setTotalSizeCap(" + input + "), totalSizeCap field should be " + expected);
    }
}
