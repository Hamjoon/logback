package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link HostClassAndPropertyDouble}.
 *
 * <p>Covered aspects:
 * <ul>
 *   <li>Public API extraction (constructor, getters, {@code equals}, {@code hashCode})</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑case handling (null values, different classes, etc.)</li>
 *   <li>Contract verification for {@code equals} and {@code hashCode}</li>
 * </ul>
 */
public class HostClassAndPropertyDoubleTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper constants used by multiple test methods                         */
    /* ---------------------------------------------------------------------- */
    private static final Class<?> CLASS_A = String.class;
    private static final Class<?> CLASS_B = Integer.class;
    private static final String PROP_X = "propertyX";
    private static final String PROP_Y = "propertyY";

    /* ---------------------------------------------------------------------- */
    /*  1. Constructor & Getter basic behavior                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void constructorShouldStoreValues() {
        HostClassAndPropertyDouble instance =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);

        assertEquals("Host class should be stored correctly",
                     CLASS_A, instance.getHostClass());
        assertEquals("Property name should be stored correctly",
                     PROP_X, instance.getPropertyName());
    }

    @Test
    public void constructorShouldAcceptNullValues() {
        HostClassAndPropertyDouble instance =
                new HostClassAndPropertyDouble(null, null);

        assertNull("Host class may be null", instance.getHostClass());
        assertNull("Property name may be null", instance.getPropertyName());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. equals() contract                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void equalsIsReflexive() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        assertTrue("Object must be equal to itself", a.equals(a));
    }

    @Test
    public void equalsIsSymmetricForEqualObjects() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        HostClassAndPropertyDouble b =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));
    }

    @Test
    public void equalsIsTransitiveForEqualObjects() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        HostClassAndPropertyDouble b =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        HostClassAndPropertyDouble c =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equalsReturnsFalseWhenComparedWithNull() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        assertFalse("Should not be equal to null", a.equals(null));
    }

    @Test
    public void equalsReturnsFalseWhenDifferentClass() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        String other = "I am not a HostClassAndPropertyDouble";
        assertFalse("Should not be equal to an object of another type", a.equals(other));
    }

    @Test
    public void equalsConsidersBothFields() {
        HostClassAndPropertyDouble base =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);

        // Different host class
        HostClassAndPropertyDouble diffHost =
                new HostClassAndPropertyDouble(CLASS_B, PROP_X);
        assertFalse("Different host class must make objects unequal", base.equals(diffHost));

        // Different property name
        HostClassAndPropertyDouble diffProp =
                new HostClassAndPropertyDouble(CLASS_A, PROP_Y);
        assertFalse("Different property name must make objects unequal", base.equals(diffProp));

        // Both different
        HostClassAndPropertyDouble bothDiff =
                new HostClassAndPropertyDouble(CLASS_B, PROP_Y);
        assertFalse("Both fields different must be unequal", base.equals(bothDiff));
    }

    @Test
    public void equalsHandlesNullFieldsCorrectly() {
        HostClassAndPropertyDouble bothNull1 = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble bothNull2 = new HostClassAndPropertyDouble(null, null);
        assertTrue("Two instances with both fields null should be equal", bothNull1.equals(bothNull2));

        HostClassAndPropertyDouble nullHost = new HostClassAndPropertyDouble(null, PROP_X);
        HostClassAndPropertyDouble nullHostDiffProp = new HostClassAndPropertyDouble(null, PROP_Y);
        assertFalse("Same null host but different property must be unequal", nullHost.equals(nullHostDiffProp));

        HostClassAndPropertyDouble nullProp = new HostClassAndPropertyDouble(CLASS_A, null);
        HostClassAndPropertyDouble nullPropDiffHost = new HostClassAndPropertyDouble(CLASS_B, null);
        assertFalse("Same null property but different host must be unequal", nullProp.equals(nullPropDiffHost));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. hashCode() contract                                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void hashCodeIsConsistentAcrossMultipleInvocations() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        int first = a.hashCode();
        int second = a.hashCode();
        assertEquals("hashCode must be consistent across calls", first, second);
    }

    @Test
    public void equalObjectsMustHaveSameHashCode() {
        HostClassAndPropertyDouble a =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        HostClassAndPropertyDouble b =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        assertEquals("Equal objects must return same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeConsidersBothFields() {
        HostClassAndPropertyDouble base =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        HostClassAndPropertyDouble diffHost =
                new HostClassAndPropertyDouble(CLASS_B, PROP_X);
        HostClassAndPropertyDouble diffProp =
                new HostClassAndPropertyDouble(CLASS_A, PROP_Y);
        HostClassAndPropertyDouble bothDiff =
                new HostClassAndPropertyDouble(CLASS_B, PROP_Y);

        // Not asserting specific numeric values; just that differing fields lead to (most likely) different hash codes.
        // Collisions are possible but extremely unlikely for these distinct inputs.
        assertNotEquals("Different host class should change hashCode", base.hashCode(), diffHost.hashCode());
        assertNotEquals("Different property name should change hashCode", base.hashCode(), diffProp.hashCode());
        assertNotEquals("Both fields different should change hashCode", base.hashCode(), bothDiff.hashCode());
    }

    @Test
    public void hashCodeHandlesNullFieldsGracefully() {
        HostClassAndPropertyDouble bothNull = new HostClassAndPropertyDouble(null, null);
        // The implementation uses 0 for null fields, so the hash should be deterministic.
        int expected = 31 * (31 * 1 + 0) + 0; // result = 31*1 + 0 = 31; then 31*31 + 0 = 961
        assertEquals("Hash code for both null fields must match the calculated value", expected, bothNull.hashCode());

        HostClassAndPropertyDouble nullHost = new HostClassAndPropertyDouble(null, PROP_X);
        int expectedNullHost = 31 * (31 * 1 + 0) + PROP_X.hashCode();
        assertEquals("Hash code with null host class", expectedNullHost, nullHost.hashCode());

        HostClassAndPropertyDouble nullProp = new HostClassAndPropertyDouble(CLASS_A, null);
        int expectedNullProp = 31 * (31 * 1 + CLASS_A.hashCode()) + 0;
        assertEquals("Hash code with null property name", expectedNullProp, nullProp.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  4. toString (not overridden) – ensure default Object.toString works   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void toStringDoesNotThrowException() {
        HostClassAndPropertyDouble instance =
                new HostClassAndPropertyDouble(CLASS_A, PROP_X);
        // Just ensure that invoking toString() does not throw and returns a non‑null string.
        assertNotNull("toString should return a non‑null value", instance.toString());
    }

}
