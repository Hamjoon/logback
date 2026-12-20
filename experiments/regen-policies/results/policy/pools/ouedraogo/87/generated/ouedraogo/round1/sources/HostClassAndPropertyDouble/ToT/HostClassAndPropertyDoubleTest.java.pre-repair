package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HostClassAndPropertyDoubleTest {

    /* --------------------------------------------------------------------- *
     *  Constructor & Getter Tests                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void constructorShouldInitializeFields() {
        Class<?> clazz = String.class;
        String prop = "myProperty";

        HostClassAndPropertyDouble dto = new HostClassAndPropertyDouble(clazz, prop);

        assertSame("hostClass getter must return the exact instance passed to ctor", clazz,
                dto.getHostClass());
        assertEquals("propertyName getter must return the exact string passed to ctor", prop,
                dto.getPropertyName());
    }

    @Test
    public void constructorShouldAcceptNullValues() {
        HostClassAndPropertyDouble dto = new HostClassAndPropertyDouble(null, null);
        assertNull("hostClass should be null when constructed with null", dto.getHostClass());
        assertNull("propertyName should be null when constructed with null", dto.getPropertyName());
    }

    /* --------------------------------------------------------------------- *
     *  equals() Contract Tests                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void equalsShouldBeReflexive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertTrue("Object must be equal to itself", a.equals(a));
    }

    @Test
    public void equalsShouldReturnFalseWhenComparedWithNull() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Object must not be equal to null", a.equals(null));
    }

    @Test
    public void equalsShouldReturnFalseWhenDifferentClass() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Integer.class, "prop");
        assertFalse("Object must not be equal to an instance of another class",
                a.equals("some string"));
    }

    @Test
    public void equalsShouldBeSymmetric() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, "p");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "p");

        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));
    }

    @Test
    public void equalsShouldBeTransitive() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Double.class, "x");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "x");
        HostClassAndPropertyDouble c = new HostClassAndPropertyDouble(Double.class, "x");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equalsShouldConsiderBothFields() {
        HostClassAndPropertyDouble base = new HostClassAndPropertyDouble(Long.class, "id");

        HostClassAndPropertyDouble diffClass = new HostClassAndPropertyDouble(Integer.class, "id");
        HostClassAndPropertyDouble diffProp = new HostClassAndPropertyDouble(Long.class, "name");
        HostClassAndPropertyDouble bothDiff = new HostClassAndPropertyDouble(Integer.class, "name");

        assertFalse("Different hostClass must make objects unequal", base.equals(diffClass));
        assertFalse("Different propertyName must make objects unequal", base.equals(diffProp));
        assertFalse("Both fields different must make objects unequal", base.equals(bothDiff));
    }

    @Test
    public void equalsShouldHandleNullFieldsCorrectly() {
        HostClassAndPropertyDouble bothNull = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble nullClass = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble nullProp = new HostClassAndPropertyDouble(String.class, null);

        assertTrue("Both null fields should be equal", bothNull.equals(new HostClassAndPropertyDouble(null, null)));
        assertFalse("null hostClass vs non‑null hostClass must be unequal", bothNull.equals(nullClass));
        assertFalse("null propertyName vs non‑null propertyName must be unequal", bothNull.equals(nullProp));
        assertFalse("nullClass vs nullProp must be unequal", nullClass.equals(nullProp));
    }

    /* --------------------------------------------------------------------- *
     *  hashCode() Consistency Tests                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void hashCodeMustBeConsistentWithEquals() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Boolean.class, "flag");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Boolean.class, "flag");

        assertTrue("Objects that are equal must have same hashCode", a.equals(b));
        assertEquals("Equal objects must produce identical hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeShouldDifferWhenHostClassDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Float.class, "value");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Double.class, "value");

        // Not a strict requirement, but highly likely for different classes.
        assertNotEquals("Different hostClass should lead to different hashCode", a.hashCode(),
                b.hashCode());
    }

    @Test
    public void hashCodeShouldDifferWhenPropertyNameDiffers() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(Character.class, "c1");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(Character.class, "c2");

        assertNotEquals("Different propertyName should lead to different hashCode", a.hashCode(),
                b.hashCode());
    }

    @Test
    public void hashCodeHandlesNullFieldsGracefully() {
        HostClassAndPropertyDouble nullBoth = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble nullClass = new HostClassAndPropertyDouble(null, "prop");
        HostClassAndPropertyDouble nullProp = new HostClassAndPropertyDouble(String.class, null);

        // Consistency: multiple invocations must return same result
        int hc1 = nullBoth.hashCode();
        int hc2 = nullBoth.hashCode();
        assertEquals("hashCode must be deterministic", hc1, hc2);

        // Different objects with different null‑field combinations should (most likely) have different hash codes
        assertNotEquals(nullBoth.hashCode(), nullClass.hashCode());
        assertNotEquals(nullBoth.hashCode(), nullProp.hashCode());
        assertNotEquals(nullClass.hashCode(), nullProp.hashCode());
    }

    /* --------------------------------------------------------------------- *
     *  toString (not overridden) – sanity check that default Object.toString
     *  does not throw – included for completeness.                           *
     * --------------------------------------------------------------------- */

    @Test
    public void toStringShouldNotThrow() {
        HostClassAndPropertyDouble dto = new HostClassAndPropertyDouble(Thread.class, "runnable");
        assertNotNull("toString must return a non‑null string", dto.toString());
    }
}
