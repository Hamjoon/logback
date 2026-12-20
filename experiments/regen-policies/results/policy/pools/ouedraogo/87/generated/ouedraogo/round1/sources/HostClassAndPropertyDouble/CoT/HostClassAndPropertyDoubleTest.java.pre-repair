package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* ----------------------------------------------------------------------
     *  Public methods extracted from HostClassAndPropertyDouble
     * ---------------------------------------------------------------------- 
     * 1. HostClassAndPropertyDouble(Class<?> hostClass, String propertyName)
     * 2. Class<?> getHostClass()
     * 3. String getPropertyName()
     * 4. int hashCode()
     * 5. boolean equals(Object obj)
     * ---------------------------------------------------------------------- */

    /** Basic construction with non‑null arguments and getter verification. */
    @Test
    public void testConstructorAndGetters_nonNull() {
        Class<?> clazz = String.class;
        String prop = "myProperty";

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(clazz, prop);

        assertSame("Host class should be the one passed to the constructor", clazz, tuple.getHostClass());
        assertEquals("Property name should be the one passed to the constructor", prop, tuple.getPropertyName());
    }

    /** Constructor should accept a null host class. */
    @Test
    public void testConstructorAndGetters_nullHostClass() {
        String prop = "prop";
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, prop);

        assertNull("Host class should be null", tuple.getHostClass());
        assertEquals("Property name should be preserved", prop, tuple.getPropertyName());
    }

    /** Constructor should accept a null property name. */
    @Test
    public void testConstructorAndGetters_nullPropertyName() {
        Class<?> clazz = Integer.class;
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(clazz, null);

        assertSame("Host class should be preserved", clazz, tuple.getHostClass());
        assertNull("Property name should be null", tuple.getPropertyName());
    }

    /** Constructor should accept both arguments as null. */
    @Test
    public void testConstructorAndGetters_bothNull() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, null);

        assertNull("Host class should be null", tuple.getHostClass());
        assertNull("Property name should be null", tuple.getPropertyName());
    }

    /** Equality is reflexive: an object must equal itself. */
    @Test
    public void testEquals_reflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue("Object must be equal to itself", a.equals(a));
    }

    /** Equality is symmetric: a.equals(b) == b.equals(a). */
    @Test
    public void testEquals_symmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");

        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));
    }

    /** Equality is transitive: if a.equals(b) && b.equals(c) then a.equals(c). */
    @Test
    public void testEquals_transitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, "prop");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    /** equals should return false when compared with null. */
    @Test
    public void testEquals_null() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Object must not be equal to null", a.equals(null));
    }

    /** equals should return false when compared with an object of a different class. */
    @Test
    public void testEquals_differentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        String other = "I am not a HostClassAndPropertyDouble";
        assertFalse("Different runtime class should not be equal", a.equals(other));
    }

    /** Objects differing only in hostClass must not be equal. */
    @Test
    public void testEquals_differentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Different hostClass should make objects unequal", a.equals(b));
    }

    /** Objects differing only in propertyName must not be equal. */
    @Test
    public void testEquals_differentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "propB");
        assertFalse("Different propertyName should make objects unequal", a.equals(b));
    }

    /** Objects with both fields null are equal to each other. */
    @Test
    public void testEquals_bothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both null fields should be considered equal", a.equals(b));
    }

    /** hashCode must be consistent with equals for non‑null fields. */
    @Test
    public void testHashCode_consistency() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");

        assertEquals("Equal objects must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    /** hashCode must not throw NPE when hostClass is null. */
    @Test
    public void testHashCode_nullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        // The mere invocation should not throw; we also assert that two equal objects share the same hash.
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, "prop");
        assertEquals(a.hashCode(), b.hashCode());
    }

    /** hashCode must not throw NPE when propertyName is null. */
    @Test
    public void testHashCode_nullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /** hashCode must be deterministic (same value on repeated calls). */
    @Test
    public void testHashCode_deterministic() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        int first = a.hashCode();
        int second = a.hashCode();
        assertEquals("hashCode should be deterministic", first, second);
    }

    /** Empty string as property name should be treated like any other string. */
    @Test
    public void testEquals_emptyPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "");
        assertTrue("Empty property name should be considered equal when other fields match", a.equals(b));
        assertEquals("Hash codes must match for empty property name", a.hashCode(), b.hashCode());
    }

    /** Different property name case sensitivity check. */
    @Test
    public void testEquals_propertyNameCaseSensitivity() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "Prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Property name comparison is case‑sensitive", a.equals(b));
    }
}
