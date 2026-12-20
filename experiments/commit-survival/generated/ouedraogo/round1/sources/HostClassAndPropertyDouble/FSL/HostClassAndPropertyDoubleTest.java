package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    // -------------------------------------------------------------------------
    // Getter tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetters_WithNonNullValues() {
        Class<?> host = String.class;
        String property = "someProperty";

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(host, property);

        assertSame("hostClass getter should return the same instance passed to constructor",
                host, tuple.getHostClass());
        assertEquals("propertyName getter should return the value passed to constructor",
                property, tuple.getPropertyName());
    }

    @Test
    public void testGetters_WithNullValues() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, null);

        assertNull("hostClass getter should return null when constructed with null", tuple.getHostClass());
        assertNull("propertyName getter should return null when constructed with null", tuple.getPropertyName());
    }

    // -------------------------------------------------------------------------
    // equals() contract tests
    // -------------------------------------------------------------------------

    @Test
    public void testEquals_Reflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue("Object must be equal to itself (reflexive)", a.equals(a));
    }

    @Test
    public void testEquals_Symmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue("a should be equal to b", a.equals(b));
        assertTrue("b should be equal to a (symmetric)", b.equals(a));
    }

    @Test
    public void testEquals_Transitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEquals_NullComparison() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Object must not be equal to null", a.equals(null));
    }

    @Test
    public void testEquals_DifferentClassComparison() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        String other = "not a HostClassAndPropertyDouble";
        assertFalse("Object must not be equal to an instance of a different class", a.equals(other));
    }

    @Test
    public void testEquals_DifferentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Objects with different hostClass should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_DifferentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop2");
        assertFalse("Objects with different propertyName should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_BothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both objects have null fields and should be equal", a.equals(b));
    }

    @Test
    public void testEquals_OneNullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("One null hostClass should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_OneNullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("One null propertyName should make objects unequal", a.equals(b));
    }

    // -------------------------------------------------------------------------
    // hashCode() contract tests
    // -------------------------------------------------------------------------

    @Test
    public void testHashCode_ConsistentWithEquals() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertEquals("Equal objects must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");

        // Not required to be different, but highly likely – we assert they are not equal.
        assertNotEquals("Objects with different hostClass should have different hashCodes (most likely)",
                a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop2");

        assertNotEquals("Objects with different propertyName should have different hashCodes (most likely)",
                a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_WithNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);

        // Ensure no NullPointerException and consistency
        assertEquals("Both objects with null fields must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_ConsistencyAcrossCalls() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "value");
        int first = a.hashCode();
        int second = a.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations", first, second);
    }

    // -------------------------------------------------------------------------
    // toString not overridden – sanity check that default Object.toString does not throw
    // -------------------------------------------------------------------------

    @Test
    public void testToString_DoesNotThrow() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "id");
        // Just ensure that calling toString() does not result in an exception.
        assertNotNull("toString() should return a non‑null string", a.toString());
    }
}
