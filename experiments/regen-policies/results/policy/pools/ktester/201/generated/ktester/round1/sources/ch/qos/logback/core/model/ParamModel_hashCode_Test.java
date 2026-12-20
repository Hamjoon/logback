package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ParamModel_hashCode_Test {

    private ParamModel modelA;

    private ParamModel modelB;

    /**
     * Simple holder for the parameters of a single test case.
     */
    private static class TestCase {

        final String nameA;

        final String valueA;

        final String nameB;

        final String valueB;

//         final ExpectedOutcome expected;

        final String description;

//         TestCase(String nameA, String valueA, String nameB, String valueB, ExpectedOutcome expected, String description) {
            this.nameA = nameA;
            this.valueA = valueA;
            this.nameB = nameB;
            this.valueB = valueB;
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
        modelA = new ParamModel();
        modelB = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        modelA = null;
        modelB = null;
    }

    /**
     * Sets the inherited {@code name} field of a {@link ParamModel} instance.
     *
     * @param model the model whose name should be set
     * @param name  the name to assign (may be {@code null})
     */
    private static void setInheritedName(ParamModel model, String name) {
        try {
            // NamedModel declares a field called "name"
            Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set inherited name field via reflection", e);
        }
    }

    /**
     * Provides arguments for the {@code hashCodeParameterizedTests} method.
     *
     * Each {@code TestCase} encapsulates the initial state of {@code modelA}
     * and {@code modelB}, the mutation (if any), and the expected relationship
     * between the two hash codes.
     */
//     private static Stream<TestCase> hashCodeTestCases() {
//         return Stream.of(// 1. Both name and value are null
//         new TestCase(null, null, null, null, ExpectedOutcome.SAME_HASH, "Both name and value are null – hashCode must not throw NPE and must be deterministic"), // 2. Identical name and value
//         new TestCase("param1", "valueA", "param1", "valueA", ExpectedOutcome.SAME_HASH, "Identical name and value should yield identical hash codes"), // 3. Same name, different value
//         new TestCase("param1", "valueA", "param1", "valueB", ExpectedOutcome.DIFFERENT_HASH, "Changing only the value must affect the hash code"), // 4. Different name, same value
//         new TestCase("param1", "valueA", "param2", "valueA", ExpectedOutcome.DIFFERENT_HASH, "Changing the inherited name must affect the hash code"), // 5. Mutating value after initial hash computation
//         new TestCase("param1", "initial", "param1", "updated", ExpectedOutcome.DIFFERENT_HASH, "hashCode after setValue(\"updated\") must differ from hash before the change"), // 6. Repeated calls on same object (stability)
//         new TestCase("param1", "valueA", "param1", "valueA", ExpectedOutcome.STABLE, "Multiple consecutive calls to hashCode() must return the same int"));
//     }

    @Test
    @DisplayName("hashCode should be consistent with equals for identical state")
    void hashCodeEqualsWhenObjectsAreEqual() {
        // given
        String commonValue = "testValue";
        modelA.setValue(commonValue);
        modelB.setValue(commonValue);
        // when
        boolean areEqual = modelA.equals(modelB);
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // then
        assertTrue(areEqual, "Objects with the same value should be equal");
        assertEquals(hashA, hashB, "Equal objects must have the same hashCode");
    }

    @Test
    @DisplayName("hashCode should differ when the value differs")
    void hashCodeDiffersWhenValueDiffers() {
        // given
        modelA.setValue("valueOne");
        modelB.setValue("valueTwo");
        // when
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // then
        assertNotEquals(hashA, hashB, "Objects with different values should have different hashCodes");
    }

    @Test
    @DisplayName("hashCode should be stable across multiple invocations")
    void hashCodeIsStable() {
        // given
        modelA.setValue("stableValue");
        // when
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        // then
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(second, third, "hashCode should be consistent across calls");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("hashCodeTestCases")
    @DisplayName("Comprehensive hashCode behaviour driven by JSON test cases")
    void hashCodeParameterizedTests(TestCase tc) {
        // -----------------------------------------------------------------
        // Setup modelA according to the first part of the test case
        // -----------------------------------------------------------------
        setInheritedName(modelA, tc.nameA);
        modelA.setValue(tc.valueA);
        // -----------------------------------------------------------------
        // Setup modelB according to the second part of the test case
        // -----------------------------------------------------------------
        setInheritedName(modelB, tc.nameB);
        modelB.setValue(tc.valueB);
        // -----------------------------------------------------------------
        // Execute hashCode() on both models
        // -----------------------------------------------------------------
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // -----------------------------------------------------------------
        // Verify expectations
        // -----------------------------------------------------------------
        switch(tc.expected) {
            case SAME_HASH:
                assertEquals(hashA, hashB, "Expected identical hash codes for: " + tc.description);
                break;
            case DIFFERENT_HASH:
                assertNotEquals(hashA, hashB, "Expected different hash codes for: " + tc.description);
                break;
            case STABLE:
                // For stability we only need one object; hashB is a duplicate of A.
                int second = modelA.hashCode();
                int third = modelA.hashCode();
                assertEquals(hashA, second, "First and second hashCode calls should be equal – " + tc.description);
                assertEquals(second, third, "Second and third hashCode calls should be equal – " + tc.description);
                break;
            default:
                fail("Unhandled expected outcome: " + tc.expected);
        }
    }
}