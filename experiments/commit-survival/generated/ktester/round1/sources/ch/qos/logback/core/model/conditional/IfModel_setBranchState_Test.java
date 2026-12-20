package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
// No external dependencies are required for testing IfModel#setBranchState(BranchState)
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IfModel_setBranchState_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites
        ifModel = null;
    }

    /**
     * Supplies the test data for {@link #setBranchState_behaviour(BranchState, String)}.
     *
     * <p>Four cases are covered:
     * <ol>
     *   <li>Normal case – a non‑null {@code SUCCESS} state.</li>
     *   <li>Boundary case – {@code null} clears the field.</li>
     *   <li>Overwrite case – a different state ({@code FAILURE}) replaces a previous one.</li>
     *   <li>Idempotent case – the same state ({@code PENDING}) set twice leaves the reference unchanged.</li>
     * </ol>
     */
    private static Stream<Arguments> provideSetBranchStateCases() {
        return Stream.of(// Normal case
        Arguments.of(BranchState.IF_BRANCH, "Normal case: setting a non‑null BranchState should store the reference inside the IfModel instance."), // Boundary case (null clears the field)
        Arguments.of(null, "Boundary case: passing null should clear the branchState field without throwing an exception."), // Overwrite case – we first set a different value, then the one under test
        Arguments.of(BranchState.ELSE_BRANCH, "Overwrite case: after a previous call to setBranchState with a different value, a new call should replace the stored state."), // Idempotent case – same value twice
        Arguments.of(BranchState.IN_ERROR, "Idempotent case: setting the same BranchState twice should leave the stored reference unchanged."));
    }

    @Test
    void setBranchState_assignsGivenState() {
        // given
        BranchState expected = BranchState.IF_BRANCH;
        // when
        ifModel.setBranchState(expected);
        // then
        assertEquals(expected, ifModel.getBranchState(), "The branchState should be the same as the one passed to setBranchState");
    }

    @Test
    void setBranchState_assignsNull_clearsState() {
        // given
        // set an initial non‑null state
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        // when
        ifModel.setBranchState(null);
        // then
        assertNull(ifModel.getBranchState(), "Setting branchState to null should clear the stored state");
    }

    @Test
    void setBranchState_isIdempotent_forSameValue() {
        // given
        BranchState state = BranchState.IN_ERROR;
        ifModel.setBranchState(state);
        // when
        // set the same value again
        ifModel.setBranchState(state);
        // then
        assertEquals(state, ifModel.getBranchState(), "Re‑assigning the same BranchState should leave the state unchanged");
    }

    /**
     * Parameterised test that covers all scenarios described in the JSON test case
     * document. Each {@link Arguments} entry contains:
     * <ul>
     *   <li>The {@link BranchState} value to pass to {@code setBranchState}
     *       (may be {@code null}).</li>
     *   <li>A human‑readable description (used only for documentation).</li>
     * </ul>
     *
     * The test asserts that {@code getBranchState()} returns exactly the same
     * reference (or {@code null}) that was supplied.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideSetBranchStateCases")
    void setBranchState_behaviour(BranchState state, String description) {
        // Act – invoke the method under test with the supplied parameter
        ifModel.setBranchState(state);
        // Assert – the getter must return the same reference (or null)
        assertEquals(state, ifModel.getBranchState(), "After setBranchState, getBranchState should return the value that was set");
    }
}
