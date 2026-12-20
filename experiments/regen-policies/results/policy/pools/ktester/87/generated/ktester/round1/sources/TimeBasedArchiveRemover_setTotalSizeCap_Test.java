package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_setTotalSizeCap_Test {

    @Mock
    Context // required by FileNamePattern ctor
    mockContext;

    private FileNamePattern fileNamePattern;

    private RollingCalendar rollingCalendar;

    private TimeBasedArchiveRemover remover;

    @BeforeEach
    void setupBeforeEach() {
        // Build a realistic FileNamePattern – the pattern itself is not important
        // for the setter test, we only need a valid instance.
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        // RollingCalendar can be instantiated with any date pattern.
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        // The object under test.
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    /**
     * Reads the private {@code totalSizeCap} field from the given remover
     * instance via reflection.
     *
     * @param remover the instance to inspect
     * @return the current value of {@code totalSizeCap}
     * @throws ReflectiveOperationException if reflection fails
     */
    private static long getTotalSizeCapViaReflection(TimeBasedArchiveRemover remover) throws ReflectiveOperationException {
        Field field = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        field.setAccessible(true);
        return field.getLong(remover);
    }

    /**
     * Provides a stream of arguments: each argument consists of the value to set
     * and the expected value that should be stored in the private field.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideTotalSizeCapValues() {
        return Stream.of(arguments(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), arguments(0L, 0L), arguments(123_456_789L, 123_456_789L), arguments(-500L, -500L), arguments(Long.MAX_VALUE, Long.MAX_VALUE), arguments(Long.MIN_VALUE, Long.MIN_VALUE), arguments(1L, 1L), // -1L is numerically equal to UNBOUNDED_TOTAL_SIZE_CAP
        arguments(-1L, -1L));
    }

    @Test
    @DisplayName("setTotalSizeCap updates the internal totalSizeCap field")
    void testSetTotalSizeCapUpdatesField() throws Exception {
        // Given
        // 10 KB
        long newCap = 10_240L;
        // When
        remover.setTotalSizeCap(newCap);
        // Then
        long actualCap = getTotalSizeCapViaReflection(remover);
        assertEquals(newCap, actualCap, "The totalSizeCap field should reflect the value passed to setTotalSizeCap");
    }

    @Test
    @DisplayName("setTotalSizeCap accepts the UNBOUNDED_TOTAL_SIZE_CAP constant")
    void testSetTotalSizeCapAcceptsUnboundedConstant() throws Exception {
        // Given
        long unbounded = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
        // When
        remover.setTotalSizeCap(unbounded);
        // Then
        long actualCap = getTotalSizeCapViaReflection(remover);
        assertEquals(unbounded, actualCap, "The totalSizeCap field should be set to the UNBOUNDED_TOTAL_SIZE_CAP constant");
    }

    @ParameterizedTest(name = "setTotalSizeCap({0}) should store {1}")
    @MethodSource("provideTotalSizeCapValues")
    @DisplayName("setTotalSizeCap stores the supplied value (single assignment)")
    void testSetTotalSizeCapSingleAssignment(long inputValue, long expectedStoredValue) throws Exception {
        // When
        remover.setTotalSizeCap(inputValue);
        // Then
        long actual = getTotalSizeCapViaReflection(remover);
        assertEquals(expectedStoredValue, actual, () -> "Expected totalSizeCap to be " + expectedStoredValue + " after setting " + inputValue);
    }

    @Test
    @DisplayName("setTotalSizeCap called twice with different values stores the last value")
    void testSetTotalSizeCapMultipleUpdates() throws Exception {
        // First assignment
        remover.setTotalSizeCap(1_000L);
        // Second assignment – the value we want to verify
        remover.setTotalSizeCap(2_000L);
        long actual = getTotalSizeCapViaReflection(remover);
        assertEquals(2_000L, actual, "When setTotalSizeCap is invoked twice with different values, the last value (2000L) must be stored.");
    }

    @Test
    @DisplayName("setTotalSizeCap called twice with the same value stores that value")
    void testSetTotalSizeCapRepeatedSameValue() throws Exception {
        remover.setTotalSizeCap(5_000L);
        // repeat
        remover.setTotalSizeCap(5_000L);
        long actual = getTotalSizeCapViaReflection(remover);
        assertEquals(5_000L, actual, "When setTotalSizeCap is invoked twice with the same value (5000L), the field should contain that value.");
    }
}
