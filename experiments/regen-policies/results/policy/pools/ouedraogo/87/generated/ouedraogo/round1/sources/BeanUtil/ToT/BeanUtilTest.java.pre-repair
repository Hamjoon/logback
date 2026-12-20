package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Comprehensive tests for {@link BeanUtil}.
 *
 * The test class covers:
 * <ul>
 *   <li>Identification of adder, getter and setter methods.</li>
 *   <li>Derivation of property names from various method signatures.</li>
 *   <li>Behaviour of the {@code toLowerCamelCase} utility, including edge cases.</li>
 * </ul>
 */
public class BeanUtilTest {

    /** Helper class containing a variety of method signatures used for reflection. */
    private static class Sample {

        // ----- Adder signatures -------------------------------------------------
        public void addItem(String item) { }
        public void addItem(int item) { }               // still a valid adder (parameter type irrelevant)
        public void addItem(String item, int qty) { }   // invalid: more than one parameter
        public String addItemAndReturn(String item) { return item; } // invalid: non‑void return
        public void add() { }                           // invalid: zero parameters

        // ----- Getter signatures ------------------------------------------------
        public String getName() { return "test"; }
        public int getCount() { return 42; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public String isWrongReturn() { return "nope"; } // invalid: 'is' prefix but not boolean
        public String getWithParam(String p) { return p; } // invalid: has a parameter
        public void getVoid() { }                     // invalid: void return
        public String get() { return "empty"; }       // edge: empty property name

        // ----- Setter signatures ------------------------------------------------
        public void setName(String name) { }
        public void setCount(int count) { }
        public String setWrongReturn(String s) { return s; } // invalid: non‑void return
        public void setNoParam() { }                     // invalid: zero parameters
        public void setTwoParams(String a, int b) { }    // invalid: more than one parameter

        // ----- Miscellaneous ---------------------------------------------------
        public void doSomething() { }
    }

    // -------------------------------------------------------------------------
    // Helper to fetch Method objects; rethrows as unchecked to keep test code clean.
    // -------------------------------------------------------------------------
    private static Method getMethod(String name, Class<?>... paramTypes) {
        try {
            return Sample.class.getMethod(name, paramTypes);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("Method not found: " + name, e);
        }
    }

    // ===================== isAdder() =====================

    @Test
    public void testIsAdder_ValidAdder() throws Exception {
        Method m = getMethod("addItem", String.class);
        assertTrue("addItem(String) should be recognised as an adder", BeanUtil.isAdder(m));

        Method m2 = getMethod("addItem", int.class);
        assertTrue("addItem(int) should also be recognised as an adder", BeanUtil.isAdder(m2));
    }

    @Test
    public void testIsAdder_InvalidDueToParameterCount() {
        Method m = getMethod("addItem", String.class, int.class);
        assertFalse("Adder with two parameters must be rejected", BeanUtil.isAdder(m));

        Method m2 = getMethod("add");
        assertFalse("Adder with zero parameters must be rejected", BeanUtil.isAdder(m2));
    }

    @Test
    public void testIsAdder_InvalidDueToReturnType() {
        Method m = getMethod("addItemAndReturn", String.class);
        assertFalse("Method returning non‑void must not be an adder", BeanUtil.isAdder(m));
    }

    @Test
    public void testIsAdder_InvalidPrefix() {
        Method m = getMethod("doSomething");
        assertFalse("Method without 'add' prefix must not be an adder", BeanUtil.isAdder(m));
    }

    // ===================== isGetter() =====================

    @Test
    public void testIsGetter_ValidGetters() {
        assertTrue("getName() should be a getter", BeanUtil.isGetter(getMethod("getName")));
        assertTrue("getCount() should be a getter", BeanUtil.isGetter(getMethod("getCount")));
    }

    @Test
    public void testIsGetter_ValidIsGetters() {
        assertTrue("isActive() (primitive boolean) should be a getter", BeanUtil.isGetter(getMethod("isActive")));
        assertTrue("isEnabled() (Boolean wrapper) should be a getter", BeanUtil.isGetter(getMethod("isEnabled")));
    }

    @Test
    public void testIsGetter_InvalidIsReturnType() {
        Method m = getMethod("isWrongReturn");
        assertFalse("'is' method returning non‑boolean must be rejected", BeanUtil.isGetter(m));
    }

    @Test
    public void testIsGetter_InvalidDueToParametersOrVoid() {
        Method withParam = getMethod("getWithParam", String.class);
        assertFalse("Getter with parameters must be rejected", BeanUtil.isGetter(withParam));

        Method voidGetter = getMethod("getVoid");
        assertFalse("Getter returning void must be rejected", BeanUtil.isGetter(voidGetter));
    }

    @Test
    public void testIsGetter_EdgeEmptyPropertyName() {
        Method m = getMethod("get");
        assertTrue("Method named exactly 'get' should still be considered a getter", BeanUtil.isGetter(m));
        // property name derived later will be empty string
        assertEquals("Property name for method 'get' should be empty", "", BeanUtil.getPropertyName(m));
    }

    // ===================== isSetter() =====================

    @Test
    public void testIsSetter_ValidSetters() {
        assertTrue("setName(String) should be a setter", BeanUtil.isSetter(getMethod("setName", String.class)));
        assertTrue("setCount(int) should be a setter", BeanUtil.isSetter(getMethod("setCount", int.class)));
    }

    @Test
    public void testIsSetter_InvalidReturnType() {
        Method m = getMethod("setWrongReturn", String.class);
        assertFalse("Setter with non‑void return must be rejected", BeanUtil.isSetter(m));
    }

    @Test
    public void testIsSetter_InvalidParameterCount() {
        Method noParam = getMethod("setNoParam");
        assertFalse("Setter with zero parameters must be rejected", BeanUtil.isSetter(noParam));

        Method twoParams = getMethod("setTwoParams", String.class, int.class);
        assertFalse("Setter with more than one parameter must be rejected", BeanUtil.isSetter(twoParams));
    }

    @Test
    public void testIsSetter_InvalidPrefix() {
        Method m = getMethod("doSomething");
        assertFalse("Method without 'set' prefix must not be a setter", BeanUtil.isSetter(m));
    }

    // ===================== getPropertyName() =====================

    @Test
    public void testGetPropertyName_FromGetter() {
        assertEquals("name", BeanUtil.getPropertyName(getMethod("getName")));
        assertEquals("count", BeanUtil.getPropertyName(getMethod("getCount")));
    }

    @Test
    public void testGetPropertyName_FromIsGetter() {
        assertEquals("active", BeanUtil.getPropertyName(getMethod("isActive")));
        assertEquals("enabled", BeanUtil.getPropertyName(getMethod("isEnabled")));
    }

    @Test
    public void testGetPropertyName_FromSetter() {
        assertEquals("name", BeanUtil.getPropertyName(getMethod("setName", String.class)));
        assertEquals("count", BeanUtil.getPropertyName(getMethod("setCount", int.class)));
    }

    @Test
    public void testGetPropertyName_FromAdder() {
        assertEquals("item", BeanUtil.getPropertyName(getMethod("addItem", String.class)));
        assertEquals("item", BeanUtil.getPropertyName(getMethod("addItem", int.class)));
    }

    @Test
    public void testGetPropertyName_EmptyRawName() {
        Method m = getMethod("get");
        assertEquals("Empty raw property should result in empty string", "", BeanUtil.getPropertyName(m));
    }

    @Test
    public void testGetPropertyName_TwoUppercasePrefix() {
        // Simulate a property like "URL" where the first two letters are uppercase.
        // We'll add a method dynamically via reflection on a new class.
        class UpperCaseSample {
            public String getURL() { return "http://example.com"; }
        }
        try {
            Method m = UpperCaseSample.class.getMethod("getURL");
            assertEquals("URL", BeanUtil.getPropertyName(m));
        } catch (NoSuchMethodException e) {
            fail("Method getURL should exist");
        }
    }

    // ===================== toLowerCamelCase() =====================

    @Test
    public void testToLowerCamelCase_NullInput() {
        assertNull("Null input must return null", BeanUtil.toLowerCamelCase(null));
    }

    @Test
    public void testToLowerCamelCase_EmptyString() {
        assertEquals("Empty string should be returned unchanged", "", BeanUtil.toLowerCamelCase(""));
    }

    @Test
    public void testToLowerCamelCase_TwoLeadingUppercaseLetters() {
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
    }

    @Test
    public void testToLowerCamelCase_SingleUppercaseFirstLetter() {
        assertEquals("name", BeanUtil.toLowerCamelCase("Name"));
        assertEquals("x", BeanUtil.toLowerCamelCase("X"));
    }

    @Test
    public void testToLowerCamelCase_AlreadyLowerCamel() {
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
    }

    @Test
    public void testToLowerCamelCase_MixedCase() {
        assertEquals("mIXed", BeanUtil.toLowerCamelCase("MIXed"));
    }

    // ===================== Defensive / Null Behaviour =====================

    @Test(expected = NullPointerException.class)
    public void testIsGetter_NullMethodThrowsNPE() {
        BeanUtil.isGetter(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsSetter_NullMethodThrowsNPE() {
        BeanUtil.isSetter(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsAdder_NullMethodThrowsNPE() {
        BeanUtil.isAdder(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetPropertyName_NullMethodThrowsNPE() {
        BeanUtil.getPropertyName(null);
    }
}
