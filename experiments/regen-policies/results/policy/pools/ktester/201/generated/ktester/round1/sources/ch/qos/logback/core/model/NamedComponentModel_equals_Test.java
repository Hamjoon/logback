import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Function;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class NamedComponentModel_equals_Test {

//     private NamedComponentModel modelA;

//     private NamedComponentModel modelB;

    /**
     * No extra behaviour; just a different runtime class
     */
//     static class SubNamedComponentModel extends NamedComponentModel {
    }

    @BeforeEach
    void setupBeforeEach() {
//         modelA = new NamedComponentModel();
//         modelB = new NamedComponentModel();
        modelA.setName("component");
        modelB.setName("component");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        modelA = null;
        modelB = null;
    }

//     private static Stream<Arguments> branchCoverageCases() {
//         // Helper to create a NamedComponentModel with a given name (may be null)
//         Function<String, NamedComponentModel> creator = name -> {
//             NamedComponentModel m = new NamedComponentModel();
//             if (name != null) {
//                 m.setName(name);
//             }
//             return m;
//         };
//         // Instances used in several cases
//         NamedComponentModel sameInstance = creator.apply("component");
//         NamedComponentModel otherSameName = creator.apply("component");
//         NamedComponentModel otherDifferentName = creator.apply("other");
//         NamedComponentModel bothNullNamesA = creator.apply(null);
//         NamedComponentModel bothNullNamesB = creator.apply(null);
//         NamedComponentModel nullNameA = creator.apply(null);
//         NamedComponentModel nonNullNameB = creator.apply("something");
//         // Subclass instance – used to trigger the getClass() mismatch branch
//         SubNamedComponentModel subClassInstance = new SubNamedComponentModel();
//         subClassInstance.setName("component");
//         return Stream.of(Arguments.of("Identity check – same reference", sameInstance, sameInstance, true), Arguments.of("Super class equality fails – plain Object", sameInstance, new Object(), false), Arguments.of("Class mismatch – subclass instance", sameInstance, subClassInstance, false), Arguments.of("Both have same name", sameInstance, otherSameName, true), Arguments.of("Names differ", sameInstance, otherDifferentName, false), Arguments.of("Both names null", bothNullNamesA, bothNullNamesB, true), Arguments.of("One name null, other non‑null", nullNameA, nonNullNameB, false));
//     }

    @Test
    @DisplayName("equals should return true when comparing the same instance")
    void equalsSameInstance() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    @DisplayName("equals should return false when comparing with null")
    void equalsNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    @DisplayName("equals should return false when comparing with an object of a different class")
    void equalsDifferentClass() {
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    @DisplayName("equals should return true for two instances with the same name")
    void equalsSameName() {
        // modelA and modelB already have the same name set in @BeforeEach
        assertTrue(modelA.equals(modelB), "Objects with the same name should be equal");
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    @DisplayName("equals should return false when names differ")
    void equalsDifferentName() {
        modelB.setName("different");
        assertFalse(modelA.equals(modelB), "Objects with different names must not be equal");
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("branchCoverageCases")
//     @DisplayName("Branch‑coverage cases for NamedComponentModel.equals(Object)")
//     void branchCoverage(String description, NamedComponentModel left, Object right, boolean expected) {
//         assertEquals(expected, left.equals(right), () -> String.format("Case \"%s\" failed: expected %s but got %s", description, expected, !expected));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalEdgeCases")
//     @DisplayName("Additional edge‑case tests for NamedComponentModel.equals(Object)")
//     void additionalEdgeCases(String description, NamedComponentModel left, Object right, boolean expected) {
//         assertEquals(expected, left.equals(right), () -> String.format("Case \"%s\" failed: expected %s but got %s", description, expected, !expected));
//     }
}