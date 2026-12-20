package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BeanUtil_isGetter_Test {

    /* -------------------------------------------------------------
     * Helper classes that contain methods used for reflection.
     * ------------------------------------------------------------- */
    static class SampleValidGetters {

        public String getName() {
            return "";
        }

        public boolean isActive() {
            return true;
        }

        public Boolean isEnabled() {
            return Boolean.TRUE;
        }

        // boolean with "get" prefix is also valid
        public boolean getFlag() {
            return false;
        }
    }

    static class SampleInvalidGetters {

        // has a parameter
        public String getName(String param) {
            return "";
        }

        // returns void
        public void getVoid() {
        }

        // wrong prefix
        public String fetchName() {
            return "";
        }

        // "is" prefix but non‑boolean return
        public String isName() {
            return "";
        }
    }

    /* -------------------------------------------------------------
     * Helper class that contains all methods referenced by the test data.
     * ------------------------------------------------------------- */
    static class BeanUtilTestSubject {

        // ----- valid getters -------------------------------------------------
        public String getStringValue() {
            return "";
        }

        public boolean isFlag() {
            return true;
        }

        public Boolean isEnabled() {
            return Boolean.TRUE;
        }

        // ----- invalid getters ------------------------------------------------
        public String methodWithParam(String param) {
            return "";
        }

        public void voidGetter() {
        }

        public int randomMethod() {
            return 0;
        }

        // 'is' prefix but non‑boolean return type
        public int isCount() {
            return 0;
        }
    }

    /* -------------------------------------------------------------
     * Parameterised test data for the normal (non‑null) cases.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> getterTestCases() {
        return Stream.of(// methodName, parameterTypes, expectedResult, description
        Arguments.of("methodWithParam", new Class<?>[] { String.class }, false, "Method has one parameter (parameterCount > 0) → not a getter."), Arguments.of("voidGetter", new Class<?>[] {}, false, "Method has no parameters but returns void → not a getter."), Arguments.of("randomMethod", new Class<?>[] {}, false, "No‑arg, non‑void method whose name does not start with \"get\" or \"is\" → not a getter."), Arguments.of("getStringValue", new Class<?>[] {}, true, "No‑arg method starting with \"get\" and returning a non‑void type → valid getter."), Arguments.of("isFlag", new Class<?>[] {}, true, "No‑arg method starting with \"is\" and returning primitive boolean → valid boolean getter."), Arguments.of("isEnabled", new Class<?>[] {}, true, "No‑arg method starting with \"is\" and returning Boolean wrapper → valid boolean getter."), Arguments.of("isCount", new Class<?>[] {}, false, "Method starts with \"is\" but returns a non‑boolean type (int) → not a getter."));
    }

    @Test
    void getterWithGetPrefixAndNonVoidReturn_isRecognized() throws Exception {
        Method m = SampleValidGetters.class.getMethod("getName");
        assertTrue(BeanUtil.isGetter(m), "public String getName() should be recognised as a getter");
    }

    @Test
    void getterWithIsPrefixAndPrimitiveBooleanReturn_isRecognized() throws Exception {
        Method m = SampleValidGetters.class.getMethod("isActive");
        assertTrue(BeanUtil.isGetter(m), "public boolean isActive() should be recognised as a getter");
    }

    @Test
    void getterWithIsPrefixAndWrapperBooleanReturn_isRecognized() throws Exception {
        Method m = SampleValidGetters.class.getMethod("isEnabled");
        assertTrue(BeanUtil.isGetter(m), "public Boolean isEnabled() should be recognised as a getter");
    }

    @Test
    void getterWithGetPrefixReturningBoolean_isRecognized() throws Exception {
        Method m = SampleValidGetters.class.getMethod("getFlag");
        assertTrue(BeanUtil.isGetter(m), "public boolean getFlag() should be recognised as a getter");
    }

    @Test
    void methodHavingParameters_isNotGetter() throws Exception {
        Method m = SampleInvalidGetters.class.getMethod("getName", String.class);
        assertFalse(BeanUtil.isGetter(m), "Method with parameters must not be considered a getter");
    }

    @Test
    void methodReturningVoid_isNotGetter() throws Exception {
        Method m = SampleInvalidGetters.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(m), "Method returning void must not be considered a getter");
    }

    @Test
    void methodWithWrongNamePrefix_isNotGetter() throws Exception {
        Method m = SampleInvalidGetters.class.getMethod("fetchName");
        assertFalse(BeanUtil.isGetter(m), "Method whose name does not start with get/is must not be a getter");
    }

    @Test
    void isPrefixWithNonBooleanReturn_isNotGetter() throws Exception {
        Method m = SampleInvalidGetters.class.getMethod("isName");
        assertFalse(BeanUtil.isGetter(m), "Method starting with 'is' but not returning boolean/Boolean must not be a getter");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("getterTestCases")
    void isGetter_variousScenarios(String methodName, Class<?>[] paramTypes, boolean expected, String description) throws Exception {
        // Obtain the Method instance via reflection.
        Method method = BeanUtilTestSubject.class.getMethod(methodName, paramTypes);
        // Execute the method under test.
        boolean actual = BeanUtil.isGetter(method);
        // Verify the outcome matches the expectation.
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     * Test case for a null Method reference.
     * ------------------------------------------------------------- */
    @Test
    void isGetter_nullMethod_throwsNullPointerException() {
        // Passing null should raise NPE according to the contract.
        assertThrows(NullPointerException.class, () -> BeanUtil.isGetter(null), "Passing a null Method reference should result in a NullPointerException.");
    }
}