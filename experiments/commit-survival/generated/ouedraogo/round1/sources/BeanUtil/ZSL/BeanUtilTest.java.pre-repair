package ch.qos.logback.core.joran.util.beans;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit4 test suite for {@link BeanUtil}.
 */
public class BeanUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes containing methods with various signatures            */
    /* --------------------------------------------------------------------- */

    // A class with valid and invalid getter methods
    public static class GetterSamples {
        public String getName() { return ""; }
        public int getCount() { return 0; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }

        // Invalid getters
        public void getVoid() {}
        public String getWithParam(String p) { return p; }
        public String fetchName() { return ""; } // wrong prefix
        public int isNumber() { return 5; } // 'is' prefix but non‑boolean return
    }

    // A class with valid and invalid setter methods
    public static class SetterSamples {
        public void setName(String name) {}
        public void setCount(int count) {}

        // Invalid setters
        public String setReturnString(String s) { return s; } // non‑void return
        public void setNoParam() {} // zero parameters
        public void setTwoParams(String a, String b) {} // two parameters
        public void assignName(String name) {} // wrong prefix
    }

    // A class with valid and invalid adder methods
    public static class AdderSamples {
        public void addItem(String item) {}
        public void addListener(Object listener) {}

        // Invalid adders
        public String addAndReturn(String s) { return s; } // non‑void return
        public void addNoParam() {} // zero parameters
        public void addTwoParams(String a, String b) {} // two parameters
        public void insertItem(String item) {} // wrong prefix
    }

    // A class with methods that have no matching bean prefix
    public static class MiscSamples {
        public void doSomething() {}
        public int compute() { return 0; }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isGetter                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsGetter_ValidGetters() throws Exception {
        Method m1 = GetterSamples.class.getMethod("getName");
        Method m2 = GetterSamples.class.getMethod("getCount");
        Method m3 = GetterSamples.class.getMethod("isActive");
        Method m4 = GetterSamples.class.getMethod("isEnabled");

        assertTrue(BeanUtil.isGetter(m1));
        assertTrue(BeanUtil.isGetter(m2));
        assertTrue(BeanUtil.isGetter(m3));
        assertTrue(BeanUtil.isGetter(m4));
    }

    @Test
    public void testIsGetter_InvalidGetters() throws Exception {
        Method voidGetter = GetterSamples.class.getMethod("getVoid");
        Method paramGetter = GetterSamples.class.getMethod("getWithParam", String.class);
        Method wrongPrefix = GetterSamples.class.getMethod("fetchName");
        Method nonBooleanIs = GetterSamples.class.getMethod("isNumber");

        assertFalse(BeanUtil.isGetter(voidGetter));
        assertFalse(BeanUtil.isGetter(paramGetter));
        assertFalse(BeanUtil.isGetter(wrongPrefix));
        assertFalse(BeanUtil.isGetter(nonBooleanIs));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isSetter                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsSetter_ValidSetters() throws Exception {
        Method m1 = SetterSamples.class.getMethod("setName", String.class);
        Method m2 = SetterSamples.class.getMethod("setCount", int.class);

        assertTrue(BeanUtil.isSetter(m1));
        assertTrue(BeanUtil.isSetter(m2));
    }

    @Test
    public void testIsSetter_InvalidSetters() throws Exception {
        Method nonVoidReturn = SetterSamples.class.getMethod("setReturnString", String.class);
        Method zeroParams = SetterSamples.class.getMethod("setNoParam");
        Method twoParams = SetterSamples.class.getMethod("setTwoParams", String.class, String.class);
        Method wrongPrefix = SetterSamples.class.getMethod("assignName", String.class);

        assertFalse(BeanUtil.isSetter(nonVoidReturn));
        assertFalse(BeanUtil.isSetter(zeroParams));
        assertFalse(BeanUtil.isSetter(twoParams));
        assertFalse(BeanUtil.isSetter(wrongPrefix));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isAdder                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsAdder_ValidAdders() throws Exception {
        Method m1 = AdderSamples.class.getMethod("addItem", String.class);
        Method m2 = AdderSamples.class.getMethod("addListener", Object.class);

        assertTrue(BeanUtil.isAdder(m1));
        assertTrue(BeanUtil.isAdder(m2));
    }

    @Test
    public void testIsAdder_InvalidAdders() throws Exception {
        Method nonVoidReturn = AdderSamples.class.getMethod("addAndReturn", String.class);
        Method zeroParams = AdderSamples.class.getMethod("addNoParam");
        Method twoParams = AdderSamples.class.getMethod("addTwoParams", String.class, String.class);
        Method wrongPrefix = AdderSamples.class.getMethod("insertItem", String.class);

        assertFalse(BeanUtil.isAdder(nonVoidReturn));
        assertFalse(BeanUtil.isAdder(zeroParams));
        assertFalse(BeanUtil.isAdder(twoParams));
        assertFalse(BeanUtil.isAdder(wrongPrefix));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getPropertyName                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertyName_GettersAndSetters() throws Exception {
        // getters
        Method getName = GetterSamples.class.getMethod("getName");
        Method isActive = GetterSamples.class.getMethod("isActive");
        // setters
        Method setCount = SetterSamples.class.getMethod("setCount", int.class);
        // adder
        Method addListener = AdderSamples.class.getMethod("addListener", Object.class);

        assertEquals("name", BeanUtil.getPropertyName(getName));
        assertEquals("active", BeanUtil.getPropertyName(isActive));
        assertEquals("count", BeanUtil.getPropertyName(setCount));
        assertEquals("listener", BeanUtil.getPropertyName(addListener));
    }

    @Test
    public void testGetPropertyName_EdgeCases() throws Exception {
        // Method with prefix but no remaining characters
        class EmptyPrefix {
            public void set() {}
        }
        Method emptySet = EmptyPrefix.class.getMethod("set");
        // Method with non‑bean prefix should return null after toLowerCamelCase (null)
        Method misc = MiscSamples.class.getMethod("doSomething");

        assertNull(BeanUtil.getPropertyName(emptySet));
        assertNull(BeanUtil.getPropertyName(misc));
    }

    @Test
    public void testGetPropertyName_CamelCaseHandling() throws Exception {
        class Complex {
            public String getURL() { return ""; } // property "URL" should stay uppercase
            public void setHTML(String html) {}
            public boolean isX() { return true; }
        }
        Method getURL = Complex.class.getMethod("getURL");
        Method setHTML = Complex.class.getMethod("setHTML", String.class);
        Method isX = Complex.class.getMethod("isX");

        assertEquals("URL", BeanUtil.getPropertyName(getURL)); // two leading caps -> unchanged
        assertEquals("HTML", BeanUtil.getPropertyName(setHTML)); // two leading caps -> unchanged
        assertEquals("x", BeanUtil.getPropertyName(isX)); // single leading cap -> decapitalize
    }

    /* --------------------------------------------------------------------- */
    /* Tests for toLowerCamelCase                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToLowerCamelCase_NullAndEmpty() {
        assertNull(BeanUtil.toLowerCamelCase(null));
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoLeadingUppercase() {
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("HTMLParser", BeanUtil.toLowerCamelCase("HTMLParser"));
    }

    @Test
    public void testToLowerCamelCase_SingleLeadingUppercase() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("x", BeanUtil.toLowerCamelCase("X"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowercase() {
        assertEquals("value", BeanUtil.toLowerCamelCase("value"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
        assertEquals("iD", BeanUtil.toLowerCamelCase("ID")); // two caps -> unchanged, but "ID" length 2, both caps, stays "ID"
        // Verify the special rule: when second char is uppercase, whole string unchanged
        assertEquals("ID", BeanUtil.toLowerCamelCase("ID"));
    }
}
