package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* ----------------------------------------------------------------------
     * Public methods of HostClassAndPropertyDouble (extracted)
     * ----------------------------------------------------------------------
     * 1. HostClassAndPropertyDouble(Class<?> hostClass, String propertyName)
     * 2. Class<?> getHostClass()
     * 3. String getPropertyName()
     * 4. int hashCode()
     * 5. boolean equals(Object obj)
     * ---------------------------------------------------------------------- */

    /** Helper to create an instance with given parameters (may be null). */
    private HostClassAndPropertyDouble newInstance(Class<?> hostClass, String propertyName) {
        return new HostClassAndPropertyDouble(hostClass, propertyName);
    }

    /** Basic test of constructor and getters. */
    @Test
    public void testConstructorAndGetters() {
        Class<?> clazz = String.class;
        String prop = "someProperty";

        HostClassAndPropertyDouble obj = newInstance(clazz, prop);

        assertSame("Host class should be stored unchanged", clazz, obj.getHostClass());
        assertEquals("Property name should be stored unchanged", prop, obj.getPropertyName());
    }

    /** Test that getters correctly return null when constructor arguments are null. */
    @Test
    public void testConstructorWithNulls() {
        HostClassAndPropertyDouble obj = newInstance(null, null);
        assertNull("Host class should be null", obj.getHostClass());
        assertNull("Property name should be null", obj.getPropertyName());
    }

    /* ---------------------- equals() edge‑case tests ---------------------- */

    @Test
    public void testEqualsReflexive() {
        HostClassAndPropertyDouble obj = newInstance(Integer.class, "intProp");
        assertTrue("Object must be equal to itself", obj.equals(obj));
    }

    @Test
    public void testEqualsNull() {
        HostClassAndPropertyDouble obj = newInstance(Double.class, "doubleProp");
        assertFalse("Object must not be equal to null", obj.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        HostClassAndPropertyDouble obj = newInstance(Long.class, "longProp");
        assertFalse("Object must not be equal to an instance of a different class",
                obj.equals("some string"));
    }

    @Test
    public void testEqualsSameValues() {
        HostClassAndPropertyDouble a = newInstance(Float.class, "floatProp");
        HostClassAndPropertyDouble b = newInstance(Float.class, "floatProp");
        assertTrue("Objects with same host class and property name must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEqualsDifferentHostClass() {
        HostClassAndPropertyDouble a = newInstance(String.class, "prop");
        HostClassAndPropertyDouble b = newInstance(Integer.class, "prop");
        assertFalse("Objects with different host classes must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsDifferentPropertyName() {
        HostClassAndPropertyDouble a = newInstance(String.class, "propA");
        HostClassAndPropertyDouble b = newInstance(String.class, "propB");
        assertFalse("Objects with different property names must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothNullFields() {
        HostClassAndPropertyDouble a = newInstance(null, null);
        HostClassAndPropertyDouble b = newInstance(null, null);
        assertTrue("Both objects with null fields should be equal", a.equals(b));
    }

    @Test
    public void testEqualsOneNullHostClass() {
        HostClassAndPropertyDouble a = newInstance(null, "prop");
        HostClassAndPropertyDouble b = newInstance(String.class, "prop");
        assertFalse("Objects differing in null hostClass should not be equal", a.equals(b));
    }

    @Test
    public void testEqualsOneNullPropertyName() {
        HostClassAndPropertyDouble a = newInstance(String.class, null);
        HostClassAndPropertyDouble b = newInstance(String.class, "prop");
        assertFalse("Objects differing in null propertyName should not be equal", a.equals(b));
    }

    /* ------------------------ hashCode() tests -------------------------- */

    @Test
    public void testHashCodeConsistency() {
        HostClassAndPropertyDouble obj = newInstance(Boolean.class, "boolProp");
        int first = obj.hashCode();
        int second = obj.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations", first, second);
    }

    @Test
    public void testHashCodeEqualityContract() {
        HostClassAndPropertyDouble a = newInstance(Byte.class, "byteProp");
        HostClassAndPropertyDouble b = newInstance(Byte.class, "byteProp");
        assertEquals("Equal objects must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentHostClass() {
        HostClassAndPropertyDouble a = newInstance(Short.class, "shortProp");
        HostClassAndPropertyDouble b = newInstance(Integer.class, "shortProp");
        // Not required to be different, but highly likely; we simply ensure they are not *forced* equal.
        if (a.equals(b)) {
            // Should never happen because host classes differ
            fail("Objects with different hostClass should not be equal, thus hashCodes need not match");
        }
    }

    @Test
    public void testHashCodeDifferentPropertyName() {
        HostClassAndPropertyDouble a = newInstance(Character.class, "propA");
        HostClassAndPropertyDouble b = newInstance(Character.class, "propB");
        if (a.equals(b)) {
            fail("Objects with different propertyName should not be equal, thus hashCodes need not match");
        }
    }

    @Test
    public void testHashCodeWithNullFields() {
        HostClassAndPropertyDouble a = newInstance(null, null);
        HostClassAndPropertyDouble b = newInstance(null, null);
        assertEquals("Objects with both fields null must be equal and have same hashCode",
                a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeNullHostClassOnly() {
        HostClassAndPropertyDouble a = newInstance(null, "onlyProp");
        HostClassAndPropertyDouble b = newInstance(null, "onlyProp");
        assertEquals("Objects with same null hostClass and same propertyName must have same hashCode",
                a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeNullPropertyNameOnly() {
        HostClassAndPropertyDouble a = newInstance(Long.class, null);
        HostClassAndPropertyDouble b = newInstance(Long.class, null);
        assertEquals("Objects with same hostClass and null propertyName must have same hashCode",
                a.hashCode(), b.hashCode());
    }

    /* ----------------------- Additional contract tests -------------------- */

    @Test
    public void testEqualsIsSymmetric() {
        HostClassAndPropertyDouble a = newInstance(Float.class, "symProp");
        HostClassAndPropertyDouble b = newInstance(Float.class, "symProp");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsIsTransitive() {
        HostClassAndPropertyDouble a = newInstance(Double.class, "transProp");
        HostClassAndPropertyDouble b = newInstance(Double.class, "transProp");
        HostClassAndPropertyDouble c = newInstance(Double.class, "transProp");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }
}
