package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanUtil}.
 *
 * The test cases are organized as follows:
 * <ol>
 *   <li>Extraction of public method signatures (documented in comments).</li>
 *   <li>Basic positive / negative tests for each public method.</li>
 *   <li>Edge‑case and exception‑handling tests (null arguments, unusual naming patterns, etc.).</li>
 * </ol>
 *
 * All tests use real {@link Method} objects obtained via reflection – no mocking
 * or subclassing is required.
 */
public class BeanUtilTest {

    /* ----------------------------------------------------------------------
     *  1.  Public methods of BeanUtil (extracted from the source)
     * ---------------------------------------------------------------------- */
    // static public boolean isAdder(Method method)
    // static public boolean isGetter(Method method)
    // static public boolean isSetter(Method method)
    // static public String getPropertyName(Method method)
    // static public String toLowerCamelCase(String string)

    /* ----------------------------------------------------------------------
     *  2.  Helper inner class containing a variety of bean‑style methods.
     * ---------------------------------------------------------------------- */
    private static class SampleBean {
        // Adder – correct
        public void addItem(String item) {}
        // Adder – wrong return type
        public String addWrongReturn(String item) { return item; }
        // Adder – wrong parameter count
        public void addNoParam() {}
        public void addTwoParams(String a, String b) {}

        // Getter – correct
        public String getName() { return ""; }
        // Getter – boolean “is” form
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        // Getter – wrong because it has parameters
        public String getWithParam(String p) { return p; }
        // Getter – void return
        public void getVoid() {}

        // Setter – correct
        public void setAge(int age) {}
        // Setter – wrong return type
        public int setWrongReturn(int age) { return age; }
        // Setter – wrong parameter count
        public void setNoParam() {}
        public void setTwoParams(int a, int b) {}

        // Misc – method that does not match any bean pattern
        public void doSomething() {}

        // Edge cases for property name extraction
        public String get() { return ""; }          // empty property name
        public void set() {}                         // empty property name
        public void add() {}                         // empty property name
        public String getURL() { return ""; }        // two leading capitals
        public String getX() { return ""; }          // single capital
    }

    /* ----------------------------------------------------------------------
     *  3.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsAdder_Positive() throws Exception {
        Method m = SampleBean.class.getMethod("addItem", String.class);
        assertTrue("addItem should be recognised as an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongReturn() throws Exception {
        Method m = SampleBean.class.getMethod("addWrongReturn", String.class);
        assertFalse("adder with non‑void return must be false", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongParamCount_Zero() throws Exception {
        Method m = SampleBean.class.getMethod("addNoParam");
        assertFalse("adder with zero parameters must be false", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_Negative_WrongParamCount_Two() throws Exception {
        Method m = SampleBean.class.getMethod("addTwoParams", String.class, String.class);
        assertFalse("adder with two parameters must be false", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsGetter_Positive_Getter() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertTrue("getName should be recognised as a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsBooleanPrimitive() throws Exception {
        Method m = SampleBean.class.getMethod("isActive");
        assertTrue("isActive (boolean) should be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Positive_IsBooleanWrapper() throws Exception {
        Method m = SampleBean.class.getMethod("isEnabled");
        assertTrue("isEnabled (Boolean) should be a getter", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_HasParameters() throws Exception {
        Method m = SampleBean.class.getMethod("getWithParam", String.class);
        assertFalse("getter with parameters must be false", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_VoidReturn() throws Exception {
        Method m = SampleBean.class.getMethod("getVoid");
        assertFalse("getter returning void must be false", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_Negative_IsWrongReturnType() throws Exception {
        // create a method named isSomething but returning String
        class BadIs {
            public String isSomething() { return ""; }
        }
        Method m = BadIs.class.getMethod("isSomething");
        assertFalse("isSomething returning non‑boolean must be false", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsSetter_Positive() throws Exception {
        Method m = SampleBean.class.getMethod("setAge", int.class);
        assertTrue("setAge should be recognised as a setter", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongReturn() throws Exception {
        Method m = SampleBean.class.getMethod("setWrongReturn", int.class);
        assertFalse("setter with non‑void return must be false", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongParamCount_Zero() throws Exception {
        Method m = SampleBean.class.getMethod("setNoParam");
        assertFalse("setter with zero parameters must be false", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_Negative_WrongParamCount_Two() throws Exception {
        Method m = SampleBean.class.getMethod("setTwoParams", int.class, int.class);
        assertFalse("setter with two parameters must be false", BeanUtil.isSetter(m));
    }

    @Test
    public void testGetPropertyName_Getter() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_IsBoolean() throws Exception {
        Method m = SampleBean.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Setter() throws Exception {
        Method m = SampleBean.class.getMethod("setAge", int.class);
        assertEquals("age", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_Adder() throws Exception {
        Method m = SampleBean.class.getMethod("addItem", String.class);
        assertEquals("item", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoMatch() throws Exception {
        Method m = SampleBean.class.getMethod("doSomething");
        assertNull("Method not matching any prefix should yield null", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_EmptyProperty() throws Exception {
        Method mGet = SampleBean.class.getMethod("get");
        Method mSet = SampleBean.class.getMethod("set");
        Method mAdd = SampleBean.class.getMethod("add");
        assertEquals("", BeanUtil.getPropertyName(mGet));
        assertEquals("", BeanUtil.getPropertyName(mSet));
        assertEquals("", BeanUtil.getPropertyName(mAdd));
    }

    @Test
    public void testGetPropertyName_TwoLeadingCapitals() throws Exception {
        Method m = SampleBean.class.getMethod("getURL");
        // raw property name = "URL", toLowerCamelCase should keep "URL"
        assertEquals("URL", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_SingleCapital() throws Exception {
        Method m = SampleBean.class.getMethod("getX");
        // raw property name = "X", lower‑camel => "x"
        assertEquals("x", BeanUtil.getPropertyName(m));
    }

    /* ----------------------------------------------------------------------
     *  4.  Edge‑case tests for toLowerCamelCase
     * ---------------------------------------------------------------------- */

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull("null input must return null", BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("empty string must be returned unchanged", "", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoUppercaseLetters() {
        assertEquals("Two leading caps should stay unchanged", "URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("Mixed case after two caps stays unchanged", "XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
    }

    @Test
    public void testToLowerCamelCase_NormalCase() {
        assertEquals("Name should become name", "name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("aBC should become aBC", "aBC", BeanUtil.toLowerCamelCase("aBC"));
    }

    @Test
    public void testToLowerCamelCase_SingleCharacter() {
        assertEquals("A -> a", "a", BeanUtil.toLowerCamelCase("A"));
        assertEquals("b -> b", "b", BeanUtil.toLowerCamelCase("b"));
    }

    /* ----------------------------------------------------------------------
     *  5.  Null‑argument safety (methods are not documented to accept null,
     *      but we verify they throw NPE rather than silently succeeding).
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testIsAdder_NullMethod() {
        BeanUtil.isAdder(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsGetter_NullMethod() {
        BeanUtil.isGetter(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsSetter_NullMethod() {
        BeanUtil.isSetter(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetPropertyName_NullMethod() {
        BeanUtil.getPropertyName(null);
    }
}
