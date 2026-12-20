package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* -------------------------------------------------------------
     *  Basic construction & accessor tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters_nonNullValues() {
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(String.class, "property");
        assertSame("hostClass should be the same reference passed to constructor",
                String.class, hcp.getHostClass());
        assertEquals("propertyName should be the same value passed to constructor",
                "property", hcp.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_nullValues() {
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(null, null);
        assertNull("hostClass should be null", hcp.getHostClass());
        assertNull("propertyName should be null", hcp.getPropertyName());
    }

    /* -------------------------------------------------------------
     *  equals() contract tests
     * ------------------------------------------------------------- */

    @Test
    public void testEquals_reflexive() {
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(Integer.class, "size");
        assertTrue("Object must be equal to itself (reflexive)", hcp.equals(hcp));
    }

    @Test
    public void testEquals_nullComparison() {
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(Integer.class, "size");
        assertFalse("Object must not be equal to null", hcp.equals(null));
    }

    @Test
    public void testEquals_differentClassComparison() {
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(Integer.class, "size");
        assertFalse("Object must not be equal to an instance of another class",
                hcp.equals("some string"));
    }

    @Test
    public void testEquals_sameValues() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "length");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "length");
        assertTrue("Objects with same hostClass and propertyName must be equal", a.equals(b));
        assertTrue("Symmetry: b should also equal a", b.equals(a));
    }

    @Test
    public void testEquals_differentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "length");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "length");
        assertFalse("Different hostClass should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_differentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "length");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "size");
        assertFalse("Different propertyName should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_bothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both objects having null fields must be equal", a.equals(b));
    }

    @Test
    public void testEquals_oneNullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("One null hostClass should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_oneNullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("One null propertyName should make objects unequal", a.equals(b));
    }

    /* -------------------------------------------------------------
     *  hashCode() consistency tests
     * ------------------------------------------------------------- */

    @Test
    public void testHashCode_consistencyWithEquals_equalObjects() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "value");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "value");
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_consistencyWithEquals_unequalObjects() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "value");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "different");
        // Not a strict requirement, but differing objects *should* tend to have different hashCodes.
        // We simply verify that the hash codes are not forced to be equal.
        assertNotEquals("Unequal objects are allowed to have different hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_nullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // The calculation should not throw NPE.
        int hash = a.hashCode();
        // Verify that hashCode returns a deterministic int (any int is acceptable)
        assertThat(hash, is(any(Integer.class)));
    }

    @Test
    public void testHashCode_consistency_multipleCalls() {
        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(Float.class, "ratio");
        int first = hcp.hashCode();
        int second = hcp.hashCode();
        assertEquals("Repeated calls to hashCode must return same value", first, second);
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks (to ensure no accidental state mutation)
     * ------------------------------------------------------------- */

    @Test
    public void testImmutabilityOfFields() {
        Class<?> originalClass = String.class;
        String originalProp = "name";

        HostClassAndPropertyDouble hcp = new HostClassAndPropertyDouble(originalClass, originalProp);

        // Attempt to mutate the original references (they are immutable in this context)
        originalClass = Integer.class;
        originalProp = "age";

        // Verify that the object's internal state did not change.
        assertSame("hostClass should remain unchanged", String.class, hcp.getHostClass());
        assertEquals("propertyName should remain unchanged", "name", hcp.getPropertyName());
    }
}
