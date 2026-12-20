package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtilTest {

    /* ---------------------------------------------------------
     * Helper classes that contain methods used for reflection.
     * --------------------------------------------------------- */
    public static class SampleAdder {
        public void addItem(String s) {}
        public void addItem(String s, int i) {}          // two parameters
        public int addItemReturn(String s) { return 0; } // non‑void return
    }

    public static class SampleGetter {
        public String getName() { return ""; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public String getWithParam(String p) { return ""; } // has parameter
        public void getVoid() {}                           // void return
        public int isNumber() { return 5; }                // is‑prefix but not boolean
    }

    public static class SampleSetter {
        public void setValue(int v) {}
        public int setValueReturn(int v) { return v; } // non‑void return
        public void setValueTwoParams(int v, String s) {} // too many params
        public void set(int v) {} // prefix matches but no property name
    }

    public static class SampleMixed {
        public String getURL() { return ""; } // property name "URL" (first two caps)
        public void setURL(String u) {}
        public void addListener(Object l) {}
        public void add() {} // adder with no property name
    }

    /* ---------------------------------------------------------
     * Tests for isAdder()
     * --------------------------------------------------------- */
    @Test
    public void testIsAdder_Positive() throws Exception {
        Method m = SampleAdder.class.getMethod("addItem", String.class);
        assertTrue(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongParameterCount() throws Exception {
        Method m = SampleAdder.class.getMethod("addItem", String.class, int.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_NonVoidReturn() throws Exception {
        Method m = SampleAdder.class.getMethod("addItemReturn", String.class);
        assertFalse(BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongPrefix() throws Exception {
        Method m = SampleAdder.class.getMethod("addItem", String.class);
        // rename method via reflection is not possible; use a different method
        Method notAdder = SampleSetter.class.getMethod("setValue", int.class);
        assertFalse(BeanUtil.isAdder(notAdder));
    }

    /* ---------------------------------------------------------
     * Tests for isGetter()
     * --------------------------------------------------------- */
    @Test
    public void testIsGetter_GetPrefix() throws Exception {
        Method m = SampleGetter.class.getMethod("getName");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefixBooleanPrimitive() throws Exception {
        Method m = SampleGetter.class.getMethod("isActive");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefixBooleanWrapper() throws Exception {
        Method m = SampleGetter.class.getMethod("isEnabled");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_HasParameters() throws Exception {
        Method m = SampleGetter.class.getMethod("getWithParam", String.class);
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_VoidReturn() throws Exception {
        Method m = SampleGetter.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsPrefixNonBoolean() throws Exception {
        Method m = SampleGetter.class.getMethod("isNumber");
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_WrongPrefix() throws Exception {
        Method m = SampleSetter.class.getMethod("setValue", int.class);
        assertFalse(BeanUtil.isGetter(m));
    }

    /* ---------------------------------------------------------
     * Tests for isSetter()
     * --------------------------------------------------------- */
    @Test
    public void testIsSetter_Positive() throws Exception {
        Method m = SampleSetter.class.getMethod("setValue", int.class);
        assertTrue(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_WrongParameterCount() throws Exception {
        Method m = SampleSetter.class.getMethod("setValueTwoParams", int.class, String.class);
        assertFalse(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_NonVoidReturn() throws Exception {
        Method m = SampleSetter.class.getMethod("setValueReturn", int.class);
        assertFalse(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_WrongPrefix() throws Exception {
        Method m = SampleGetter.class.getMethod("getName");
        assertFalse(BeanUtil.isSetter(m));
    }

    /* ---------------------------------------------------------
     * Tests for getPropertyName()
     * --------------------------------------------------------- */
    @Test
    public void testGetPropertyName_Getter() throws Exception {
        Method m = SampleGetter.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_IsGetter() throws Exception {
        Method m = SampleGetter.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Setter() throws Exception {
        Method m = SampleSetter.class.getMethod("setValue", int.class);
        assertEquals("value", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Adder() throws Exception {
        Method m = SampleMixed.class.getMethod("addListener", Object.class);
        assertEquals("listener", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoPropertyPart() throws Exception {
        Method m = SampleSetter.class.getMethod("set", int.class);
        // raw property name is empty string; toLowerCamelCase returns empty string
        assertEquals("", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_UnknownPrefix() throws Exception {
        Method m = Object.class.getMethod("toString");
        // No matching prefix → rawPropertyName stays null → result null
        assertNull(BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FirstTwoUpperCase() throws Exception {
        Method m = SampleMixed.class.getMethod("getURL");
        // raw property name = "URL", toLowerCamelCase should keep it unchanged
        assertEquals("URL", BeanUtil.getPropertyName(m));
    }

    /* ---------------------------------------------------------
     * Tests for toLowerCamelCase()
     * --------------------------------------------------------- */
    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull(BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLower() {
        assertEquals("name", BeanUtil.toLowerCamelCase("name"));
    }

    @Test
    public void testToLowerCamelCase_FirstCharUpper() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
    }

    @Test
    public void testToLowerCamelCase_FirstTwoUpper() {
        // According to spec, keep as‑is when first two chars are upper case
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
    }

    @Test
    public void testToLowerCamelCase_SingleUpperChar() {
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
    }
}
