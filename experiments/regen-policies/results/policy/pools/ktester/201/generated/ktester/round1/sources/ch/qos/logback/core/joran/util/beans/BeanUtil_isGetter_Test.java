package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isGetter_Test {

    /* ----------------------------------------------------------------------
     *  Test fixtures
     * ---------------------------------------------------------------------- */
    private static class SampleBean {

        // not a getter – has a parameter
        public String getWithParam(String p) {
            return p;
        }

        // not a getter – void return type
        public void getVoid() {
        }

        // not a getter – name does not start with get/is
        public String fetchSomething() {
            return "x";
        }

        // is‑prefix but wrong return type
        public String isNotBoolean() {
            return "no";
        }

        // valid getter – get‑prefix
        public int getAge() {
            return 30;
        }

        // valid getter – is‑prefix, primitive boolean
        public boolean isActive() {
            return true;
        }

        // valid getter – is‑prefix, Boolean wrapper
        public Boolean isEnabled() {
            return Boolean.TRUE;
        }

        // edge case: name "is" only, primitive boolean return
        public boolean is() {
            return false;
        }

        // edge case: name "get" only, non‑void return
        public String get() {
            return "x";
        }

        // additional edge: get‑prefix returning primitive boolean (allowed)
        public boolean getFlag() {
            return true;
        }

        // additional edge: is‑prefix returning Boolean wrapper but method name longer
        public Boolean isAvailable() {
            return Boolean.FALSE;
        }
    }

    /**
     * Simple holder class to transport test data into the parameterized test.
     */
    private static class ArgumentsHolder {

        final Method method;

        final boolean expected;

        final String description;

        ArgumentsHolder(Method method, boolean expected, String description) {
            this.method = method;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Supplies a stream of {@link Method} objects together with the expected boolean
     * outcome. Each entry corresponds to a distinct logical branch of {@code isGetter}.
     */
    private static Stream<ArgumentsHolder> getterScenarios() throws NoSuchMethodException {
        return Stream.of(// (method, expectedResult, description)
        new ArgumentsHolder(SampleBean.class.getMethod("getAge"), true, "Standard get‑prefixed getter"), new ArgumentsHolder(SampleBean.class.getMethod("isActive"), true, "Standard is‑prefixed getter with primitive boolean"), new ArgumentsHolder(SampleBean.class.getMethod("isEnabled"), true, "Standard is‑prefixed getter with Boolean wrapper"), new ArgumentsHolder(SampleBean.class.getMethod("getWithParam", String.class), false, "Getter‑like name but has parameters"), new ArgumentsHolder(SampleBean.class.getMethod("getVoid"), false, "Getter‑like name but void return type"), new ArgumentsHolder(SampleBean.class.getMethod("fetchSomething"), false, "Method name does not start with get/is"), new ArgumentsHolder(SampleBean.class.getMethod("isNotBoolean"), false, "is‑prefixed but non‑boolean return type"), new ArgumentsHolder(SampleBean.class.getMethod("is"), true, "Edge case: method name exactly \"is\" with boolean return"), new ArgumentsHolder(SampleBean.class.getMethod("get"), true, "Edge case: method name exactly \"get\" with non‑void return"), new ArgumentsHolder(SampleBean.class.getMethod("getFlag"), true, "get‑prefixed method returning primitive boolean"), new ArgumentsHolder(SampleBean.class.getMethod("isAvailable"), true, "is‑prefixed method returning Boolean wrapper"));
    }

    @Test
    void returnsFalseWhenMethodHasParameters() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getWithParam", String.class);
        assertFalse(BeanUtil.isGetter(m), "Method with parameters should not be considered a getter");
    }

    @Test
    void returnsFalseWhenReturnTypeIsVoid() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(m), "Void‑returning method should not be considered a getter");
    }

    @Test
    void returnsFalseWhenNameDoesNotStartWithGetOrIs() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("fetchSomething");
        assertFalse(BeanUtil.isGetter(m), "Method name not starting with get/is should not be a getter");
    }

    @Test
    void returnsFalseWhenIsPrefixAndReturnTypeIsNotBoolean() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isNotBoolean");
        assertFalse(BeanUtil.isGetter(m), "is‑prefixed method returning non‑boolean should not be a getter");
    }

    @Test
    void returnsTrueForValidGetPrefixGetter() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getAge");
        assertTrue(BeanUtil.isGetter(m), "Valid get‑prefixed getter should be recognized");
    }

    @Test
    void returnsTrueForValidIsPrefixGetterWithPrimitiveBoolean() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isActive");
        assertTrue(BeanUtil.isGetter(m), "Valid is‑prefixed getter returning primitive boolean should be recognized");
    }

    @Test
    void returnsTrueForValidIsPrefixGetterWithBooleanWrapper() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("isEnabled");
        assertTrue(BeanUtil.isGetter(m), "Valid is‑prefixed getter returning Boolean wrapper should be recognized");
    }

    @Test
    void edgeCaseIsOnlyNameWithBooleanReturn() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("is");
        assertTrue(BeanUtil.isGetter(m), "Method named exactly \"is\" returning boolean should be treated as a getter");
    }

    @Test
    void edgeCaseGetOnlyNameWithNonVoidReturn() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("get");
        assertTrue(BeanUtil.isGetter(m), "Method named exactly \"get\" returning non‑void should be treated as a getter");
    }

    @Test
    void getPrefixReturningPrimitiveBooleanIsAccepted() throws NoSuchMethodException {
        Method m = SampleBean.class.getMethod("getFlag");
        assertTrue(BeanUtil.isGetter(m), "Getter with 'get' prefix returning primitive boolean should be accepted");
    }

    @Test
    void nullMethodThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BeanUtil.isGetter(null), "Calling isGetter with null should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("getterScenarios")
    void parameterizedIsGetterTests(ArgumentsHolder holder) {
        assertEquals(holder.expected, BeanUtil.isGetter(holder.method), holder.description);
    }
}