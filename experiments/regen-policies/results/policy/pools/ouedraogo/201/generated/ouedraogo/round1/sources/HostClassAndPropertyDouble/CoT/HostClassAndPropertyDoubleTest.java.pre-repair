package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* --------------------------------------------------------------------- */
    /* Basic tests for constructor and getters                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters_nonNullValues() {
        Class<?> clazz = String.class;
        String prop = "myProperty";

        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(clazz, prop);

        assertSame("hostClass should be the one passed to the constructor", clazz, obj.getHostClass());
        assertEquals("propertyName should be the one passed to the constructor", prop, obj.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_nullHostClass() {
        String prop = "onlyProperty";

        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(null, prop);

        assertNull("hostClass should be null", obj.getHostClass());
        assertEquals("propertyName should be the one passed to the constructor", prop, obj.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_nullPropertyName() {
        Class<?> clazz = Integer.class;

        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(clazz, null);

        assertSame("hostClass should be the one passed to the constructor", clazz, obj.getHostClass());
        assertNull("propertyName should be null", obj.getPropertyName());
    }

    @Test
    public void testConstructorAndGetters_bothNull() {
        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(null, null);

        assertNull("hostClass should be null", obj.getHostClass());
        assertNull("propertyName should be null", obj.getPropertyName());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for equals()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_reflexive() {
        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(Double.class, "prop");
        assertTrue("Object must be equal to itself", obj.equals(obj));
    }

    @Test
    public void testEquals_null() {
        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(Long.class, "prop");
        assertFalse("Object must not be equal to null", obj.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(Float.class, "prop");
        assertFalse("Object must not be equal to an instance of another class", obj.equals("some string"));
    }

    @Test
    public void testEquals_sameValues() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Byte.class, "p");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Byte.class, "p");
        assertTrue("Objects with same hostClass and propertyName must be equal", a.equals(b));
        assertTrue("Symmetry: b should also equal a", b.equals(a));
    }

    @Test
    public void testEquals_differentHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "p");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Long.class, "p");
        assertFalse("Objects with different hostClass must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_differentPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Boolean.class, "propA");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Boolean.class, "propB");
        assertFalse("Objects with different propertyName must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_oneNullHostClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "p");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "p");
        assertFalse("One null hostClass should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_oneNullPropertyName() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "p");
        assertFalse("One null propertyName should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_bothNullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue("Both objects with null fields must be equal", a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for hashCode()                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_consistency() {
        HostClassAndPropertyDouble obj = new HostClassAndPropertyDouble(Character.class, "hash");
        int first = obj.hashCode();
        int second = obj.hashCode();
        assertEquals("hashCode must be consistent across multiple calls", first, second);
    }

    @Test
    public void testHashCode_equalObjectsSameHash() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Short.class, "same");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Short.class, "same");
        assertEquals("Equal objects must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_unequalObjectsMayDiffer() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "prop1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "prop2");
        // Not a strict requirement, but most implementations produce different hashes.
        assertThat("Unequal objects usually have different hashCodes", a.hashCode(), not(b.hashCode()));
    }

    @Test
    public void testHashCode_nullFields() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertEquals("Objects with both fields null must have same hashCode", a.hashCode(), b.hashCode());
    }
}
