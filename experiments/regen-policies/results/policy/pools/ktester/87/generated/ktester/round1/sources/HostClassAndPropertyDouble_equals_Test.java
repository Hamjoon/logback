package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class HostClassAndPropertyDouble_equals_Test {

    private HostClassAndPropertyDouble reference;

    @BeforeEach
    void setupBeforeEach() {
        // a typical instance used in several test cases
        reference = new HostClassAndPropertyDouble(String.class, "property");
    }

    /**
     * Provides a stream of arguments representing each test case from the JSON
     * description.  The first element is a readable name (used as the test
     * display name), followed by the reference object, the object to compare
     * against, and the expected boolean result.
     */
    private static Stream<Arguments> equalsProvider() {
        return Stream.of(// Reference Equality – already covered above but kept for completeness
        Arguments.of("Reference Equality – same instance", new HostClassAndPropertyDouble(String.class, "prop"), // self‑reference will be passed later inside the test method
        // placeholder, will be replaced with the same instance
        null, true), // Null Comparison
        Arguments.of("Null Comparison", new HostClassAndPropertyDouble(String.class, "prop"), null, false), // Class Mismatch
        Arguments.of("Class Mismatch", new HostClassAndPropertyDouble(String.class, "prop"), "some string", false), // HostClass Null vs Non‑Null (target null, argument non‑null)
        Arguments.of("HostClass Null vs Non‑Null", new HostClassAndPropertyDouble(null, "prop"), new HostClassAndPropertyDouble(String.class, "prop"), false), // HostClass Not Equal (both non‑null, different classes)
        Arguments.of("HostClass Not Equal", new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(Integer.class, "prop"), false), // PropertyName Null vs Non‑Null (target null, argument non‑null)
        Arguments.of("PropertyName Null vs Non‑Null", new HostClassAndPropertyDouble(String.class, null), new HostClassAndPropertyDouble(String.class, "prop"), false), // PropertyName Not Equal (both non‑null, different strings)
        Arguments.of("PropertyName Not Equal", new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(String.class, "different"), false), // Both Fields Null
        Arguments.of("Both Fields Null", new HostClassAndPropertyDouble(null, null), new HostClassAndPropertyDouble(null, null), true), // All Fields Equal (both non‑null and equal)
        Arguments.of("All Fields Equal", new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(String.class, "prop"), true), // HostClass Non‑Null vs Null (target non‑null, argument null)
        Arguments.of("HostClass Non‑Null vs Null", new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(null, "prop"), false), // PropertyName Non‑Null vs Null (target non‑null, argument null)
        Arguments.of("PropertyName Non‑Null vs Null", new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(String.class, null), false), // Both HostClass Equal, PropertyName Null on Both
        Arguments.of("Both HostClass Equal, PropertyName Null on Both", new HostClassAndPropertyDouble(String.class, null), new HostClassAndPropertyDouble(String.class, null), true), // Both HostClass Null, PropertyName Equal
        Arguments.of("Both HostClass Null, PropertyName Equal", new HostClassAndPropertyDouble(null, "prop"), new HostClassAndPropertyDouble(null, "prop"), true), // Both HostClass Null, PropertyName Different
        Arguments.of("Both HostClass Null, PropertyName Different", new HostClassAndPropertyDouble(null, "prop"), new HostClassAndPropertyDouble(null, "different"), false), // PropertyName Same Content Different Instances
        Arguments.of("PropertyName Same Content Different Instances", new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(String.class, new String("prop")), true));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(reference.equals(reference), "An object must be equal to itself");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(reference.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(reference.equals("some string"), "Objects of different classes must not be equal");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        HostClassAndPropertyDouble other = new HostClassAndPropertyDouble(String.class, "property");
        assertTrue(reference.equals(other), "Objects with identical hostClass and propertyName must be equal");
        // also verify symmetry
        assertTrue(other.equals(reference), "Equality must be symmetric");
    }

    @Test
    void equals_bothHostClassNullAndPropertyNameNull_returnsTrue() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(null, null);
        assertTrue(a.equals(b), "Both fields null should be considered equal");
    }

    @Test
    void equals_hostClassDiff_returnsFalse() {
        HostClassAndPropertyDouble other = new HostClassAndPropertyDouble(Integer.class, "property");
        assertFalse(reference.equals(other), "Different hostClass must make objects unequal");
    }

    @Test
    void equals_propertyNameDiff_returnsFalse() {
        HostClassAndPropertyDouble other = new HostClassAndPropertyDouble(String.class, "different");
        assertFalse(reference.equals(other), "Different propertyName must make objects unequal");
    }

    @Test
    void equals_oneHostClassNull_otherNotNull_returnsFalse() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(null, "property");
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "property");
        assertFalse(a.equals(b), "If one hostClass is null and the other is not, objects must be unequal");
    }

    @Test
    void equals_onePropertyNameNull_otherNotNull_returnsFalse() {
        HostClassAndPropertyDouble a = new HostClassAndPropertyDouble(String.class, null);
        HostClassAndPropertyDouble b = new HostClassAndPropertyDouble(String.class, "property");
        assertFalse(a.equals(b), "If one propertyName is null and the other is not, objects must be unequal");
    }

    /**
     * Parameterised test that executes every scenario from {@link #equalsProvider()}.
     *
     * <p>When the {@code other} argument is {@code null} or a plain {@link String},
     * the test invokes {@code reference.equals(other)} directly.  For the special
     * "Reference Equality – same instance" case we reuse the same object for both
     * parameters.</p>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("equalsProvider")
    void equals_parameterisedTests(String description, HostClassAndPropertyDouble referenceObj, Object otherObj, boolean expected) {
        // Handle the special placeholder used for the "same instance" case
        if (otherObj == null && description.contains("Reference Equality")) {
            // otherObj should be the same instance as referenceObj
            otherObj = referenceObj;
        }
        // Perform the equality check
        boolean actual = referenceObj.equals(otherObj);
        // Assert the expected outcome
        assertEquals(expected, actual, () -> String.format("Failed case '%s': expected %s but got %s", description, expected, actual));
    }
}
