package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isAdder_Test {

    /**
     * A class with a proper adder method.
     */
    static class ValidAdder {

        public void addItem(String item) {
            /* no‑op */
        }
    }

    /**
     * A class with a method that has no parameters.
     */
    static class NoParam {

        public void addItem() {
            /* no‑op */
        }
    }

    /**
     * A class with a method that has two parameters.
     */
    static class TwoParams {

        public void addItem(String a, int b) {
            /* no‑op */
        }
    }

    /**
     * A class with a method that returns a non‑void type.
     */
    static class NonVoidReturn {

        public int addItem(String item) {
            return 0;
        }
    }

    /**
     * A class with a method whose name does not start with "add".
     */
    static class WrongName {

        public void setItem(String item) {
            /* no‑op */
        }
    }

    /**
     * A class with a method named exactly "add".
     */
    static class ExactAdd {

        public void add(String item) {
            /* no‑op */
        }
    }

    /* --------------------------------------------------------------------- */
    static class TestBean {

        // ----- Positive cases ------------------------------------------------
        public void addItem(String item) {
            /* no‑op */
        }

        public void add(int value) {
            /* no‑op */
        }

        public void adder(Object obj) {
            /* no‑op */
        }

        // ----- Negative cases ------------------------------------------------
        public void addNothing() {
            /* no‑op */
        }

        public void addTwo(String a, int b) {
            /* no‑op */
        }

        public String addAndReturn(String item) {
            return item;
        }

        public void setItem(String item) {
            /* no‑op */
        }

        // capital “A”
        public void AddItem(String item) {
            /* no‑op */
        }

        // ----- Additional positive cases ------------------------------------
        public static void addStatic(String item) {
            /* no‑op */
        }

        public void addItems(String... items) {
            /* no‑op */
        }
    }

    /* --------------------------------------------------------------------- */
    static class BeanUtilTestHelper {

        /**
         * Retrieves a {@link Method} from {@code clazz} with the given name
         * and parameter types.  If {@code parameterTypes} is empty the method
         * without parameters is looked up.
         */
        static Method getMethod(Class<?> clazz, String name, Class<?>... parameterTypes) {
            try {
                return clazz.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException e) {
                throw new IllegalArgumentException("Method not found: " + name + " in " + clazz.getName(), e);
            }
        }
    }

    /**
     * Positive Cases – valid adder methods.
     */
    static Stream<Arguments> positiveAdderMethods() {
        return Stream.of(// method, expected result
        Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "addItem", String.class), true, "Method is void, has exactly one parameter, and name starts with \"add\""), Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "add", int.class), true, "Method name is exactly \"add\", has one int parameter, returns void"), Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "adder", Object.class), true, "Method name starts with the prefix \"add\" (\"adder\"), one parameter, void return"), Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "addStatic", String.class), true, "Static method with void return, one parameter, name starting with \"add\""), Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "addItems", String[].class), true, "Varargs method represented as a single array parameter"));
    }

    /**
     * Negative Cases – incorrect parameter count.
     */
    static Stream<Arguments> negativeParameterCount() {
        return Stream.of(Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "addNothing"), false, "Zero parameters – should not be identified as an adder"), Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "addTwo", String.class, int.class), false, "Two parameters – should not be identified as an adder"));
    }

    /**
     * Negative Cases – incorrect return type.
     */
    static Stream<Arguments> negativeReturnType() {
        return Stream.of(Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "addAndReturn", String.class), false, "Non‑void return type – should not be identified as an adder"));
    }

    /**
     * Negative Cases – incorrect method name.
     */
    static Stream<Arguments> negativeMethodName() {
        return Stream.of(Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "setItem", String.class), false, "Name does not start with \"add\""), Arguments.of(BeanUtilTestHelper.getMethod(TestBean.class, "AddItem", String.class), false, "Capitalised \"Add\" – case‑sensitive mismatch"));
    }

    @Test
    void shouldReturnTrueForValidAdder() throws Exception {
        Method method = ValidAdder.class.getMethod("addItem", String.class);
        assertTrue(BeanUtil.isAdder(method), "Method with one parameter, void return type and name starting with 'add' should be recognised as an adder");
    }

    @Test
    void shouldReturnFalseWhenParameterCountIsZero() throws Exception {
        Method method = NoParam.class.getMethod("addItem");
        assertFalse(BeanUtil.isAdder(method), "Method with zero parameters must not be considered an adder");
    }

    @Test
    void shouldReturnFalseWhenParameterCountIsMoreThanOne() throws Exception {
        Method method = TwoParams.class.getMethod("addItem", String.class, int.class);
        assertFalse(BeanUtil.isAdder(method), "Method with more than one parameter must not be considered an adder");
    }

    @Test
    void shouldReturnFalseWhenReturnTypeIsNotVoid() throws Exception {
        Method method = NonVoidReturn.class.getMethod("addItem", String.class);
        assertFalse(BeanUtil.isAdder(method), "Method that does not return void must not be considered an adder");
    }

    @Test
    void shouldReturnFalseWhenMethodNameDoesNotStartWithAdd() throws Exception {
        Method method = WrongName.class.getMethod("setItem", String.class);
        assertFalse(BeanUtil.isAdder(method), "Method whose name does not start with 'add' must not be considered an adder");
    }

    @Test
    void shouldReturnTrueWhenMethodNameIsExactlyAdd() throws Exception {
        Method method = ExactAdd.class.getMethod("add", String.class);
        assertTrue(BeanUtil.isAdder(method), "Method named exactly 'add' with correct signature should be recognised as an adder");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("positiveAdderMethods")
    void shouldIdentifyValidAdderMethods(Method method, boolean expected, String description) {
        assertEquals(expected, BeanUtil.isAdder(method), () -> "Expected " + expected + " for method: " + method);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeParameterCount")
    void shouldRejectMethodsWithInvalidParameterCount(Method method, boolean expected, String description) {
        assertEquals(expected, BeanUtil.isAdder(method), () -> "Expected " + expected + " for method: " + method);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeReturnType")
    void shouldRejectMethodsWithNonVoidReturn(Method method, boolean expected, String description) {
        assertEquals(expected, BeanUtil.isAdder(method), () -> "Expected " + expected + " for method: " + method);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeMethodName")
    void shouldRejectMethodsWithWrongName(Method method, boolean expected, String description) {
        assertEquals(expected, BeanUtil.isAdder(method), () -> "Expected " + expected + " for method: " + method);
    }

    @Test
    void shouldThrowNPEWhenMethodIsNull() {
        assertThrows(NullPointerException.class, () -> BeanUtil.isAdder(null), "Passing a null Method reference should result in NullPointerException");
    }
}