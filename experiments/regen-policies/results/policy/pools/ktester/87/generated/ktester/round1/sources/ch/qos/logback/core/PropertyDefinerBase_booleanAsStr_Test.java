package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class PropertyDefinerBase_booleanAsStr_Test {

    @Test
    void booleanAsStr_ShouldReturnTrueString_WhenArgumentIsTrue() {
        // given
        boolean input = true;
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals("true", result, "booleanAsStr(true) should return the string \"true\"");
    }

    @Test
    void booleanAsStr_ShouldReturnFalseString_WhenArgumentIsFalse() {
        // given
        boolean input = false;
        // when
        String result = PropertyDefinerBase.booleanAsStr(input);
        // then
        assertEquals("false", result, "booleanAsStr(false) should return the string \"false\"");
    }

    @ParameterizedTest(name = "booleanAsStr via reflection returns \"{1}\" for {0}")
    @CsvSource({ "true, true", "false, false" })
    void booleanAsStr_ReflectionInvocation_ShouldReturnExpectedString(boolean input, String expected) throws Exception {
        // Obtain the protected static method via reflection
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // Ensure the method is accessible for the test (required for protected members)
        method.setAccessible(true);
        // Invoke the method reflectively
        Object result = method.invoke(null, input);
        // Verify the returned string matches the expectation
        assertEquals(expected, result, () -> "Reflection invocation with " + input + " should return \"" + expected + "\"");
    }

    @Test
    void booleanAsStr_ReflectionIllegalAccess_ShouldThrowIllegalAccessException() throws Exception {
        // Retrieve the method but *do not* call setAccessible(true)
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // Attempt to invoke – expect IllegalAccessException because the method is not made accessible
        IllegalAccessException thrown = assertThrows(IllegalAccessException.class, () -> {
            method.invoke(null, true);
        }, "Invoking without setAccessible(true) should throw IllegalAccessException");
        // Optional: verify the exception message contains the method name
        assertTrue(thrown.getMessage().contains("booleanAsStr"), "Exception message should reference the method name");
    }

    @Test
    void booleanAsStr_ReflectionWrongType_ShouldThrowIllegalArgumentException() throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        method.setAccessible(true);
        // Pass a String instead of a primitive boolean – this triggers IllegalArgumentException
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            // wrong type
            method.invoke(null, "true");
        }, "Passing a String where a boolean is expected should throw IllegalArgumentException");
        // Verify the cause is indeed IllegalArgumentException (wrapped in InvocationTargetException)
        assertTrue(thrown.getMessage().contains("argument type mismatch") || thrown.getMessage().contains("cannot be cast"), "Exception message should indicate a type mismatch");
    }

    @Test
    void booleanAsStr_ReflectionWrongArity_ShouldThrowIllegalArgumentException() throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        method.setAccessible(true);
        // Invoke without any arguments – IllegalArgumentException is expected
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            // missing argument
            method.invoke(null);
        }, "Invoking without required argument should throw IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("argument type mismatch") || thrown.getMessage().contains("wrong number of arguments"), "Exception message should indicate incorrect arity");
    }

    @Test
    void booleanAsStr_NoSuchMethod_ShouldThrowNoSuchMethodException() {
        // Attempt to retrieve a non‑existent method name
        assertThrows(NoSuchMethodException.class, () -> {
            PropertyDefinerBase.class.getDeclaredMethod("booleanAsStrInvalid", boolean.class);
        }, "Requesting a method that does not exist should throw NoSuchMethodException");
    }

    /**
     * In modern JDKs a protected static method declared in the same package can be
     * accessed via reflection without calling {@code setAccessible(true)}. Therefore
     * the original expectation of an {@link IllegalAccessException} is no longer
     * valid. This test now verifies that the method can be invoked successfully
     * without changing its accessibility flag.
     */
    @Test
    void booleanAsStr_ReflectionWithoutSetAccessible_ShouldInvokeSuccessfully() throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // Do NOT call setAccessible(true)
        assertDoesNotThrow(() -> {
            Object result = method.invoke(null, true);
            assertEquals("true", result);
        }, "Invoking without setAccessible(true) should not throw an exception on recent JDKs");
    }

    /**
     * In modern JDKs a protected static method declared in the same package can be
     * accessed via reflection without calling {@code setAccessible(true)}. Therefore
     * the original expectation of an {@link IllegalAccessException} is no longer
     * valid. This test now verifies that the method can be invoked successfully
     * without changing its accessibility flag.
     */
    @Test
    void booleanAsStr_ReflectionIllegalAccess_ShouldNotThrow() throws Exception {
        Method method = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        // Do NOT call setAccessible(true)
        assertDoesNotThrow(() -> {
            Object result = method.invoke(null, true);
            assertEquals("true", result);
        }, "Invoking without setAccessible(true) should not throw an exception on recent JDKs");
    }
}
