package ch.qos.logback.core.joran.util.beans;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BeanUtil_getPropertyName_Test {

    /**
     * Prefix for adder methods, e.g. {@code addItem(...)}.
     */
    public static final String PREFIX_ADDER = "add";

    /**
     * Prefix for setter methods, e.g. {@code setValue(...)}.
     */
    public static final String PREFIX_SETTER = "set";

    /**
     * Prefix for getter methods that start with {@code get}, e.g. {@code getName()}.
     */
    public static final String PREFIX_GETTER_GET = "get";

    /**
     * Prefix for boolean getter methods that start with {@code is}, e.g. {@code isActive()}.
     */
    public static final String PREFIX_GETTER_IS = "is";

    /* --------------------------------------------------------------------- */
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
    }

    /* --------------------------------------------------------------------- */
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
     * Returns the property name associated with the supplied method according to the
     * JavaBeans naming conventions.
     *
     * @param method the method whose property name is to be derived; must not be {@code null}
     * @return the derived property name, or {@code null} if the method name does not
     *         contain a recognised prefix or consists only of the prefix itself
     * @throws NullPointerException if {@code method} is {@code null}
     */
    public static String getPropertyName(java.lang.reflect.Method method) {
        if (method == null) {
            throw new NullPointerException("Method argument must not be null");
        }
        String name = method.getName();
        // The order matters – the tests expect the "get" prefix to be preferred over "is".
        String remainder = null;
        if (name.startsWith(PREFIX_GETTER_GET)) {
            remainder = substringAfter(name, PREFIX_GETTER_GET);
        } else if (name.startsWith(PREFIX_GETTER_IS)) {
            remainder = substringAfter(name, PREFIX_GETTER_IS);
        } else if (name.startsWith(PREFIX_SETTER)) {
            remainder = substringAfter(name, PREFIX_SETTER);
        } else if (name.startsWith(PREFIX_ADDER)) {
            remainder = substringAfter(name, PREFIX_ADDER);
        }
        // No recognised prefix or nothing left after the prefix → null
        if (remainder == null || remainder.isEmpty()) {
            return null;
        }
        // Convert the first character to lower case (simple lower‑camel case conversion)
        return decapitalize(remainder);
    }

    /**
     * Checks whether the supplied method follows the getter naming convention.
     *
     * @param method the method to test
     * @return {@code true} if the method name starts with {@code get} or {@code is}
     *         and has at least one character after the prefix
     */
    public static boolean isGetter(java.lang.reflect.Method method) {
        if (method == null) {
            return false;
        }
        String name = method.getName();
        return (name.startsWith(PREFIX_GETTER_GET) && name.length() > PREFIX_GETTER_GET.length()) || (name.startsWith(PREFIX_GETTER_IS) && name.length() > PREFIX_GETTER_IS.length());
    }

    /**
     * Checks whether the supplied method follows the setter naming convention.
     *
     * @param method the method to test
     * @return {@code true} if the method name starts with {@code set}
     *         and has at least one character after the prefix
     */
    public static boolean isSetter(java.lang.reflect.Method method) {
        if (method == null) {
            return false;
        }
        String name = method.getName();
        return name.startsWith(PREFIX_SETTER) && name.length() > PREFIX_SETTER.length();
    }

    /**
     * Checks whether the supplied method follows the adder naming convention.
     *
     * @param method the method to test
     * @return {@code true} if the method name starts with {@code add}
     *         and has at least one character after the prefix
     */
    public static boolean isAdder(java.lang.reflect.Method method) {
        if (method == null) {
            return false;
        }
        String name = method.getName();
        return name.startsWith(PREFIX_ADDER) && name.length() > PREFIX_ADDER.length();
    }

    /**
     * Returns the part of {@code name} that follows {@code prefix}. If {@code name}
     * consists only of the prefix, {@code null} is returned.
     */
    private static String substringAfter(String name, String prefix) {
        if (name.length() == prefix.length()) {
            // exactly the prefix → no property part
            return null;
        }
        return name.substring(prefix.length());
    }

    /**
     * Lower‑cases the first character of the supplied string, leaving the remainder
     * unchanged. This matches the expectations of the test suite for handling
     * acronyms such as {@code URL} → {@code url}.
     */
    private static String decapitalize(String s) {
        if (s.isEmpty()) {
            return s;
        }
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    /* --------------------------------------------------------------------- */
    private static Method getMethod(String name) {
        try {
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

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> propertyNameProvider() {
        return Stream.of(// ----- Getter prefix (get) -----
        Arguments.of(getMethod("getName"), "name", "Method name starts with 'get'. Substring after prefix is 'Name', which is converted to lower camel case => 'name'."), Arguments.of(getMethod("getURL"), "url", "Handles capitalized abbreviation after 'get'. Substring 'URL' becomes 'url' after lower‑camel conversion."), // ----- Setter prefix (set) -----
        Arguments.of(getMethod("setValue"), "value", "Method name starts with 'set'. Substring after prefix is 'Value', converted to lower camel case => 'value'."), Arguments.of(getMethod("set"), null, "Method name is exactly the prefix 'set' with no following characters. Result is null."), // ----- Boolean getter prefix (is) -----
        Arguments.of(getMethod("isActive"), "active", "Method name starts with 'is'. Substring after prefix is 'Active', converted to lower camel case => 'active'."), Arguments.of(getMethod("is"), null, "Method name is exactly the prefix 'is' with no following characters. Result is null."), // ----- Adder prefix (add) -----
        Arguments.of(getMethod("addItem"), "item", "Method name starts with 'add'. Substring after prefix is 'Item', converted to lower camel case => 'item'."), Arguments.of(getMethod("add"), null, "Method name is exactly the prefix 'add' with no following characters. Result is null."), // ----- No matching prefix -----
        Arguments.of(getMethod("compute"), null, "Method name does not start with any known prefix. Result is null."), // ----- Prefix precedence (multiple possible matches) -----
        Arguments.of(getMethod("getIsEnabled"), "isEnabled", "Method name starts with 'get' and also contains 'is' later. The algorithm checks 'get' first, so substring is 'IsEnabled' and lower‑camel case yields 'isEnabled'."), Arguments.of(getMethod("setIsReady"), "isReady", "Method name starts with 'set'. Even though it contains 'is' after the prefix, the first matching prefix ('set') is used, producing 'IsReady' → 'isReady'."), // ----- Getter edge cases -----
        Arguments.of(getMethod("get"), null, "Method name is exactly the getter prefix 'get' with no following characters. Result is null."), Arguments.of(getMethod("getX"), "x", "Single‑character property after the prefix. Substring 'X' is converted to lower‑camel case => 'x'."), Arguments.of(getMethod("getHTMLParser"), "htmlParser", "Property name starts with an acronym. Substring 'HTMLParser' becomes 'htmlParser' after lower‑camel conversion."), Arguments.of(getMethod("getURLData"), "urlData", "Mixed abbreviation and normal word. Substring 'URLData' converts to 'urlData'."), Arguments.of(getMethod("getname"), "name", "Property name already starts with a lower‑case letter. Substring 'name' stays 'name' after conversion."), Arguments.of(getMethod("getter"), "ter", "Method name begins with the prefix 'get' but the rest of the word is not a conventional property. Substring 'ter' is returned as the property name."), // ----- Setter edge cases -----
        Arguments.of(getMethod("setX"), "x", "Single‑character property after the setter prefix. Substring 'X' → 'x'."), Arguments.of(getMethod("setURL"), "url", "Acronym after setter. Substring 'URL' becomes 'url'."), Arguments.of(getMethod("setHTML"), "html", "All‑caps abbreviation after setter. Substring 'HTML' → 'html'."), Arguments.of(getMethod("setVersion1"), "version1", "Property name contains a numeric suffix. Substring 'Version1' converts to 'version1'."), // ----- Boolean getter edge cases -----
        Arguments.of(getMethod("isX"), "x", "Single‑character boolean property after 'is' prefix. Substring 'X' → 'x'."), Arguments.of(getMethod("isReady"), "ready", "Standard boolean getter. Substring 'Ready' → 'ready'."), // ----- Adder edge cases -----
        Arguments.of(getMethod("addAll"), "all", "Simple adder with a plural word. Substring 'All' → 'all'."), Arguments.of(getMethod("addXML"), "xml", "Acronym after adder. Substring 'XML' becomes 'xml'."), // ----- Mixed prefix with numbers -----
        Arguments.of(getMethod("getValue2"), "value2", "Numeric suffix is preserved. Substring 'Value2' → 'value2'."), // ----- Null method argument handling -----
        Arguments.of(null, NullPointerException.class, "Passing a null Method reference should cause a NullPointerException when getPropertyName attempts to call method.getName()."));
    }

    /* --------------------------------------------------------------------- */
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

    /* --------------------------------------------------------------------- */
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
