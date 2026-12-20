package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_isApplicable_Test {

    private IntegerTokenConverter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        converter = new IntegerTokenConverter();
    }

    /**
     * Supplies the test data for {@link #shouldRespectIsApplicableContract(Object, boolean)}.
     *
     * <p>The data mirrors the JSON test cases, including positive Integer
     * instances, various non‑Integer numeric types, collections, arrays,
     * and boundary values.</p>
     */
    private static Stream<Arguments> provideIsApplicableCases() {
        return Stream.of(// Positive Integer cases
        // regular Integer
        arguments(Integer.valueOf(123), true), // zero boundary
        arguments(Integer.valueOf(0), true), // upper int bound
        arguments(Integer.valueOf(Integer.MAX_VALUE), true), // lower int bound
        arguments(Integer.valueOf(Integer.MIN_VALUE), true), // Negative cases – other numeric wrapper types
        arguments(Long.valueOf(123L), false), arguments(Short.valueOf((short) 5), false), arguments(Byte.valueOf((byte) 1), false), arguments(Double.valueOf(1.0), false), // Negative cases – non‑numeric types
        arguments(new BigInteger("123"), false), arguments(new AtomicInteger(10), false), arguments(new Object(), false), arguments(new int[] { 1, 2, 3 }, false), // Explicit null case (already covered in a dedicated test, but kept for completeness)
        arguments(null, false));
    }

    @Test
    void shouldReturnTrueWhenObjectIsInteger() {
        // given
        Integer input = 42;
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertTrue(result, "Converter should be applicable for Integer instances");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNotInteger() {
        // given
        String input = "not an integer";
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "Converter should not be applicable for non‑Integer instances");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNull() {
        // given
        Object input = null;
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertFalse(result, "Converter should not be applicable for null");
    }

    /**
     * Parameterized test that iterates over all cases defined in the JSON
     * specification. Each {@link Arguments} entry contains the input object
     * and the expected boolean result.
     */
    @ParameterizedTest(name = "[{index}] isApplicable({0}) => {1}")
    @MethodSource("provideIsApplicableCases")
    void shouldRespectIsApplicableContract(Object input, boolean expected) {
        // when
        boolean actual = converter.isApplicable(input);
        // then
        assertEquals(expected, actual, () -> String.format("Expected isApplicable(%s) to be %s", input, expected));
    }
}
