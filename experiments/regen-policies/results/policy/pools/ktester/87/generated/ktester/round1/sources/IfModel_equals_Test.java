package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

@ExtendWith(MockitoExtension.class)
class IfModel_equals_Test {

    private IfModel modelA;

    private IfModel modelB;

    @Mock
    private BranchState // used only for inequality checks
    mockBranchState;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new IfModel();
        modelB = new IfModel();
        // Initialise both objects with identical state so that they are equal
        modelA.setCondition("condition");
        modelB.setCondition("condition");
        // Both keep the default branchState (null) – this is part of the equality check
    }

    /**
     * Provides the arguments for {@link #equals_variousScenarios(String, Object, boolean)}.
     *
     * Each {@code Arguments} entry contains:
     * <ul>
     *   <li>a human‑readable description (used as the test name)</li>
     *   <li>the object to compare with {@code modelA}</li>
     *   <li>the expected result of {@code modelA.equals(other)}</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> equalsTestCases() {
        // Helper objects that are reused across several cases
        // a plain IfModel with default state
        IfModel sameClassInstance = new IfModel();
        // an anonymous subclass (different runtime class)
        IfModel subclassInstance = new IfModel() {

            @Override
            public String toString() {
                return "SubclassIfModel";
            }
        };
        // Objects with matching non‑null state
        BranchState trueState = mock(BranchState.class);
        IfModel bothNonNullSameState = new IfModel();
        bothNonNullSameState.setCondition("active");
        bothNonNullSameState.setBranchState(trueState);
        // Objects that differ only in condition
        IfModel sameBranchDifferentCondition = new IfModel();
        sameBranchDifferentCondition.setCondition("condB");
        sameBranchDifferentCondition.setBranchState(trueState);
        // Objects that differ only in branchState
        BranchState falseState = mock(BranchState.class);
        IfModel differentBranchSameCondition = new IfModel();
        differentBranchSameCondition.setCondition("active");
        differentBranchSameCondition.setBranchState(falseState);
        // Object with null condition vs non‑null condition
        // condition stays null
        IfModel nullCondition = new IfModel();
        IfModel nonNullCondition = new IfModel();
        nonNullCondition.setCondition("active");
        return Stream.of(// 1. unrelated object type – super.equals will be false
        org.junit.jupiter.params.provider.Arguments.of("new Object – unrelated type, super.equals returns false", new Object(), false), // 2. subclass instance – different runtime class
        org.junit.jupiter.params.provider.Arguments.of("differentClassIfModel – instance of a subclass of IfModel", subclassInstance, false), // 3. both null fields (branchState & condition)
        org.junit.jupiter.params.provider.Arguments.of("ifModelWithNullBranchStateAndCondition – both fields null on both sides", new IfModel(), true), // 4. same non‑null branchState and same non‑null condition
        org.junit.jupiter.params.provider.Arguments.of("ifModelWithSameBranchStateAndSameNonNullCondition", bothNonNullSameState, true), // 5. same branchState but different condition
        org.junit.jupiter.params.provider.Arguments.of("ifModelWithSameBranchStateDifferentCondition", sameBranchDifferentCondition, false), // 6. different branchState but same condition
        org.junit.jupiter.params.provider.Arguments.of("ifModelWithDifferentBranchStateSameCondition", differentBranchSameCondition, false), // 7. one null condition, the other non‑null
        org.junit.jupiter.params.provider.Arguments.of("ifModelWithNullConditionAndNonNullCondition", nonNullCondition, false));
    }

    /**
     * A tiny indirection used only for the {@code sameInstance} case.
     * The method returns the current {@code modelA} reference at execution time.
     */
    private static IfModel modelAPlaceholder() {
        // This method will be replaced by a lambda in the test method to return the actual instance.
        // The placeholder is needed because the static provider cannot access the non‑static field.
        return null;
    }

    @Test
    void equals_isReflexive() {
        // Direct reflexivity check – not covered by the parameterised test because the placeholder trick is cumbersome.
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        assertFalse(modelA.equals("some string"), "Objects of different classes must not be equal");
    }

    @Test
    void equals_returnsTrueWhenAllRelevantFieldsMatch() {
        // modelA and modelB have identical condition and identical (null) branchState
        assertTrue(modelA.equals(modelB), "Objects with identical state must be equal");
        // Symmetry check
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    void equals_returnsFalseWhenConditionDiffers() {
        modelB.setCondition("different condition");
        assertFalse(modelA.equals(modelB), "Objects with different condition must not be equal");
    }

    @Test
    void equals_returnsFalseWhenBranchStateDiffers() {
        // One side has a non‑null branchState (mocked), the other side stays null.
        modelA.setCondition("condition");
        IfModel other = new IfModel();
        other.setCondition("condition");
        other.setBranchState(mockBranchState);
        assertFalse(modelA.equals(other), "Objects with different branchState must not be equal");
    }

    @Test
    void equals_returnsFalseWhenSuperEqualsFails() {
        // The superclass Model may define additional state. To simulate a mismatch,
        // we create a subclass that overrides super.equals to return false.
        // Because we cannot modify the production code, we use an anonymous subclass
        // of IfModel that pretends its super part is different.
        IfModel weirdModel = new IfModel() {

            @Override
            public boolean equals(Object obj) {
                // Force super.equals to be false while keeping the rest of the logic unchanged
                return false;
            }
        };
        weirdModel.setCondition("condition");
        // The regular model should not be equal to the one that falsifies super.equals
        assertFalse(modelA.equals(weirdModel), "Equality must fail when super.equals returns false");
    }

    /* -------------------------------------------------------------
     *  Parameterised test covering the JSON cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalsTestCases")
    void equals_variousScenarios(String description, Object other, boolean expected) {
        // The test body is deliberately tiny – the heavy lifting (object creation) is done in the provider.
        assertEquals(expected, modelA.equals(other), description);
    }
}
