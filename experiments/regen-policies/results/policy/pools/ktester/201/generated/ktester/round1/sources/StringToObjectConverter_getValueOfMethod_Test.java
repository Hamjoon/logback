package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_getValueOfMethod_Test {

    /**
     * A simple class that declares a private static {@code valueOf(String)} method.
     * The method is intentionally private to verify that {@link StringToObjectConverter#getValueOfMethod}
     * does not expose it.
     */
    private static final class PrivateValueOf {

        @SuppressWarnings("unused")
        private static PrivateValueOf valueOf(String s) {
            return new PrivateValueOf();
        }
    }

    /**
     * Class with a public **instance** (non‑static) {@code valueOf(String)} method.
     */
    private static final class InstanceValueOf {

        @SuppressWarnings("unused")
        public InstanceValueOf valueOf(String s) {
            return this;
        }
    }

    /**
     * Superclass that defines a public static {@code valueOf(String)} method.
     */
    private static class BaseWithValueOf {

        @SuppressWarnings("unused")
        public static BaseWithValueOf valueOf(String s) {
            return new BaseWithValueOf();
        }
    }

    /**
     * Subclass that does not declare {@code valueOf(String)} but inherits it
     * from {@link BaseWithValueOf}.
     */
    private static final class SubClassInheritingValueOf extends BaseWithValueOf {
        // No additional members
    }

    /**
     * Class that defines a {@code valueOf(CharSequence)} method – the parameter type
     * does not match the required {@code String}, therefore the utility method
     * should return {@code null}.
     */
    private static final class ValueOfCharSequence {

        @SuppressWarnings("unused")
        public static ValueOfCharSequence valueOf(CharSequence cs) {
            return new ValueOfCharSequence();
        }
    }

    private static Stream<Arguments> provideTypesWithPublicStaticValueOf() {
        return Stream.of(// Integer.valueOf(String)
        Arguments.of(Integer.class), // Boolean.valueOf(String)
        Arguments.of(Boolean.class));
    }

    private static Stream<Arguments> provideTypesWithoutValueOf() {
        return Stream.of(// no valueOf at all
        Arguments.of(Object.class), // no valueOf at all
        Arguments.of(java.util.Date.class));
    }

    @Test
    void returnsMethodWhenPublicStaticValueOfExists() {
        // GIVEN a class that provides a public static valueOf(String) method
        // Integer has public static Integer valueOf(String)
        Class<?> target = Integer.class;
        // WHEN the utility method is invoked
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN a non‑null Method representing Integer.valueOf(String) is returned
        assertNotNull(result, "Expected a Method object, but got null");
        assertEquals("valueOf", result.getName());
        assertEquals(Integer.class, result.getReturnType());
        assertTrue(java.lang.reflect.Modifier.isStatic(result.getModifiers()));
    }

    @Test
    void returnsNullWhenNoValueOfMethodIsPresent() {
        // GIVEN a class that does not declare a valueOf(String) method
        Class<?> target = Object.class;
        // WHEN the utility method is invoked
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN null is returned because Object has no such method
        assertNull(result, "Expected null for a class without a public static valueOf(String) method");
    }

    @Test
    void returnsNullWhenValueOfIsNotPublic() {
        // GIVEN a class that defines a private static valueOf(String) method
        Class<?> target = PrivateValueOf.class;
        // WHEN the utility method is invoked
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN null is returned because getMethod only finds public methods
        assertNull(result, "Expected null for a class with a non‑public valueOf(String) method");
    }

    @Test
    void returnsMethodWhenInstanceValueOfExists() {
        // GIVEN a class with a public instance method valueOf(String)
        Class<?> target = InstanceValueOf.class;
        // WHEN
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN
        assertNotNull(result, "Expected a Method object for the instance method");
        assertEquals("valueOf", result.getName());
        assertEquals(String.class, result.getParameterTypes()[0]);
        assertFalse(Modifier.isStatic(result.getModifiers()), "Method should be an instance method");
    }

    @Test
    void returnsMethodWhenInheritedStaticValueOfExists() {
        // GIVEN a subclass that inherits a public static valueOf(String) from its superclass
        Class<?> target = SubClassInheritingValueOf.class;
        // WHEN
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN
        assertNotNull(result, "Expected a Method object inherited from the superclass");
        assertEquals("valueOf", result.getName());
        assertEquals(String.class, result.getParameterTypes()[0]);
        assertTrue(Modifier.isStatic(result.getModifiers()), "Inherited method should be static");
        assertEquals(BaseWithValueOf.class, result.getDeclaringClass(), "Method should be declared in the superclass");
    }

    @Test
    void throwsNullPointerExceptionWhenTypeIsNull() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.getValueOfMethod(null), "Passing null should result in NullPointerException");
    }

    @Test
    void returnsNullForPrimitiveTypeArgument() {
        // GIVEN primitive type
        Class<?> target = int.class;
        // WHEN
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN
        assertNull(result, "Primitive types cannot have methods; expected null");
    }

    @Test
    void returnsNullForArrayTypeArgument() {
        // GIVEN array type
        Class<?> target = String[].class;
        // WHEN
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN
        assertNull(result, "Array classes do not declare valueOf(String); expected null");
    }

    @Test
    void returnsNullWhenValueOfHasDifferentParameterType() {
        // GIVEN a class that defines valueOf(CharSequence) instead of valueOf(String)
        Class<?> target = ValueOfCharSequence.class;
        // WHEN
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // THEN
        assertNull(result, "Method with non‑String parameter should not be found; expected null");
    }

    @Test
    void returnsNullWhenSecurityExceptionIsThrown(@Mock Class<?> mockedClass) throws Exception {
        // GIVEN a mock Class that throws SecurityException on getMethod(...)
        when(mockedClass.getMethod(eq(CoreConstants.VALUE_OF), any(Class[].class))).thenThrow(new SecurityException("Simulated security restriction"));
        // WHEN
        Method result = StringToObjectConverter.getValueOfMethod(mockedClass);
        // THEN
        assertNull(result, "SecurityException should be caught and result in null");
    }
}