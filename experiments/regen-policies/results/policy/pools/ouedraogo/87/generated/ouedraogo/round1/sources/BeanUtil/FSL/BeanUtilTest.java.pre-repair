package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive tests for {@link BeanUtil}.
 */
public class BeanUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes containing methods with various signatures            */
    /* --------------------------------------------------------------------- */
    public static class Sample {

        // getters
        public int getCount() { return 0; }
        public String getName() { return ""; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public String isInvalid() { return ""; } // not a boolean getter

        // setters
        public void setCount(int count) {}
        public void setName(String name) {}
        public int setInvalid(int x) { return x; } // wrong return type
        public void setTwoParams(int a, int b) {} // wrong parameter count

        // adders
        public void addItem(String item) {}
        public void addElements(java.util.Collection<String> items) {}
        public String addInvalid(String s) { return s; } // wrong return type
        public void addNoParam() {} // wrong parameter count

        // non‑bean methods
        public void doSomething() {}
        public static void staticMethod() {}
    }

    /* --------------------------------------------------------------------- */
    /* isAdder tests                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsAdder_Positive() throws Exception {
        Method m = Sample.class.getMethod("addItem", String.class);
        assertTrue("addItem should be recognised as an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongReturnType() throws Exception {
        Method m = Sample.class.getMethod("addInvalid", String.class);
        assertFalse("addInvalid has non‑void return, should not be an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongParameterCount() throws Exception {
        Method m = Sample.class.getMethod("addNoParam");
        assertFalse("addNoParam has zero parameters, should not be an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongPrefix() throws Exception {
        Method m = Sample.class.getMethod("doSomething");
        assertFalse("doSomething does not start with 'add', should not be an adder", BeanUtil.isAdder(m));
    }

    /* --------------------------------------------------------------------- */
    /* isGetter tests                                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsGetter_Positive_GetPrefix() throws Exception {
        Method m = Sample.class.getMethod("getCount");
        assertTrue("getCount should be recognised as a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsPrefix_BooleanPrimitive() throws Exception {
        Method m = Sample.class.getMethod("isActive");
        assertTrue("isActive (primitive boolean) should be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsPrefix_BooleanWrapper() throws Exception {
        Method m = Sample.class.getMethod("isEnabled");
        assertTrue("isEnabled (Boolean) should be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_IsPrefix_NonBooleanReturn() throws Exception {
        Method m = Sample.class.getMethod("isInvalid");
        assertFalse("isInvalid returns String, not boolean, should not be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_HasParameters() throws Exception {
        Method m = Sample.class.getMethod("setCount", int.class);
        assertFalse("setCount has a parameter, should not be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_VoidReturn() throws Exception {
        Method m = Sample.class.getMethod("doSomething");
        assertFalse("void methods cannot be getters", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_WrongPrefix() throws Exception {
        Method m = Sample.class.getMethod("doSomething");
        assertFalse("Method without get/is prefix should not be a getter", BeanUtil.isGetter(m));
    }

    /* --------------------------------------------------------------------- */
    /* isSetter tests                                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsSetter_Positive() throws Exception {
        Method m = Sample.class.getMethod("setName", String.class);
        assertTrue("setName should be recognised as a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongReturnType() throws Exception {
        Method m = Sample.class.getMethod("setInvalid", int.class);
        assertFalse("setInvalid returns int, should not be a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongParameterCount() throws Exception {
        Method m = Sample.class.getMethod("setTwoParams", int.class, int.class);
        assertFalse("setTwoParams has two parameters, should not be a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongPrefix() throws Exception {
        Method m = Sample.class.getMethod("addItem", String.class);
        assertFalse("addItem does not start with 'set', should not be a setter", BeanUtil.isSetter(m));
    }

    /* --------------------------------------------------------------------- */
    /* getPropertyName tests                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetPropertyName_GetPrefix() throws Exception {
        Method m = Sample.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_SetPrefix() throws Exception {
        Method m = Sample.class.getMethod("setCount", int.class);
        assertEquals("count", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_IsPrefix() throws Exception {
        Method m = Sample.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_AdderPrefix() throws Exception {
        Method m = Sample.class.getMethod("addElements", java.util.Collection.class);
        assertEquals("elements", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoMatchingPrefix() throws Exception {
        Method m = Sample.class.getMethod("doSomething");
        assertNull("Method without bean prefix should yield null property name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_UpperCaseAcronym() throws Exception {
        // Simulate a getter for an acronym, e.g., getURL()
        class AcronymSample {
            public String getURL() { return ""; }
        }
        Method m = AcronymSample.class.getMethod("getURL");
        // raw property name = "URL", toLowerCamelCase should keep it unchanged
        assertEquals("URL", BeanUtil.getPropertyName(m));
    }

    /* --------------------------------------------------------------------- */
    /* toLowerCamelCase tests                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToLowerCamelCase_Null() {
        assertNull("Null input should return null", BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_Empty() {
        assertEquals("Empty string should be returned unchanged", "", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoUppercaseLetters() {
        assertEquals("Two leading uppercase letters should stay unchanged",
                "URL", BeanUtil.toLowerCamelCase("URL"));
    }

    @Test
    public void testToLowerCamelCase_NormalCase() {
        assertEquals("First character should be decapitalized",
                "name", BeanUtil.toLowerCamelCase("Name"));
    }

    @Test
    public void testToLowerCamelCase_SingleLetter() {
        assertEquals("Single character should be lower‑cased",
                "x", BeanUtil.toLowerCamelCase("X"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowerCase() {
        assertEquals("String already lower‑cased should stay unchanged",
                "value", BeanUtil.toLowerCamelCase("value"));
    }
}
