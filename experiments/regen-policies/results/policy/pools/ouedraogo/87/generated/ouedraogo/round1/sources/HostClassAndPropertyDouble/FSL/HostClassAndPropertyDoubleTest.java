package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* ----------------------------------------------------
     *  Constructor & getters
     * ---------------------------------------------------- */
    @Test
    public void constructorAndGetters_ShouldReturnSuppliedValues() {
        Class<?> host = String.class;
        String property = "someProperty";

        HostClassAndPropertyDouble hcpd = new HostClassAndPropertyDouble(host, property);

        assertSame("hostClass getter should return the exact instance passed to ctor", host, hcpd.getHostClass());
        assertEquals("propertyName getter should return the exact string passed to ctor", property, hcpd.getPropertyName());
    }

    @Test
    public void constructorAndGetters_WithNullValues() {
        HostClassAndPropertyDouble hcpd = new HostClassAndPropertyDouble(null, null);
        assertNull("hostClass should be null when constructed with null", hcpd.getHostClass());
        assertNull("propertyName should be null when constructed with null", hcpd.getPropertyName());
    }

    /* ----------------------------------------------------
     *  equals() contract
     * ---------------------------------------------------- */
    @Test
    public void equals_Reflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue("object must be equal to itself", a.equals(a));
    }

    @Test
    public void equals_Symmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Long.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "propA");
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));
    }

    @Test
    public void equals_Transitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "propX");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "propX");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Double.class, "propX");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_NullComparison() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Float.class, "p");
        assertFalse("object must not be equal to null", a.equals(null));
    }

    @Test
    public void equals_DifferentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        Object other = new Object();
        assertFalse("object must not be equal to an instance of a different class", a.equals(other));
    }

    @Test
    public void equals_DifferentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "prop");
        assertFalse("different hostClass should make objects unequal", a.equals(b));
    }

    @Test
    public void equals_DifferentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Boolean.class, "prop1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Boolean.class, "prop2");
        assertFalse("different propertyName should make objects unequal", a.equals(b));
    }

    @Test
    public void equals_BothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("both objects with null fields should be equal", a.equals(b));
    }

    @Test
    public void equals_OneNullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("null hostClass vs non‑null should be unequal", a.equals(b));
    }

    @Test
    public void equals_OneNullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("null propertyName vs non‑null should be unequal", a.equals(b));
    }

    /* ----------------------------------------------------
     *  hashCode() contract
     * ---------------------------------------------------- */
    @Test
    public void hashCode_ConsistentWithEquals_ForEqualObjects() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Byte.class, "id");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Byte.class, "id");
        assertTrue("objects must be equal", a.equals(b));
        assertEquals("equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_DifferentWhenHostClassDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Short.class, "name");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "name");
        // hash codes may collide by chance, but extremely unlikely for different classes
        assertNotEquals("different hostClass should usually yield different hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_DifferentWhenPropertyNameDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Character.class, "alpha");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Character.class, "beta");
        assertNotEquals("different propertyName should usually yield different hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_HandlesNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // Ensure no NullPointerException and a deterministic value
        int hash = a.hashCode();
        // Hash code must be consistent across multiple invocations
        assertEquals("hashCode must be consistent across calls", hash, a.hashCode());
    }

    /* ----------------------------------------------------
     *  Additional sanity checks
     * ---------------------------------------------------- */
    @Test
    public void toString_NotOverridden_BehavesLikeObject() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "foo");
        String s = a.toString();
        // Default Object.toString contains the class name and '@' sign
        assertThat(s, startsWith(HostClassAndPropertyDouble.class.getName() + "@"));
    }
}
