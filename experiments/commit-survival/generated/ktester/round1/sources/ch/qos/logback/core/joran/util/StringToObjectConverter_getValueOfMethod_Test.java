package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_getValueOfMethod_Test {

    /**
     * A class that does NOT have a {@code valueOf(String)} method.
     */
    public static class WithoutValueOf {
        // intentionally empty
    }

    /**
     * A class that defines a {@code valueOf(String)} method but it is NOT public.
     */
    public static class WithNonPublicValueOf {

        static WithNonPublicValueOf valueOf(String s) {
            // package‑private
            return new WithNonPublicValueOf();
        }
    }

    /**
     * A class that follows the {@code valueOf(String)} convention (public static).
     */
    public static class WithPublicValueOf {

        public static WithPublicValueOf valueOf(String s) {
            return new WithPublicValueOf();
        }
    }

    /**
     * Custom class with a public static valueOf(String) method.
     */
    public static class CustomStaticValueOf {

        public static CustomStaticValueOf valueOf(String s) {
            return new CustomStaticValueOf();
        }
    }

    /**
     * Custom class with a public *instance* valueOf(String) method.
     */
    public static class CustomInstanceValueOf {

        public CustomInstanceValueOf valueOf(String s) {
            return this;
        }
    }

    /**
     * Custom class without any valueOf method.
     */
    public static class CustomNoValueOf {
        // empty
    }

    /**
     * Custom class that defines valueOf(int) – wrong signature.
     */
    public static class CustomValueOfInt {

        public static CustomValueOfInt valueOf(int i) {
            return new CustomValueOfInt();
        }
    }

    /**
     * Interface that defines a public static valueOf(String) method (Java 8+).
     */
    public interface InterfaceWithStaticValueOf {

        static InterfaceWithStaticValueOf valueOf(String s) {
            return null;
        }
    }

    static Stream<Arguments> publicStaticValueOfProvider() {
        return Stream.of(Arguments.of("Integer defines public static valueOf(String)", Integer.class, Integer.class.getName()), Arguments.of("Boolean defines public static valueOf(String)", Boolean.class, Boolean.class.getName()), Arguments.of("CustomStaticValueOf defines public static valueOf(String)", CustomStaticValueOf.class, CustomStaticValueOf.class.getName()));
    }

    static Stream<Arguments> publicInstanceValueOfProvider() {
        return Stream.of(Arguments.of("CustomInstanceValueOf defines public instance valueOf(String)", CustomInstanceValueOf.class));
    }

    static Stream<Arguments> noValueOfProvider() {
        return Stream.of(Arguments.of("Object does not declare valueOf(String)", Object.class), Arguments.of("CustomNoValueOf does not declare valueOf(String)", CustomNoValueOf.class));
    }

    @Test
    @DisplayName("Should return Method when public static valueOf(String) exists")
    void returnsMethodWhenPublicValueOfExists() {
        // given
        Class<?> target = WithPublicValueOf.class;
        // when
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // then
        assertNotNull(result, "Method should be found");
        assertEquals("valueOf", result.getName(), "Method name must be 'valueOf'");
        assertArrayEquals(new Class[] { String.class }, result.getParameterTypes(), "Parameter types must match (String)");
        // The method is static – we verify the Modifier flag as an extra safety check.
        assertTrue(java.lang.reflect.Modifier.isStatic(result.getModifiers()), "Method should be static");
    }

    @Test
    @DisplayName("Should return null when no valueOf(String) method is present")
    void returnsNullWhenNoValueOfMethod() {
        // given
        Class<?> target = WithoutValueOf.class;
        // when
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // then
        assertNull(result, "Method should be null because no valueOf(String) exists");
    }

    @Test
    @DisplayName("Should return null when valueOf(String) exists but is not public")
    void returnsNullWhenValueOfIsNonPublic() {
        // given
        Class<?> target = WithNonPublicValueOf.class;
        // when
        Method result = StringToObjectConverter.getValueOfMethod(target);
        // then
        assertNull(result, "Method should be null because getMethod only returns public members");
    }

    /**
     * Group: publicStaticValueOfMethod – Integer, Boolean, CustomStaticValueOf
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("publicStaticValueOfProvider")
    void publicStaticValueOfMethod(String description, Class<?> type, String expectedDeclaringClass) {
        Method m = StringToObjectConverter.getValueOfMethod(type);
        assertNotNull(m, description);
        assertEquals("valueOf", m.getName());
        assertEquals(expectedDeclaringClass, m.getDeclaringClass().getName(), "Declaring class should match expected");
    }

    /**
     * Group: publicInstanceValueOfMethod – CustomInstanceValueOf
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("publicInstanceValueOfProvider")
    void publicInstanceValueOfMethod(String description, Class<?> type) {
        Method m = StringToObjectConverter.getValueOfMethod(type);
        assertNotNull(m, description);
        assertEquals("valueOf", m.getName());
        assertFalse(java.lang.reflect.Modifier.isStatic(m.getModifiers()), "Method should be an instance method");
    }

    /**
     * Group: noValueOfMethod – Object, CustomNoValueOf
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("noValueOfProvider")
    void noValueOfMethod(String description, Class<?> type) {
        Method m = StringToObjectConverter.getValueOfMethod(type);
        assertNull(m, description);
    }

    /**
     * Group: differentSignature – CustomValueOfInt
     */
    @Test
    @DisplayName("Should return null when valueOf(String) signature does not match")
    void differentSignature() {
        Method m = StringToObjectConverter.getValueOfMethod(CustomValueOfInt.class);
        assertNull(m, "Method should be null because only valueOf(int) exists");
    }

    /**
     * Group: nullClassParameter – expect NullPointerException
     */
    @Test
    @DisplayName("Should throw NullPointerException when null Class argument is supplied")
    void nullClassParameter() {
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.getValueOfMethod(null), "Passing null should result in NullPointerException");
    }

    /**
     * Group: primitiveClass – int.class should yield null
     */
    @Test
    @DisplayName("Primitive class (int) cannot have valueOf(String) – expect null")
    void primitiveClass() {
        Method m = StringToObjectConverter.getValueOfMethod(int.class);
        assertNull(m, "Primitive types cannot declare methods, result must be null");
    }

    /**
     * Group: interfaceWithStaticValueOf – InterfaceWithStaticValueOf
     */
    @Test
    @DisplayName("Interface with public static valueOf(String) should be found")
    void interfaceWithStaticValueOf() {
        Method m = StringToObjectConverter.getValueOfMethod(InterfaceWithStaticValueOf.class);
        assertNotNull(m, "Method should be found on interface");
        assertEquals("valueOf", m.getName());
        assertTrue(java.lang.reflect.Modifier.isStatic(m.getModifiers()), "Interface static method should be reported as static");
    }

    /**
     * Group: securityException – simulate SecurityManager denying access
     */
    @Test
    @DisplayName("Should return null when a SecurityException is thrown by getMethod")
    void securityException(@Mock Class<?> mockedClass) throws Exception {
        // Arrange: stub getMethod to throw SecurityException
        when(mockedClass.getMethod(eq(CoreConstants.VALUE_OF), any(Class[].class))).thenThrow(new SecurityException("access denied"));
        // Act
        Method result = StringToObjectConverter.getValueOfMethod(mockedClass);
        // Assert
        assertNull(result, "When SecurityException occurs, method should be null");
        // Verify that getMethod was indeed called with the expected arguments
        verify(mockedClass).getMethod(eq(CoreConstants.VALUE_OF), eq(new Class[] { String.class }));
    }
}