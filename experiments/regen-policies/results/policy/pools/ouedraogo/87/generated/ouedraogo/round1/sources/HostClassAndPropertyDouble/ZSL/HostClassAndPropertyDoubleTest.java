/**
 * JUnit 4 test suite for {@link HostClassAndPropertyDouble}.
 *
 * This test class verifies the contract of getters, {@code equals(Object)} and
 * {@code hashCode()} methods, covering typical, null and edge cases.
 *
 * The tests are deliberately exhaustive to ensure that any future changes to
 * {@code HostClassAndPropertyDouble} that break its equality or hash‑code logic
 * are caught immediately.
 */
package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /**
     * Simple helper class used only as a distinct host class reference.
     */
    private static class DummyHost {}

    /* --------------------------------------------------------------------- *
     *  Constructor & Getter tests
     * --------------------------------------------------------------------- */

    @Test
    public void constructorAndGetters_withNonNullValues() {
        Class<?> host = String.class;
        String prop = "someProperty";

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(host, prop);

        assertSame("hostClass getter should return the exact instance passed to ctor", host,
                tuple.getHostClass());
        assertEquals("propertyName getter should return the exact string passed to ctor", prop,
                tuple.getPropertyName());
    }

    @Test
    public void constructorAndGetters_withNullValues() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, null);

        assertNull("hostClass getter should return null when constructed with null", tuple.getHostClass());
        assertNull("propertyName getter should return null when constructed with null",
                tuple.getPropertyName());
    }

    /* --------------------------------------------------------------------- *
     *  equals(Object) contract tests
     * --------------------------------------------------------------------- */

    @Test
    public void equals_isReflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue("object must be equal to itself (reflexive)", a.equals(a));
    }

    @Test
    public void equals_isSymmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue("a should equal b (symmetry)", a.equals(b));
        assertTrue("b should equal a (symmetry)", b.equals(a));
    }

    @Test
    public void equals_isTransitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_returnsFalseWhenComparedWithNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("any non‑null object must not be equal to null", a.equals(null));
    }

    @Test
    public void equals_returnsFalseWhenComparedWithDifferentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        String other = "not a HostClassAndPropertyDouble";
        assertFalse("objects of different runtime class must not be equal", a.equals(other));
    }

    @Test
    public void equals_returnsTrueWhenBothFieldsMatch() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHost.class, "myProp");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHost.class, "myProp");
        assertTrue(a.equals(b));
    }

    @Test
    public void equals_returnsFalseWhenHostClassDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_returnsFalseWhenPropertyNameDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "propB");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_handlesNullHostClassCorrectly() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue("both null hostClass should be considered equal", a.equals(b));
        assertFalse("null hostClass should not equal non‑null hostClass", a.equals(c));
    }

    @Test
    public void equals_handlesNullPropertyNameCorrectly() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, null);
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue("both null propertyName should be considered equal", a.equals(b));
        assertFalse("null propertyName should not equal non‑null propertyName", a.equals(c));
    }

    @Test
    public void equals_handlesBothFieldsNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, null);
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(null, "prop");

        assertTrue("objects with both fields null must be equal", a.equals(b));
        assertFalse("null hostClass should not equal non‑null hostClass even if propertyName null",
                a.equals(c));
        assertFalse("null propertyName should not equal non‑null propertyName even if hostClass null",
                a.equals(d));
    }

    /* --------------------------------------------------------------------- *
     *  hashCode() tests
     * --------------------------------------------------------------------- */

    @Test
    public void hashCode_isConsistentAcrossMultipleInvocations() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(Integer.class, "prop");
        int first = tuple.hashCode();
        int second = tuple.hashCode();
        assertEquals("hashCode must be consistent across multiple calls", first, second);
    }

    @Test
    public void hashCode_equalObjectsHaveSameHash() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(DummyHost.class, "myProp");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(DummyHost.class, "myProp");
        assertEquals("equal objects must return the same hash code", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_diffObjectsMayHaveDifferentHash() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "propB");
        // Not a strict requirement, but highly likely; we assert inequality to catch obvious bugs.
        assertThat("different propertyNames should usually result in different hash codes",
                a.hashCode(), not(equalTo(b.hashCode())));
    }

    @Test
    public void hashCode_handlesNullFieldsGracefully() {
        HostClassAndPropertyDouble bothNull = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble nullHost = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble nullProp = new HostClassAndPropertyDouble(Integer.class, null);

        // No exceptions should be thrown; just verify that a hash code is produced.
        assertNotNull("hashCode should not be null even when hostClass is null", bothNull.hashCode());
        assertNotNull("hashCode should not be null even when propertyName is null", nullHost.hashCode());
        assertNotNull("hashCode should not be null even when hostClass is non‑null and propertyName is null",
                nullProp.hashCode());

        // Objects that are equal must share the same hash code.
        HostClassAndPropertyDouble anotherBothNull = new HostClassAndPropertyDouble(null, null);
        assertEquals("objects with both fields null must have identical hash codes",
                bothNull.hashCode(), anotherBothNull.hashCode());
    }
}
