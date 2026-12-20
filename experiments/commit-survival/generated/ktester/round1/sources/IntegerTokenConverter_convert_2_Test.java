package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_convert_2_Test {

    private TestableIntegerTokenConverter converter;

    /**
     * Simple concrete implementation that records the received int value.
     */
    private static class TestableIntegerTokenConverter extends IntegerTokenConverter {

        private Integer received;

        @Override
        public String convert(int i) {
            received = i;
            // Deterministic conversion – just the decimal representation.
            return Integer.toString(i);
        }

        /**
         * Helper to retrieve the int that was passed to {@code convert(int)}.
         */
        Integer getReceived() {
            return received;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestableIntegerTokenConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        converter = null;
    }

    /**
     * Provider for all non‑Integer inputs (including null is handled separately).
     */
    private static Stream<Arguments> nonIntegerProvider() {
        // String
        Object str = "some string";
        // Double
        Object dbl = 3.14;
        // Boolean
        Object bool = true;
        // Map (LinkedHashMap preserves insertion order, matching the expected toString)
        Map<String, String> map = new LinkedHashMap<>();
        map.put("custom", "object");
        // Long (value exceeds int range)
        Object lng = Long.valueOf(1234567890123L);
        // Short
        Object sht = Short.valueOf((short) 123);
        // Byte
        Object byt = Byte.valueOf((byte) 12);
        // BigInteger
        Object bigInt = new BigInteger("123456789012345678901234567890");
        // BigDecimal
        Object bigDec = new BigDecimal("12345.6789");
        return Stream.of(Arguments.of(str, "Cannot convert some string of typejava.lang.String"), Arguments.of(dbl, "Cannot convert 3.14 of typejava.lang.Double"), Arguments.of(bool, "Cannot convert true of typejava.lang.Boolean"), Arguments.of(map, "Cannot convert {custom=object} of typejava.util.LinkedHashMap"), Arguments.of(lng, "Cannot convert 1234567890123 of typejava.lang.Long"), Arguments.of(sht, "Cannot convert 123 of typejava.lang.Short"), Arguments.of(byt, "Cannot convert 12 of typejava.lang.Byte"), Arguments.of(bigInt, "Cannot convert 123456789012345678901234567890 of typejava.math.BigInteger"), Arguments.of(bigDec, "Cannot convert 12345.6789 of typejava.math.BigDecimal"));
    }

    /**
     * Provider for valid {@link Integer} values (including boundary values).
     */
    private static Stream<Arguments> validIntegerProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(0), "0"), Arguments.of(Integer.valueOf(42), "42"), Arguments.of(Integer.valueOf(-7), "-7"), Arguments.of(Integer.valueOf(Integer.MAX_VALUE), String.valueOf(Integer.MAX_VALUE)), Arguments.of(Integer.valueOf(Integer.MIN_VALUE), String.valueOf(Integer.MIN_VALUE)));
    }

    @Test
    @DisplayName("convert(null) should throw IllegalArgumentException")
    void convert_NullArgument_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null));
        assertEquals("Null argument forbidden", ex.getMessage());
    }

    @Test
    @DisplayName("convert(non‑Integer) should throw IllegalArgumentException")
    void convert_NonIntegerArgument_ThrowsIllegalArgumentException() {
        Object notAnInteger = "not an integer";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(notAnInteger));
        // The message is built in the source code; we verify the beginning part.
        assertTrue(ex.getMessage().startsWith("Cannot convert " + notAnInteger));
        assertTrue(ex.getMessage().contains(notAnInteger.getClass().getName()));
    }

    @Test
    @DisplayName("convert(Integer) should delegate to convert(int) and return its result")
    void convert_IntegerArgument_DelegatesToConvertInt() {
        Integer input = 42;
        String result = converter.convert(input);
        // Verify that the delegate method was called with the correct primitive value.
        assertEquals(input, converter.getReceived(), "convert(int) should have been called with the int value of the Integer argument");
        // Verify that the returned string matches the implementation of convert(int).
        assertEquals("42", result);
    }

    @ParameterizedTest(name = "[{index}] convert({0}) → IllegalArgumentException")
    @MethodSource("nonIntegerProvider")
    @DisplayName("convert(non‑Integer) should throw IllegalArgumentException with exact message")
    void convert_NonInteger_ThrowsIllegalArgumentException(Object input, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(input));
        assertEquals(expectedMessage, ex.getMessage(), () -> "Unexpected exception message for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] convert({0}) → \"{1}\"")
    @MethodSource("validIntegerProvider")
    @DisplayName("convert(Integer) should delegate to convert(int) and return its string")
    void convert_ValidInteger_DelegatesAndReturnsString(Integer input, String expectedString) {
        String result = converter.convert(input);
        // Verify delegation
        assertEquals(input, converter.getReceived(), "convert(int) should have been called with the primitive int value");
        // Verify result
        assertEquals(expectedString, result, "Returned string should match the overridden convert(int) implementation");
    }
}