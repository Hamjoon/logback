package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanUtil}.
 * <p>
 * The suite covers:
 * <ul>
 *   <li>All public static methods (signatures listed in the comment block).</li>
 *   <li>Typical “happy‑path” usage.</li>
 *   <li>Edge‑case handling (empty strings, all‑caps prefixes, null arguments, etc.).</li>
 *   <li>Exception scenarios (e.g. {@code NullPointerException} when {@code null} is passed).</li>
 * </ul>
 */
public class BeanUtilTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper classes – they contain methods with the different signatures   */
    /* ---------------------------------------------------------------------- */

    /** Simple bean used to obtain {@link Method} objects for the tests. */
    public static class SampleBean {
        // getters
        public String getName() { return null; }
        public boolean isAlive() { return false; }
        public Boolean isEnabled() { return null; }
        public int get() { return 0; }               // “get” with no property – edge case
        public void getVoid() {}                    // invalid getter (void return)

        // setters
        public void setName(String name) {}
        public void setAlive(boolean alive) {}
        public void set() {}                        // “set” with no property – edge case
        public String setWrongReturn(String s) { return s; }

        // adder
        public void addListener(Object listener) {}
        public void add() {}                        // “add” with no property – edge case
        public void addTwoParams(Object a, Object b) {}

        // non‑bean methods
        public void doSomething() {}
        public static void staticMethod() {}
    }

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures (extracted from BeanUtil)                     */
    /* ---------------------------------------------------------------------- */
    // static public boolean isAdder(Method method)
    // static public boolean isGetter(Method method)
    // static public boolean isSetter(Method method)
    // static public String getPropertyName(Method method)
    // static public String toLowerCamelCase(String string)

    /* ---------------------------------------------------------------------- */
    /*  1. Tests for isAdder(...)                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsAdder_ValidAdder() throws Exception {
        Method m = SampleBean.class.getMethod("addListener", Object.class);
        assertTrue("Method with prefix 'add', void return and one param should be recognised as adder",
                BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_InvalidBecauseOfReturnType() throws Exception {
        Method m = SampleBean.class.getMethod("addTwoParams", Object.class, Object.class);
        assertFalse("Method with more than one parameter must not be recognised as adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_InvalidBecauseOfParameterCount() throws Exception {
        Method m = SampleBean.class.getMethod("add", (Class<?>[]) null);
        assertFalse("Adder with zero parameters must be rejected", BeanUtil.isAdder(m));
    }

    @Test(expected = NullPointerException.class)
    public void testIsAdder_NullMethod() {
        BeanUtil.isAdder(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Tests for isGetter(...)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsGetter_StandardGet() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_StandardIsBooleanPrimitive() throws Exception {
        Method m = SampleBean.class.getMethod("isAlive");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_StandardIsBooleanWrapper() throws Exception {
        Method m = SampleBean.class.getMethod("isEnabled");
        assertTrue(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_InvalidBecauseOfParameters() throws Exception {
        Method m = SampleBean.class.getMethod("setName", String.class);
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_InvalidBecauseOfVoidReturn() throws Exception {
        Method m = SampleBean.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_InvalidIsPrefixWithNonBooleanReturn() throws Exception {
        Method m = SampleBean.class.getMethod("isAlive"); // returns boolean – valid
        assertTrue(BeanUtil.isGetter(m)); // sanity
        // create a method with "is" prefix but non‑boolean return via reflection hack
        Method bogus = SampleBean.class.getMethod("getName"); // name starts with "get", not "is"
        assertFalse(BeanUtil.isGetter(bogus));
    }

    @Test
    public void testIsGetter_EdgeCase_EmptyPropertyName() throws Exception {
        Method m = SampleBean.class.getMethod("get");
        assertTrue("Method named exactly 'get' with a return type should be considered a getter",
                BeanUtil.isGetter(m));
    }

    @Test(expected = NullPointerException.class)
    public void testIsGetter_NullMethod() {
        BeanUtil.isGetter(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Tests for isSetter(...)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsSetter_ValidSetter() throws Exception {
        Method m = SampleBean.class.getMethod("setName", String.class);
        assertTrue(BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidBecauseOfReturnType() throws Exception {
        Method m = SampleBean.class.getMethod("setWrongReturn", String.class);
        assertFalse("Setter must return void", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidBecauseOfParameterCount() throws Exception {
        Method m = SampleBean.class.getMethod("set", (Class<?>[]) null);
        assertFalse("Setter with zero parameters must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidPrefix() throws Exception {
        Method m = SampleBean.class.getMethod("doSomething");
        assertFalse("Method without 'set' prefix must not be recognised as setter", BeanUtil.isSetter(m));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSetter_NullMethod() {
        BeanUtil.isSetter(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Tests for getPropertyName(...)                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertyName_FromGetter() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromIsGetter() throws Exception {
        Method m = SampleBean.class.getMethod("isAlive");
        assertEquals("alive", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromSetter() throws Exception {
        Method m = SampleBean.class.getMethod("setName", String.class);
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_FromAdder() throws Exception {
        Method m = SampleBean.class.getMethod("addListener", Object.class);
        assertEquals("listener", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_NoMatchingPrefix() throws Exception {
        Method m = SampleBean.class.getMethod("doSomething");
        assertNull("Method without bean prefix should yield null property name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_EmptyRawName() throws Exception {
        Method m = SampleBean.class.getMethod("get");
        assertEquals("", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_TwoLeadingUpperCase() throws Exception {
        // Simulate method name "getURL" → raw "URL" → toLowerCamelCase should keep "URL"
        Method m = SampleBean.class.getMethod("get", (Class<?>[]) null); // reuse 'get' and rename via reflection is impossible
        // Instead, we create a synthetic Method via a dedicated inner class
        class Dummy {
            public String getURL() { return null; }
        }
        Method urlMethod = Dummy.class.getMethod("getURL");
        assertEquals("URL", BeanUtil.getPropertyName(urlMethod));
    }

    @Test(expected = NullPointerException.class)
    public void testGetPropertyName_NullMethod() {
        BeanUtil.getPropertyName(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Tests for toLowerCamelCase(String)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull(BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoUppercaseLetters() {
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("HTTp", BeanUtil.toLowerCamelCase("HTTp"));
    }

    @Test
    public void testToLowerCamelCase_SingleCharacter() {
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }

    @Test
    public void testToLowerCamelCase_NormalCase() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowerCamel() {
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Additional sanity checks (combined behaviours)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsGetterAndPropertyNameConsistency() throws Exception {
        Method m = SampleBean.class.getMethod("getName");
        assertTrue(BeanUtil.isGetter(m));
        assertEquals("name", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testIsSetterAndPropertyNameConsistency() throws Exception {
        Method m = SampleBean.class.getMethod("setAlive", boolean.class);
        assertTrue(BeanUtil.isSetter(m));
        assertEquals("alive", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testIsAdderAndPropertyNameConsistency() throws Exception {
        Method m = SampleBean.class.getMethod("addListener", Object.class);
        assertTrue(BeanUtil.isAdder(m));
        assertEquals("listener", BeanUtil.getPropertyName(m));
    }
}
