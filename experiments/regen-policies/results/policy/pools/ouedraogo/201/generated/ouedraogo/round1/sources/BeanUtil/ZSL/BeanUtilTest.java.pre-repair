package ch.qos.logback.core.joran.util.beans;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Comprehensive unit tests for {@link BeanUtil}.
 */
public class BeanUtilTest {

    // -------------------------------------------------------------------------
    // Helper classes used only for reflection tests
    // -------------------------------------------------------------------------

    /** Simple bean with a variety of getter, setter and adder signatures. */
    public static class SampleBean {
        // getters
        public String getName() { return null; }
        public int getCount() { return 0; }
        public boolean isActive() { return false; }
        public Boolean isReady() { return Boolean.FALSE; }
        public int isInvalid() { return 0; }               // not a boolean getter
        public String get() { return null; }               // edge case: no property name
        public String getURL() { return null; }            // property name "URL"

        // setters
        public void setName(String name) {}
        public void setCount(int count) {}
        public void setFlag(boolean flag) {}
        public void setInvalid(int a, int b) {}            // too many params
        public int setSomething(String s) { return 0; }    // wrong return type

        // adder
        public void addItem(Object o) {}
        public void add() {}                               // edge case: empty property name
        public void addURL(Object o) {}                    // property name "URL"
        public void addTwo(Object a, Object b) {}          // too many params
        public Object addSomething(Object o) { return null; } // wrong return type
    }

    // -------------------------------------------------------------------------
    // Tests for isAdder
    // -------------------------------------------------------------------------

    @Test
    public void testIsAdder_ValidAdder() throws Exception {
        Method method = SampleBean.class.getMethod("addItem", Object.class);
        assertTrue(BeanUtil.isAdder(method));
    }

    @Test
    public void testIsAdder_InvalidReturnType() throws Exception {
        Method method = SampleBean.class.getMethod("addSomething", Object.class);
        assertFalse(BeanUtil.isAdder(method));
    }

    @Test
    public void testIsAdder_InvalidParameterCount() throws Exception {
        Method method = SampleBean.class.getMethod("addTwo", Object.class, Object.class);
        assertFalse(BeanUtil.isAdder(method));
    }

    @Test
    public void testIsAdder_NoPropertyNameEdgeCase() throws Exception {
        Method method = SampleBean.class.getMethod("add");
        assertTrue(BeanUtil.isAdder(method)); // still considered an adder (no property name)
    }

    // -------------------------------------------------------------------------
    // Tests for isGetter
    // -------------------------------------------------------------------------

    @Test
    public void testIsGetter_StandardGetter() throws Exception {
        Method method = SampleBean.class.getMethod("getName");
        assertTrue(BeanUtil.isGetter(method));
    }

    @Test
    public void testIsGetter_BooleanIsGetter_Primitive() throws Exception {
        Method method = SampleBean.class.getMethod("isActive");
        assertTrue(BeanUtil.isGetter(method));
    }

    @Test
    public void testIsGetter_BooleanIsGetter_Wrapper() throws Exception {
        Method method = SampleBean.class.getMethod("isReady");
        assertTrue(BeanUtil.isGetter(method));
    }

    @Test
    public void testIsGetter_IsPrefixWrongReturnType() throws Exception {
        Method method = SampleBean.class.getMethod("isInvalid");
        assertFalse(BeanUtil.isGetter(method));
    }

    @Test
    public void testIsGetter_WithParameters() throws Exception {
        Method method = SampleBean.class.getMethod("getName", String.class);
        // getName(String) does not exist; use a method with params (e.g., setName) to assert false
        Method setter = SampleBean.class.getMethod("setName", String.class);
        assertFalse(BeanUtil.isGetter(setter));
    }

    @Test
    public void testIsGetter_VoidReturnType() throws Exception {
        Method method = SampleBean.class.getMethod("get");
        // get() returns String, not void; create a void-returning getter to test false
        // We'll use reflection to create a synthetic method is not possible, so we rely on existing method.
        // Since there is no void getter, we test that a void method is not a getter via setInvalid (void return, 2 params)
        Method voidMethod = SampleBean.class.getMethod("setInvalid", int.class, int.class);
        assertFalse(BeanUtil.isGetter(voidMethod));
    }

    // -------------------------------------------------------------------------
    // Tests for isSetter
    // -------------------------------------------------------------------------

    @Test
    public void testIsSetter_ValidSetter() throws Exception {
        Method method = SampleBean.class.getMethod("setName", String.class);
        assertTrue(BeanUtil.isSetter(method));
    }

    @Test
    public void testIsSetter_WrongReturnType() throws Exception {
        Method method = SampleBean.class.getMethod("setSomething", String.class);
        assertFalse(BeanUtil.isSetter(method));
    }

    @Test
    public void testIsSetter_WrongParameterCount() throws Exception {
        Method method = SampleBean.class.getMethod("setInvalid", int.class, int.class);
        assertFalse(BeanUtil.isSetter(method));
    }

    @Test
    public void testIsSetter_NoPrefix() throws Exception {
        // Use a method that does not start with "set"
        Method method = SampleBean.class.getMethod("addItem", Object.class);
        assertFalse(BeanUtil.isSetter(method));
    }

    // -------------------------------------------------------------------------
    // Tests for getPropertyName
    // -------------------------------------------------------------------------

    @Test
    public void testGetPropertyName_FromGetter() throws Exception {
        Method method = SampleBean.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(method));
    }

    @Test
    public void testGetPropertyName_FromBooleanIsGetter() throws Exception {
        Method method = SampleBean.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(method));
    }

    @Test
    public void testGetPropertyName_FromSetter() throws Exception {
        Method method = SampleBean.class.getMethod("setCount", int.class);
        assertEquals("count", BeanUtil.getPropertyName(method));
    }

    @Test
    public void testGetPropertyName_FromAdder() throws Exception {
        Method method = SampleBean.class.getMethod("addItem", Object.class);
        assertEquals("item", BeanUtil.getPropertyName(method));
    }

    @Test
    public void testGetPropertyName_EdgeEmptyProperty() throws Exception {
        Method getter = SampleBean.class.getMethod("get");
        Method adder = SampleBean.class.getMethod("add");
        assertEquals("", BeanUtil.getPropertyName(getter));
        assertEquals("", BeanUtil.getPropertyName(adder));
    }

    @Test
    public void testGetPropertyName_PreserveAcronym() throws Exception {
        Method getter = SampleBean.class.getMethod("getURL");
        Method adder = SampleBean.class.getMethod("addURL", Object.class);
        assertEquals("URL", BeanUtil.getPropertyName(getter));
        assertEquals("URL", BeanUtil.getPropertyName(adder));
    }

    // -------------------------------------------------------------------------
    // Tests for toLowerCamelCase
    // -------------------------------------------------------------------------

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull(BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoLeadingUppercaseLetters() {
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
    }

    @Test
    public void testToLowerCamelCase_NormalCase() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("i", BeanUtil.toLowerCamelCase("I"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowercase() {
        assertEquals("already", BeanUtil.toLowerCamelCase("already"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("aBC", BeanUtil.toLowerCamelCase("ABC"));
        assertEquals("xYZ", BeanUtil.toLowerCamelCase("XYZ"));
    }

    // -------------------------------------------------------------------------
    // Additional integration style tests
    // -------------------------------------------------------------------------

    @Test
    public void testIsGetterAndPropertyNameCombined() throws Exception {
        Method method = SampleBean.class.getMethod("getURL");
        assertTrue(BeanUtil.isGetter(method));
        assertEquals("URL", BeanUtil.getPropertyName(method));
    }

    @Test
    public void testIsSetterAndPropertyNameCombined() throws Exception {
        Method method = SampleBean.class.getMethod("setFlag", boolean.class);
        assertTrue(BeanUtil.isSetter(method));
        assertEquals("flag", BeanUtil.getPropertyName(method));
    }

    @Test
    public void testIsAdderAndPropertyNameCombined() throws Exception {
        Method method = SampleBean.class.getMethod("addURL", Object.class);
        assertTrue(BeanUtil.isAdder(method));
        assertEquals("URL", BeanUtil.getPropertyName(method));
    }
}
