package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isAdder_Test {

    /* --------------------------------------------------------------------- */
    private static class Sample {

        // Valid adder – should return true
        public void addItem(String item) {
        }

        // Wrong parameter count (2) – should return false
        public void addItem(String item, int quantity) {
        }

        // Wrong return type – should return false
        public int addItemReturnInt(String item) {
            return 0;
        }

        // Correct signature but wrong prefix – should return false
        public void setItem(String item) {
        }
    }

    /* --------------------------------------------------------------------- */
    private static class TestBean {

        // ---------- happy‑path ----------
        public void addItem(String item) {
        }

        // ---------- parameter‑count ----------
        // two parameters
        public void addItem(String item, int quantity) {
        }

        // zero parameters
        public void addItem() {
        }

        // ---------- return‑type ----------
        public int addItemReturnInt(String item) {
            return 0;
        }

        public String addItemReturnString(String item) {
            return "";
        }

        // ---------- wrong prefix ----------
        public void setItem(String item) {
        }

        public void adderItem(String item) {
        }

        // ---------- exact prefix ----------
        public void add(String item) {
        }

        // ---------- static method ----------
        public static void addItemStatic(String item) {
        }
    }

    /**
     * Supplies a stream of arguments: the {@link Method} to test,
     * a short description (used in the assertion message) and the
     * expected boolean outcome.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> methodProvider() throws NoSuchMethodException {
        return Stream.of(// Parameter count validation – happy path
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("addItem", String.class), "Valid adder – one parameter, void return, name starts with 'add'", true), // Parameter count > 1
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("addItem", String.class, int.class), "Two parameters – should be rejected", false), // Parameter count == 0
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("addItem"), "Zero parameters – should be rejected", false), // Return type not void (int)
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("addItemReturnInt", String.class), "Return type int – should be rejected", false), // Return type not void (String)
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("addItemReturnString", String.class), "Return type String – should be rejected", false), // Wrong prefix – starts with 'set'
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("setItem", String.class), "Method name starts with 'set' – should be rejected", false), // Wrong prefix – starts with 'adder'
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("adderItem", String.class), "Method name starts with 'adder' (not exact 'add') – should be rejected", false), // Exact prefix 'add' (no property name)
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("add", String.class), "Method name exactly 'add' – valid adder", true), // Static method – modifiers are not checked by isAdder
        org.junit.jupiter.params.provider.Arguments.of(TestBean.class.getMethod("addItemStatic", String.class), "Static method with correct signature – should be accepted", true));
    }

    @Test
    void whenMethodHasOneParameterVoidReturnAndStartsWithAdd_thenIsAdderReturnsTrue() throws Exception {
        // given
        var method = Sample.class.getMethod("addItem", String.class);
        // when
        boolean result = BeanUtil.isAdder(method);
        // then
        assertTrue(result, "Method that matches adder contract should be recognised as an adder");
    }

    @Test
    void whenMethodHasMoreThanOneParameter_thenIsAdderReturnsFalse() throws Exception {
        // given
        var method = Sample.class.getMethod("addItem", String.class, int.class);
        // when
        boolean result = BeanUtil.isAdder(method);
        // then
        assertFalse(result, "Method with parameter count != 1 must not be recognised as an adder");
    }

    @Test
    void whenMethodReturnTypeIsNotVoid_thenIsAdderReturnsFalse() throws Exception {
        // given
        var method = Sample.class.getMethod("addItemReturnInt", String.class);
        // when
        boolean result = BeanUtil.isAdder(method);
        // then
        assertFalse(result, "Method whose return type is not void must not be recognised as an adder");
    }

    @Test
    void whenMethodNameDoesNotStartWithAdd_thenIsAdderReturnsFalse() throws Exception {
        // given
        var method = Sample.class.getMethod("setItem", String.class);
        // when
        boolean result = BeanUtil.isAdder(method);
        // then
        assertFalse(result, "Method whose name does not start with the 'add' prefix must not be recognised as an adder");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: isAdder({1}) → {2}")
    @MethodSource("methodProvider")
    void isAdder_behaviour(Method method, String description, boolean expected) {
        // when
        boolean result = BeanUtil.isAdder(method);
        // then
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whenMethodIsNull_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BeanUtil.isAdder(null), "Passing null should result in NullPointerException");
    }
}
