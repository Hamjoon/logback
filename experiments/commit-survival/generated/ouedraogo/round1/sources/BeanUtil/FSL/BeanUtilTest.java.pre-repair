package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtilTest {

    /* ----------------------------------------------------------------------
     * Helper classes that expose methods with various signatures.
     * ---------------------------------------------------------------------- */
    static class SampleBean {
        // getters
        public String getName() { return null; }
        public boolean isAlive() { return false; }
        public Boolean isEnabled() { return null; }
        public int getAge() { return 0; }

        // not a getter (has parameter)
        public String getWithParam(String p) { return null; }

        // not a getter (void return)
        public void getVoid() {}

        // setter
        public void setName(String name) {}
        public void setAge(int age) {}

        // not a setter (wrong return type)
        public String setWrongReturn(String s) { return s; }

        // not a setter (no parameters)
        public void setNoParam() {}

        // adder
        public void addListener(Object listener) {}

        // not an adder (returns something)
        public Object addWrongReturn(Object o) { return o; }

        // not an adder (more than one param)
        public void addTwo(Object a, Object b) {}

        // method with only prefix, no property part
        public void set() {}
        public String get() { return null; }
        public boolean is() { return false; }
        public void add() {}
    }

    /* ----------------------------------------------------------------------
     * Tests for isGetter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsGetter_PositiveCases() throws Exception {
        Method mGetName = SampleBean.class.getMethod("getName");
        Method mIsAlive = SampleBean.class.getMethod("isAlive");
        Method mIsEnabled = SampleBean.class.getMethod("isEnabled");
        Method mGetAge = SampleBean.class.getMethod("getAge");

        assertTrue(BeanUtil.isGetter(mGetName));
        assertTrue(BeanUtil.isGetter(mIsAlive));
        assertTrue(BeanUtil.isGetter(mIsEnabled));
        assertTrue(BeanUtil.isGetter(mGetAge));
    }

    @Test
    public void testIsGetter_NegativeCases() throws Exception {
        Method mGetWithParam = SampleBean.class.getMethod("getWithParam", String.class);
        Method mGetVoid = SampleBean.class.getMethod("getVoid");
        Method mSetName = SampleBean.class.getMethod("setName", String.class);
        Method mAddListener = SampleBean.class.getMethod("addListener", Object.class);

        assertFalse(BeanUtil.isGetter(mGetWithParam)); // has parameter
        assertFalse(BeanUtil.isGetter(mGetVoid));      // void return
        assertFalse(BeanUtil.isGetter(mSetName));      // wrong prefix
        assertFalse(BeanUtil.isGetter(mAddListener)); // wrong prefix
    }

    @Test
    public void testIsGetter_IsPrefixRequiresBooleanReturn() throws Exception {
        // isAlive returns primitive boolean – OK
        Method mIsAlive = SampleBean.class.getMethod("isAlive");
        // isEnabled returns Boolean – OK
        Method mIsEnabled = SampleBean.class.getMethod("isEnabled");
        // is (no property part) returns boolean – OK, should be considered getter
        Method mIsOnly = SampleBean.class.getMethod("is");

        assertTrue(BeanUtil.isGetter(mIsAlive));
        assertTrue(BeanUtil.isGetter(mIsEnabled));
        assertTrue(BeanUtil.isGetter(mIsOnly));

        // create a method that starts with "is" but returns non‑boolean
        class BadIs {
            public String isWrong() { return null; }
        }
        Method mIsWrong = BadIs.class.getMethod("isWrong");
        assertFalse(BeanUtil.isGetter(mIsWrong));
    }

    /* ----------------------------------------------------------------------
     * Tests for isSetter()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsSetter_PositiveCases() throws Exception {
        Method mSetName = SampleBean.class.getMethod("setName", String.class);
        Method mSetAge = SampleBean.class.getMethod("setAge", int.class);
        Method mSetOnly = SampleBean.class.getMethod("set"); // no property part but still matches rule

        assertTrue(BeanUtil.isSetter(mSetName));
        assertTrue(BeanUtil.isSetter(mSetAge));
        assertTrue(BeanUtil.isSetter(mSetOnly));
    }

    @Test
    public void testIsSetter_NegativeCases() throws Exception {
        Method mSetWrongReturn = SampleBean.class.getMethod("setWrongReturn", String.class);
        Method mSetNoParam = SampleBean.class.getMethod("setNoParam");
        Method mGetName = SampleBean.class.getMethod("getName");
        Method mAddListener = SampleBean.class.getMethod("addListener", Object.class);

        assertFalse(BeanUtil.isSetter(mSetWrongReturn)); // return type not void
        assertFalse(BeanUtil.isSetter(mSetNoParam));     // no parameters
        assertFalse(BeanUtil.isSetter(mGetName));        // wrong prefix
        assertFalse(BeanUtil.isSetter(mAddListener));   // wrong prefix
    }

    /* ----------------------------------------------------------------------
     * Tests for isAdder()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsAdder_PositiveCases() throws Exception {
        Method mAddListener = SampleBean.class.getMethod("addListener", Object.class);
        Method mAddOnly = SampleBean.class.getMethod("add"); // no property part but matches rule

        assertTrue(BeanUtil.isAdder(mAddListener));
        assertTrue(BeanUtil.isAdder(mAddOnly));
    }

    @Test
    public void testIsAdder_NegativeCases() throws Exception {
        Method mAddWrongReturn = SampleBean.class.getMethod("addWrongReturn", Object.class);
        Method mAddTwo = SampleBean.class.getMethod("addTwo", Object.class, Object.class);
        Method mSetName = SampleBean.class.getMethod("setName", String.class);
        Method mGetName = SampleBean.class.getMethod("getName");

        assertFalse(BeanUtil.isAdder(mAddWrongReturn)); // returns non‑void
        assertFalse(BeanUtil.isAdder(mAddTwo));         // more than one parameter
        assertFalse(BeanUtil.isAdder(mSetName));        // wrong prefix
        assertFalse(BeanUtil.isAdder(mGetName));        // wrong prefix
    }

    /* ----------------------------------------------------------------------
     * Tests for getPropertyName()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetPropertyName_StandardPrefixes() throws Exception {
        Method mGetName = SampleBean.class.getMethod("getName");
        Method mSetAge = SampleBean.class.getMethod("setAge", int.class);
        Method mIsAlive = SampleBean.class.getMethod("isAlive");
        Method mAddListener = SampleBean.class.getMethod("addListener", Object.class);

        assertEquals("name", BeanUtil.getPropertyName(mGetName));
        assertEquals("age", BeanUtil.getPropertyName(mSetAge));
        assertEquals("alive", BeanUtil.getPropertyName(mIsAlive));
        assertEquals("listener", BeanUtil.getPropertyName(mAddListener));
    }

    @Test
    public void testGetPropertyName_EmptyPropertyPart() throws Exception {
        Method mGetOnly = SampleBean.class.getMethod("get");
        Method mSetOnly = SampleBean.class.getMethod("set");
        Method mIsOnly = SampleBean.class.getMethod("is");
        Method mAddOnly = SampleBean.class.getMethod("add");

        // raw property name is empty string, toLowerCamelCase returns empty string
        assertEquals("", BeanUtil.getPropertyName(mGetOnly));
        assertEquals("", BeanUtil.getPropertyName(mSetOnly));
        assertEquals("", BeanUtil.getPropertyName(mIsOnly));
        assertEquals("", BeanUtil.getPropertyName(mAddOnly));
    }

    @Test
    public void testGetPropertyName_NonBeanMethodReturnsNull() throws Exception {
        Method mToString = Object.class.getMethod("toString");
        assertNull(BeanUtil.getPropertyName(mToString));
    }

    /* ----------------------------------------------------------------------
     * Tests for toLowerCamelCase()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLowerCamelCase_NullAndEmpty() {
        assertNull(BeanUtil.toLowerCamelCase(null));
        assertEquals("", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_SimpleDecapitalize() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("i", BeanUtil.toLowerCamelCase("I"));
    }

    @Test
    public void testToLowerCamelCase_PreserveAcronym() {
        // first two letters are uppercase → keep as‑is
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("XMLEngine", BeanUtil.toLowerCamelCase("XMLEngine"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("myProperty", BeanUtil.toLowerCamelCase("MyProperty"));
        assertEquals("aBC", BeanUtil.toLowerCamelCase("ABC"));
    }
}
