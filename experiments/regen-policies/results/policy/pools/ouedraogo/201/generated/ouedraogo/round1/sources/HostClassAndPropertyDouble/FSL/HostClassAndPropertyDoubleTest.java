package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class HostClassAndPropertyDoubleTest {

    // -------------------------------------------------------------------------
    // Getter tests
    // -------------------------------------------------------------------------
    @Test
    public void testGettersReturnConstructorValues() {
        Class<?> host = String.class;
        String property = "myProperty";

        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(host, property);

        assertEquals(host, tuple.getHostClass());
        assertEquals(property, tuple.getPropertyName());
    }

    @Test
    public void testGettersWhenBothArgumentsAreNull() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, null);
        assertNull(tuple.getHostClass());
        assertNull(tuple.getPropertyName());
    }

    @Test
    public void testGettersWhenOnlyHostIsNull() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(null, "prop");
        assertNull(tuple.getHostClass());
        assertEquals("prop", tuple.getPropertyName());
    }

    @Test
    public void testGettersWhenOnlyPropertyIsNull() {
        HostClassAndPropertyDouble tuple = new HostClassAndPropertyDouble(Integer.class, null);
        assertEquals(Integer.class, tuple.getHostClass());
        assertNull(tuple.getPropertyName());
    }

    // -------------------------------------------------------------------------
    // equals() contract tests
    // -------------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(a));
    }

    @Test
    public void testEqualsSymmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsConsistent() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        for (int i = 0; i < 10; i++) {
            assertTrue(a.equals(b));
        }
    }

    @Test
    public void testEqualsWithNullReturnsFalse() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(null));
    }

    @Test
    public void testEqualsDifferentClassReturnsFalse() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testEqualsDifferentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "propB");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothHostNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, "prop");
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsBothPropertyNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsBothFieldsNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsHostNullOtherNotNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsPropertyNullOtherNotNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse(a.equals(b));
    }

    // -------------------------------------------------------------------------
    // hashCode() tests
    // -------------------------------------------------------------------------
    @Test
    public void testHashCodeConsistentWithEquals() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenHostDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        // Not required to be different, but highly likely; assert inequality when objects are not equal
        if (!a.equals(b)) {
            assertNotEquals(a.hashCode(), b.hashCode());
        }
    }

    @Test
    public void testHashCodeDifferentWhenPropertyDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "propB");
        if (!a.equals(b)) {
            assertNotEquals(a.hashCode(), b.hashCode());
        }
    }

    @Test
    public void testHashCodeWhenBothFieldsNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // The implementation uses 0 for null fields, so hashCode should be 1 (result = 1; result = 31*1+0; result = 31*31+0 = 961)
        int expected = 31 * (31 * 1 + 0) + 0; // equals 961
        assertEquals(expected, a.hashCode());
    }

    @Test
    public void testHashCodeConsistencyAcrossMultipleInvocations() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "value");
        int first = a.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals(first, a.hashCode());
        }
    }

    // -------------------------------------------------------------------------
    // toString is not overridden – ensure default Object.toString does not affect equality
    // -------------------------------------------------------------------------
    @Test
    public void testToStringDoesNotImpactEquality() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        // Just call toString to ensure no exception is thrown
        assertNotNull(a.toString());
        assertNotNull(b.toString());
    }
}
