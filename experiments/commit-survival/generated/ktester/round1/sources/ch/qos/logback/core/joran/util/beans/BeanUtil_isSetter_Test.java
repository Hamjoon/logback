package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isSetter_Test {

    /**
     * Class that contains methods which violate one of the setter rules.
     */
    static class InvalidBean {

        // No parameters
        public void setAge() {
        }

        // More than one parameter
        public void setAddress(String street, String city) {
        }

        // Non‑void return type
        public String setPhone(String phone) {
            return phone;
        }

        // Wrong prefix
        public void updateSalary(double salary) {
        }
    }

    /**
     * Sample class containing a variety of methods used for the parameterised tests.
     */
    static class SampleBean {

        // ----- valid setters -------------------------------------------------
        /**
         * setValue(String) – typical setter.
         */
        public void setValue(String value) {
        }

        /**
         * set(String) – name is exactly the prefix, still a setter.
         */
        public void set(String value) {
        }

        /**
         * static setter – static modifier is ignored by the implementation.
         */
        public static void setStaticValue(String value) {
        }

        // ----- invalid because of parameter count ----------------------------
        public void setNoParam() {
        }

        public void setTwoParams(String a, String b) {
        }

        // ----- invalid because of return type --------------------------------
        public int setReturningInt(String value) {
            return 0;
        }

        public Object setReturningObject(String value) {
            return null;
        }

        // ----- invalid because of prefix ------------------------------------
        public void getValue() {
        }

        public void addValue() {
        }

        /**
         * Capitalised prefix – check is case‑sensitive.
         */
        public void SetValue(String value) {
        }

        // ----- edge cases ----------------------------------------------------
        public void set$Special(String value) {
        }

        public void set_underscore(String value) {
        }
    }

    /**
     * Provides all test scenarios described in the JSON payload.
     *
     * <p>Each {@link Arguments} element contains:
     * <ul>
     *   <li>a {@link Method} instance obtained via reflection,</li>
     *   <li>the expected boolean result, and</li>
     *   <li>a human‑readable description (used as the display name).</li>
     * </ul>
     */
    private static Stream<Arguments> provideIsSetterCases() {
        return Stream.of(// ---------- valid setters ----------
        Arguments.of(method("setValue", String.class), true, "Method has exactly one parameter, returns void, and name starts with \"set\" – should be recognised as a setter."), Arguments.of(method("set", String.class), true, "Method name is exactly \"set\" (no property part) but still satisfies the prefix rule, has one parameter and void return – should be considered a setter."), Arguments.of(method("setStaticValue", String.class), true, "Static method with correct signature (one parameter, void return, name starts with \"set\") – static modifier is not checked, so it is a setter."), // ---------- invalid parameter count ----------
        Arguments.of(method("setNoParam"), false, "Method has zero parameters – should not be considered a setter."), Arguments.of(method("setTwoParams", String.class, String.class), false, "Method has two parameters – should not be considered a setter."), // ---------- non‑void return ----------
        Arguments.of(method("setReturningInt", String.class), false, "Method returns a non‑void type (int) despite correct name and parameter count – should be rejected."), Arguments.of(method("setReturningObject", String.class), false, "Method returns an object type – not void, therefore not a setter."), // ---------- wrong prefix ----------
        Arguments.of(method("getValue"), false, "Method name starts with \"get\" instead of \"set\" – should not be recognized as a setter."), Arguments.of(method("addValue"), false, "Method name starts with \"add\" – not a setter prefix."), Arguments.of(method("SetValue", String.class), false, "Method name uses capital \"S\" (\"Set\") – prefix check is case‑sensitive, so it fails."), // ---------- edge cases ----------
        Arguments.of(method("set$Special", String.class), true, "Method name contains a special character after the \"set\" prefix but still starts with \"set\" – should be accepted as a setter."), Arguments.of(method("set_underscore", String.class), true, "Method name includes an underscore after the prefix – still a valid setter according to the implementation."));
    }

    /**
     * Helper that hides the checked {@link NoSuchMethodException} from the
     * {@code MethodSource} lambda.
     */
    private static Method method(String name, Class<?>... parameterTypes) {
        try {
            return SampleBean.class.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            // This should never happen – if it does, the test data is wrong.
            throw new RuntimeException("Failed to locate method '" + name + "' on SampleBean", e);
        }
    }

    @Test
    void shouldIdentifyValidSetter() throws NoSuchMethodException {
        // given
        Method setter = SampleBean.class.getMethod("setValue", String.class);
        // when
        boolean result = BeanUtil.isSetter(setter);
        // then
        assertTrue(result, "Method setValue(String) should be recognised as a setter");
    }

    @Test
    void shouldRejectWhenParameterCountIsZero() throws NoSuchMethodException {
        // given
        Method method = InvalidBean.class.getMethod("setAge");
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertFalse(result, "Method setAge() has no parameters and must not be considered a setter");
    }

    @Test
    void shouldRejectWhenParameterCountIsGreaterThanOne() throws NoSuchMethodException {
        // given
        Method method = InvalidBean.class.getMethod("setAddress", String.class, String.class);
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertFalse(result, "Method setAddress(String, String) has more than one parameter and must not be considered a setter");
    }

    @Test
    void shouldRejectWhenReturnTypeIsNotVoid() throws NoSuchMethodException {
        // given
        Method method = InvalidBean.class.getMethod("setPhone", String.class);
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertFalse(result, "Method setPhone(String) returns a value and must not be considered a setter");
    }

    @Test
    void shouldRejectWhenMethodNameDoesNotStartWithSet() throws NoSuchMethodException {
        // given
        Method method = InvalidBean.class.getMethod("updateSalary", double.class);
        // when
        boolean result = BeanUtil.isSetter(method);
        // then
        assertFalse(result, "Method updateSalary(double) does not start with 'set' and must not be considered a setter");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideIsSetterCases")
    void isSetterParameterizedTest(Method method, boolean expected, String description) {
        // when
        boolean actual = BeanUtil.isSetter(method);
        // then
        assertEquals(expected, actual, description);
    }
}