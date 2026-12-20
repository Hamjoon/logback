package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_followsTheValueOfConvention_Test {

    /**
     * A class that defines a **non‑static** valueOf(String) method.
     * Because the method is not static, the convention is not followed and the
     * method under test should return {@code false}.
     */
    static class NonStaticValueOf {

        public NonStaticValueOf valueOf(String s) {
            return this;
        }
    }

    /**
     * Public static valueOf(String) – should be recognised as true.
     */
    static class StaticValueOf {

        public static StaticValueOf valueOf(String s) {
            return new StaticValueOf();
        }
    }

    /**
     * Instance (non‑static) valueOf(String) – should be false.
     */
    static class InstanceValueOf {

        public InstanceValueOf valueOf(String s) {
            return this;
        }
    }

    /**
     * Protected static valueOf(String) – JSON expects false.
     */
    static class ProtectedStaticValueOf {

        protected static ProtectedStaticValueOf valueOf(String s) {
            return new ProtectedStaticValueOf();
        }
    }

    /**
     * No valueOf method at all – should be false.
     */
    static class NoValueOf {
        // intentionally empty
    }

    /**
     * Public static valueOf(String) returning a primitive int – should be true.
     */
    static class StaticValueOfReturnsInt {

        public static int valueOf(String s) {
            return 0;
        }
    }

    /**
     * Public static valueOf(CharSequence) – wrong parameter type, should be false.
     */
    static class StaticValueOfCharSequence {

        public static StaticValueOfCharSequence valueOf(CharSequence cs) {
            return new StaticValueOfCharSequence();
        }
    }

    /**
     * Two static overloads, one of which matches the convention.
     */
    static class OverloadedValueOf {

        public static OverloadedValueOf valueOf(String s) {
            return new OverloadedValueOf();
        }

        public static OverloadedValueOf valueOf(int i) {
            return new OverloadedValueOf();
        }
    }

    /**
     * Private static valueOf(String) – should be false because it is not public.
     */
    static class PrivateStaticValueOf {

        private static PrivateStaticValueOf valueOf(String s) {
            return new PrivateStaticValueOf();
        }
    }

    /**
     * Test data for cases that must return {@code true}.
     */
//     static Stream<Arguments> trueCases() {
//         return Stream.of(// Standard JDK classes
//         arguments(Integer.class, "java.lang.Integer has static valueOf(String)"), arguments(Boolean.class, "java.lang.Boolean has static valueOf(String)"), // Custom class with static valueOf
//         arguments(StaticValueOf.class, "Custom class with public static valueOf(String)"), // Static valueOf returning primitive int
//         arguments(StaticValueOfReturnsInt.class, "Static valueOf returning int is still considered static"), // Overloaded static valueOf (String version present)
//         arguments(OverloadedValueOf.class, "Overloaded static valueOf with a String overload"), // Enum type
//         arguments(SampleEnum.class, "Enum types implicitly provide a static valueOf(String)"));
//     }

    /**
     * Test data for cases that must return {@code false}.
     */
    static Stream<Arguments> falseCases() {
        return Stream.of(// Non‑static valueOf
        arguments(InstanceValueOf.class, "Instance (non‑static) valueOf should be false"), // Protected static valueOf – not public
        arguments(ProtectedStaticValueOf.class, "Protected static valueOf is not public, expected false"), // No valueOf method
        arguments(NoValueOf.class, "Class without any valueOf method"), // Static valueOf with wrong parameter type
        arguments(StaticValueOfCharSequence.class, "Static valueOf with CharSequence parameter is not a match"), // Primitive type
        arguments(int.class, "Primitive types have no methods"), // Array type
        arguments(String[].class, "Array classes cannot declare valueOf"), // Private static valueOf – not public
        arguments(PrivateStaticValueOf.class, "Private static valueOf should not be detected"));
    }

    /**
     * Test data for cases that must throw an exception.
     */
    static Stream<Arguments> exceptionCases() {
        return Stream.of(// Null argument – expected NPE according to the spec
        arguments(null, NullPointerException.class, "null Class reference should cause NPE"), // Security manager blocking reflective access – expect SecurityException
        arguments(StaticValueOf.class, SecurityException.class, "SecurityManager blocks reflective access"));
    }

    @Test
    void returnsTrueWhenClassHasStaticValueOfMethod() {
        // Integer has a public static valueOf(String) method, so the convention is met.
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Integer.class), "Expected true for java.lang.Integer which has a static valueOf method");
        // Our own test class with a static valueOf method should also return true.
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(StaticValueOf.class), "Expected true for class with static valueOf method");
    }

    @Test
    void returnsFalseWhenClassHasNonStaticValueOfMethod() {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NonStaticValueOf.class), "Expected false because valueOf method is not static");
    }

    @Test
    void returnsFalseWhenClassHasNoValueOfMethod() {
        // java.lang.Object does not declare a valueOf method.
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(Object.class), "Expected false for class without a valueOf method");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("trueCases")
    void shouldReturnTrueWhenConventionIsMet(Class<?> clazz, String description) {
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(clazz), () -> "Expected true for " + description);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("falseCases")
    void shouldReturnFalseWhenConventionIsNotMet(Class<?> clazz, String description) {
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(clazz), () -> "Expected false for " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCases")
    void shouldPropagateExpectedException(Class<?> clazz, Class<? extends Throwable> expectedException, String description) {
        // Special handling for the SecurityManager scenario
        if (expectedException == SecurityException.class) {
            // Install a restrictive SecurityManager that denies reflective access.
            SecurityManager original = System.getSecurityManager();
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Disallow reflective access to suppressAccessChecks.
                    if ("suppressAccessChecks".equals(perm.getName())) {
                        throw new SecurityException("Reflective access blocked by test SecurityManager");
                    }
                }

                // Some JDK versions treat this method as non‑overridable; we simply provide it.
                public void checkMemberAccess(Class<?> cls, int which) {
                    throw new SecurityException("Member access blocked by test SecurityManager");
                }
            });
            try {
                assertThrows(expectedException, () -> StringToObjectConverter.followsTheValueOfConvention(clazz), () -> "Expected " + expectedException.getSimpleName() + " for " + description);
            } finally {
                // Restore the original SecurityManager to avoid side‑effects on other tests.
                System.setSecurityManager(original);
            }
        } else {
            // For NullPointerException we simply invoke the method with null.
            assertThrows(expectedException, () -> StringToObjectConverter.followsTheValueOfConvention(clazz), () -> "Expected " + expectedException.getSimpleName() + " for " + description);
        }
    }
}