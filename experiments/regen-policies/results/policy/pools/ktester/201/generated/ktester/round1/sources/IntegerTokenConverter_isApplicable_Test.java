package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito not strictly needed but kept from template
@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_isApplicable_Test {

    private IntegerTokenConverter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new IntegerTokenConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure clean state
        converter = null;
    }

    /**
     * Provides a stream of arguments: the input object, the expected boolean
     * result, and a short description used as the assertion message.
     */
    private static Stream<Arguments> provideIsApplicableCases() {
        return Stream.of(// Basic cases from the first group
        Arguments.of(Integer.valueOf(42), true, "The argument is an Integer instance; method should return true."), Arguments.of(null, false, "Null is not an instance of Integer; method should return false."), Arguments.of("hello", false, "A String object is not an Integer; method should return false."), Arguments.of(Long.valueOf(123L), false, "A Long object (different numeric wrapper) is not an Integer; method should return false."), Arguments.of(new Object(), false, "An arbitrary Object that is not an Integer; method should return false."), // Additional cases from the second group
        Arguments.of(Integer.valueOf(0), true, "Zero is a valid Integer instance; method should return true."), Arguments.of(Integer.valueOf(-5), true, "Negative Integer value; method should return true."), Arguments.of(Integer.valueOf(Integer.MAX_VALUE), true, "Maximum int value wrapped as Integer; method should return true."), Arguments.of(Integer.valueOf(Integer.MIN_VALUE), true, "Minimum int value wrapped as Integer; method should return true."), Arguments.of(Short.valueOf((short) 5), false, "Short wrapper is not an Integer; method should return false."), Arguments.of(Byte.valueOf((byte) 3), false, "Byte wrapper is not an Integer; method should return false."), Arguments.of(Double.valueOf(2.5), false, "Double wrapper is not an Integer; method should return false."), Arguments.of(Float.valueOf(1.0f), false, "Float wrapper is not an Integer; method should return false."), Arguments.of(new BigInteger("12345678901234567890"), false, "BigInteger is not an Integer; method should return false."), Arguments.of(new BigDecimal("123.45"), false, "BigDecimal is not an Integer; method should return false."), Arguments.of(new AtomicInteger(10), false, "AtomicInteger is a distinct type, not an Integer; method should return false."), Arguments.of(new int[] { 1, 2, 3 }, false, "An int array is not an Integer instance; method should return false."), Arguments.of(new Integer[0], false, "An Integer array is not an Integer instance; method should return false."));
    }

    @Test
    void shouldReturnTrueWhenObjectIsInteger() {
        // given
        Integer input = 42;
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertTrue(result, "isApplicable should return true for Integer instances");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNotInteger() {
        // given
        String input = "not an integer";
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "isApplicable should return false for non‑Integer instances");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNull() {
        // given
        Object input = null;
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "isApplicable should return false for null");
    }

    @ParameterizedTest(name = "{index}: isApplicable({0}) => {1}")
    @MethodSource("provideIsApplicableCases")
    void shouldDetermineApplicability(Object input, boolean expected, String description) {
        // when
        boolean actual = converter.isApplicable(input);
        // then
        assertEquals(expected, actual, description);
    }
}
