package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AppenderRefModel_equals_Test {

    private AppenderRefModel modelA;

    private AppenderRefModel modelB;

    class DummyModel extends Model {
        // No additional state; inherits Model's equals implementation.
    }

    @BeforeEach
    void setupBeforeEach() {
        modelA = new AppenderRefModel();
        modelB = new AppenderRefModel();
    }

    @Test
    void equalsShouldBeReflexive() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnFalseForNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsShouldReturnFalseForDifferentClass() {
        assertFalse(modelA.equals("some string"), "An object must not be equal to an instance of a different class");
    }

    @Test
    void equalsShouldReturnTrueWhenRefsAreEqual() {
        String commonRef = "myAppender";
        modelA.setRef(commonRef);
        modelB.setRef(commonRef);
        assertTrue(modelA.equals(modelB), "Objects with the same 'ref' value should be equal");
        // Symmetry check
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    void equalsShouldReturnFalseWhenRefsDiffer() {
        modelA.setRef("refA");
        modelB.setRef("refB");
        assertFalse(modelA.equals(modelB), "Objects with different 'ref' values must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenSuperEqualsIsFalse() {
        // Create a minimal concrete subclass of Model that is NOT an AppenderRefModel.
        class DummyModel extends Model {
            // No additional state; inherits Model's equals implementation.
        }
        Model dummy = new DummyModel();
        // The first check in AppenderRefModel.equals is `super.equals(obj)`.
        // Because dummy is not an AppenderRefModel, the super implementation (Model.equals)
        // should return false, causing the whole method to return false.
        assertFalse(modelA.equals(dummy), "Equality should be false when the super class comparison fails");
    }

    /**
     * The implementation accesses {@code obj.getClass()} after delegating to
     * {@code super.equals(obj)}. When {@code obj} is {@code null} this results in
     * a {@link NullPointerException}.
     */
    @Test
    void equalsShouldThrowNPEWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> modelA.equals(null), "Passing null should trigger NullPointerException");
    }

    /**
     * Parameterized test that checks both equal and unequal {@code ref} scenarios.
     *
     * @param refA      value for {@code modelA}
     * @param refB      value for {@code modelB}
     * @param expected  expected result of {@code modelA.equals(modelB)}
     */
    @ParameterizedTest(name = "refA=''{0}'', refB=''{1}'' → expected={2}")
    @CsvSource({ // equal refs
    "'same', 'same', true", // different refs
    "'first', 'second', false", // one null, one non‑null (should be false)
    "'null', 'nonNull', false", "'nonNull', 'null', false", // both null (should be true because Objects.equals(null,null) is true)
    "'null', 'null', true" })
    void equalsParameterizedByRefValues(String refA, String refB, boolean expected) {
        // Convert the literal "null" used in CSV to an actual null reference.
        String a = "null".equals(refA) ? null : refA;
        String b = "null".equals(refB) ? null : refB;
        modelA.setRef(a);
        modelB.setRef(b);
        assertEquals(expected, modelA.equals(modelB), () -> String.format("Expected equals to be %s for refA=%s, refB=%s", expected, a, b));
    }
}
