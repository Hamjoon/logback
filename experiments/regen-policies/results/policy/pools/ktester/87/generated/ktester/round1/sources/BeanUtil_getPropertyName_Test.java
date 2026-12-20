package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BeanUtil_getPropertyName_Test {

    /**
     * Simple class that provides methods with the various bean prefixes.
     */
    private static class SampleBean {

        public String getName() {
            return null;
        }

        public void setAge(int age) {
        }

        public boolean isActive() {
            return false;
        }

        public void addItem(Object item) {
        }

        public String somethingElse() {
            return null;
        }
    }

    /**
     * Dummy class containing every method name required by the parameterized tests.
     */
    @SuppressWarnings("unused")
    private static class Dummy {

        // Standard prefixes
        public String getName() {
            return null;
        }

        public String getURL() {
            return null;
        }

        public void setValue(String v) {
        }

        public void set() {
        }

        public boolean isActive() {
            return false;
        }

        public boolean is() {
            return false;
        }

        public void addItem(Object o) {
        }

        public void add() {
        }

        // No matching prefix
        public String compute() {
            return null;
        }

        // Prefix precedence cases
        public String getIsEnabled() {
            return null;
        }

        public void setIsReady(String s) {
        }

        // Getter edge cases
        public String get() {
            return null;
        }

        public String getX() {
            return null;
        }

        public String getHTMLParser() {
            return null;
        }

        public String getURLData() {
            return null;
        }

        public String getname() {
            return null;
        }

        public String getter() {
            return null;
        }

        // Setter edge cases
        public void setX(String s) {
        }

        public void setURL(String s) {
        }

        public void setHTML(String s) {
        }

        public void setVersion1(String s) {
        }

        // Boolean getter edge cases
        public boolean isX() {
            return false;
        }

        public boolean isReady() {
            return false;
        }

        // Adder edge cases
        public void addAll(Object o) {
        }

        public void addXML(Object o) {
        }

        // Mixed prefix with numbers
        public String getValue2() {
            return null;
        }
        // The duplicate setVersion1 method has been removed.
    }

    /**
     * Supplies all test cases defined in the JSON specification.
     */
    private static Stream<Arguments> propertyNameProvider() {
        return Stream.of(// ----- Getter prefix (get) -----
        Arguments.of(getMethod("getName"), "name", "Method name starts with 'get'. Substring after prefix is 'Name', which is converted to lower camel case => 'name'."), Arguments.of(getMethod("getURL"), "url", "Handles capitalized abbreviation after 'get'. Substring 'URL' becomes 'url' after lower‑camel conversion."), // ----- Setter prefix (set) -----
        Arguments.of(getMethod("setValue"), "value", "Method name starts with 'set'. Substring after prefix is 'Value', converted to lower camel case => 'value'."), Arguments.of(getMethod("set"), null, "Method name is exactly the prefix 'set' with no following characters. getSubstringIfPrefixMatches returns null, leading to a null result."), // ----- Boolean getter prefix (is) -----
        Arguments.of(getMethod("isActive"), "active", "Method name starts with 'is'. Substring after prefix is 'Active', converted to lower camel case => 'active'."), Arguments.of(getMethod("is"), null, "Method name is exactly the prefix 'is' with no following characters. Returns null."), // ----- Adder prefix (add) -----
        Arguments.of(getMethod("addItem"), "item", "Method name starts with 'add'. Substring after prefix is 'Item', converted to lower camel case => 'item'."), Arguments.of(getMethod("add"), null, "Method name is exactly the prefix 'add' with no following characters. Returns null."), // ----- No matching prefix -----
        Arguments.of(getMethod("compute"), null, "Method name does not start with any known prefix. All substring checks return null, so final result is null."), // ----- Prefix precedence (multiple possible matches) -----
        Arguments.of(getMethod("getIsEnabled"), "isEnabled", "Method name starts with 'get' and also contains 'is' later. The algorithm checks 'get' first, so substring is 'IsEnabled' and lower‑camel case yields 'isEnabled'."), Arguments.of(getMethod("setIsReady"), "isReady", "Method name starts with 'set'. Even though it contains 'is' after the prefix, the first matching prefix ('set') is used, producing 'IsReady' → 'isReady'."), // ----- Getter prefix edge cases -----
        Arguments.of(getMethod("get"), null, "Method name is exactly the getter prefix 'get' with no following characters. No substring can be extracted, so the result is null."), Arguments.of(getMethod("getX"), "x", "Single‑character property after the prefix. Substring 'X' is converted to lower‑camel case => 'x'."), Arguments.of(getMethod("getHTMLParser"), "htmlParser", "Property name starts with an acronym. Substring 'HTMLParser' becomes 'htmlParser' after lower‑camel conversion."), Arguments.of(getMethod("getURLData"), "urlData", "Mixed abbreviation and normal word. Substring 'URLData' converts to 'urlData'."), Arguments.of(getMethod("getname"), "name", "Property name already starts with a lower‑case letter. Substring 'name' stays 'name' after conversion."), Arguments.of(getMethod("getter"), "ter", "Method name begins with the prefix 'get' but the rest of the word is not a conventional property. Substring 'ter' is returned as the property name."), // ----- Setter prefix edge cases -----
        Arguments.of(getMethod("setX"), "x", "Single‑character property after the setter prefix. Substring 'X' → 'x'."), Arguments.of(getMethod("setURL"), "url", "Acronym after setter. Substring 'URL' becomes 'url'."), Arguments.of(getMethod("setHTML"), "html", "All‑caps abbreviation after setter. Substring 'HTML' → 'html'."), Arguments.of(getMethod("setVersion1"), "version1", "Property name contains a numeric suffix. Substring 'Version1' converts to 'version1'."), // ----- Boolean getter (is) edge cases -----
        Arguments.of(getMethod("isX"), "x", "Single‑character boolean property after 'is' prefix. Substring 'X' → 'x'."), Arguments.of(getMethod("isReady"), "ready", "Standard boolean getter. Substring 'Ready' → 'ready'."), // ----- Adder prefix edge cases -----
        Arguments.of(getMethod("addAll"), "all", "Simple adder with a plural word. Substring 'All' → 'all'."), Arguments.of(getMethod("addXML"), "xml", "Acronym after adder. Substring 'XML' becomes 'xml'."), // ----- Mixed prefix with numbers -----
        Arguments.of(getMethod("getValue2"), "value2", "Numeric suffix is preserved. Substring 'Value2' → 'value2'."), Arguments.of(getMethod("setVersion1"), "version1", "Numeric suffix after setter. Substring 'Version1' → 'version1'."), // ----- Null method argument handling -----
        Arguments.of(null, NullPointerException.class, "Passing a null Method reference should cause a NullPointerException when getPropertyName attempts to call method.getName()."));
    }

    /**
     * Helper to obtain a {@link Method} from {@link Dummy} by name.
     */
    private static Method getMethod(String name) {
        try {
            // Find a method with the given name irrespective of parameters
            for (Method m : Dummy.class.getDeclaredMethods()) {
                if (m.getName().equals(name)) {
                    return m;
                }
            }
            throw new IllegalArgumentException("Method '" + name + "' not found in Dummy class.");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getPropertyName_returnsGetterProperty() throws NoSuchMethodException {
        Method method = SampleBean.class.getMethod("getName");
        String property = BeanUtil.getPropertyName(method);
        assertEquals("name", property, "Getter 'getName' should map to property 'name'");
    }

    @Test
    void getPropertyName_returnsSetterProperty() throws NoSuchMethodException {
        Method method = SampleBean.class.getMethod("setAge", int.class);
        String property = BeanUtil.getPropertyName(method);
        assertEquals("age", property, "Setter 'setAge' should map to property 'age'");
    }

    @Test
    void getPropertyName_returnsIsGetterProperty() throws NoSuchMethodException {
        Method method = SampleBean.class.getMethod("isActive");
        String property = BeanUtil.getPropertyName(method);
        assertEquals("active", property, "Boolean getter 'isActive' should map to property 'active'");
    }

    @Test
    void getPropertyName_returnsAdderProperty() throws NoSuchMethodException {
        Method method = SampleBean.class.getMethod("addItem", Object.class);
        String property = BeanUtil.getPropertyName(method);
        assertEquals("item", property, "Adder 'addItem' should map to property 'item'");
    }

    @Test
    void getPropertyName_returnsNullWhenNoPrefixMatches() throws NoSuchMethodException {
        Method method = SampleBean.class.getMethod("somethingElse");
        String property = BeanUtil.getPropertyName(method);
        assertNull(property, "Method without bean prefix should yield null property name");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("propertyNameProvider")
    void getPropertyName_variousScenarios(Method method, Object expected, String description) {
        if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            // Expect a NPE when the supplied method is null
            assertThrows(NullPointerException.class, () -> BeanUtil.getPropertyName(method), description);
        } else {
            String result = BeanUtil.getPropertyName(method);
            if (expected == null) {
                assertNull(result, description);
            } else {
                assertEquals(expected, result, description);
            }
        }
    }
}
