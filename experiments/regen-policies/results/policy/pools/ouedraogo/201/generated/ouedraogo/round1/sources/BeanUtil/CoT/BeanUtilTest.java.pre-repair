package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtilTest {

    /* ----------------------------------------------------------------------
     *  List of public methods in BeanUtil (as required)
     * ---------------------------------------------------------------------- */
    // public static boolean isAdder(Method method)
    // public static boolean isGetter(Method method)
    // public static boolean isSetter(Method method)
    // public static String getPropertyName(Method method)
    // public static String toLowerCamelCase(String string)

    /* ----------------------------------------------------------------------
     *  Helper classes used for reflection in the tests
     * ---------------------------------------------------------------------- */
    private static class Sample {
        public void addItem(String item) {}
        public void addTooMany(String a, String b) {}
        public void addWrongReturn(String s) { }

        public String getName() { return null; }
        public void getVoid() {}
        public String getWithParam(String p) { return null; }

        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public int isNumber() { return 0; } // invalid is‑getter (return not boolean)

        public void setAge(int age) {}
        public void setWrongReturn(int age) { return; }
        public void setNoParam() {}
        public void setTwoParams(int a, int b) {}

        // edge cases for property name extraction
        public void get() {}
        public void set() {}
        public void is() {}
        public void add() {}
    }

    /* ----------------------------------------------------------------------
     *  Basic tests for isAdder
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsAdder_Positive() throws Exception {
        Method m = Sample.class.getMethod("addItem", String.class);
        assertTrue("addItem(String) should be recognised as an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongParameterCount() throws Exception {
        Method m = Sample.class.getMethod("addTooMany", String.class, String.class);
        assertFalse("Method with more than one parameter must not be an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongReturnType() throws Exception {
        Method m = Sample.class.getMethod("addWrongReturn", String.class);
        assertFalse("Adder must return void", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_NoPrefix() throws Exception {
        Method m = Sample.class.getMethod("setAge", int.class);
        assertFalse("Method without 'add' prefix must not be an adder", BeanUtil.isAdder(m));
    }

    /* ----------------------------------------------------------------------
     *  Basic tests for isGetter
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsGetter_Positive_Getter() throws Exception {
        Method m = Sample.class.getMethod("getName");
        assertTrue("getName() should be recognised as a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsBooleanPrimitive() throws Exception {
        Method m = Sample.class.getMethod("isActive");
        assertTrue("isActive() returning primitive boolean should be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsBooleanWrapper() throws Exception {
        Method m = Sample.class.getMethod("isEnabled");
        assertTrue("isEnabled() returning Boolean should be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_HasParameters() throws Exception {
        Method m = Sample.class.getMethod("getWithParam", String.class);
        assertFalse("Getter with parameters must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_VoidReturn() throws Exception {
        Method m = Sample.class.getMethod("getVoid");
        assertFalse("Getter returning void must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_IsWrongReturnType() throws Exception {
        Method m = Sample.class.getMethod("isNumber");
        assertFalse("isX() must return boolean/Boolean to be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_NoPrefix() throws Exception {
        Method m = Sample.class.getMethod("setAge", int.class);
        assertFalse("Method without get/is prefix must not be a getter", BeanUtil.isGetter(m));
    }

    /* ----------------------------------------------------------------------
     *  Basic tests for isSetter
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsSetter_Positive() throws Exception {
        Method m = Sample.class.getMethod("setAge", int.class);
        assertTrue("setAge(int) should be recognised as a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongParameterCount() throws Exception {
        Method m = Sample.class.getMethod("setNoParam");
        assertFalse("Setter with zero parameters must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_TwoParameters() throws Exception {
        Method m = Sample.class.getMethod("setTwoParams", int.class, int.class);
        assertFalse("Setter with more than one parameter must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongReturnType() throws Exception {
        Method m = Sample.class.getMethod("setWrongReturn", int.class);
        assertFalse("Setter must return void", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_NoPrefix() throws Exception {
        Method m = Sample.class.getMethod("addItem", String.class);
        assertFalse("Method without 'set' prefix must not be a setter", BeanUtil.isSetter(m));
    }

    /* ----------------------------------------------------------------------
     *  Tests for getPropertyName – normal cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetPropertyName_Getter() throws Exception {
        Method m = Sample.class.getMethod("getName");
        assertEquals("Property name derived from getter should be 'name'", "name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Setter() throws Exception {
        Method m = Sample.class.getMethod("setAge", int.class);
        assertEquals("Property name derived from setter should be 'age'", "age", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_IsGetter() throws Exception {
        Method m = Sample.class.getMethod("isActive");
        assertEquals("Property name derived from is‑getter should be 'active'", "active", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Adder() throws Exception {
        Method m = Sample.class.getMethod("addItem", String.class);
        assertEquals("Property name derived from adder should be 'item'", "item", BeanUtil.getPropertyName(m));
    }

    /* ----------------------------------------------------------------------
     *  Edge cases for getPropertyName
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetPropertyName_NoMatchingPrefix() throws Exception {
        Method m = Sample.class.getMethod("toString");
        assertNull("Method without bean prefix should yield null property name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_EmptyRawProperty() throws Exception {
        // Methods that are exactly the prefix (e.g., "get")
        Method m = Sample.class.getMethod("get");
        assertEquals("Empty raw property should stay empty after camel‑casing", "", BeanUtil.getPropertyName(m));

        Method m2 = Sample.class.getMethod("set");
        assertEquals("", BeanUtil.getPropertyName(m2));

        Method m3 = Sample.class.getMethod("is");
        assertEquals("", BeanUtil.getPropertyName(m3));

        Method m4 = Sample.class.getMethod("add");
        assertEquals("", BeanUtil.getPropertyName(m4));
    }

    /* ----------------------------------------------------------------------
     *  Tests for toLowerCamelCase – basic and edge cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull("Null input should return null", BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("Empty string should be returned unchanged", "", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_SingleCharacter() {
        assertEquals("Single uppercase character should be lowercased", "x", BeanUtil.toLowerCamelCase("X"));
        assertEquals("Single lowercase character should stay unchanged", "y", BeanUtil.toLowerCamelCase("y"));
    }

    @Test
    public void testToLowerCamelCase_TwoUppercaseLetters() {
        assertEquals("String with two leading uppercase letters must stay unchanged", "URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("String with two leading uppercase letters must stay unchanged", "IOStream", BeanUtil.toLowerCamelCase("IOStream"));
    }

    @Test
    public void testToLowerCamelCase_NormalCase() {
        assertEquals("First character should be lowercased", "name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("First character should be lowercased, rest unchanged", "myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowerCamel() {
        assertEquals("Already lower camel case should be unchanged", "alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
    }
}
