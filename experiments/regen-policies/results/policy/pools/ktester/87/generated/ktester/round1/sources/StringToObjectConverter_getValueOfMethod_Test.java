package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.security.Permission;
import ch.qos.logback.core.CoreConstants;

class StringToObjectConverter_getValueOfMethod_Test {

    // Helper class used in the third test case
    static class NonPublicValueOf {

        // package‑private (default) visibility static method
        static NonPublicValueOf valueOf(String s) {
            return new NonPublicValueOf();
        }
    }

    /**
     * Sample class that defines a public static {@code valueOf(String)} method.
     */
    public static class SampleWithValueOf {

        public static SampleWithValueOf valueOf(String s) {
            return new SampleWithValueOf();
        }
    }

    /**
     * Sample class that does NOT define any {@code valueOf} method.
     */
    public static class SampleWithoutValueOf {
        // No valueOf method.
    }

    /**
     * Sample class that defines a private static {@code valueOf(String)} method.
     */
    public static class SamplePrivateValueOf {

        private static SamplePrivateValueOf valueOf(String s) {
            return new SamplePrivateValueOf();
        }
    }

    /**
     * Sample class that defines a public static {@code valueOf(int)} method (wrong parameter type).
     */
    public static class SampleIntValueOf {

        public static SampleIntValueOf valueOf(int i) {
            return new SampleIntValueOf();
        }
    }

    /**
     * Sample class that overloads {@code valueOf}: one with String, one with int.
     */
    public static class SampleOverloadedValueOf {

        public static SampleOverloadedValueOf valueOf(String s) {
            return new SampleOverloadedValueOf();
        }

        public static SampleOverloadedValueOf valueOf(int i) {
            return new SampleOverloadedValueOf();
        }
    }

    @Test
    void returnsMethodWhenPublicStaticValueOfExists() {
        // GIVEN a class that defines a public static valueOf(String) method (Integer)
        Class<?> target = Integer.class;
        // WHEN we ask the converter for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN a non‑null Method is returned with the expected signature
        assertNotNull(method, "Method should not be null for Integer");
        assertEquals("valueOf", method.getName(), "Method name should be 'valueOf'");
        assertArrayEquals(new Class<?>[] { String.class }, method.getParameterTypes(), "Parameter type should be a single String");
        assertTrue(java.lang.reflect.Modifier.isStatic(method.getModifiers()), "Method should be static");
    }

    @Test
    void returnsNullWhenNoValueOfMethodPresent() {
        // GIVEN a class that does not define a valueOf(String) method
        Class<?> target = SampleWithoutValueOf.class;
        // WHEN we ask the converter for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN the result should be null
        assertNull(method, "Method should be null for SampleWithoutValueOf");
    }

    @Test
    void returnsNullWhenValueOfIsNotPublic() {
        // GIVEN a class that defines a private static valueOf(String) method
        Class<?> target = SamplePrivateValueOf.class;
        // WHEN we ask the converter for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN the result should be null because getMethod only returns public methods
        assertNull(method, "Method should be null when valueOf is not public");
    }

    @Test
    @DisplayName("Class with valueOf having non‑String parameter")
    void returnsNullWhenValueOfHasWrongParameterType() {
        // GIVEN a class that defines a public static valueOf(int) method only
        Class<?> target = SampleIntValueOf.class;
        // WHEN we ask the converter for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN the result should be null because the signature does not match (String)
        assertNull(method, "Method should be null when valueOf does not accept a String");
    }

    @Test
    @DisplayName("Class with overloaded valueOf methods")
    void returnsStringOverloadWhenMultipleValueOfExist() {
        // GIVEN a class that provides both valueOf(String) and valueOf(int)
        Class<?> target = SampleOverloadedValueOf.class;
        // WHEN we ask the converter for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN the returned method must be the one taking a String argument
        assertNotNull(method, "Method should not be null for overloaded class");
        assertEquals("valueOf", method.getName(), "Method name should be 'valueOf'");
        assertArrayEquals(new Class<?>[] { String.class }, method.getParameterTypes(), "Returned overload must accept a single String");
    }

    @Test
    @DisplayName("Null type argument")
    void throwsNullPointerExceptionWhenTypeIsNull() {
        // GIVEN a null argument
        Class<?> target = null;
        // WHEN we invoke the method, THEN a NullPointerException propagates
        assertThrows(NullPointerException.class, () -> StringToObjectConverter.getValueOfMethod(target), "Calling with null should throw NullPointerException");
    }

    @Test
    @DisplayName("Primitive type argument")
    void returnsNullWhenPrimitiveTypeProvided() {
        // GIVEN a primitive type (int.class)
        Class<?> target = int.class;
        // WHEN we ask for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN result should be null (NoSuchMethodException is caught)
        assertNull(method, "Method should be null for primitive type int");
    }

    @Test
    @DisplayName("Inherited valueOf method (Integer)")
    void returnsMethodForStandardLibraryClass() {
        // GIVEN the standard Integer class which defines public static valueOf(String)
        Class<?> target = Integer.class;
        // WHEN we ask the converter for the method
        Method method = StringToObjectConverter.getValueOfMethod(target);
        // THEN a valid Method is returned
        assertNotNull(method, "Method should not be null for Integer");
        assertEquals("valueOf", method.getName());
        assertArrayEquals(new Class<?>[] { String.class }, method.getParameterTypes());
        assertTrue(Modifier.isStatic(method.getModifiers()));
    }

    @Test
    @DisplayName("SecurityException during method lookup")
    void returnsNullWhenSecurityManagerBlocksReflection() {
        // Install a SecurityManager that throws SecurityException for reflective member access
        SecurityManager originalSm = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            // Removed @Override to avoid compilation issues on newer JDKs
            public void checkMemberAccess(Class<?> clazz, int which) {
                throw new SecurityException("Access denied by test SecurityManager");
            }

            // Removed @Override to avoid compilation issues on newer JDKs
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        try {
            // GIVEN a class that would otherwise have a public static valueOf(String)
            Class<?> target = SampleWithValueOf.class;
            // WHEN we ask the converter for the method
            Method method = StringToObjectConverter.getValueOfMethod(target);
            // THEN the implementation catches the SecurityException and returns null
            assertNull(method, "Method should be null when SecurityException is thrown");
        } finally {
            // Restore original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(originalSm);
        }
    }

    @Test
    @DisplayName("Null CoreConstants.VALUE_OF constant")
    void throwsNullPointerExceptionWhenCoreConstantsValueOfIsNull() throws Exception {
        // Save original value
        Field valueOfField = CoreConstants.class.getDeclaredField("VALUE_OF");
        valueOfField.setAccessible(true);
        String original = (String) valueOfField.get(null);
        // Set the static final field to null via reflection
        // (remove final modifier for the duration of the test)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(valueOfField, valueOfField.getModifiers() & ~Modifier.FINAL);
        valueOfField.set(null, null);
        try {
            // GIVEN a class with a proper valueOf method
            Class<?> target = SampleWithValueOf.class;
            // WHEN we invoke the method, THEN a NullPointerException propagates
            assertThrows(NullPointerException.class, () -> StringToObjectConverter.getValueOfMethod(target), "Null CoreConstants.VALUE_OF should cause NullPointerException");
        } finally {
            // Restore original constant value and modifiers
            valueOfField.set(null, original);
            modifiersField.setInt(valueOfField, valueOfField.getModifiers() | Modifier.FINAL);
        }
    }
}
