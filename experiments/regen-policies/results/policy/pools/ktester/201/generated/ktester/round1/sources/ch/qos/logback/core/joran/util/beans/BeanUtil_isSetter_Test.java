package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isSetter_Test {

    static class ValidSetter {

        public void setFoo(String foo) {
        }
    }

    static class NonSetterPrefix {

        public void getFoo(String foo) {
        }
    }

    static class NonVoidReturn {

        public String setBar(String bar) {
            return bar;
        }
    }

    static class WrongParameterCountZero {

        public void setBaz() {
        }
    }

    static class WrongParameterCountTwo {

        public void setQux(String a, int b) {
        }
    }

    static class StaticSetter {

        public static void setStatic(String s) {
        }
    }

    static class EdgeCaseSet {

        public void set(String s) {
        }
    }

    /**
     * Helper class that contains a wide variety of method signatures.
     */
    static class TestBean {

        // happy path
        public void setValid(String s) {
        }

        // wrong number of parameters
        public void setTwoParams(String s, int i) {
        }

        public void setNoParams() {
        }

        // non‑void return type
        public String setReturnsString(String s) {
            return s;
        }

        // wrong prefix
        public void getFoo(String s) {
        }

        // static method
        public static void staticSet(String s) {
        }

        // edge case: method name exactly "set"
        public void set(String s) {
        }

        // case‑sensitive negative test
        public void SetFoo(String s) {
        }

        // var‑args (treated as a single array parameter)
        public void setVarArgs(String... s) {
        }

        // primitive parameter
        public void setInt(int i) {
        }

        // array parameter
        public void setArray(String[] arr) {
        }

        // private visibility
        private void privateSet(String s) {
        }

        // method that declares a checked exception
        public void setThrows(String s) throws java.io.IOException {
        }

        // generic parameter (type erasure -> List)
        public void setGeneric(java.util.List<String> list) {
        }

        // longer name that still starts with "set"
        public void setupSomething(String s) {
        }
    }

    /**
     * Interface to provide an abstract method scenario.
     */
    interface TestInterface {

        void setAbstract(String s);
    }

    /**
     * Provides a {@link Method} together with the expected boolean outcome for
     * {@link BeanUtil#isSetter(Method)}.
     */
    static Stream<Arguments> setterMethodProvider() throws Exception {
        // public methods obtained via getMethod
        Method setValid = TestBean.class.getMethod("setValid", String.class);
        Method setTwoParams = TestBean.class.getMethod("setTwoParams", String.class, int.class);
        Method setNoParams = TestBean.class.getMethod("setNoParams");
        Method setReturnsString = TestBean.class.getMethod("setReturnsString", String.class);
        Method getFoo = TestBean.class.getMethod("getFoo", String.class);
        Method staticSet = TestBean.class.getMethod("staticSet", String.class);
        Method setExact = TestBean.class.getMethod("set", String.class);
        Method SetFoo = TestBean.class.getMethod("SetFoo", String.class);
        Method setVarArgs = TestBean.class.getDeclaredMethod("setVarArgs", String[].class);
        Method setInt = TestBean.class.getMethod("setInt", int.class);
        Method setArray = TestBean.class.getMethod("setArray", String[].class);
        Method privateSet = TestBean.class.getDeclaredMethod("privateSet", String.class);
        Method setThrows = TestBean.class.getMethod("setThrows", String.class);
        Method setGeneric = TestBean.class.getMethod("setGeneric", java.util.List.class);
        Method setupSomething = TestBean.class.getMethod("setupSomething", String.class);
        Method setAbstract = TestInterface.class.getMethod("setAbstract", String.class);
        // make non‑public methods accessible – the implementation does not check visibility
        setVarArgs.setAccessible(true);
        privateSet.setAccessible(true);
        return Stream.of(// happy path
        Arguments.of(setValid, true), // wrong parameter count
        Arguments.of(setTwoParams, false), Arguments.of(setNoParams, false), // non‑void return type
        Arguments.of(setReturnsString, false), // wrong prefix
        Arguments.of(getFoo, false), // static method – still a setter
        Arguments.of(staticSet, true), // method name exactly "set"
        Arguments.of(setExact, true), // case‑sensitive negative test
        Arguments.of(SetFoo, false), // var‑args (treated as a single array parameter)
        Arguments.of(setVarArgs, true), // primitive parameter
        Arguments.of(setInt, true), // array parameter
        Arguments.of(setArray, true), // private method – visibility ignored
        Arguments.of(privateSet, true), // abstract method in an interface – modifiers ignored
        Arguments.of(setAbstract, true), // method declaring a checked exception – ignored
        Arguments.of(setThrows, true), // generic parameter – type erasure makes it a List
        Arguments.of(setGeneric, true), // longer name that still starts with "set"
        Arguments.of(setupSomething, true));
    }

    @Test
    void shouldReturnTrueForValidSetter() throws NoSuchMethodException {
        Method method = ValidSetter.class.getMethod("setFoo", String.class);
        assertTrue(BeanUtil.isSetter(method), "Method that follows the setter convention should be recognized as a setter");
    }

    @Test
    void shouldReturnFalseWhenMethodNameDoesNotStartWithSet() throws NoSuchMethodException {
        Method method = NonSetterPrefix.class.getMethod("getFoo", String.class);
        assertFalse(BeanUtil.isSetter(method), "Method with a different prefix should not be recognized as a setter");
    }

    @Test
    void shouldReturnFalseWhenReturnTypeIsNotVoid() throws NoSuchMethodException {
        Method method = NonVoidReturn.class.getMethod("setBar", String.class);
        assertFalse(BeanUtil.isSetter(method), "Method returning a non‑void type should not be recognized as a setter");
    }

    @Test
    void shouldReturnFalseWhenParameterCountIsZero() throws NoSuchMethodException {
        Method method = WrongParameterCountZero.class.getMethod("setBaz");
        assertFalse(BeanUtil.isSetter(method), "Method with no parameters should not be recognized as a setter");
    }

    @Test
    void shouldReturnFalseWhenParameterCountIsTwo() throws NoSuchMethodException {
        Method method = WrongParameterCountTwo.class.getMethod("setQux", String.class, int.class);
        assertFalse(BeanUtil.isSetter(method), "Method with more than one parameter should not be recognized as a setter");
    }

    @Test
    void shouldReturnTrueForStaticSetter() throws NoSuchMethodException {
        Method method = StaticSetter.class.getMethod("setStatic", String.class);
        assertTrue(BeanUtil.isSetter(method), "Static method that follows the setter convention should be recognized as a setter");
    }

    @Test
    void shouldReturnTrueWhenMethodNameIsExactlySet() throws NoSuchMethodException {
        Method method = EdgeCaseSet.class.getMethod("set", String.class);
        assertTrue(BeanUtil.isSetter(method), "Method named exactly \"set\" with correct signature should be recognized as a setter");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setterMethodProvider")
    void shouldDetectSetterCorrectly(Method method, boolean expected) {
        assertEquals(expected, BeanUtil.isSetter(method), () -> "Method [" + method + "] expected to be " + (expected ? "a setter" : "not a setter"));
    }

    @Test
    void shouldThrowNPEWhenMethodIsNull() {
        assertThrows(NullPointerException.class, () -> BeanUtil.isSetter(null), "Passing a null Method should result in NullPointerException");
    }
}