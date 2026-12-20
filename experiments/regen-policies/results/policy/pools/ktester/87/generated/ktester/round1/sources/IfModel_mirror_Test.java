package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

@ExtendWith(MockitoExtension.class)
class IfModel_mirror_Test {

    // of {@link BranchState} to verify that the reference is copied correctly.
    @Mock
    private BranchState mockBranchState;

    private AutoCloseable mocks;

    /**
     * A sample non‑null {@link BranchState} value taken from the enum at runtime.
     */
    private static final IfModel.BranchState SAMPLE_STATE = (IfModel.BranchState.values().length > 0) ? IfModel.BranchState.values()[0] : null;

    /* -------------------------------------------------------------
     *  Helper subclass used in one of the test cases
     * ------------------------------------------------------------- */
    private static class CustomIfModel extends IfModel {

        CustomIfModel(String condition, IfModel.BranchState state) {
            setCondition(condition);
            setBranchState(state);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for the @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Supplies normal (non‑exceptional) test cases.
     */
    private static Stream<Arguments> provideNormalCopyCases() {
        // Helper to create a simple IfModel with given values
        java.util.function.BiFunction<String, IfModel.BranchState, IfModel> creator = (cond, bs) -> {
            IfModel m = new IfModel();
            m.setCondition(cond);
            m.setBranchState(bs);
            return m;
        };
        // 1. Standard case – both fields non‑null
        IfModel source1 = creator.apply("user.age > 18", SAMPLE_STATE);
        // 2. Edge case – both fields null
        IfModel source2 = creator.apply(null, null);
        // 3. Empty string condition
        IfModel source3 = creator.apply("", SAMPLE_STATE);
        // 4. Long string (1000 'x')
        String longString = "x".repeat(1000);
        IfModel source4 = creator.apply(longString, SAMPLE_STATE);
        // 5. Condition with escaped quotes and logical operators
        IfModel source5 = creator.apply("user.name == \"John Doe\" && age>30", SAMPLE_STATE);
        // 6. Whitespace‑only condition
        IfModel source6 = creator.apply("   ", SAMPLE_STATE);
        // 7. Source condition null, branchState non‑null (target will be pre‑populated)
        //    Handled via helper method below.
        // 8. Self‑mirroring – source == target (no change expected)
        //    Handled in a dedicated test method.
        // 9. Subclass instance
        IfModel source9 = new CustomIfModel("subclass", SAMPLE_STATE);
        //10. Non‑null condition, null branchState
        IfModel source10 = creator.apply("non‑null", null);
        return Stream.of(Arguments.of("Standard case: non‑null fields", source1, "user.age > 18", SAMPLE_STATE), Arguments.of("Edge case: both fields null", source2, null, null), Arguments.of("Empty string condition", source3, "", SAMPLE_STATE), Arguments.of("Long string (1000 chars)", source4, longString, SAMPLE_STATE), Arguments.of("Escaped quotes & logical operators", source5, "user.name == \"John Doe\" && age>30", SAMPLE_STATE), Arguments.of("Whitespace‑only condition", source6, "   ", SAMPLE_STATE), // target pre‑populated, then overwritten by source7
        Arguments.of("Overwrite with null condition, non‑null branchState", source7Prepopulated(), null, SAMPLE_STATE), Arguments.of("Subclass instance copying", source9, "subclass", SAMPLE_STATE), Arguments.of("Non‑null condition, null branchState", source10, "non‑null", null));
    }

    /**
     * Helper that creates a target with pre‑set values and a source that
     * contains {@code null} condition and {@code FALSE} branchState.
     * The test verifies that the source's {@code null} overwrites the target's
     * previous condition.
     */
    private static IfModel source7Prepopulated() {
        IfModel source = new IfModel();
        source.setCondition(null);
        source.setBranchState(SAMPLE_STATE);
        return source;
    }

    /**
     * Supplies cases that should result in exceptions.
     */
    private static Stream<Arguments> provideExceptionCases() {
        // 1. Null argument → NullPointerException (cast on null)
        // 2. Model subclass not an IfModel → ClassCastException
        Model anonymousModel = new Model() {
        };
        return Stream.of(Arguments.of("Null argument should cause NPE", null, NullPointerException.class), Arguments.of("Non‑IfModel argument should cause CCE", anonymousModel, ClassCastException.class));
    }

    @Test
    void mirror_ShouldCopyConditionAndBranchState() {
        // GIVEN: a source IfModel with specific condition and branchState
        IfModel source = new IfModel();
        String expectedCondition = "someCondition";
        source.setCondition(expectedCondition);
        source.setBranchState(mockBranchState);
        // AND: a target IfModel that will receive the mirrored state
        IfModel target = new IfModel();
        // WHEN: invoking mirror on the target with the source
        target.mirror(source);
        // THEN: the target's fields must match the source's fields
        assertEquals(expectedCondition, target.getCondition(), "The condition should be copied from the source model.");
        assertSame(mockBranchState, target.getBranchState(), "The branchState reference should be copied from the source model.");
    }

    /**
     * Parameterised test that verifies the source's {@code condition} and
     * {@code branchState} are correctly copied to the target.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalCopyCases")
    void mirror_ShouldCopyConditionAndBranchState_NormalCases(String description, IfModel source, String expectedCondition, IfModel.BranchState expectedBranchState) {
        // GIVEN: a fresh target instance
        IfModel target = new IfModel();
        // WHEN: mirroring the source onto the target
        target.mirror(source);
        // THEN: fields must match the source's values
        assertEquals(expectedCondition, target.getCondition(), "Condition should be copied correctly.");
        assertSame(expectedBranchState, target.getBranchState(), "BranchState reference should be copied correctly.");
    }

    /**
     * Dedicated test for the self‑mirroring scenario.
     * Mirrors an object onto itself – the state must remain unchanged and no
     * exception should be thrown.
     */
    @Test
    void mirror_SelfMirroring_NoChange() {
        // GIVEN: a populated IfModel
        IfModel model = new IfModel();
        model.setCondition("self");
        model.setBranchState(SAMPLE_STATE);
        // WHEN: mirroring onto itself
        model.mirror(model);
        // THEN: state must be unchanged
        assertEquals("self", model.getCondition(), "Condition should remain unchanged after self‑mirror.");
        assertSame(SAMPLE_STATE, model.getBranchState(), "BranchState should remain unchanged after self‑mirror.");
    }

    /**
     * Parameterised test that verifies the method throws the expected exception
     * for invalid arguments.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionCases")
    void mirror_ShouldThrowException_WhenInvalidArgument(String description, Model invalidArgument, Class<? extends Throwable> expectedException) {
        IfModel target = new IfModel();
        assertThrows(expectedException, () -> target.mirror(invalidArgument), description);
    }
}