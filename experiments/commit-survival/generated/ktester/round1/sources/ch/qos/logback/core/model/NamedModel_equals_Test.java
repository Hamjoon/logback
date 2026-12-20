import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Function;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class NamedModel_equals_Test {

//     private NamedModel modelA;

//     private NamedModel modelB;

    /**
     * Distinct subclass used for the “class‑mismatch” test case.
     */
//     static class NamedModelSub extends NamedModel {
    }

    /**
     * Simple holder for the parameterised test cases.
     */
    private static class EqualsTestCase {

        final String description;

//         final NamedModel left;

        final Object right;

        final boolean expected;

//         EqualsTestCase(String description, NamedModel left, Object right, boolean expected) {
            this.description = description;
            this.left = left;
            this.right = right;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    // No extra behaviour – just a distinct runtime class
    @BeforeEach
    void setupBeforeEach() {
//         modelA = new NamedModel();
//         modelB = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        modelA = null;
        modelB = null;
    }

    /**
     * Provides a stream of test cases covering:
     * <ul>
     *   <li>Super‑equals false even when names match</li>
     *   <li>Class mismatch with a subclass</li>
     *   <li>Name equality / inequality (including case sensitivity)</li>
     *   <li>Null argument handling</li>
     *   <li>Symmetry checks</li>
     * </ul>
     */
//     private static Stream<EqualsTestCase> equalsTestCases() {
//         Function<String, NamedModel> mk = name -> {
//             NamedModel m = new NamedModel();
//             m.setName(name);
//             return m;
//         };
//         NamedModelSub sub = new NamedModelSub();
//         sub.setName("beta");
//         return Stream.of(new EqualsTestCase("Super equals false – distinct instances with same name", mk.apply("alpha"), mk.apply("alpha"), false), new EqualsTestCase("Class mismatch – subclass of NamedModel", mk.apply("beta"), sub, false), new EqualsTestCase("Same name – true", mk.apply("gamma"), mk.apply("gamma"), true), new EqualsTestCase("Different names – false", mk.apply("delta"), mk.apply("epsilon"), false), new EqualsTestCase("Argument is null – false", mk.apply("zeta"), null, false), new EqualsTestCase("Both names null – true", mk.apply(null), mk.apply(null), true), new EqualsTestCase("Left name null, right non‑null – false", mk.apply(null), mk.apply("theta"), false), new EqualsTestCase("Left name non‑null, right null – false", mk.apply("theta"), mk.apply(null), false), new EqualsTestCase("Unrelated type (String) – false", mk.apply("iota"), new String("iota"), false), new EqualsTestCase("Symmetry – true (both sides equal)", mk.apply("kappa"), mk.apply("kappa"), true), new EqualsTestCase("Case‑sensitive name mismatch – false", mk.apply("Lambda"), mk.apply("lambda"), false), new EqualsTestCase("Super equals true, names differ – false", mk.apply("mu"), mk.apply("nu"), false));
//     }

//     @Test
//     void equals_sameReference_returnsTrue() {
//         NamedModel same = modelA;
//         boolean result = modelA.equals(same);
//         assertTrue(result, "equals should return true when comparing the same instance");
//     }

    @Test
    void equals_differentClass_returnsFalse() {
        Object other = new Object();
        boolean result = modelA.equals(other);
        assertFalse(result, "equals should return false when the other object is of a different class");
    }

    @Test
    void equals_otherNamedModelDifferentName_returnsFalse() {
        modelA.setName("alpha");
        modelB.setName("beta");
        boolean result = modelA.equals(modelB);
        assertFalse(result, "equals should return false when names differ");
    }

    @Test
    void equals_otherNamedModelSameName_returnsTrue() {
        modelA.setName("gamma");
        modelB.setName("gamma");
        boolean result = modelA.equals(modelB);
        assertTrue(result, "equals should return true when names are equal and super.equals passes");
    }

    @Test
    void equals_otherNamedModelNullName_returnsTrueIfBothNull() {
        modelA.setName(null);
        modelB.setName(null);
        boolean result = modelA.equals(modelB);
        assertTrue(result, "equals should treat two null names as equal");
    }

    @Test
    void equals_otherNamedModelOneNullName_returnsFalse() {
        modelA.setName(null);
        modelB.setName("delta");
        boolean result = modelA.equals(modelB);
        assertFalse(result, "equals should return false when only one name is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("equalsTestCases")
    void equals_parameterisedTests(EqualsTestCase tc) {
        boolean result = tc.left.equals(tc.right);
        assertEquals(tc.expected, result, () -> String.format("Equals test failed for case: %s", tc.description));
    }

    @Test
    void equals_symmetry_true() {
        modelA.setName("sym");
        modelB.setName("sym");
        assertTrue(modelA.equals(modelB), "a.equals(b) should be true");
        assertTrue(modelB.equals(modelA), "b.equals(a) should be true (symmetry)");
    }
}