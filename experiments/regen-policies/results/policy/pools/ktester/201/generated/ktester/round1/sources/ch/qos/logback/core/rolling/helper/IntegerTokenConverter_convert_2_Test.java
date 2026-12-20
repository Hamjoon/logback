package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IntegerTokenConverter_convert_2_Test {

    private IntegerTokenConverter converter;

    /**
     * Simple custom class to verify that the fully‑qualified class name appears in the message.
     */
    static class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomObject:" + value;
        }
    }

    /**
     * An object whose {@code toString()} deliberately throws a {@link RuntimeException}.
     */
    static class FaultyToStringObject {

        @Override
        public String toString() {
            throw new RuntimeException("Intentional failure in toString()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        converter = new IntegerTokenConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    private static Stream<Arguments> validIntegerProvider() {
        return Stream.of(Arguments.of(0, "0"), Arguments.of(12345, "12345"), Arguments.of(-987, "-987"), Arguments.of(Integer.MAX_VALUE, String.valueOf(Integer.MAX_VALUE)), Arguments.of(Integer.MIN_VALUE, String.valueOf(Integer.MIN_VALUE)));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// basic types
        Arguments.of("some string", "Cannot convert some string of typejava.lang.String"), Arguments.of(3.14, "Cannot convert 3.14 of typejava.lang.Double"), Arguments.of(true, "Cannot convert true of typejava.lang.Boolean"), // additional wrappers
        Arguments.of(123L, "Cannot convert 123 of typejava.lang.Long"), Arguments.of((short) 7, "Cannot convert 7 of typejava.lang.Short"), Arguments.of((byte) 2, "Cannot convert 2 of typejava.lang.Byte"), // BigInteger
        Arguments.of(new BigInteger("12345678901234567890"), "Cannot convert 12345678901234567890 of typejava.math.BigInteger"), // user‑defined class
        Arguments.of(new CustomObject("Test"), "Cannot convert CustomObject:Test of typecom.example.CustomObject"), // primitive wrapper handling
        Arguments.of(1.23f, "Cannot convert 1.23 of typejava.lang.Float"), Arguments.of('c', "Cannot convert c of typejava.lang.Character"));
    }

    @Test
    void convert_shouldReturnStringRepresentation_whenArgumentIsInteger() {
        // given
        Integer input = 42;
        // when
        String result = converter.convert(input);
        // then
        assertEquals("42", result, "The converter should return the decimal string of the integer");
    }

    @Test
    void convert_shouldDelegateToConvertInt_andHandleEdgeValues() {
        // given
        int[] edgeValues = { Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE };
        for (int value : edgeValues) {
            Integer wrapper = Integer.valueOf(value);
            // when
            String result = converter.convert(wrapper);
            // then
            assertEquals(String.valueOf(value), result, "Failed for edge value: " + value);
        }
    }

    @Test
    void convert_shouldThrowIllegalArgumentException_whenArgumentIsNull() {
        // given
        Object nullArg = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(nullArg));
        assertEquals("Null argument forbidden", ex.getMessage(), "Exception message should indicate null argument is forbidden");
    }

    @Test
    void convert_shouldThrowIllegalArgumentException_whenArgumentIsNotInteger() {
        // given
        Object notAnInteger = "not an integer";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(notAnInteger));
        String expectedMessageStart = "Cannot convert " + notAnInteger + " of type";
        assertTrue(ex.getMessage().startsWith(expectedMessageStart), "Exception message should contain the offending object and its type");
    }

    @Test
    void convert_shouldPropagateRuntimeException_whenToStringFails() {
        Object faulty = new FaultyToStringObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.convert(faulty));
        assertTrue(ex.getMessage().contains("Intentional failure"), "The original RuntimeException should be propagated");
    }
}