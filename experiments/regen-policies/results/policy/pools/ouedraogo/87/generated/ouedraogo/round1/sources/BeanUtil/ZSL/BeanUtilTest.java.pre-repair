package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes containing methods that will be inspected via reflection */
    /* --------------------------------------------------------------------- */

    /** Simple bean with a correct adder method. */
    public static class ValidAdderBean {
        public void addItem(String item) { }
    }

    /** Bean with an adder‑like method that returns a value (invalid). */
    public static class InvalidAdderReturnBean {
        public String addItem(String item) { return item; }
    }

    /** Bean with an adder‑like method that takes two arguments (invalid). */
    public static class InvalidAdderParamsBean {
        public void addItem(String a, String b) { }
    }

    /** Bean with a method that does not start with “add”. */
    public static class NonAdderBean {
        public void insertItem(String item) { }
    }

    /** Bean with proper getter methods. */
    public static class ValidGetterBean {
        public int getCount() { return 0; }
        public boolean isEnabled() { return true; }
        public Boolean isAvailable() { return Boolean.FALSE; }
    }

    /** Bean with getter‑like methods that are invalid. */
    public static class InvalidGetterBean {
        public void getVoid() { }
        public int getWithParam(int x) { return x; }
        public String isNotBoolean() { return "no"; }
        public boolean isWithParam(boolean b) { return b; }
        public int fetchNumber() { return 42; } // wrong prefix
    }

    /** Bean with proper setter methods. */
    public static class ValidSetterBean {
        public void setName(String name) { }
        public void setCount(int count) { }
    }

    /** Bean with setter‑like methods that are invalid. */
    public static class InvalidSetterBean {
        public int setName(String name) { return 0; }      // non‑void return
        public void set() { }                             // missing parameter
        public void setName(String name, int id) { }      // too many parameters
        public void assignName(String name) { }           // wrong prefix
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isAdder */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsAdder_Valid() throws Exception {
        Method m = ValidAdderBean.class.getMethod("addItem", String.class);
        assertTrue("Method should be recognised as an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_InvalidReturnType() throws Exception {
        Method m = InvalidAdderReturnBean.class.getMethod("addItem", String.class);
        assertFalse("Adder with non‑void return must be rejected", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_InvalidParameterCount() throws Exception {
        Method m = InvalidAdderParamsBean.class.getMethod("addItem", String.class, String.class);
        assertFalse("Adder with more than one parameter must be rejected", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_WrongPrefix() throws Exception {
        Method m = NonAdderBean.class.getMethod("insertItem", String.class);
        assertFalse("Method not starting with 'add' must be rejected", BeanUtil.isAdder(m));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isGetter */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsGetter_StandardGet() throws Exception {
        Method m = ValidGetterBean.class.getMethod("getCount");
        assertTrue("Standard getter should be recognised", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsBooleanPrimitive() throws Exception {
        Method m = ValidGetterBean.class.getMethod("isEnabled");
        assertTrue("Boolean primitive 'is' getter should be recognised", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsBooleanWrapper() throws Exception {
        Method m = ValidGetterBean.class.getMethod("isAvailable");
        assertTrue("Boolean wrapper 'is' getter should be recognised", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_VoidReturn() throws Exception {
        Method m = InvalidGetterBean.class.getMethod("getVoid");
        assertFalse("Getter returning void must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_WithParameters() throws Exception {
        Method m = InvalidGetterBean.class.getMethod("getWithParam", int.class);
        assertFalse("Getter with parameters must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsWrongReturnType() throws Exception {
        Method m = InvalidGetterBean.class.getMethod("isNotBoolean");
        assertFalse("'is' method returning non‑boolean must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_IsWithParameters() throws Exception {
        Method m = InvalidGetterBean.class.getMethod("isWithParam", boolean.class);
        assertFalse("'is' method with parameters must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_WrongPrefix() throws Exception {
        Method m = InvalidGetterBean.class.getMethod("fetchNumber");
        assertFalse("Method with non‑getter prefix must be rejected", BeanUtil.isGetter(m));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for isSetter */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsSetter_Valid() throws Exception {
        Method m = ValidSetterBean.class.getMethod("setName", String.class);
        assertTrue("Standard setter should be recognised", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidReturnType() throws Exception {
        Method m = InvalidSetterBean.class.getMethod("setName", String.class);
        assertFalse("Setter with non‑void return must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidParameterCount_Zero() throws Exception {
        Method m = InvalidSetterBean.class.getMethod("set");
        assertFalse("Setter with zero parameters must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidParameterCount_Two() throws Exception {
        Method m = InvalidSetterBean.class.getMethod("setName", String.class, int.class);
        assertFalse("Setter with more than one parameter must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_WrongPrefix() throws Exception {
        Method m = InvalidSetterBean.class.getMethod("assignName", String.class);
        assertFalse("Method not starting with 'set' must be rejected", BeanUtil.isSetter(m));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getPropertyName */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertyName_FromGetter() throws Exception {
        Method m = ValidGetterBean.class.getMethod("getCount");
        assertEquals("Property name should be derived from getter", "count", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromIsGetter() throws Exception {
        Method m = ValidGetterBean.class.getMethod("isEnabled");
        assertEquals("Property name should be derived from 'is' getter", "enabled", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromSetter() throws Exception {
        Method m = ValidSetterBean.class.getMethod("setName", String.class);
        assertEquals("Property name should be derived from setter", "name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromAdder() throws Exception {
        Method m = ValidAdderBean.class.getMethod("addItem", String.class);
        assertEquals("Property name should be derived from adder", "item", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_EmptyRawName() throws Exception {
        class EdgeCase {
            public void get() { }
        }
        Method m = EdgeCase.class.getMethod("get");
        // rawPropertyName will be empty string, toLowerCamelCase returns empty string.
        assertEquals("Empty property name should result in empty string", "", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NullWhenNoMatch() throws Exception {
        class NoMatch {
            public void compute() { }
        }
        Method m = NoMatch.class.getMethod("compute");
        // No prefix matches, getSubstringIfPrefixMatches returns null each time,
        // then toLowerCamelCase(null) returns null.
        assertNull("Method with no bean prefix should yield null property name", BeanUtil.getPropertyName(m));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for toLowerCamelCase */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull("null input must return null", BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("empty string must be returned unchanged", "", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoInitialCapitals() {
        assertEquals("String with two leading caps must stay unchanged", "URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("String with two leading caps followed by lower case must stay unchanged", "XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
    }

    @Test
    public void testToLowerCamelCase_SingleCapital() {
        assertEquals("Single leading capital should be lower‑cased", "name", BeanUtil.toLowerCamelCase("Name"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("First character lower‑cased only", "nAME", BeanUtil.toLowerCamelCase("NAME"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowerCase() {
        assertEquals("Already lower‑case string should be unchanged", "value", BeanUtil.toLowerCamelCase("value"));
    }
}
