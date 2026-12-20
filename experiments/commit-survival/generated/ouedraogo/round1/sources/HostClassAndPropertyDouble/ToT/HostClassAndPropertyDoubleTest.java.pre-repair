package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* -------------------------------------------------------
     * Constructor & getters
     * ------------------------------------------------------- */

    @Test
    public void constructor_andGetters_withNonNullValues() {
        Class<?> clazz = String.class;
        String prop = "someProperty";

        HostClassAndPropertyDouble doubleObj = new HostClassAndPropertyDouble(clazz, prop);

        assertSame("hostClass getter should return the exact instance passed to ctor", clazz,
                doubleObj.getHostClass());
        assertEquals("propertyName getter should return the exact string passed to ctor", prop,
                doubleObj.getPropertyName());
    }

    @Test
    public void constructor_andGetters_withNullValues() {
        HostClassAndPropertyDouble doubleObj = new HostClassAndPropertyDouble(null, null);

        assertNull("hostClass getter should be null when null supplied to ctor", doubleObj.getHostClass());
        assertNull("propertyName getter should be null when null supplied to ctor", doubleObj.getPropertyName());
    }

    /* -------------------------------------------------------
     * equals()
     * ------------------------------------------------------- */

    @Test
    public void equals_isReflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue("Object must be equal to itself (reflexive)", a.equals(a));
    }

    @Test
    public void equals_returnsFalseWhenComparedWithNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Object must not be equal to null", a.equals(null));
    }

    @Test
    public void equals_returnsFalseWhenComparedWithDifferentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));
    }

    @Test
    public void equals_isSymmetric_forEqualObjects() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a (symmetry)", b.equals(a));
    }

    @Test
    public void equals_isTransitive_forThreeEqualObjects() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_returnsFalseWhenHostClassDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        assertFalse("Objects with different hostClass must not be equal", a.equals(b));
    }

    @Test
    public void equals_returnsFalseWhenPropertyNameDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "propB");
        assertFalse("Objects with different propertyName must not be equal", a.equals(b));
    }

    @Test
    public void equals_handlesNullHostClassProperly() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue("Both null hostClass should be considered equal", a.equals(b));
        assertFalse("Null hostClass vs non‑null hostClass should not be equal", a.equals(c));
    }

    @Test
    public void equals_handlesNullPropertyNameProperly() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, null);
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Integer.class, "prop");

        assertTrue("Both null propertyName should be considered equal", a.equals(b));
        assertFalse("Null propertyName vs non‑null propertyName should not be equal", a.equals(c));
    }

    @Test
    public void equals_considersBothFieldsWhenBothAreNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Two instances with both fields null must be equal", a.equals(b));
    }

    /* -------------------------------------------------------
     * hashCode()
     * ------------------------------------------------------- */

    @Test
    public void hashCode_isConsistentAcrossInvocations() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        int first = a.hashCode();
        int second = a.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations", first, second);
    }

    @Test
    public void hashCode_equalityContract() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertEquals("Equal objects must have equal hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_differsWhenHostClassDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "prop");
        // Not required to be different, but highly likely; we assert they are not equal to catch obvious bugs.
        assertThat("Hash codes should differ when hostClass differs", a.hashCode(), not(equalTo(b.hashCode())));
    }

    @Test
    public void hashCode_differsWhenPropertyNameDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Integer.class, "propB");
        assertThat("Hash codes should differ when propertyName differs", a.hashCode(), not(equalTo(b.hashCode())));
    }

    @Test
    public void hashCode_handlesNullFieldsGracefully() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        // The implementation uses 0 for null fields, so we can assert the exact value.
        int expected = 1; // result = 1; result = 31*1 + 0; result = 31*result + 0 => 31*1 =31; 31+0=31? Wait compute:
        // Let's compute according to code:
        // int result = 1;
        // result = 31 * result + ((hostClass == null) ? 0 : hostClass.hashCode());
        // => result = 31*1 + 0 = 31
        // result = 31 * result + ((propertyName == null) ? 0 : propertyName.hashCode());
        // => result = 31*31 + 0 = 961
        // So expected = 961
        int expectedHash = 961;
        assertEquals("Hash code for both null fields should follow the algorithm", expectedHash, a.hashCode());
    }
}
