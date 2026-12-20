package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// No mocks are required but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class BeanUtil_isAdder_Test {

    /* --------------------------------------------------------------------- */
    private static class Sample {

        // valid adder: one parameter, void return, name starts with "add"
        public void addItem(String item) {
        }

        // invalid – wrong prefix
        public void insertItem(String item) {
        }

        // invalid – more than one parameter
        public void addMultiple(String a, String b) {
        }

        // invalid – non‑void return type
        public String addAndReturn(String item) {
            return item;
        }

        // invalid – zero parameters
        public void addNothing() {
        }
    }

    /* --------------------------------------------------------------------- */
    private static class TestBean {

        // zero parameters – should NOT be recognised as an adder
        public void noParams() {
        }

        // two parameters – should NOT be recognised as an adder
        public void twoParams(String a, String b) {
        }

        // one parameter but non‑void return – should NOT be recognised as an adder
        public String singleParamNonVoid(String a) {
            return a;
        }

        // valid adder – one parameter, void return, name starts with "add"
        public void addItem(String a) {
        }

        // correct signature but wrong prefix – should NOT be recognised as an adder
        public void setItem(String a) {
        }

        // name starts with capital "Add" – case‑sensitive check must fail
        public void AddItem(String a) {
        }
    }

    /**
     * Supplies {@link Method} instances together with the expected result
     * and a short description for each test case defined in the JSON spec.
     */
    private static Stream<Arguments> adderMethodProvider() throws NoSuchMethodException {
        return Stream.of(// Method has zero parameters → first branch (parameterCount != 1) returns false.
        Arguments.of(TestBean.class.getMethod("noParams"), false, "Method has zero parameters – should return false"), // Method has two parameters → first branch (parameterCount != 1) returns false.
        Arguments.of(TestBean.class.getMethod("twoParams", String.class, String.class), false, "Method has two parameters – should return false"), // Method has exactly one parameter but returns a non‑void type – second branch returns false.
        Arguments.of(TestBean.class.getMethod("singleParamNonVoid", String.class), false, "One parameter but non‑void return – should return false"), // Valid adder – all checks pass, returns true.
        Arguments.of(TestBean.class.getMethod("addItem", String.class), true, "Valid adder (one param, void return, name starts with \"add\") – should return true"), // One parameter, void return, but name does not start with "add" – final return false.
        Arguments.of(TestBean.class.getMethod("setItem", String.class), false, "Correct signature but wrong prefix – should return false"), // Name starts with capital "Add" – case‑sensitive check fails.
        Arguments.of(TestBean.class.getMethod("AddItem", String.class), false, "Method name starts with capital \"Add\" – should return false"));
    }

    @Test
    void whenMethodIsValidAdder_thenReturnsTrue() throws NoSuchMethodException {
        Method method = Sample.class.getMethod("addItem", String.class);
        assertTrue(BeanUtil.isAdder(method), "Method that matches the adder contract should be recognised as an adder");
    }

    @Test
    void whenMethodNameDoesNotStartWithAdd_thenReturnsFalse() throws NoSuchMethodException {
        Method method = Sample.class.getMethod("insertItem", String.class);
        assertFalse(BeanUtil.isAdder(method), "Method with correct signature but wrong prefix must not be considered an adder");
    }

    @Test
    void whenMethodHasMoreThanOneParameter_thenReturnsFalse() throws NoSuchMethodException {
        Method method = Sample.class.getMethod("addMultiple", String.class, String.class);
        assertFalse(BeanUtil.isAdder(method), "Method with more than one parameter must not be considered an adder");
    }

    @Test
    void whenMethodReturnTypeIsNotVoid_thenReturnsFalse() throws NoSuchMethodException {
        Method method = Sample.class.getMethod("addAndReturn", String.class);
        assertFalse(BeanUtil.isAdder(method), "Method returning a value must not be considered an adder");
    }

    @Test
    void whenMethodHasNoParameters_thenReturnsFalse() throws NoSuchMethodException {
        Method method = Sample.class.getMethod("addNothing");
        assertFalse(BeanUtil.isAdder(method), "Method without parameters must not be considered an adder");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("adderMethodProvider")
    void isAdder_branchCoverage(Method method, boolean expected, String description) {
        // Act
        boolean actual = BeanUtil.isAdder(method);
        // Assert
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void isAdder_nullArgument_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> BeanUtil.isAdder(null), "Passing null should result in a NullPointerException");
    }
}
