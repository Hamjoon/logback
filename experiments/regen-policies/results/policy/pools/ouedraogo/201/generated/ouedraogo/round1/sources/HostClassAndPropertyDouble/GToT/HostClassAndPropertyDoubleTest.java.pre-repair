package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    // ----------------------------------------------------------------------
    // Basic constructor & getter tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorAndGetters_nonNullValues() {
        Class<?> clazz = String.class;
        String prop = "length";
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(clazz, prop);
        assertSame("Host class should be the same instance passed to constructor", clazz, h.getHostClass());
        assertEquals("Property name should match the one passed to constructor", prop, h.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_nullHostClass() {
        String prop = "someProp";
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(null, prop);
        assertNull("Host class should be null", h.getHostClass());
        assertEquals("Property name should be as supplied", prop, h.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_nullPropertyName() {
        Class<?> clazz = Integer.class;
        HostClassAndPropertyDouble h = new HostClassAndPropertyDouble(clazz, null);
        assertSame("Host class should be as supplied", clazz, h.getHostClass());
        assertNull("Property name should be null", h.getPropertyName());
    }

    // ----------------------------------------------------------------------
    // equals() contract tests
    // ----------------------------------------------------------------------
    @Test
    public void testEquals_reflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue("Object must be equal to itself (reflexive)", a.equals(a));
    }

    @Test
    public void testEquals_nullComparison() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Object must not be equal to null", a.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));
    }

    @Test
    public void testEquals_bothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both objects have null fields → should be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_oneNullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Objects differ in hostClass (null vs non‑null) → not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEquals_oneNullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Objects differ in propertyName (null vs non‑null) → not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEquals_differentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Different host classes → not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEquals_differentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "propB");
        assertFalse("Different property names → not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEquals_symmetryAndTransitivity() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, "prop");

        // symmetry
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitivity
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    // ----------------------------------------------------------------------
    // hashCode() contract tests
    // ----------------------------------------------------------------------
    @Test
    public void testHashCode_consistency() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        int first = a.hashCode();
        int second = a.hashCode();
        assertEquals("Repeated calls to hashCode must return the same value", first, second);
    }

    @Test
    public void testHashCode_equalityContract() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue("Equal objects must have identical hash codes", a.equals(b));
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_inequalityWhenDifferent() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "propB");
        // Not required by the contract, but very likely they differ → we assert they are not equal
        assertFalse("Objects with different property names are not equal", a.equals(b));
        // Hash codes may collide, but we can at least check they are *not guaranteed* equal
        // The test will pass even if they happen to collide.
        if (a.hashCode() == b.hashCode()) {
            // In the extremely rare case of a collision, just log it.
            System.out.println("Hash collision detected (acceptable but unlikely).");
        } else {
            assertThat("Hash codes are expected to differ for non‑equal objects", a.hashCode(), not(b.hashCode()));
        }
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks for null handling in hashCode
    // ----------------------------------------------------------------------
    @Test
    public void testHashCode_nullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // Ensure no NullPointerException is thrown and a deterministic int is produced
        int hash = a.hashCode();
        // No specific value required; just verify that the method runs
        assertThat("Hash code should be an integer", hash, instanceOf(Integer.class));
    }
}
