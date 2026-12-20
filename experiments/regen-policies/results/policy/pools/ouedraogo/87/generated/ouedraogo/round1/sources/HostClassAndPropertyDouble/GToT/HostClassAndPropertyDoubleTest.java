package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* -------------------------------------------------------------
     *  Basic constructor & accessor tests
     * ------------------------------------------------------------- */

    @Test
    public void shouldReturnSuppliedValuesFromGetters() {
        Class<?> host = String.class;
        String property = "myProperty";

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(host, property);

        assertSame("host class should be exactly the one supplied", host, tuple.getHostClass());
        assertEquals("property name should be exactly the one supplied", property, tuple.getPropertyName());
    }

    @Test
    public void shouldAllowNullHostClass() {
        String property = "onlyProperty";

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, property);

        assertNull("host class should be null", tuple.getHostClass());
        assertEquals("property name should be the supplied non‑null value", property, tuple.getPropertyName());
    }

    @Test
    public void shouldAllowNullPropertyName() {
        Class<?> host = Integer.class;

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(host, null);

        assertSame("host class should be the supplied non‑null value", host, tuple.getHostClass());
        assertNull("property name should be null", tuple.getPropertyName());
    }

    @Test
    public void shouldAllowBothFieldsNull() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, null);

        assertNull(tuple.getHostClass());
        assertNull(tuple.getPropertyName());
    }

    /* -------------------------------------------------------------
     *  equals() contract tests
     * ------------------------------------------------------------- */

    @Test
    public void equalsIsReflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(a));
    }

    @Test
    public void equalsIsSymmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsIsTransitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equalsHandlesNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(null));
    }

    @Test
    public void equalsHandlesDifferentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals("some string"));
    }

    @Test
    public void notEqualWhenHostClassDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse(a.equals(b));
    }

    @Test
    public void notEqualWhenPropertyNameDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop2");
        assertFalse(a.equals(b));
    }

    @Test
    public void equalsWhenBothFieldsNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void equalsWhenOnlyHostClassNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, "prop");
        assertTrue(a.equals(b));
    }

    @Test
    public void equalsWhenOnlyPropertyNameNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void notEqualWhenOneHostClassNullOtherNot() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(b));
    }

    @Test
    public void notEqualWhenOnePropertyNameNullOtherNot() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(b));
    }

    /* -------------------------------------------------------------
     *  hashCode() contract tests
     * ------------------------------------------------------------- */

    @Test
    public void hashCodeConsistentAcrossInvocations() {
        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(String.class, "prop");
        int first = obj.hashCode();
        int second = obj.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void equalObjectsHaveSameHashCode() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void differentHostClassResultsInDifferentHashCode() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        // Not a strict requirement, but highly likely – we assert inequality of hash codes
        // to catch accidental implementation errors.
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void differentPropertyNameResultsInDifferentHashCode() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop2");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeHandlesNullFieldsGracefully() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // Should not throw NPE
        int hash = a.hashCode();
        // Just ensure a deterministic value is produced (no exception)
        assertThat(hash, any(Integer.class));
    }

    @Test
    public void hashCodeMatchesEqualsContractWhenOneFieldNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, "prop");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble d = new HostClassAndPropertyDouble(String.class, null);
        assertEquals(c, d);
        assertEquals(c.hashCode(), d.hashCode());
    }
}
