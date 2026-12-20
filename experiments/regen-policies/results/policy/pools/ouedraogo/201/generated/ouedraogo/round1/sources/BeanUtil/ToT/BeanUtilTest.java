package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtilTest {

    /**
     * Simple bean used only for reflection in the tests.
     */
    public static class SampleBean {

        // getters
        public String getName() { return null; }
        public String getURL() { return null; }
        public boolean isActive() { return false; }
        public Boolean isEnabled() { return null; }
        public int getWithParam(String p) { return 0; }          // not a getter (has param)
        public void getVoid() {}                               // not a getter (void return)
        public int isNotBoolean() { return 0; }               // not a getter (wrong return type)

        // setters
        public void setName(String name) {}
        public void set() {}                                   // not a setter (no param)
        public void setValue(int v, int w) {}                  // not a setter (too many params)
        public int setIntReturn(String s) { return 0; }        // not a setter (non‑void return)

        // adder
        public void addItem(Object o) {}
        public void add() {}                                   // not an adder (no param)
        public void addTwo(Object o1, Object o2) {}           // not an adder (too many params)
        public int addInt(Object o) { return 0; }              // not an adder (non‑void return)

        // method with no bean prefix
        public void foo() {}
    }

    /* -------------------- isAdder -------------------- */

    @Test
    public void testIsAdder_Positive() throws Exception {
        Method m = SampleBean.class.getMethod("addItem", Object.class);
        assertTrue("addItem(Object) should be recognised as an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_NoParam() throws Exception {
        Method m = SampleBean.class.getMethod("add");
        assertFalse("add() has no parameters and should not be an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_TooManyParams() throws Exception {
        Method m = SampleBean.class.getMethod("addTwo", Object.class, Object.class);
        assertFalse("addTwo(Object, Object) has two parameters and should not be an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_NonVoidReturn() throws Exception {
        Method m = SampleBean.class.getMethod("addInt", Object.class);
        assertFalse("addInt(Object) returns int and should not be an adder", BeanUtil.isAdder(m));
    }

    /* -------------------- isGetter -------------------- */

    @Test
    public void testIsGetter_Positive_GetPrefix() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertTrue("getName() should be recognised as a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_GetPrefix_WithUppercaseAcronym() throws Exception {
        Method m = SampleBean.class.getMethod("getURL");
        assertTrue("getURL() should be recognised as a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsPrefix_PrimitiveBoolean() throws Exception {
        Method m = SampleBean.class.getMethod("isActive");
        assertTrue("isActive() should be recognised as a boolean getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsPrefix_WrapperBoolean() throws Exception {
        Method m = SampleBean.class.getMethod("isEnabled");
        assertTrue("isEnabled() should be recognised as a Boolean getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_HasParameters() throws Exception {
        Method m = SampleBean.class.getMethod("getWithParam", String.class);
        assertFalse("getWithParam(String) has parameters and should not be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_VoidReturn() throws Exception {
        Method m = SampleBean.class.getMethod("getVoid");
        assertFalse("getVoid() returns void and should not be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_IsPrefix_NonBooleanReturn() throws Exception {
        Method m = SampleBean.class.getMethod("isNotBoolean");
        assertFalse("isNotBoolean() returns int and should not be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_NoBeanPrefix() throws Exception {
        Method m = SampleBean.class.getMethod("foo");
        assertFalse("foo() does not start with get/is and should not be a getter", BeanUtil.isGetter(m));
    }

    /* -------------------- isSetter -------------------- */

    @Test
    public void testIsSetter_Positive() throws Exception {
        Method m = SampleBean.class.getMethod("setName", String.class);
        assertTrue("setName(String) should be recognised as a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_NoParam() throws Exception {
        Method m = SampleBean.class.getMethod("set");
        assertFalse("set() has no parameters and should not be a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_TooManyParams() throws Exception {
        Method m = SampleBean.class.getMethod("setValue", int.class, int.class);
        assertFalse("setValue(int, int) has two parameters and should not be a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_NonVoidReturn() throws Exception {
        Method m = SampleBean.class.getMethod("setIntReturn", String.class);
        assertFalse("setIntReturn(String) returns int and should not be a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_NoBeanPrefix() throws Exception {
        Method m = SampleBean.class.getMethod("foo");
        assertFalse("foo() does not start with set and should not be a setter", BeanUtil.isSetter(m));
    }

    /* -------------------- getPropertyName -------------------- */

    @Test
    public void testGetPropertyName_Getter() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertEquals("Property name for getName() should be 'name'", "name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Getter_WithAcronym() throws Exception {
        Method m = SampleBean.class.getMethod("getURL");
        assertEquals("Property name for getURL() should be 'URL'", "URL", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_IsGetter() throws Exception {
        Method m = SampleBean.class.getMethod("isActive");
        assertEquals("Property name for isActive() should be 'active'", "active", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Setter() throws Exception {
        Method m = SampleBean.class.getMethod("setName", String.class);
        assertEquals("Property name for setName(String) should be 'name'", "name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Adder() throws Exception {
        Method m = SampleBean.class.getMethod("addItem", Object.class);
        assertEquals("Property name for addItem(Object) should be 'item'", "item", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_EmptyRawName() throws Exception {
        // Define a method named exactly "get" that returns something.
        class Dummy {
            public String get() { return null; }
        }
        Method m = Dummy.class.getMethod("get");
        // rawPropertyName will be empty string, toLowerCamelCase("") returns "".
        assertEquals("Empty raw property name should result in empty string", "", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoMatch() throws Exception {
        Method m = SampleBean.class.getMethod("foo");
        assertNull("Method without bean prefix should yield null property name", BeanUtil.getPropertyName(m));
    }

    /* -------------------- toLowerCamelCase -------------------- */

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull("Null input should return null", BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("Empty string should be returned unchanged", "", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_SingleUppercaseChar() {
        assertEquals("Single uppercase char should be lowercased", "x", BeanUtil.toLowerCamelCase("X"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowercase() {
        assertEquals("Already lowercased string stays the same", "name", BeanUtil.toLowerCamelCase("name"));
    }

    @Test
    public void testToLowerCamelCase_NormalCapitalization() {
        assertEquals("First character should be lowercased", "url", BeanUtil.toLowerCamelCase("URL"));
    }

    @Test
    public void testToLowerCamelCase_TwoLeadingUppercaseLetters() {
        // According to the contract, if the first two chars are uppercase, the string is returned unchanged.
        assertEquals("String with two leading uppercase letters stays unchanged", "ABc", BeanUtil.toLowerCamelCase("ABc"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("Mixed case string should have only first char lowercased", "uRL", BeanUtil.toLowerCamelCase("URL"));
    }

    @Test
    public void testToLowerCamelCase_LowercaseFirstUppercaseSecond() {
        // Example: "aBc" – first char already lower, should stay unchanged.
        assertEquals("String with lower first char stays unchanged", "aBc", BeanUtil.toLowerCamelCase("aBc"));
    }
}
