package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;   // ← missing semicolon fixed
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;   // static assertions import

@ExtendWith(MockitoExtension.class)
class BeanUtil_isSetter_Test {

    /**
     * Prefix used for JavaBeans setters.
     */
    static final String PREFIX_SETTER = "set";

    /**
     * Prefix used for JavaBeans getters.
     */
    static final String PREFIX_GETTER = "get";

    /**
     * Helper class that provides a variety of method signatures for reflection.
     */
    static class Sample {

        // valid setter
        public void setValue(String v) {
        }

        // two parameters
        public void setValue(String v, int i) {
        }

        // non‑void return
        public String setValueReturn(String v) {
            return v;
        }

        // not a setter (wrong name)
        public void getValue() {
        }

        // edge case: name is exactly "set"
        public void set(String v) {
        }
    }

    /**
     * Dummy class used for the JSON‑driven test cases.
     */
    static class DummyClass {

        // branch‑coverage cases
        // zero parameters
        public void noParams() {
        }

        // two parameters
        public void twoParams(String a, int b) {
        }

        // non‑void return
        public java.lang.String returnsString(String a) {
            return a;
        }

        // wrong prefix
        public void getFoo(String a) {
        }

        // valid setter
        public void setFoo(String a) {
        }

        // edge case: name exactly "set"
        public void set(String a) {
        }

        // additional cases
        // var‑args (still one parameter)
        public void setVarArgs(String... args) {
        }

        // Void object return
        public java.lang.Void returnsVoidObject(String a) {
            return null;
        }

        // static method
        public static void staticSetFoo(String a) {
        }

        // private method
        private void privateSetFoo(String a) {
        }
    }

    /**
     * Provides {@link Method} instances together with the expected boolean
     * outcome for {@link BeanUtil#isSetter(Method)}.
     */
    static Stream<Arguments> setterMethodProvider() throws NoSuchMethodException {
        return // ---- branch coverage -------------------------------------------------
                Stream. // ---- branch coverage -------------------------------------------------
                        of( // ---- additional cases ------------------------------------------------
                        Arguments.of(DummyClass.class.getDeclaredMethod("noParams"), false,
                                "Zero parameters → should return false"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("twoParams", String.class, int.class), false,
                                "Two parameters → should return false"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("returnsString", String.class), false,
                                "Non‑void return type → should return false"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("getFoo", String.class), false,
                                "Wrong prefix (get) → should return false"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("setFoo", String.class), true,
                                "Valid setter → should return true"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("set", String.class), true,
                                "Edge case: method name exactly 'set' → should return true"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("setVarArgs", String[].class), true,
                                "Var‑args parameter (treated as single array) → should return true"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("returnsVoidObject", String.class), false,
                                "Return type java.lang.Void (object) → should return false"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("staticSetFoo", String.class), true,
                                "Static method with correct signature → should return true"),
                        Arguments.of(DummyClass.class.getDeclaredMethod("privateSetFoo", String.class), true,
                                "Private method with correct signature → should return true")
                );
    }

    /**
     * Checks whether the supplied {@link Method} follows the JavaBeans
     * setter conventions.
     *
     * @param method the method to inspect; must not be {@code null}
     * @return {@code true} if the method is a standard JavaBeans setter,
     *         {@code false} otherwise
     * @throws NullPointerException if {@code method} is {@code null}
     */
    public static boolean isSetter(Method method) {
        if (method == null) {
            throw new NullPointerException("method must not be null");
        }
        // name must start with "set"
        String name = method.getName();
        if (!name.startsWith(PREFIX_SETTER)) {
            return false;
        }
        // must have exactly one parameter (var‑args count as one)
        if (method.getParameterCount() != 1) {
            return false;
        }
        // return type must be primitive void
        if (!void.class.equals(method.getReturnType())) {
            return false;
        }
        // modifiers (static, private, etc.) are irrelevant for the definition
        return true;
    }

    /**
     * Checks whether the supplied {@link Method} follows the JavaBeans
     * getter conventions.
     *
     * @param method the method to inspect; must not be {@code null}
     * @return {@code true} if the method is a standard JavaBeans getter,
     *         {@code false} otherwise
     */
    public static boolean isGetter(Method method) {
        if (method == null) {
            throw new NullPointerException("method must not be null");
        }
        String name = method.getName();
        if (!name.startsWith(PREFIX_GETTER) || name.length() <= PREFIX_GETTER.length()) {
            return false;
        }
        // getters must have no parameters
        if (method.getParameterCount() != 0) {
            return false;
        }
        // return type must not be void
        return !void.class.equals(method.getReturnType());
    }

    /**
     * Returns the property name associated with a standard JavaBeans getter
     * or setter.
     *
     * @param method the method to analyse; must not be {@code null}
     * @return the property name (e.g. for {@code setFoo(...)} returns {@code foo})
     * @throws IllegalArgumentException if the method is neither a getter nor a setter
     */
    public static String getPropertyName(Method method) {
        if (method == null) {
            throw new NullPointerException("method must not be null");
        }
        if (isGetter(method)) {
            return decapitalize(method.getName().substring(PREFIX_GETTER.length()));
        }
        if (isSetter(method)) {
            return decapitalize(method.getName().substring(PREFIX_SETTER.length()));
        }
        throw new IllegalArgumentException("Method is not a getter or setter");
    }

    /**
     * Helper that decapitalizes the first character of a string according to
     * the JavaBeans Introspector rules.
     */
    private static String decapitalize(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        if (name.length() > 1 && Character.isUpperCase(name.charAt(0)) && Character.isUpperCase(name.charAt(1))) {
            return name;
        }
        char[] chars = name.toCharArray();
        chars[0] = Character.toLowerCase(chars[0]);
        return new String(chars);
    }

    @Test
    void shouldReturnTrueForValidSetter() throws Exception {
        // given
        Method method = Sample.class.getMethod("setValue", String.class);
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertTrue(result, "Method named 'setValue' with a single parameter and void return type must be recognised as a setter");
    }

    @Test
    void shouldReturnFalseWhenParameterCountIsNotOne() throws Exception {
        // given
        Method zeroParam = Sample.class.getMethod("getValue");
        Method twoParams = Sample.class.getMethod("setValue", String.class, int.class);
        // when / then
        assertFalse(BeanUtil.isSetter(zeroParam), "Method with zero parameters must not be considered a setter");
        assertFalse(BeanUtil.isSetter(twoParams), "Method with two parameters must not be considered a setter");
    }

    @Test
    void shouldReturnFalseWhenReturnTypeIsNotVoid() throws Exception {
        // given
        Method method = Sample.class.getMethod("setValueReturn", String.class);
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertFalse(result, "Setter must have a void return type; a non‑void return should cause false");
    }

    @Test
    void shouldReturnFalseWhenNameDoesNotStartWithSet() throws Exception {
        // given
        Method method = Sample.class.getMethod("getValue");
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertFalse(result, "Method name not starting with the 'set' prefix must not be recognised as a setter");
    }

    @Test
    void shouldHandleEdgeCaseNameExactlySet() throws Exception {
        // given
        Method method = Sample.class.getMethod("set", String.class);
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertTrue(result, "Method named exactly 'set' with correct signature should be considered a setter");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("setterMethodProvider")
    void shouldDetectSetterAccordingToSpecification(Method method, boolean expected, String description) {
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenMethodIsNull() {
        // given
        Method nullMethod = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BeanUtil.isSetter(nullMethod),
                "Passing a null Method reference must throw NullPointerException");
    }
}