package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BeanUtil_getPropertyName_Test {

    // -----------------------------------------------------------------
    private static class DummyBean {

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public boolean isActive() {
            return false;
        }

        public void addItem(Object item) {
        }

        // Method that does not follow any bean convention
        public void compute() {
        }
    }

    // -----------------------------------------------------------------
    private static class SampleBean {

        // Standard getter
        public String getUserName() {
            return null;
        }

        // Standard setter
        public void setUserAge(int age) {
        }

        // Boolean getter (is)
        public boolean isActive() {
            return false;
        }

        // Adder method
        public void addListener(Object listener) {
        }

        // Method that does not follow any bean convention
        public void computeValue() {
        }

        // Edge case: prefix only, no property part
        public String get() {
            return null;
        }

        // Single‑character property names
        public String getX() {
            return null;
        }

        public void setY(int y) {
        }

        public void addZ(Object z) {
        }
    }

    /**
     * Provides a stream of arguments: a {@link Method} instance and the expected
     * property name (or {@code null} when no prefix matches).
     */
    private static Stream<Arguments> provideMethodsForPropertyName() throws NoSuchMethodException {
        return Stream.of(// Getter prefix (get)
        Arguments.of(SampleBean.class.getMethod("getUserName"), "userName"), // Setter prefix (set)
        Arguments.of(SampleBean.class.getMethod("setUserAge", int.class), "userAge"), // Boolean getter prefix (is)
        Arguments.of(SampleBean.class.getMethod("isActive"), "active"), // Adder prefix (add)
        Arguments.of(SampleBean.class.getMethod("addListener", Object.class), "listener"), // No matching prefix → null
        Arguments.of(SampleBean.class.getMethod("computeValue"), null), // Edge case: prefix only, no property part → empty string
        Arguments.of(SampleBean.class.getMethod("get"), ""), // Single‑character property name – getter
        Arguments.of(SampleBean.class.getMethod("getX"), "x"), // Single‑character property name – setter
        Arguments.of(SampleBean.class.getMethod("setY", int.class), "y"), // Single‑character property name – adder
        Arguments.of(SampleBean.class.getMethod("addZ", Object.class), "z"));
    }

    @Test
    void getPropertyName_returnsCamelCaseForGetter() throws NoSuchMethodException {
        Method getter = DummyBean.class.getMethod("getName");
        String prop = BeanUtil.getPropertyName(getter);
        assertEquals("name", prop, "Getter should yield property name 'name'");
    }

    @Test
    void getPropertyName_returnsCamelCaseForSetter() throws NoSuchMethodException {
        Method setter = DummyBean.class.getMethod("setName", String.class);
        String prop = BeanUtil.getPropertyName(setter);
        assertEquals("name", prop, "Setter should yield property name 'name'");
    }

    @Test
    void getPropertyName_returnsCamelCaseForBooleanGetter() throws NoSuchMethodException {
        Method isGetter = DummyBean.class.getMethod("isActive");
        String prop = BeanUtil.getPropertyName(isGetter);
        assertEquals("active", prop, "Boolean getter should yield property name 'active'");
    }

    @Test
    void getPropertyName_returnsCamelCaseForAdder() throws NoSuchMethodException {
        Method adder = DummyBean.class.getMethod("addItem", Object.class);
        String prop = BeanUtil.getPropertyName(adder);
        assertEquals("item", prop, "Adder should yield property name 'item'");
    }

    @Test
    void getPropertyName_returnsNullWhenNoPrefixMatches() throws NoSuchMethodException {
        Method other = DummyBean.class.getMethod("compute");
        // The contract of BeanUtil.getPropertyName for a non‑bean method is not
        // explicitly documented; we expect a null result rather than an exception.
        String prop = BeanUtil.getPropertyName(other);
        assertNull(prop, "Method without a bean prefix should return null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMethodsForPropertyName")
    void getPropertyName_variousScenarios(Method method, String expected) {
        // Act
        String actual = BeanUtil.getPropertyName(method);
        // Assert
        assertEquals(expected, actual, () -> String.format("Method %s should yield property name '%s'", method.getName(), expected));
    }

    @Test
    void getPropertyName_nullMethod_throwsNullPointerException() {
        // The implementation calls method.getName() directly, so a null argument
        // must result in an NPE.
        assertThrows(NullPointerException.class, () -> BeanUtil.getPropertyName(null), "Calling getPropertyName with a null Method should throw NullPointerException");
    }
}