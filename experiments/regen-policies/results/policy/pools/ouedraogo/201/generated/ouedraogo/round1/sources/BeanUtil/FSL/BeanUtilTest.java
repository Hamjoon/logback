package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive unit tests for {@link BeanUtil}.
 */
public class BeanUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes containing methods with various signatures            */
    /* --------------------------------------------------------------------- */

    /** Sample bean with a mixture of getter, setter, adder and unrelated methods. */
    private static class SampleBean {

        // ----- getters ----------------------------------------------------
        public String getName() { return null; }
        public int getAge() { return 0; }
        public Boolean isActive() { return Boolean.TRUE; }
        public boolean isEnabled() { return true; }

        // false getters
        public void getVoid() {}
        public String getWithParam(String p) { return null; }
        public String isNotBoolean() { return null; } // starts with "is" but return not boolean

        // ----- setters ----------------------------------------------------
        public void setName(String name) {}
        public void setAge(int age) {}
        public String setWrongReturn(String s) { return s; } // non‑void return
        public void setNoParam() {} // no parameters

        // ----- adders -----------------------------------------------------
        public void addListener(Object listener) {}
        public void add() {} // no parameter
        public int addInvalid(Object o) { return 0; } // non‑void return

        // ----- other methods -----------------------------------------------
        public String toString() { return super.toString(); }
        public static void staticMethod() {}
    }

    /** Bean with property names that start with two uppercase letters. */
    private static class UpperCaseBean {
        public String getURL() { return null; }
        public void setURL(String url) {}
        public void addXML(Object o) {}
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isGetter                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsGetter_ValidGetters() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method getAge = SampleBean.class.getMethod("getAge");
        Method isActive = SampleBean.class.getMethod("isActive");
        Method isEnabled = SampleBean.class.getMethod("isEnabled");

        assertTrue(BeanUtil.isGetter(getName));
        assertTrue(BeanUtil.isGetter(getAge));
        assertTrue(BeanUtil.isGetter(isActive));
        assertTrue(BeanUtil.isGetter(isEnabled));
    }

    @Test
    public void testIsGetter_InvalidGetters() throws Exception {
        Method getVoid = SampleBean.class.getMethod("getVoid");
        Method getWithParam = SampleBean.class.getMethod("getWithParam", String.class);
        Method isNotBoolean = SampleBean.class.getMethod("isNotBoolean");
        Method staticMethod = SampleBean.class.getMethod("staticMethod");

        assertFalse(BeanUtil.isGetter(getVoid));
        assertFalse(BeanUtil.isGetter(getWithParam));
        assertFalse(BeanUtil.isGetter(isNotBoolean));
        // static methods are still regular methods; they have no parameters and a void return,
        // but they do not start with "get"/"is", so should be false.
        assertFalse(BeanUtil.isGetter(staticMethod));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isSetter                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsSetter_ValidSetters() throws Exception {
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method setAge = SampleBean.class.getMethod("setAge", int.class);

        assertTrue(BeanUtil.isSetter(setName));
        assertTrue(BeanUtil.isSetter(setAge));
    }

    @Test
    public void testIsSetter_InvalidSetters() throws Exception {
        Method setWrongReturn = SampleBean.class.getMethod("setWrongReturn", String.class);
        Method setNoParam = SampleBean.class.getMethod("setNoParam");
        Method getName = SampleBean.class.getMethod("getName");

        assertFalse(BeanUtil.isSetter(setWrongReturn)); // non‑void return
        assertFalse(BeanUtil.isSetter(setNoParam));     // zero parameters
        assertFalse(BeanUtil.isSetter(getName));        // not a setter prefix
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isAdder                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsAdder_ValidAdders() throws Exception {
        Method addListener = SampleBean.class.getMethod("addListener", Object.class);
        Method addURL = UpperCaseBean.class.getMethod("addXML", Object.class);

        assertTrue(BeanUtil.isAdder(addListener));
        assertTrue(BeanUtil.isAdder(addURL));
    }

    @Test
    public void testIsAdder_InvalidAdders() throws Exception {
        Method addNoParam = SampleBean.class.getMethod("add");
        Method addInvalid = SampleBean.class.getMethod("addInvalid", Object.class);
        Method setName = SampleBean.class.getMethod("setName", String.class);

        assertFalse(BeanUtil.isAdder(addNoParam));   // wrong parameter count
        assertFalse(BeanUtil.isAdder(addInvalid));   // non‑void return
        assertFalse(BeanUtil.isAdder(setName));      // wrong prefix
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getPropertyName                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertyName_GetterPrefix() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method getURL = UpperCaseBean.class.getMethod("getURL");

        // "Name" -> "name"
        assertEquals("name", BeanUtil.getPropertyName(getName));
        // "URL" -> stays "URL" because first two chars are uppercase
        assertEquals("URL", BeanUtil.getPropertyName(getURL));
    }

    @Test
    public void testGetPropertyName_IsPrefix() throws Exception {
        Method isActive = SampleBean.class.getMethod("isActive");
        Method isEnabled = SampleBean.class.getMethod("isEnabled");

        // "Active" -> "active"
        assertEquals("active", BeanUtil.getPropertyName(isActive));
        // "Enabled" -> "enabled"
        assertEquals("enabled", BeanUtil.getPropertyName(isEnabled));
    }

    @Test
    public void testGetPropertyName_SetterPrefix() throws Exception {
        Method setAge = SampleBean.class.getMethod("setAge", int.class);
        Method setURL = UpperCaseBean.class.getMethod("setURL", String.class);

        // "Age" -> "age"
        assertEquals("age", BeanUtil.getPropertyName(setAge));
        // "URL" -> remains "URL"
        assertEquals("URL", BeanUtil.getPropertyName(setURL));
    }

    @Test
    public void testGetPropertyName_AdderPrefix() throws Exception {
        Method addListener = SampleBean.class.getMethod("addListener", Object.class);
        Method addXML = UpperCaseBean.class.getMethod("addXML", Object.class);

        // "Listener" -> "listener"
        assertEquals("listener", BeanUtil.getPropertyName(addListener));
        // "XML" -> stays "XML"
        assertEquals("XML", BeanUtil.getPropertyName(addXML));
    }

    @Test
    public void testGetPropertyName_NoMatchingPrefix() throws Exception {
        Method toString = SampleBean.class.getMethod("toString");
        // No bean prefix, rawPropertyName becomes null, toLowerCamelCase(null) returns null
        assertNull(BeanUtil.getPropertyName(toString));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for toLowerCamelCase                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToLowerCamelCase_NullAndEmpty() {
        assertNull(BeanUtil.toLowerCamelCase(null));
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_FirstTwoUppercase() {
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
    }

    @Test
    public void testToLowerCamelCase_NormalCases() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("age", BeanUtil.toLowerCamelCase("Age"));
        assertEquals("i", BeanUtil.toLowerCamelCase("I"));
        assertEquals("aBC", BeanUtil.toLowerCamelCase("aBC")); // first char already lower
    }

    @Test
    public void testToLowerCamelCase_SingleUpperChar() {
        assertEquals("x", BeanUtil.toLowerCamelCase("X"));
    }

    /* --------------------------------------------------------------------- */
    /* Additional edge cases for property name extraction                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertyName_ComplexScenario() throws Exception {
        // Method name that matches multiple prefixes: "getURL" also starts with "get"
        Method getURL = UpperCaseBean.class.getMethod("getURL");
        // Expected: rawPropertyName = "URL" (from PREFIX_GETTER_GET) -> toLowerCamelCase keeps "URL"
        assertEquals("URL", BeanUtil.getPropertyName(getURL));

        // Method name "setURL" also matches setter prefix; same result.
        Method setURL = UpperCaseBean.class.getMethod("setURL", String.class);
        assertEquals("URL", BeanUtil.getPropertyName(setURL));
    }

    @Test
    public void testGetPropertyName_PrefixOnly() throws Exception {
        // A method that is exactly the prefix with no property part.
        class PrefixOnly {
            public void set() {}
            public void get() {}
            public void add() {}
            public boolean is() { return true; }
        }

        Method set = PrefixOnly.class.getMethod("set");
        Method get = PrefixOnly.class.getMethod("get");
        Method add = PrefixOnly.class.getMethod("add");
        Method is = PrefixOnly.class.getMethod("is");

        // rawPropertyName will be empty string; toLowerCamelCase("") returns ""
        assertEquals("", BeanUtil.getPropertyName(set));
        assertEquals("", BeanUtil.getPropertyName(get));
        assertEquals("", BeanUtil.getPropertyName(add));
        assertEquals("", BeanUtil.getPropertyName(is));
    }
}
