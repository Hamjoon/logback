package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.*;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CharsetDecoder;

class StringToObjectConverter_canBeBuiltFromSimpleString_Test {

    /**
     * Simple class that follows the valueOf(String) convention.
     */
    public static class ClassWithValueOf {

        public static ClassWithValueOf valueOf(String s) {
            return new ClassWithValueOf();
        }
    }

    /**
     * Class that does not satisfy any of the supported criteria.
     */
    public static class CustomClass {
        // No static valueOf, not an enum, not in java.lang, not primitive, not Charset.
    }

    /**
     * Custom class that defines a static valueOf(String) method (different name is allowed).
     */
    public static class MyValueOf {

        public static MyValueOf valueOf(String s) {
            return new MyValueOf();
        }
    }

    /**
     * Subclass of {@link Charset} to test the isOfTypeCharset branch.
     */
    public static class MyCharset extends Charset {

        protected MyCharset() {
            // Charset expects a String[] for aliases; provide an empty array.
            super("MyCharset", new String[0]);
        }

        @Override
        public boolean contains(Charset cs) {
            return false;
        }

        @Override
        public CharsetEncoder newEncoder() {
            throw new UnsupportedOperationException();
        }

        @Override
        public CharsetDecoder newDecoder() {
            throw new UnsupportedOperationException();
        }
    }

    static Stream<Arguments> primitiveTypesProvider() {
        return Stream.of(Arguments.of("int primitive should be buildable", int.class, true), Arguments.of("boolean primitive should be buildable", boolean.class, true), Arguments.of("double primitive should be buildable", double.class, true), Arguments.of("char primitive should be buildable", char.class, true), Arguments.of("long primitive should be buildable", long.class, true), Arguments.of("void primitive should be buildable", void.class, true));
    }

    static Stream<Arguments> javaLangClassesProvider() {
        return Stream.of(Arguments.of("java.lang.String should be buildable", String.class, true), Arguments.of("java.lang.Integer should be buildable", Integer.class, true), Arguments.of("java.lang.Object should be buildable", Object.class, true), Arguments.of("java.lang.Void should be buildable", Void.class, true), Arguments.of("java.lang.Thread should be buildable", Thread.class, true));
    }

    static Stream<Arguments> valueOfConventionProvider() {
        return Stream.of(Arguments.of("java.math.BigInteger follows valueOf(String)", java.math.BigInteger.class, true), Arguments.of("java.time.LocalDate follows valueOf convention via parse", LocalDate.class, true), Arguments.of("custom ClassWithValueOf follows valueOf convention", ClassWithValueOf.class, true), Arguments.of("custom MyValueOf follows valueOf convention", MyValueOf.class, true));
    }

//     static Stream<Arguments> enumTypesProvider() {
//         return Stream.of(Arguments.of("java.time.DayOfWeek enum should be buildable", DayOfWeek.class, true), Arguments.of("custom SampleEnum should be buildable", SampleEnum.class, true));
//     }

    static Stream<Arguments> charsetTypesProvider() {
        return Stream.of(Arguments.of("java.nio.charset.Charset should be buildable", Charset.class, true), Arguments.of("custom subclass of Charset should be buildable", MyCharset.class, true));
    }

    static Stream<Arguments> nonBuildableTypesProvider() {
        return Stream.of(Arguments.of("custom class without any rule should be false", CustomClass.class, false), Arguments.of("array of primitives should be false", int[].class, false), Arguments.of("array of java.lang.String should be false (array's package is null)", String[].class, false), Arguments.of("java.util.List interface should be false", List.class, false));
    }

    @Test
    void primitiveTypesAreSupported() {
        // GIVEN a primitive type
        Class<?> primitive = int.class;
        // WHEN we ask if it can be built from a simple string
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(primitive);
        // THEN the answer is true
        assertTrue(result, "Primitive types should be buildable from a simple string");
    }

    @Test
    void javaLangClassesAreSupported() {
        // GIVEN a class from java.lang package
        Class<?> javaLangClass = String.class;
        // WHEN we ask if it can be built from a simple string
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(javaLangClass);
        // THEN the answer is true
        assertTrue(result, "Classes from java.lang should be buildable from a simple string");
    }

    @Test
    void classesFollowingValueOfConventionAreSupported() {
        // GIVEN a class that follows the valueOf(String) convention
        Class<?> valueOfClass = ClassWithValueOf.class;
        // WHEN we ask if it can be built from a simple string
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(valueOfClass);
        // THEN the answer is true
        assertTrue(result, "Classes with a static valueOf(String) method should be buildable");
    }

//     @Test
//     void enumTypesAreSupported() {
//         // GIVEN an enum type
//         Class<?> enumClass = SampleEnum.class;
//         // WHEN we ask if it can be built from a simple string
//         boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(enumClass);
//         // THEN the answer is true
//         assertTrue(result, "Enum types should be buildable from a simple string");
//     }

    @Test
    void charsetTypeIsSupported() {
        // GIVEN the java.nio.charset.Charset class
        Class<?> charsetClass = Charset.class;
        // WHEN we ask if it can be built from a simple string
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(charsetClass);
        // THEN the answer is true
        assertTrue(result, "Charset type should be buildable from a simple string");
    }

    @Test
    void unrelatedClassesAreNotSupported() {
        // GIVEN a custom class that does not meet any of the criteria
        Class<?> customClass = CustomClass.class;
        // WHEN we ask if it can be built from a simple string
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(customClass);
        // THEN the answer is false
        assertFalse(result, "Classes that do not satisfy any rule should not be buildable");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("javaLangClassesProvider")
    void javaLangPackageClassesAreSupported(String description, Class<?> clazz, boolean expected) {
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(clazz);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("valueOfConventionProvider")
    void valueOfConventionClassesAreSupported(String description, Class<?> clazz, boolean expected) {
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(clazz);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("charsetTypesProvider")
    void charsetTypesAreSupported(String description, Class<?> clazz, boolean expected) {
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(clazz);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonBuildableTypesProvider")
    void nonBuildableTypesReturnFalse(String description, Class<?> clazz, boolean expected) {
        boolean result = StringToObjectConverter.canBeBuiltFromSimpleString(clazz);
        assertEquals(expected, result, description);
    }

    @Test
    void nullInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.canBeBuiltFromSimpleString(null), "Passing null should result in NullPointerException");
    }
}