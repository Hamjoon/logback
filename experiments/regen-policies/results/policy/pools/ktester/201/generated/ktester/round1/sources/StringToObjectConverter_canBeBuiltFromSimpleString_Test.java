package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.stream.Stream;

class StringToObjectConverter_canBeBuiltFromSimpleString_Test {

    /**
     * Simple class that follows the "valueOf(String)" convention.
     */
    public static class ValueOfClass {

        public static ValueOfClass valueOf(String s) {
            return new ValueOfClass();
        }
    }

    /**
     * Custom class that follows the static {@code valueOf(String)} convention.
     */
    public static class ValueOfString {

        public static ValueOfString valueOf(String s) {
            return new ValueOfString();
        }
    }

    /**
     * Custom class that does NOT provide a {@code valueOf(String)} method.
     */
    public static class NoValueOf {
        // intentionally empty
    }

    /**
     * Wrapper class to expose {@link java.util.ArrayList} without importing it directly.
     */
    public static class ArrayListWrapper extends java.util.ArrayList<Object> {
        // No additional behaviour; used only as a non‑buildable class reference
    }

    static Stream<Arguments> primitiveTypesProvider() {
        return Stream.of(Arguments.of(int.class), Arguments.of(boolean.class), Arguments.of(double.class), Arguments.of(long.class), Arguments.of(byte.class), Arguments.of(short.class), Arguments.of(char.class), Arguments.of(float.class));
    }

    static Stream<Arguments> javaLangClassesProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Integer.class), Arguments.of(Boolean.class), Arguments.of(Double.class), Arguments.of(Long.class));
    }

    static Stream<Arguments> valueOfConventionProvider() {
        return Stream.of(// Custom class defined above that follows the convention
        Arguments.of(ValueOfString.class), // java.lang.Boolean also has a valueOf(String) method – we still expect true
        Arguments.of(Boolean.class));
    }

//     static Stream<Arguments> enumTypesProvider() {
//         return Stream.of(Arguments.of(java.time.DayOfWeek.class), Arguments.of(SampleEnum.class));
//     }

    static Stream<Arguments> charsetTypesProvider() {
        return Stream.of(// abstract charset class
        Arguments.of(Charset.class), // concrete charset implementation
        Arguments.of(StandardCharsets.UTF_8.getClass()));
    }

    static Stream<Arguments> negativeCasesProvider() {
        return Stream.of(Arguments.of(Date.class), Arguments.of(NoValueOf.class), // wrapper for java.util.ArrayList to avoid import clash
        Arguments.of(ArrayListWrapper.class));
    }

    @Test
    void primitiveTypesReturnTrue() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(int.class), "int primitive should be buildable from a simple string");
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(boolean.class), "boolean primitive should be buildable from a simple string");
    }

    @Test
    void javaLangClassesReturnTrue() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(String.class), "java.lang.String should be buildable from a simple string");
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class), "java.lang.Integer should be buildable from a simple string");
    }

    @Test
    void classesFollowingValueOfConventionReturnTrue() {
        assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(ValueOfClass.class), "Class with a static valueOf(String) method should be buildable from a simple string");
    }

//     @Test
//     void enumTypesReturnTrue() {
//         assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(parameterClass), parameterClass.getName() + " is an enum and should be buildable");
//     }

//     @Test
//     void charsetTypesReturnTrue() {
//         assertTrue(StringToObjectConverter.canBeBuiltFromSimpleString(parameterClass), parameterClass.getName() + " should be recognised as a Charset type");
//     }

//     @Test
//     void unrelatedClassesReturnFalse() {
//         assertFalse(StringToObjectConverter.canBeBuiltFromSimpleString(parameterClass), parameterClass.getName() + " does not satisfy any accepted criteria and should return false");
//     }

    @Test
    void nullParameterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.canBeBuiltFromSimpleString(null), "Passing null should raise NullPointerException");
    }
}