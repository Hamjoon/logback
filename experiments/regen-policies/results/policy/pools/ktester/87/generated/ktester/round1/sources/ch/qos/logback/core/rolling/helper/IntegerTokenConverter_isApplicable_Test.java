package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_isApplicable_Test {

    private IntegerTokenConverter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new IntegerTokenConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /**
     * Supplies the test data for {@link #testIsApplicable(Object, boolean, String)}.
     */
    private static Stream<Arguments> provideIsApplicableTestCases() {
        return Stream.of(// Integer values – should be applicable
        Arguments.of(Integer.valueOf(0), true, "Zero integer should be recognized as applicable."), Arguments.of(Integer.valueOf(12345), true, "A positive Integer value should be applicable."), Arguments.of(Integer.valueOf(-9876), true, "A negative Integer value should be applicable."), Arguments.of(Integer.valueOf(Integer.MAX_VALUE), true, "Integer.MAX_VALUE should be applicable."), Arguments.of(Integer.valueOf(Integer.MIN_VALUE), true, "Integer.MIN_VALUE should be applicable."), // Null – not applicable
        Arguments.of(null, false, "null should not be applicable."), // Non‑Integer numeric types – not applicable
        Arguments.of(Double.valueOf(42.0), false, "A Double (even if whole number) is not an Integer."), Arguments.of(Long.valueOf(1234567890123L), false, "A Long value is not an Integer."), // Other object types – not applicable
        Arguments.of("123", false, "A String representation of a number is not an Integer."), Arguments.of(Boolean.TRUE, false, "A Boolean value is not an Integer."), Arguments.of(new HashMap<>(), false, "An arbitrary Object (empty map) is not an Integer."));
    }

    @Test
    void givenIntegerObject_isApplicableReturnsTrue() {
        // given
        Integer input = Integer.valueOf(42);
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertTrue(result, "Integer should be applicable");
    }

    @Test
    void givenStringObject_isApplicableReturnsFalse() {
        // given
        String input = "not an integer";
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "String should not be applicable");
    }

    @Test
    void givenNull_isApplicableReturnsFalse() {
        // given
        Object input = null;
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "null should not be applicable");
    }

    @Test
    void givenNonIntegerNumber_isApplicableReturnsFalse() {
        // given
        Double input = Double.valueOf(3.14);
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "Non‑Integer Number should not be applicable");
    }

    /**
     * Parameterized test that iterates over all scenarios defined in the JSON
     * test data. Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the input object (may be null, Integer, Double, Long, String, Boolean, Map)</li>
     *   <li>the expected boolean result</li>
     *   <li>a description used as the assertion message</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideIsApplicableTestCases")
    void testIsApplicable(Object input, boolean expected, String description) {
        // when
        boolean actual = converter.isApplicable(input);
        // then
        assertEquals(expected, actual, description);
    }
}
