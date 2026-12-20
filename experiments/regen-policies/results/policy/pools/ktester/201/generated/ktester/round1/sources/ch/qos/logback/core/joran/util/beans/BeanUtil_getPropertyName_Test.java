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
    private static class GetterSample {

        public String getName() {
            return null;
        }
    }

    private static class SetterSample {

        public void setAge(int age) {
        }
    }

    private static class IsGetterSample {

        public boolean isEnabled() {
            return false;
        }
    }

    private static class AdderSample {

        public void addItem(Object item) {
        }
    }

    private static class NoPrefixSample {

        public void compute() {
        }
    }

    /**
     * Supplies a stream of {@link Method} / expected‑property name pairs.
     */
    private static Stream<Arguments> methodProvider() throws NoSuchMethodException {
        return Stream.of(Arguments.of(GetterSample.class.getMethod("getName"), "name"), Arguments.of(SetterSample.class.getMethod("setAge", int.class), "age"), Arguments.of(IsGetterSample.class.getMethod("isEnabled"), "enabled"), Arguments.of(AdderSample.class.getMethod("addItem", Object.class), "item"));
    }

    // -----------------------------------------------------------------
    @Test
    void getPropertyName_returnsLowerCamelCaseForGetter() throws NoSuchMethodException {
        Method method = GetterSample.class.getMethod("getName");
        String propertyName = BeanUtil.getPropertyName(method);
        assertEquals("name", propertyName, "Getter 'getName' should map to property 'name'");
    }

    @Test
    void getPropertyName_returnsLowerCamelCaseForSetter() throws NoSuchMethodException {
        Method method = SetterSample.class.getMethod("setAge", int.class);
        String propertyName = BeanUtil.getPropertyName(method);
        assertEquals("age", propertyName, "Setter 'setAge' should map to property 'age'");
    }

    @Test
    void getPropertyName_returnsLowerCamelCaseForIsGetter() throws NoSuchMethodException {
        Method method = IsGetterSample.class.getMethod("isEnabled");
        String propertyName = BeanUtil.getPropertyName(method);
        assertEquals("enabled", propertyName, "Is‑getter 'isEnabled' should map to property 'enabled'");
    }

    @Test
    void getPropertyName_returnsLowerCamelCaseForAdder() throws NoSuchMethodException {
        Method method = AdderSample.class.getMethod("addItem", Object.class);
        String propertyName = BeanUtil.getPropertyName(method);
        assertEquals("item", propertyName, "Adder 'addItem' should map to property 'item'");
    }

    @Test
    void getPropertyName_returnsNullWhenNoPrefixMatches() throws NoSuchMethodException {
        Method method = NoPrefixSample.class.getMethod("compute");
        String propertyName = BeanUtil.getPropertyName(method);
        assertNull(propertyName, "Method without bean prefix should result in null property name");
    }

    // -----------------------------------------------------------------
    @Test
    void getPropertyName_throwsNullPointerException_whenMethodIsNull() {
        // The implementation directly calls method.getName() → NPE expected
        assertThrows(NullPointerException.class, () -> BeanUtil.getPropertyName(null), "Calling getPropertyName with null should throw NullPointerException");
    }

    @Test
    void getPropertyName_throwsNullPointerException_whenNoPrefixMatches() throws NoSuchMethodException {
        // Method name "compute" does not start with any supported prefix.
        Method method = NoPrefixSample.class.getMethod("compute");
        assertThrows(NullPointerException.class, () -> BeanUtil.getPropertyName(method), "Method without bean prefix should cause NullPointerException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("methodProvider")
    void getPropertyName_parameterizedTests(Method method, String expectedProperty) {
        String actual = BeanUtil.getPropertyName(method);
        assertEquals(expectedProperty, actual, () -> String.format("Method %s should map to property '%s'", method.getName(), expectedProperty));
    }
}