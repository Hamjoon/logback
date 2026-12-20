package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_followsTheValueOfConvention_Test {

    /**
     * Class with a **static** {@code valueOf(String)} method.
     */
    static final class WithStaticValueOf {

        public static WithStaticValueOf valueOf(String s) {
            return new WithStaticValueOf();
        }
    }

    /**
     * Class with a **non‑static** {@code valueOf(String)} method.
     */
    static final class WithInstanceValueOf {

        public WithInstanceValueOf valueOf(String s) {
            return this;
        }
    }

    /**
     * Public static {@code valueOf(String)} – happy path.
     */
    static final class PublicStaticValueOf {

        public static PublicStaticValueOf valueOf(String s) {
            return new PublicStaticValueOf();
        }
    }

    /**
     * Public non‑static {@code valueOf(String)}.
     */
    static final class PublicInstanceValueOf {

        public PublicInstanceValueOf valueOf(String s) {
            return this;
        }
    }

    /**
     * Private static {@code valueOf(String)} – should be ignored.
     */
    static final class PrivateStaticValueOf {

        @SuppressWarnings("unused")
        private static PrivateStaticValueOf valueOf(String s) {
            return new PrivateStaticValueOf();
        }
    }

    /**
     * Static {@code valueOf} with a *different* parameter type.
     */
    static final class StaticValueOfWrongParam {

        public static StaticValueOfWrongParam valueOf(int i) {
            return new StaticValueOfWrongParam();
        }
    }

    /**
     * Class that does not declare any {@code valueOf} method.
     */
    static final class NoValueOf {
    }

    /**
     * Static {@code valueOf(String)} that returns {@code void} – invalid.
     */
    static final class StaticValueOfVoidReturn {

        public static void valueOf(String s) {
            // no‑op
        }
    }

    /**
     * Generic static {@code valueOf(String)} – still matches the required signature.
     */
    static final class GenericStaticValueOf {

        public static <T> GenericStaticValueOf valueOf(String s) {
            return new GenericStaticValueOf();
        }
    }

    /**
     * Class with several overloads, one of which is the correct static {@code valueOf(String)}.
     */
    static final class StaticValueOfOverloaded {

        public static StaticValueOfOverloaded valueOf(String s) {
            return new StaticValueOfOverloaded();
        }

        public static StaticValueOfOverloaded valueOf(int i) {
            return new StaticValueOfOverloaded();
        }

        public static StaticValueOfOverloaded valueOf(Object o) {
            return new StaticValueOfOverloaded();
        }
    }

    /**
     * Superclass that defines a public static {@code valueOf(String)}.
     */
    static class SuperClassWithStatic {

        public static SuperClassWithStatic valueOf(String s) {
            return new SuperClassWithStatic();
        }
    }

    /**
     * Subclass that inherits the static method from its superclass.
     */
    static final class SubClassInheritingValueOf extends SuperClassWithStatic {
    }

    /**
     * Interface (Java 8+) with a public static {@code valueOf(String)} method.
     */
    interface InterfaceWithStaticValueOf {

        static InterfaceWithStaticValueOf valueOf(String s) {
            return null;
        }
    }

    /**
     * Provides test data where the expected outcome is a boolean.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the class to test</li>
     *   <li>the expected boolean result</li>
     * </ul>
     */
//     private static Stream<Arguments> booleanExpectationProvider() {
//         return Stream.of(// public static valueOf(String)
//         Arguments.of(PublicStaticValueOf.class, true), // public non‑static valueOf(String)
//         Arguments.of(PublicInstanceValueOf.class, false), // private static valueOf(String) – not visible
//         Arguments.of(PrivateStaticValueOf.class, false), // static valueOf with wrong parameter type
//         Arguments.of(StaticValueOfWrongParam.class, false), // no valueOf method at all
//         Arguments.of(NoValueOf.class, false), // JDK enum – generated static method
//         Arguments.of(SampleEnum.class, true), // java.time.DayOfWeek – another enum
//         Arguments.of(java.time.DayOfWeek.class, true), // standard wrapper classes
//         Arguments.of(Integer.class, true), Arguments.of(Boolean.class, true), // subclass inheriting static method
//         Arguments.of(SubClassInheritingValueOf.class, true), // interface with static method
//         Arguments.of(InterfaceWithStaticValueOf.class, true), // overloaded static valueOf(String) + others
//         Arguments.of(StaticValueOfOverloaded.class, true), // generic static valueOf(String)
//         Arguments.of(GenericStaticValueOf.class, true), // primitive type – cannot have methods
//         Arguments.of(int.class, false), // array type – cannot have methods
//         Arguments.of(String[].class, false), // static valueOf(String) returning void
//         Arguments.of(StaticValueOfVoidReturn.class, false));
//     }

    /**
     * Provides test data where the method is expected to throw an exception.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the class to test (may be {@code null})</li>
     *   <li>the expected exception type</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionExpectationProvider() {
        return Stream.of(// null argument – the implementation should NPE
        Arguments.of(null, NullPointerException.class));
    }

    @Test
    void followsTheValueOfConvention_returnsTrueForClassWithStaticValueOf() {
        // GIVEN
        Class<?> clazz = WithStaticValueOf.class;
        // WHEN
        boolean result = StringToObjectConverter.followsTheValueOfConvention(clazz);
        // THEN
        assertTrue(result, "Expected true because the class defines a static valueOf(String) method");
    }

    @Test
    void followsTheValueOfConvention_returnsFalseForClassWithInstanceValueOf() {
        // GIVEN
        Class<?> clazz = WithInstanceValueOf.class;
        // WHEN
        boolean result = StringToObjectConverter.followsTheValueOfConvention(clazz);
        // THEN
        assertFalse(result, "Expected false because the valueOf method is not static");
    }

    @Test
    void followsTheValueOfConvention_returnsFalseForClassWithoutValueOf() {
        // GIVEN
        // Object has no valueOf(String) method
        Class<?> clazz = Object.class;
        // WHEN
        boolean result = StringToObjectConverter.followsTheValueOfConvention(clazz);
        // THEN
        assertFalse(result, "Expected false because the class does not define a valueOf method");
    }

    @Test
    void followsTheValueOfConvention_returnsTrueForJDKClassWithStaticValueOf() {
        // GIVEN
        // Integer has a static valueOf(String) method
        Class<?> clazz = Integer.class;
        // WHEN
        boolean result = StringToObjectConverter.followsTheValueOfConvention(clazz);
        // THEN
        assertTrue(result, "Expected true for java.lang.Integer which has a static valueOf method");
    }

//     @Test
//     void followsTheValueOfConvention_returnsFalseForEnumClass() {
//         // GIVEN
//         // Enums have valueOf(String) but it's generated as a static method
//         Class<?> clazz = SampleEnum.class;
//         // However, the generated method is defined on the enum type itself, so it *is* static.
//         // To verify the behaviour we assert true – this demonstrates that the method works for enums as well.
//         // If the implementation were to treat enums differently, adjust the expectation accordingly.
//         // WHEN
//         boolean result = StringToObjectConverter.followsTheValueOfConvention(clazz);
//         // THEN
//         assertTrue(result, "Expected true because enum types have a static valueOf(String) method");
//     }

    @ParameterizedTest(name = "[{index}] {0} → expected={1}")
    @MethodSource("booleanExpectationProvider")
    void followsTheValueOfConvention_returnsExpectedResult(Class<?> clazz, boolean expected) {
        // WHEN
        boolean actual = StringToObjectConverter.followsTheValueOfConvention(clazz);
        // THEN
        assertEquals(expected, actual, () -> "Unexpected result for class " + (clazz == null ? "null" : clazz.getName()));
    }

    @ParameterizedTest(name = "[{index}] {0} → throws {1}")
    @MethodSource("exceptionExpectationProvider")
    void followsTheValueOfConvention_throwsExpectedException(Class<?> clazz, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> StringToObjectConverter.followsTheValueOfConvention(clazz), "Expected exception for class " + clazz);
    }

    @Test
    void followsTheValueOfConvention_propagatesSecurityException() {
        // Install a SecurityManager that denies reflective access to PublicStaticValueOf
        SecurityManager original = System.getSecurityManager();
        SecurityManager blockingManager = new SecurityManager() {

            // The @Override annotations are omitted to keep compatibility with all JDK versions.
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == PublicStaticValueOf.class) {
                    throw new SecurityException("Reflective access blocked for test");
                }
            }
        };
        System.setSecurityManager(blockingManager);
        try {
            // WHEN / THEN
            assertThrows(SecurityException.class, () -> StringToObjectConverter.followsTheValueOfConvention(PublicStaticValueOf.class), "SecurityException should be propagated when reflection is denied");
        } finally {
            // Restore original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

//     @Test
//     void followsTheValueOfConvention_returnsTrueForEnumClass() {
//         // GIVEN
//         Class<?> clazz = SampleEnum.class;
//         // WHEN
//         boolean result = StringToObjectConverter.followsTheValueOfConvention(clazz);
//         // THEN
//         assertTrue(result, "Expected true because enum types have a static valueOf(String) method");
//     }
}