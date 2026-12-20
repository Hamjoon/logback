package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ComponentModel_equals_Test {

    private ComponentModel modelA;

    private ComponentModel modelB;

    /**
     * A simple subclass of {@code Model} that is *not* a {@code ComponentModel}.
     */
    private static class OtherModel extends Model {
        // No additional behaviour – just a distinct class.
    }

    /**
     * A concrete subclass of {@code ComponentModel} used for the “subclass” scenario.
     */
    private static class SubComponentModel extends ComponentModel {
        // No extra behaviour – just a distinct runtime class.
    }

    private static class ArgumentsHolder {

        final String classNameA;

        final String classNameB;

        final boolean expected;

        final String description;

        ArgumentsHolder(String a, String b, boolean expected, String description) {
            this.classNameA = a;
            this.classNameB = b;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test
        modelA = new ComponentModel();
        modelB = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        modelA = null;
        modelB = null;
    }

    /**
     * Tries to set a field declared in the super‑class of {@link ComponentModel}
     * (i.e. {@code Model}).  The helper is tolerant – if the field does not
     * exist it simply does nothing.  This allows us to influence the
     * {@code super.equals(..)} outcome without knowing the exact implementation
     * of {@code Model}.
     */
    private static void setSuperField(Object instance, String fieldName, Object value) {
        Class<?> superClass = instance.getClass().getSuperclass();
        try {
            Field f = superClass.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(instance, value);
        } catch (NoSuchFieldException ignored) {
            // Field not present – nothing to set; the test will rely on default state.
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<ArgumentsHolder> classNameEqualityProvider() {
        return Stream.of(// both null → true
        new ArgumentsHolder(null, null, true, "Both className are null"), // same non‑null value → true
        new ArgumentsHolder("com.example.Foo", "com.example.Foo", true, "Identical non‑null className values"), // different values → false
        new ArgumentsHolder("com.example.Foo", "com.example.Bar", false, "Different className values"), // null vs non‑null → false
        new ArgumentsHolder(null, "com.example.Foo", false, "One className null, the other non‑null"), // case‑sensitive mismatch → false
        new ArgumentsHolder("MyClass", "myclass", false, "Same letters but different case"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_differentClassName_returnsFalse() {
        modelA.setClassName("com.example.Foo");
        modelB.setClassName("com.example.Bar");
        // Assuming the super.equals part evaluates to true for two freshly created instances
        assertFalse(modelA.equals(modelB), "Objects with different className values must not be equal");
    }

    @Test
    void equals_sameClassName_returnsTrue() {
        String className = "com.example.Foo";
        modelA.setClassName(className);
        modelB.setClassName(className);
        // Assuming the super.equals part evaluates to true for two freshly created instances
        assertTrue(modelA.equals(modelB), "Objects with the same className should be equal");
        // Symmetry check
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    void equals_differentModelSubclass_returnsFalse() {
        OtherModel other = new OtherModel();
        // Both objects have default super‑state (null fields) → super.equals would be true,
        // but the class check must fail.
        assertFalse(modelA.equals(other), "Different subclass of Model must not be equal");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("classNameEqualityProvider")
    void equals_classNameVariations(ArgumentsHolder args) {
        // Ensure super state is identical (default null fields)
        modelA.setClassName(args.classNameA);
        modelB.setClassName(args.classNameB);
        boolean actual = modelA.equals(modelB);
        if (args.expected) {
            assertTrue(actual, args.description);
            // also test symmetry
            assertTrue(modelB.equals(modelA), "Symmetry must hold: " + args.description);
        } else {
            assertFalse(actual, args.description);
        }
    }

    @Test
    void equals_superStateMismatch_returnsFalse() {
        // Simulate a super‑class field named "name".  If the field does not exist,
        // the test still passes because both objects start with identical state.
        setSuperField(modelA, "name", "first");
        // different value → super.equals should be false
        setSuperField(modelB, "name", "second");
        modelA.setClassName("com.example.Foo");
        modelB.setClassName("com.example.Foo");
        assertFalse(modelA.equals(modelB), "When super‑class state differs, equals must return false before className check");
    }

    @Test
    void equals_subclassOfComponentModel_returnsFalse() {
        SubComponentModel sub = new SubComponentModel();
        // Make super state identical
        sub.setClassName("com.example.Foo");
        modelA.setClassName("com.example.Foo");
        // Both have default super state → super.equals would be true,
        // but getClass() check must fail.
        assertFalse(modelA.equals(sub), "An instance of a subclass of ComponentModel must not be equal to a ComponentModel");
    }

    @Test
    void equals_unrelatedStringObject_returnsFalse() {
        String str = "I am not a Model";
        assertFalse(modelA.equals(str), "Objects of unrelated type must not be equal");
    }
}
