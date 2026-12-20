package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtilTest {

    /* --------------------------------------------------------------
     * Helper classes – they contain methods that will be used via
     * reflection to exercise BeanUtil's public API.
     * -------------------------------------------------------------- */
    private static class SampleBean {
        // valid adder
        public void addItem(String item) { }

        // invalid adder – wrong return type
        public String addWrongReturn(String item) { return item; }

        // invalid adder – wrong parameter count
        public void addTwoParams(String a, String b) { }

        // valid setter
        public void setValue(int v) { }

        // invalid setter – returns something
        public int setReturns(int v) { return v; }

        // invalid setter – no parameters
        public void setNoParam() { }

        // valid getter (get)
        public int getValue() { return 0; }

        // invalid getter – has parameters
        public int getWithParam(int p) { return p; }

        // invalid getter – returns void
        public void getVoid() { }

        // valid boolean getter (is) – primitive
        public boolean isActive() { return true; }

        // valid boolean getter (is) – wrapper
        public Boolean isReady() { return Boolean.FALSE; }

        // invalid "is" getter – returns non‑boolean
        public String isNotBoolean() { return "no"; }

        // method with no bean prefix
        public void fooBar() { }
    }

    /* --------------------------------------------------------------
     * 1. Tests for isAdder(...)
     * -------------------------------------------------------------- */
    @Test
    public void testIsAdder_Valid() throws Exception {
        Method m = SampleBean.class.getMethod("addItem", String.class);
        assertTrue(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongReturnType() throws Exception {
        Method m = SampleBean.class.getMethod("addWrongReturn", String.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongParameterCount() throws Exception {
        Method m = SampleBean.class.getMethod("addTwoParams", String.class, String.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    /* --------------------------------------------------------------
     * 2. Tests for isSetter(...)
     * -------------------------------------------------------------- */
    @Test
    public void testIsSetter_Valid() throws Exception {
        Method m = SampleBean.class.getMethod("setValue", int.class);
        assertTrue(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_ReturnsValue() throws Exception {
        Method m = SampleBean.class.getMethod("setReturns", int.class);
        assertFalse(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_NoParameters() throws Exception {
        Method m = SampleBean.class.getMethod("setNoParam");
        assertFalse(BeanUtil.isSetter(m));
    }

    /* --------------------------------------------------------------
     * 3. Tests for isGetter(...)
     * -------------------------------------------------------------- */
    @Test
    public void testIsGetter_GetPrefix_Valid() throws Exception {
        Method m = SampleBean.class.getMethod("getValue");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_GetPrefix_WithParameters() throws Exception {
        Method m = SampleBean.class.getMethod("getWithParam", int.class);
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_GetPrefix_VoidReturn() throws Exception {
        Method m = SampleBean.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefix_PrimitiveBoolean() throws Exception {
        Method m = SampleBean.class.getMethod("isActive");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefix_WrapperBoolean() throws Exception {
        Method m = SampleBean.class.getMethod("isReady");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefix_NonBooleanReturn() throws Exception {
        Method m = SampleBean.class.getMethod("isNotBoolean");
        assertFalse(BeanUtil.isGetter(m));
    }

    /* --------------------------------------------------------------
     * 4. Tests for getPropertyName(...)
     * -------------------------------------------------------------- */
    @Test
    public void testGetPropertyName_FromGetter() throws Exception {
        Method m = SampleBean.class.getMethod("getValue");
        assertEquals("value", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromSetter() throws Exception {
        Method m = SampleBean.class.getMethod("setValue", int.class);
        assertEquals("value", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromIsGetter() throws Exception {
        Method m = SampleBean.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromAdder() throws Exception {
        Method m = SampleBean.class.getMethod("addItem", String.class);
        assertEquals("item", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoMatchingPrefix() throws Exception {
        Method m = SampleBean.class.getMethod("fooBar");
        assertNull(BeanUtil.getPropertyName(m));
    }

    /* --------------------------------------------------------------
     * 5. Tests for toLowerCamelCase(...)
     * -------------------------------------------------------------- */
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
    public void testToLowerCamelCase_SingleUppercase() {
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }

    @Test
    public void testToLowerCamelCase_NormalCase() {
        assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
        assertEquals("x", BeanUtil.toLowerCamelCase("x"));
    }
}
