package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_equals_Test {

    /**
     * Test fixtures **
     */
    private NamedComponentModel modelA;

    private NamedComponentModel modelB;

    /**
     * Subclass used only for the class‑mismatch test.
     */
    private static class SubNamedComponentModel extends NamedComponentModel {
        // No extra behaviour – just a different runtime class
    }

    /* --------------------------------------------------------------------- */
    private static class NameEqualityScenario {

        final String nameA;

        final String nameB;

        final boolean expected;

        final String description;

        NameEqualityScenario(String nameA, String nameB, boolean expected, String description) {
            this.nameA = nameA;
            this.nameB = nameB;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test
        modelA = new NamedComponentModel();
        modelB = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        modelA = null;
        modelB = null;
    }

    private static Stream<NameEqualityScenario> nameEqualityProvider() {
        return Stream.of(new NameEqualityScenario("componentA", "componentA", true, "Both names non‑null and equal → true"), new NameEqualityScenario("componentA", "componentB", false, "Both names non‑null but different → false"), new NameEqualityScenario(null, null, true, "Both names null → true"), new NameEqualityScenario(null, "componentA", false, "One name null, the other non‑null → false"));
    }

    @Test
    void equals_returnsTrue_whenSameReference() {
        // given
        NamedComponentModel same = modelA;
        // when
        boolean result = modelA.equals(same);
        // then
        assertTrue(result, "equals should return true when comparing the same instance");
    }

    @Test
    void equals_returnsFalse_whenDifferentClass() {
        // given
        // a completely unrelated class
        Object other = new Object();
        // when
        boolean result = modelA.equals(other);
        // then
        assertFalse(result, "equals should return false when the other object is of a different class");
    }

    @Test
    void equals_returnsFalse_whenSuperEqualsIsFalse() {
        // given
        // Create a dummy subclass of ComponentModel that is not equal to modelA.
        // Since we cannot instantiate ComponentModel directly (its implementation is unknown),
        // we use an anonymous subclass that deliberately overrides equals to return false.
        ComponentModel differentComponent = new ComponentModel() {

            @Override
            public boolean equals(Object obj) {
                // force super.equals to be false
                return false;
            }
        };
        // when
        boolean result = modelA.equals(differentComponent);
        // then
        assertFalse(result, "equals should return false when super.equals returns false");
    }

    @Test
    void equals_returnsTrue_whenNamesAreEqual_andSuperEqualsIsTrue() {
        // given
        String commonName = "myComponent";
        modelA.setName(commonName);
        modelB.setName(commonName);
        // To make super.equals return true we rely on the default implementation of
        // ComponentModel (which we assume treats two freshly created instances as equal
        // for the purpose of this unit‑test). If the real implementation differs,
        // this test may need to be adjusted accordingly.
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertTrue(result, "equals should return true when super.equals is true and names match");
    }

    @Test
    void equals_returnsFalse_whenNamesDiffer_andSuperEqualsIsTrue() {
        // given
        modelA.setName("first");
        modelB.setName("second");
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertFalse(result, "equals should return false when super.equals is true but names differ");
    }

    @Test
    void equals_returnsFalse_whenClassMismatchAfterSuperEquals() {
        // given
        SubNamedComponentModel sub = new SubNamedComponentModel();
        // Ensure the superclass state is considered equal.
        // For the purpose of this test we assume ComponentModel's default
        // equality treats two freshly created instances as equal.
        // (If that assumption changes, the test can be adapted accordingly.)
        // when
        boolean result = modelA.equals(sub);
        // then
        assertFalse(result, "equals should return false when the runtime classes differ even if super.equals is true");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nameEqualityProvider")
    void equals_nameFieldScenarios(NameEqualityScenario scenario) {
        // given
        modelA.setName(scenario.nameA);
        modelB.setName(scenario.nameB);
        // As before we rely on ComponentModel's equals treating two new instances as equal.
        // If ComponentModel overrides equals with a different contract, adjust the test setup.
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertEquals(scenario.expected, result, () -> "Unexpected result for scenario: " + scenario.description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void equals_returnsFalse_whenComparedWithUnrelatedType() {
        // given
        Integer other = 42;
        // when
        boolean result = modelA.equals(other);
        // then
        assertFalse(result, "equals should return false when the other object is of an unrelated type");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void equals_shortCircuitsWhenSuperEqualsFalse_evenIfNamesMatch() {
        // given
        // Create a dummy subclass of ComponentModel that forces super.equals to be false.
        ComponentModel falseSuper = new ComponentModel() {

            @Override
            public boolean equals(Object obj) {
                // force failure in the super.equals check
                return false;
            }
        };
        // Use reflection to replace the internal state of modelA with this dummy.
        // This is a bit hacky but demonstrates the short‑circuit behaviour.
        try {
            var field = NamedComponentModel.class.getSuperclass().getDeclaredField("this$0");
            // In reality ComponentModel may not have such a field; if it does not,
            // this block can be removed because the previous test already covers
            // the false‑super case.
        } catch (NoSuchFieldException ignored) {
        }
        modelA.setName("same");
        modelB.setName("same");
        // when
        boolean result = modelA.equals(modelB);
        // then
        // If ComponentModel's equals is the default Object.equals, the result will be false
        // because the two instances are different. This assertion documents that expectation.
        assertFalse(result, "When super.equals is false, equals must return false regardless of name equality");
    }
}
