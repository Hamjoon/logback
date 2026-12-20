package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanUtil}.
 * Covers normal behaviour, edge cases and expected exception scenarios.
 */
public class BeanUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper bean classes used to obtain Method objects via reflection.   */
    /* --------------------------------------------------------------------- */

    public static class AdderBean {
        public void addItem(String item) { }
        public void addItems(String a, String b) { }          // wrong param count
        public int addNumber(String n) { return 0; }          // wrong return type
        public void add(String s) { }                         // wrong prefix
    }

    public static class GetterBean {
        public int getCount() { return 0; }
        public boolean isEnabled() { return true; }
        public Boolean isAvailable() { return Boolean.TRUE; }
        public String isName() { return ""; }                // is‑prefix but non‑boolean
        public void getNothing() { }                         // void return
        public int getWithParam(int x) { return x; }         // has parameter
        public String getURL() { return ""; }                // property name starts with two caps
    }

    public static class SetterBean {
        public void setValue(int v) { }
        public void setFlag(boolean b, boolean c) { }        // wrong param count
        public int setNumber(int n) { return n; }            // wrong return type
        public void set(String s) { }                        // wrong prefix (should be setX)
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isAdder(..)                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsAdder_Valid() throws Exception {
        Method m = AdderBean.class.getMethod("addItem", String.class);
        assertTrue(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongParameterCount() throws Exception {
        Method m = AdderBean.class.getMethod("addItems", String.class, String.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongReturnType() throws Exception {
        Method m = AdderBean.class.getMethod("addNumber", String.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongPrefix() throws Exception {
        Method m = AdderBean.class.getMethod("add", String.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    @Test(expected = NullPointerException.class)
    public void testIsAdder_NullMethod() {
        BeanUtil.isAdder(null);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isGetter(..)                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsGetter_ValidGet() throws Exception {
        Method m = GetterBean.class.getMethod("getCount");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_ValidIsBooleanPrimitive() throws Exception {
        Method m = GetterBean.class.getMethod("isEnabled");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_ValidIsBooleanObject() throws Exception {
        Method m = GetterBean.class.getMethod("isAvailable");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefixNonBooleanReturn() throws Exception {
        Method m = GetterBean.class.getMethod("isName");
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_VoidReturn() throws Exception {
        Method m = GetterBean.class.getMethod("getNothing");
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_WithParameters() throws Exception {
        Method m = GetterBean.class.getMethod("getWithParam", int.class);
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_WrongPrefix() throws Exception {
        Method m = GetterBean.class.getMethod("getURL");
        // getURL is still a getter (prefix "get") – should be true
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test(expected = NullPointerException.class)
    public void testIsGetter_NullMethod() {
        BeanUtil.isGetter(null);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isSetter(..)                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsSetter_Valid() throws Exception {
        Method m = SetterBean.class.getMethod("setValue", int.class);
        assertTrue(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_WrongParameterCount() throws Exception {
        Method m = SetterBean.class.getMethod("setFlag", boolean.class, boolean.class);
        assertFalse(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_WrongReturnType() throws Exception {
        Method m = SetterBean.class.getMethod("setNumber", int.class);
        assertFalse(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_WrongPrefix() throws Exception {
        Method m = SetterBean.class.getMethod("set", String.class);
        assertFalse(BeanUtil.isSetter(m));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSetter_NullMethod() {
        BeanUtil.isSetter(null);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getPropertyName(..)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertyName_FromGetterGet() throws Exception {
        Method m = GetterBean.class.getMethod("getCount");
        assertEquals("count", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromGetterIs() throws Exception {
        Method m = GetterBean.class.getMethod("isEnabled");
        assertEquals("enabled", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromSetter() throws Exception {
        Method m = SetterBean.class.getMethod("setValue", int.class);
        assertEquals("value", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromAdder() throws Exception {
        Method m = AdderBean.class.getMethod("addItem", String.class);
        assertEquals("item", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoMatch() throws Exception {
        Method m = GetterBean.class.getMethod("getURL");
        // raw property name is "URL", toLowerCamelCase should keep it unchanged
        assertEquals("URL", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NullMethod() {
        try {
            BeanUtil.getPropertyName(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for toLowerCamelCase(..)                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull(BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoLeadingUppercase() {
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
    }

    @Test
    public void testToLowerCamelCase_Normal() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }

    /* --------------------------------------------------------------------- */
    /* Additional edge‑case tests for combined behaviour                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPropertyNameForIsPrefixWithNonBooleanIsIgnored() throws Exception {
        Method m = GetterBean.class.getMethod("isName"); // not a getter per BeanUtil
        // Since prefix matches "is", raw property name = "Name"
        // toLowerCamelCase makes it "name"
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testPropertyNameWhenMethodNameIsExactlyPrefix() throws Exception {
        // Create a synthetic method name that is exactly the prefix, e.g., "get"
        // Use a dummy class with such a method via reflection.
        class Dummy {
            public int get() { return 0; }
        }
        Method m = Dummy.class.getMethod("get");
        // No substring after prefix → rawPropertyName == ""
        assertEquals("", BeanUtil.getPropertyName(m));
    }
}
