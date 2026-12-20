package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    @Test
    public void testConstructorAndGetters_nonNullValues() {
        Class<?> host = String.class;
        String prop = "someProperty";

        HostClassAndPropertyDouble pair = new HostClassAndPropertyDouble(host, prop);

        assertSame("Host class should be returned unchanged", host, pair.getHostClass());
        assertEquals("Property name should be returned unchanged", prop, pair.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_nullValues() {
        HostClassAndPropertyDouble pair = new HostClassAndPropertyDouble(null, null);

        assertNull("Host class should be null", pair.getHostClass());
        assertNull("Property name should be null", pair.getPropertyName());
    }

    @Test
    public void testEquals_reflexive() {
        HostClassAndPropertyDouble pair = new HostClassAndPropertyDouble(Integer.class, "intProp");
        assertTrue("Object must be equal to itself", pair.equals(pair));
    }

    @Test
    public void testEquals_nullComparison() {
        HostClassAndPropertyDouble pair = new HostClassAndPropertyDouble(Integer.class, "intProp");
        assertFalse("Object must not be equal to null", pair.equals(null));
    }

    @Test
    public void testEquals_differentClassComparison() {
        HostClassAndPropertyDouble pair = new HostClassAndPropertyDouble(Integer.class, "intProp");
        assertFalse("Object must not be equal to an instance of another class", pair.equals("some string"));
    }

    @Test
    public void testEquals_sameValues() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "doubleProp");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "doubleProp");
        assertTrue("Objects with same host class and property name must be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));
    }

    @Test
    public void testEquals_differentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Float.class, "prop");
        assertFalse("Objects with different host classes must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_differentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "propB");
        assertFalse("Objects with different property names must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_bothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both objects have null fields and should be equal", a.equals(b));
    }

    @Test
    public void testEquals_oneNullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Objects differ on hostClass (null vs non‑null) must not be equal", a.equals(b));
        assertFalse("Symmetry check", b.equals(a));
    }

    @Test
    public void testEquals_oneNullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Objects differ on propertyName (null vs non‑null) must not be equal", a.equals(b));
        assertFalse("Symmetry check", b.equals(a));
    }

    @Test
    public void testHashCode_consistencyWithEquals_equalObjects() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Boolean.class, "boolProp");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Boolean.class, "boolProp");

        assertEquals("Equal objects must have identical hash codes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_differentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Byte.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Character.class, "prop");

        // Not required to be different, but highly likely; we assert they are not equal and hash codes differ
        assertNotEquals("Objects with different host classes should not be equal", a, b);
        // Allow possible hash collision but check that at least one differs in many runs
        // Here we simply document the expectation.
        assertThat("Hash codes are expected to differ for different host classes", a.hashCode(), not(equalTo(b.hashCode())));
    }

    @Test
    public void testHashCode_differentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Byte.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Byte.class, "propB");

        assertNotEquals("Objects with different property names should not be equal", a, b);
        assertThat("Hash codes are expected to differ for different property names", a.hashCode(), not(equalTo(b.hashCode())));
    }

    @Test
    public void testHashCode_nullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);

        assertEquals("Both objects have null fields and must be equal", a, b);
        assertEquals("Hash codes must be equal for objects with null fields", a.hashCode(), b.hashCode());

        // Ensure that null handling does not throw NPE
        int hash = a.hashCode();
        assertTrue("Hash code computation with null fields should produce a non‑negative integer", hash >= 0);
    }

    @Test
    public void testEquals_transitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, "prop");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEquals_consistencyAcrossMultipleCalls() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "num");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "num");

        for (int i = 0; i < 5; i++) {
            assertTrue("Equality must be consistent across multiple invocations", a.equals(b));
            assertTrue("Symmetric equality must be consistent", b.equals(a));
        }
    }
}
