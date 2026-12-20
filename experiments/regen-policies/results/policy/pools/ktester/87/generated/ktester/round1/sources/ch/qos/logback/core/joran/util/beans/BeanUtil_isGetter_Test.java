package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isGetter_Test {

    /* -----------------------------------------------------------
     *  Test fixtures – simple bean classes with various method signatures
     * ----------------------------------------------------------- */
    static class SampleBean {

        public String getName() {
            return "name";
        }

        public void getVoid() {
        }

        public String getWithParam(String p) {
            return p;
        }

        public int getAge() {
            return 30;
        }

        public Boolean getBooleanObject() {
            return Boolean.TRUE;
        }

        public boolean isActive() {
            return true;
        }

        public Boolean isEnabled() {
            return Boolean.TRUE;
        }

        public String isNotBoolean() {
            return "no";
        }

        public boolean isFlag() {
            return false;
        }

        public Boolean isFlagObj() {
            return Boolean.FALSE;
        }

        public String notGetter() {
            return "no";
        }
    }

    /**
     * Additional bean that contains every method required by the
     * JSON test cases.  Method names deliberately match the strings
     * used in the test data (e.g. {@code get}, {@code is}, {@code IsValid}).
     */
    static class SampleClass {

        public int getAge() {
            return 42;
        }

        public String getName() {
            return "sample";
        }

        // primitive boolean
        public boolean isEnabled() {
            return true;
        }

        // wrapper Boolean
        public Boolean isActive() {
            return Boolean.TRUE;
        }

        // name exactly "get"
        public String get() {
            return "get";
        }

        // name exactly "is"
        public boolean is() {
            return true;
        }

        public int getAgeWithParam(int i) {
            return i;
        }

        public boolean isReadyWithParam(int i) {
            return i > 0;
        }

        public void getVoid() {
        }

        // non‑boolean return for "is"
        public int isCount() {
            return 5;
        }

        public String isName() {
            return "name";
        }

        public String fetchData() {
            return "data";
        }

        // Capitalised “Is” – should NOT be recognised because startsWith is case‑sensitive
        public boolean IsValid() {
            return true;
        }

        // starts with "get"
        public String getter() {
            return "getter";
        }

        // starts with "get", camel‑case edge case
        public int getURL() {
            return 8080;
        }
    }

    /**
     * Supplies method / expected‑result pairs for the exhaustive JSON‑driven scenarios.
     */
    static Stream<Arguments> getterMethodProvider() {
        return Stream.of(// true cases
        Arguments.of(getMethod("getAge"), true, "Public method with no parameters, name starts with 'get', returns primitive int – valid getter."), Arguments.of(getMethod("getName"), true, "Public method with no parameters, name starts with 'get', returns String – valid getter."), Arguments.of(getMethod("isEnabled"), true, "Public method with no parameters, name starts with 'is', returns primitive boolean – valid boolean getter."), Arguments.of(getMethod("isActive"), true, "Public method with no parameters, name starts with 'is', returns Boolean wrapper – valid boolean getter."), Arguments.of(getMethod("get"), true, "Method name exactly 'get' with no parameters and non‑void return – qualifies as getter."), Arguments.of(getMethod("is"), true, "Method name exactly 'is' with no parameters and boolean return – qualifies as getter."), Arguments.of(getMethod("getter"), true, "Method name starts with 'get' (e.g., 'getter'), no parameters, non‑void return – valid getter."), Arguments.of(getMethod("getURL"), true, "Method name starts with 'get', returns int, no parameters – valid getter (tests camel‑case handling)."), // false cases
        Arguments.of(getMethod("getAgeWithParam", int.class), false, "Method has a parameter (int) despite 'get' prefix – not a getter."), Arguments.of(getMethod("isReadyWithParam", int.class), false, "Method has a parameter (int) and 'is' prefix – not a getter."), Arguments.of(getMethod("getVoid"), false, "Method returns void; even though name starts with 'get' and has no parameters, it is not a getter."), Arguments.of(getMethod("isCount"), false, "Method name starts with 'is' but return type is int (non‑boolean) – not a getter."), Arguments.of(getMethod("isName"), false, "Method name starts with 'is' but returns String – not a getter."), Arguments.of(getMethod("fetchData"), false, "Method name does not start with 'get' or 'is' – not a getter."), Arguments.of(getMethod("IsValid"), false, "Method name starts with capital 'Is' (case‑sensitive mismatch); startsWith('is') fails – not a getter."));
    }

    /**
     * Helper that obtains a {@link Method} instance from {@link SampleClass}.
     * If the method cannot be found, the test suite fails immediately.
     */
    private static Method getMethod(String name, Class<?>... parameterTypes) {
        try {
            return SampleClass.class.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("Test setup error – method not found: " + name, e);
        }
    }

    @Test
    void getterWithNoParametersAndNonVoidReturn_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getName");
        assertTrue(BeanUtil.isGetter(m), "public String getName() should be recognised as a getter");
    }

    @Test
    void getterReturningVoid_isFalse() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(m), "public void getVoid() must not be considered a getter");
    }

    @Test
    void getterWithParameters_isFalse() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getWithParam", String.class);
        assertFalse(BeanUtil.isGetter(m), "Method with parameters cannot be a getter");
    }

    @Test
    void isGetterWithPrimitiveBooleanReturn_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isActive");
        assertTrue(BeanUtil.isGetter(m), "public boolean isActive() should be recognised as a getter");
    }

    @Test
    void isGetterWithWrapperBooleanReturn_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isEnabled");
        assertTrue(BeanUtil.isGetter(m), "public Boolean isEnabled() should be recognised as a getter");
    }

    @Test
    void isGetterWithNonBooleanReturn_isFalse() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isNotBoolean");
        assertFalse(BeanUtil.isGetter(m), "public String isNotBoolean() must not be considered a getter");
    }

    @Test
    void methodNameNotStartingWithGetOrIs_isFalse() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("notGetter");
        assertFalse(BeanUtil.isGetter(m), "Method not starting with 'get' or 'is' must not be a getter");
    }

    @Test
    void getterReturningPrimitiveNonVoid_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getAge");
        assertTrue(BeanUtil.isGetter(m), "public int getAge() should be recognised as a getter");
    }

    @Test
    void getterReturningBooleanWrapper_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getBooleanObject");
        assertTrue(BeanUtil.isGetter(m), "public Boolean getBooleanObject() should be recognised as a getter");
    }

    @Test
    void additionalIsGetterPrimitiveBoolean_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isFlag");
        assertTrue(BeanUtil.isGetter(m), "public boolean isFlag() should be recognised as a getter");
    }

    @Test
    void additionalIsGetterWrapperBoolean_isTrue() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isFlagObj");
        assertTrue(BeanUtil.isGetter(m), "public Boolean isFlagObj() should be recognised as a getter");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("getterMethodProvider")
    void testIsGetterFromJson(Method method, boolean expected, String description) {
        assertEquals(expected, BeanUtil.isGetter(method), () -> "Method " + method.getName() + " – expected: " + expected + ". " + description);
    }

    @Test
    void isGetter_nullMethod_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BeanUtil.isGetter(null), "Passing a null Method reference should result in a NullPointerException.");
    }
}