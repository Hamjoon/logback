package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanUtil}.
 *
 * The suite follows the requested steps:
 * <ol>
 *   <li>List all public methods.</li>
 *   <li>Provide basic functional tests.</li>
 *   <li>Identify edge‑cases & exception scenarios.</li>
 *   <li>Provide dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 *
 * The test class uses a small inner {@code SampleBean} that contains a variety
 * of methods required to exercise the BeanUtil logic. No external mocking
 * frameworks are used – only the public API present in the supplied source.
 */
public class BeanUtilTest {

    /** --------------------------------------------------------------------
     *  1.  Public methods of {@link BeanUtil}
     *  --------------------------------------------------------------------
     *
     *  <pre>
     *  public static boolean isAdder(Method method)
     *  public static boolean isGetter(Method method)
     *  public static boolean isSetter(Method method)
     *  public static String  getPropertyName(Method method)
     *  public static String  toLowerCamelCase(String string)
     *  </pre>
     */

    /** --------------------------------------------------------------------
     *  Helper bean used to obtain {@link Method} objects for the tests.
     *  --------------------------------------------------------------------
     */
    @SuppressWarnings("unused")
    private static class SampleBean {

        // ----- getters ----------------------------------------------------
        public String getName()               { return null; }
        public int    getCount()              { return 0; }
        public boolean isActive()             { return false; }
        public Boolean isEnabled()            { return null; }
        public String getURL()                { return null; } // two leading caps
        public void   getVoid()               { }               // illegal getter
        public String getWithParam(String p) { return null; }    // illegal getter

        // ----- setters ----------------------------------------------------
        public void setName(String name)                 {}
        public void setCount(int count)                  {}
        public void setFlag(Boolean flag)                {}
        public void set()                                 {} // illegal setter
        public void setTwo(String a, int b)              {} // illegal setter
        public int  setReturningInt(String s)            { return 0; } // illegal setter

        // ----- adders -----------------------------------------------------
        public void addItem(Object o)                    {}
        public void addItemWithTwoParams(Object a, Object b) {}
        public int  addReturningInt(Object o)            { return 0; } // illegal adder
        public void add()                                {} // illegal adder (no param)

        // ----- unrelated --------------------------------------------------
        public void doSomething()                        {}
    }

    /** --------------------------------------------------------------------
     *  2.  Basic functional tests for each public method
     *  --------------------------------------------------------------------
     */

    // ----- isGetter -------------------------------------------------------
    @Test
    public void testIsGetter_validGetters() throws Exception {
        assertTrue(BeanUtil.isGetter(SampleBean.class.getMethod("getName")));
        assertTrue(BeanUtil.isGetter(SampleBean.class.getMethod("getCount")));
        assertTrue(BeanUtil.isGetter(SampleBean.class.getMethod("isActive")));
        assertTrue(BeanUtil.isGetter(SampleBean.class.getMethod("isEnabled")));
        assertTrue(BeanUtil.isGetter(SampleBean.class.getMethod("getURL")));
    }

    @Test
    public void testIsGetter_invalidGetters() throws Exception {
        // void return type
        assertFalse(BeanUtil.isGetter(SampleBean.class.getMethod("getVoid")));
        // has parameters
        assertFalse(BeanUtil.isGetter(SampleBean.class.getMethod("getWithParam", String.class)));
        // method name does not start with get/is
        assertFalse(BeanUtil.isGetter(SampleBean.class.getMethod("doSomething")));
    }

    // ----- isSetter -------------------------------------------------------
    @Test
    public void testIsSetter_validSetters() throws Exception {
        assertTrue(BeanUtil.isSetter(SampleBean.class.getMethod("setName", String.class)));
        assertTrue(BeanUtil.isSetter(SampleBean.class.getMethod("setCount", int.class)));
        assertTrue(BeanUtil.isSetter(SampleBean.class.getMethod("setFlag", Boolean.class)));
    }

    @Test
    public void testIsSetter_invalidSetters() throws Exception {
        // no parameters
        assertFalse(BeanUtil.isSetter(SampleBean.class.getMethod("set")));
        // more than one parameter
        assertFalse(BeanUtil.isSetter(SampleBean.class.getMethod("setTwo", String.class, int.class)));
        // non‑void return type
        assertFalse(BeanUtil.isSetter(SampleBean.class.getMethod("setReturningInt", String.class)));
        // wrong prefix
        assertFalse(BeanUtil.isSetter(SampleBean.class.getMethod("doSomething")));
    }

    // ----- isAdder ---------------------------------------------------------
    @Test
    public void testIsAdder_validAdder() throws Exception {
        assertTrue(BeanUtil.isAdder(SampleBean.class.getMethod("addItem", Object.class)));
    }

    @Test
    public void testIsAdder_invalidAdders() throws Exception {
        // no parameters
        assertFalse(BeanUtil.isAdder(SampleBean.class.getMethod("add")));
        // more than one parameter
        assertFalse(BeanUtil.isAdder(SampleBean.class.getMethod("addItemWithTwoParams", Object.class, Object.class)));
        // non‑void return type
        assertFalse(BeanUtil.isAdder(SampleBean.class.getMethod("addReturningInt", Object.class)));
        // wrong prefix
        assertFalse(BeanUtil.isAdder(SampleBean.class.getMethod("doSomething")));
    }

    // ----- toLowerCamelCase ------------------------------------------------
    @Test
    public void testToLowerCamelCase_regular() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("i", BeanUtil.toLowerCamelCase("I"));
    }

    @Test
    public void testToLowerCamelCase_twoUppercaseLetters() {
        // Should remain unchanged because first two chars are uppercase
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));
    }

    @Test
    public void testToLowerCamelCase_nullAndEmpty() {
        assertNull(BeanUtil.toLowerCamelCase(null));
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    // ----- getPropertyName -------------------------------------------------
    @Test
    public void testGetPropertyName_gettersAndSetters() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method isActive = SampleBean.class.getMethod("isActive");
        Method addItem = SampleBean.class.getMethod("addItem", Object.class);
        Method getURL = SampleBean.class.getMethod("getURL");

        assertEquals("name", BeanUtil.getPropertyName(getName));
        assertEquals("name", BeanUtil.getPropertyName(setName));
        assertEquals("active", BeanUtil.getPropertyName(isActive));
        assertEquals("item", BeanUtil.getPropertyName(addItem));
        assertEquals("URL", BeanUtil.getPropertyName(getURL)); // two leading caps stay intact
    }

    @Test
    public void testGetPropertyName_noMatchingPrefix() throws Exception {
        Method doSomething = SampleBean.class.getMethod("doSomething");
        assertNull(BeanUtil.getPropertyName(doSomething));
    }

    @Test
    public void testGetPropertyName_emptyRawProperty() throws Exception {
        // Method named exactly "get" – raw property name is empty string
        class EmptyPropBean {
            public String get() { return null; }
        }
        Method get = EmptyPropBean.class.getMethod("get");
        assertEquals("", BeanUtil.getPropertyName(get));
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case & exception tests
     *  --------------------------------------------------------------------
     *
     *  The BeanUtil methods do not defensively guard against {@code null}
     *  arguments; they will throw a {@link NullPointerException}. These
     *  behaviours are verified below.
     */

    @Test(expected = NullPointerException.class)
    public void testIsGetter_nullArgument() {
        BeanUtil.isGetter(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsSetter_nullArgument() {
        BeanUtil.isSetter(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsAdder_nullArgument() {
        BeanUtil.isAdder(null);
    }

    @Test
    public void testGetPropertyName_nullArgument() {
        assertNull(BeanUtil.getPropertyName(null));
    }

    /** --------------------------------------------------------------------
     *  4.  Additional sanity checks (combination of behaviours)
     *  --------------------------------------------------------------------
     */

    @Test
    public void testCombinedScenarios() throws Exception {
        // A method that looks like a getter but returns void -> not a getter
        Method getVoid = SampleBean.class.getMethod("getVoid");
        assertFalse(BeanUtil.isGetter(getVoid));
        assertNull(BeanUtil.getPropertyName(getVoid));

        // A method that starts with "is" but does not return boolean -> not a getter
        class BadIsBean {
            public String isNotBoolean() { return null; }
        }
        Method badIs = BadIsBean.class.getMethod("isNotBoolean");
        assertFalse(BeanUtil.isGetter(badIs));
        assertEquals("NotBoolean", BeanUtil.getPropertyName(badIs)); // prefix stripped, camel‑casing applied
    }
}
