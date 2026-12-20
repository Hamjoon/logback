package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FormatInfo_setMin_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so the initial state is well known
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        formatInfo = null;
    }

    /**
     * Provides a stream of integer values to be used with the
     * {@link #setMinUpdatesMinParameterized(int)} test.
     *
     * <p>Cases covered:
     * <ul>
     *   <li>0</li>
     *   <li>12345 (regular positive)</li>
     *   <li>-9876 (regular negative)</li>
     *   <li>Integer.MAX_VALUE</li>
     *   <li>Integer.MIN_VALUE (also the default state)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideMinValues() {
        return Stream.of(Arguments.of(0), Arguments.of(12345), Arguments.of(-9876), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("Default min value should be Integer.MIN_VALUE")
    void defaultMinIsIntegerMinValue() {
        assertEquals(Integer.MIN_VALUE, formatInfo.getMin(), "Before calling setMin, the default min should be Integer.MIN_VALUE");
    }

    @Test
    @DisplayName("setMin should correctly update the min field")
    void setMinUpdatesMin() {
        int newMin = 10;
        formatInfo.setMin(newMin);
        assertEquals(newMin, formatInfo.getMin(), "After calling setMin, getMin should return the value that was set");
    }

    @Test
    @DisplayName("setMin should work with negative values")
    void setMinWithNegativeValue() {
        int newMin = -5;
        formatInfo.setMin(newMin);
        assertEquals(newMin, formatInfo.getMin(), "setMin must accept and store negative values correctly");
    }

    @Test
    @DisplayName("Multiple calls to setMin should reflect the last value")
    void multipleSetMinCalls() {
        formatInfo.setMin(3);
        assertEquals(3, formatInfo.getMin());
        formatInfo.setMin(7);
        assertEquals(7, formatInfo.getMin());
        formatInfo.setMin(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, formatInfo.getMin());
    }

    @Test
    @DisplayName("setMin should not affect max, leftPad, or leftTruncate")
    void setMinDoesNotAffectOtherProperties() {
        // Initialise with non‑default values for the other properties
        FormatInfo info = new FormatInfo(1, 20, true, false);
        info.setMin(15);
        // Verify min changed
        assertEquals(15, info.getMin());
        // Verify other properties remain unchanged
        assertEquals(20, info.getMax(), "max should stay unchanged");
        assertTrue(info.isLeftPad(), "leftPad should stay unchanged");
        assertFalse(info.isLeftTruncate(), "leftTruncate should stay unchanged");
    }

    @ParameterizedTest(name = "setMin({0}) → getMin() returns {0}")
    @MethodSource("provideMinValues")
    @DisplayName("setMin should store the supplied value and be retrievable via getMin()")
    void setMinUpdatesMinParameterized(int min) {
        // Act
        formatInfo.setMin(min);
        // Assert
        assertEquals(min, formatInfo.getMin(), () -> "After setMin(" + min + "), getMin() must return the same value");
    }

    /**
     * Test that a later call to {@code setMin} overwrites a previous value.
     *
     * <p>This corresponds to the JSON case where {@code min = 42}
     * is set after an earlier value.</p>
     */
    @Test
    @DisplayName("Subsequent setMin calls overwrite previous values")
    void laterSetMinOverridesEarlierValue() {
        // First set a different value
        formatInfo.setMin(7);
        assertEquals(7, formatInfo.getMin(), "Initial setMin should work");
        // Now set the target value (42)
        formatInfo.setMin(42);
        assertEquals(42, formatInfo.getMin(), "The last call to setMin must determine the final min value");
    }

    /**
     * Verify that setting {@code min} does not modify unrelated fields.
     *
     * <p>This is the JSON case with {@code min = 100}.</p>
     */
    @Test
    @DisplayName("setMin must not affect max, leftPad or leftTruncate")
    void setMinDoesNotTouchOtherState() {
        // Create a FormatInfo with explicit non‑default auxiliary fields
        int initialMax = 55;
        boolean initialLeftPad = true;
        boolean initialLeftTruncate = true;
        FormatInfo info = new FormatInfo(Integer.MIN_VALUE, initialMax, initialLeftPad, initialLeftTruncate);
        // Act: change only the min field
        info.setMin(100);
        // Assert: min is updated
        assertEquals(100, info.getMin(), "min should be updated to 100");
        // Assert: other fields remain exactly as they were
        assertEquals(initialMax, info.getMax(), "max must stay unchanged");
        assertEquals(initialLeftPad, info.isLeftPad(), "leftPad must stay unchanged");
        assertEquals(initialLeftTruncate, info.isLeftTruncate(), "leftTruncate must stay unchanged");
    }
}
