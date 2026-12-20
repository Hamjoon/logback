package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IfModel_setBranchState_Test {

    private IfModel ifModel;

    /**
     * Simple concrete subclass of {@link IfModel.BranchState} used in the
     * "Subclass BranchState handling" test.  It stores a name for debugging
     * purposes only.
     */
//     static class CustomBranchState extends IfModel.BranchState {

        private final String name;

//         CustomBranchState(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomBranchState{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helpful for static analysis tools
        ifModel = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> basicFunctionalityProvider() {
        // Mocked BranchState instance representing "STATE_A"
        IfModel.BranchState mockStateA = mock(IfModel.BranchState.class);
        when(mockStateA.toString()).thenReturn("STATE_A");
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(mockStateA, "BranchState should be stored and returned unchanged"), org.junit.jupiter.params.provider.Arguments.of(null, "BranchState should be null after passing null"));
    }

    @Test
    void setBranchState_withExplicitEnum_setsCorrectState() {
        // GIVEN
        IfModel.BranchState expected = IfModel.BranchState.IF_BRANCH;
        // WHEN
        ifModel.setBranchState(expected);
        // THEN
        assertEquals(expected, ifModel.getBranchState(), "BranchState should be set to the enum value passed to setBranchState");
    }

    @Test
    void setBranchState_withNull_resetsStateToNull() {
        // GIVEN
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: branchState should be non‑null");
        // WHEN
        ifModel.setBranchState(null);
        // THEN
        assertNull(ifModel.getBranchState(), "BranchState should be null after calling setBranchState(null)");
    }

    @Test
    void resetBranchState_callsSetBranchStateWithNull() {
        // GIVEN
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: branchState should be non‑null");
        // WHEN
        ifModel.resetBranchState();
        // THEN
        assertNull(ifModel.getBranchState(), "resetBranchState should set the branchState to null");
    }

    @Test
    void setBranchState_booleanTrue_overwritesWithElseBranch() {
        // GIVEN
        // The boolean overload first sets IF_BRANCH then ELSE_BRANCH (as per source)
        // The final state should therefore be ELSE_BRANCH
        IfModel.BranchState expected = IfModel.BranchState.ELSE_BRANCH;
        // WHEN
        ifModel.setBranchState(true);
        // THEN
        assertEquals(expected, ifModel.getBranchState(), "When boolean true is supplied, the final branchState should be ELSE_BRANCH");
    }

    @Test
    void setBranchState_booleanFalse_doesNotChangeState() {
        // GIVEN
        IfModel.BranchState original = IfModel.BranchState.IF_BRANCH;
        ifModel.setBranchState(original);
        // WHEN
        ifModel.setBranchState(false);
        // THEN
        assertEquals(original, ifModel.getBranchState(), "When boolean false is supplied, branchState should remain unchanged");
    }

    /**
     * Parameterized test covering the "Basic functionality" group:
     *   - storing a non‑null BranchState
     *   - clearing the state with a null argument
     */
    @ParameterizedTest(name = "{index} => state={0}")
    @MethodSource("basicFunctionalityProvider")
    void setBranchState_basicFunctionality(IfModel.BranchState state, String expectation) {
        // WHEN
        ifModel.setBranchState(state);
        // THEN
        assertEquals(state, ifModel.getBranchState(), expectation);
    }

    /**
     * Verifies that a second call overwrites the previous BranchState
     * (group: "State replacement").
     */
    @Test
    void setBranchState_stateReplacement_overwritesPrevious() {
        // GIVEN first state
        IfModel.BranchState first = mock(IfModel.BranchState.class);
        when(first.toString()).thenReturn("FIRST");
        ifModel.setBranchState(first);
        assertEquals(first, ifModel.getBranchState(), "Pre‑condition: first state must be stored");
        // WHEN second state is set
        IfModel.BranchState second = mock(IfModel.BranchState.class);
        when(second.toString()).thenReturn("SECOND");
        ifModel.setBranchState(second);
        // THEN the stored reference must be the second one
        assertEquals(second, ifModel.getBranchState(), "Second call should replace the previous BranchState");
    }

    /**
     * Ensures that {@code setBranchState} does not touch the {@code condition}
     * field (group: "Interaction with other fields").
     */
    @Test
    void setBranchState_doesNotAffectConditionField() {
        // GIVEN a non‑null BranchState
        IfModel.BranchState onlyState = mock(IfModel.BranchState.class);
        when(onlyState.toString()).thenReturn("ONLY_STATE");
        // WHEN
        ifModel.setBranchState(onlyState);
        // THEN condition must remain its default (null) and BranchState stored
        assertNull(ifModel.getCondition(), "Condition field should stay null after setting BranchState");
        assertEquals(onlyState, ifModel.getBranchState(), "BranchState must be stored correctly");
    }

    /**
     * Idempotent set: the second call with an equal logical state (different
     * instance) should replace the reference with the new one (group:
     * "Idempotent set").
     */
    @Test
    void setBranchState_idempotentSet_replacesWithSecondInstance() {
        // GIVEN first instance representing "IDEMPOTENT"
        IfModel.BranchState first = mock(IfModel.BranchState.class);
        when(first.toString()).thenReturn("IDEMPOTENT");
        ifModel.setBranchState(first);
        assertEquals(first, ifModel.getBranchState(), "Pre‑condition: first instance stored");
        // WHEN second (different object, same logical value) is set
        IfModel.BranchState second = mock(IfModel.BranchState.class);
        when(second.toString()).thenReturn("IDEMPOTENT");
        ifModel.setBranchState(second);
        // THEN the stored reference must be the second instance
        assertEquals(second, ifModel.getBranchState(), "Second call should replace the reference with the new instance");
    }

    /**
     * After a successful set, {@code resetBranchState} must clear the value
     * (group: "Reset after set").
     */
    @Test
    void setBranchState_thenResetBranchState_resultsInNull() {
        // GIVEN a state to be cleared later
        IfModel.BranchState toReset = mock(IfModel.BranchState.class);
        when(toReset.toString()).thenReturn("TO_RESET");
        ifModel.setBranchState(toReset);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: branchState must be non‑null before reset");
        // WHEN
        ifModel.resetBranchState();
        // THEN
        assertNull(ifModel.getBranchState(), "resetBranchState should clear a previously set BranchState");
    }

    /**
     * Setting a non‑null state followed by a null argument must result in a
     * null state (group: "Null after non‑null").
     */
    @Test
    void setBranchState_nonNullThenNull_resultsInNull() {
        // GIVEN initial non‑null state
        IfModel.BranchState initial = mock(IfModel.BranchState.class);
        when(initial.toString()).thenReturn("INITIAL");
        ifModel.setBranchState(initial);
        assertNotNull(ifModel.getBranchState(), "Pre‑condition: initial state must be stored");
        // WHEN null is supplied
        ifModel.setBranchState(null);
        // THEN
        assertNull(ifModel.getBranchState(), "BranchState should be null after a subsequent null assignment");
    }

    /**
     * Custom subclass handling (group: "Subclass BranchState handling").
     *
     * <p>We create a simple concrete subclass of {@code BranchState} to verify
     * that {@code setBranchState} accepts subclass instances without altering
     * them.</p>
     */
    @Test
    void setBranchState_acceptsSubclassInstance() {
        // GIVEN a custom subclass instance
        CustomBranchState custom = new CustomBranchState("CUSTOM");
        ifModel.setBranchState(custom);
        // THEN the exact same instance must be returned by the getter
        assertSame(custom, ifModel.getBranchState(), "Custom subclass instance should be stored unchanged");
    }

    /**
     * Equality contract after both models have the same condition (null) and
     * equal BranchState objects (group: "Interaction with equals after state change").
     */
    @Test
    void equals_considersBranchState_whenBothModelsHaveSameState() {
        // GIVEN two distinct IfModel objects
        IfModel modelA = new IfModel();
        IfModel modelB = new IfModel();
        // Both have null condition by default
        assertNull(modelA.getCondition());
        assertNull(modelB.getCondition());
        // Create two mock BranchState objects that are equal according to equals()
        IfModel.BranchState stateA = mock(IfModel.BranchState.class);
        IfModel.BranchState stateB = mock(IfModel.BranchState.class);
        when(stateA.equals(stateB)).thenReturn(true);
        when(stateB.equals(stateA)).thenReturn(true);
        // also make hashCode consistent
        when(stateA.hashCode()).thenReturn(1234);
        when(stateB.hashCode()).thenReturn(1234);
        // WHEN both models receive the (logically) equal state
        modelA.setBranchState(stateA);
        modelB.setBranchState(stateB);
        // THEN they should be considered equal
        assertEquals(modelA, modelB, "IfModel instances with identical condition and equal BranchState should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must have identical hash codes");
    }

    /**
     * Verifies that an enum instance can be stored and retrieved unchanged.
     */
    @Test
    void setBranchState_acceptsEnumInstance() {
        // GIVEN a concrete enum constant
        IfModel.BranchState enumState = IfModel.BranchState.IF_BRANCH;
        // WHEN
        ifModel.setBranchState(enumState);
        // THEN the exact same instance must be returned by the getter
        assertSame(enumState, ifModel.getBranchState(), "Enum instance should be stored unchanged");
    }
}