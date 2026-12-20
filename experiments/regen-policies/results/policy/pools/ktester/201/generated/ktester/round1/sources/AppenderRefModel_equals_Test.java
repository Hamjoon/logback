package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_equals_Test {

    private AppenderRefModel modelA;

    private AppenderRefModel modelB;

    /* --------------------------------------------------------------------- */
    private static class RefEqualityCase {

        final String refA;

        final String refB;

        final boolean expected;

        final String description;

        RefEqualityCase(String refA, String refB, boolean expected, String description) {
            this.refA = refA;
            this.refB = refB;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Simple subclass of {@link Model}. It does not override {@code equals},
     * therefore the {@code super.equals} call in {@code AppenderRefModel}
     * will return {@code false} when compared with an {@code AppenderRefModel}
     * instance, which is sufficient for the test expectations.
     */
    private static class DummyModel extends Model {
        // No additional state; inherits Model's behaviour.
    }

    /**
     * Subclass of {@code AppenderRefModel} used to verify that runtime class
     * differences cause {@code equals} to return {@code false}.
     */
    private static class SubAppenderRefModel extends AppenderRefModel {
        // No extra behaviour – we only need a distinct runtime class.
    }

    @BeforeEach
    void setupBeforeEach() {
        modelA = new AppenderRefModel();
        modelB = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        modelA = null;
        modelB = null;
    }

    /**
     * Provides combinations of {@code ref} values for the two models.
     * The expected result follows the contract of {@link Objects#equals(Object, Object)}.
     */
    private static Stream<RefEqualityCase> refEqualityProvider() {
        return Stream.of(// both null -> true
        new RefEqualityCase(null, null, true, "both refs null"), // both equal non‑null -> true
        new RefEqualityCase("X", "X", true, "same non‑null ref"), // different non‑null -> false
        new RefEqualityCase("A", "B", false, "different non‑null refs"), // left null, right non‑null -> false
        new RefEqualityCase(null, "Y", false, "left null, right non‑null"), // left non‑null, right null -> false
        new RefEqualityCase("Z", null, false, "left non‑null, right null"));
    }

    @Test
    void equals_isReflexive() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_returnsTrueWhenBothRefsAreNull() {
        // both ref fields are null by default
        assertTrue(modelA.equals(modelB), "Objects with equal (null) ref values should be equal");
    }

    @Test
    void equals_returnsTrueWhenRefsAreEqual() {
        String ref = "myAppender";
        modelA.setRef(ref);
        modelB.setRef(ref);
        assertTrue(modelA.equals(modelB), "Objects with the same ref value should be equal");
    }

    @Test
    void equals_returnsFalseWhenRefsDiffer() {
        modelA.setRef("refA");
        modelB.setRef("refB");
        assertFalse(modelA.equals(modelB), "Objects with different ref values should not be equal");
    }

    /**
     * Comparison with another {@code Model} subclass (not {@code AppenderRefModel}).
     * The expectation is {@code false} because the runtime class differs.
     */
    @Test
    void equals_returnsFalseWhenComparedWithDifferentModelSubclass() {
        // a plain subclass of Model
        DummyModel dummy = new DummyModel();
        assertFalse(modelA.equals(dummy), "Different Model subclasses must not be equal");
    }

    /**
     * One object has a {@code null} ref while the other has a non‑null ref.
     * Expected result: {@code false}.
     */
    @Test
    void equals_returnsFalseWhenOneRefIsNull() {
        modelA.setRef("notNull");
        // modelB.ref stays null
        assertFalse(modelA.equals(modelB), "Objects with one null ref must not be equal");
    }

    /**
     * Equality with a subclass of {@code AppenderRefModel}.
     * Even if the {@code ref} values match, the runtime classes differ,
     * therefore {@code equals} must return {@code false}.
     */
    @Test
    void equals_returnsFalseWhenComparedWithSubclassInstance() {
        SubAppenderRefModel sub = new SubAppenderRefModel();
        sub.setRef("sameRef");
        modelA.setRef("sameRef");
        assertFalse(modelA.equals(sub), "Subclass instances must not be equal to super‑class instances");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("refEqualityProvider")
    void equals_behaviourWithVariousRefValues(RefEqualityCase tc) {
        modelA.setRef(tc.refA);
        modelB.setRef(tc.refB);
        assertEquals(tc.expected, modelA.equals(modelB), "Equality with refs: " + tc.description);
    }
}