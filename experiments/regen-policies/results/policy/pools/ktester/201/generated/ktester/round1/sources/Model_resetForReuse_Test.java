package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not strictly needed but kept from template
@ExtendWith(MockitoExtension.class)
class Model_resetForReuse_Test {

    private Model rootModel;

    private Model childModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh model hierarchy before each test
        rootModel = new Model();
        childModel = new Model();
        // Mark both models as handled and skipped so we can verify the reset clears them
        rootModel.markAsHandled();
        rootModel.markAsSkipped();
        childModel.markAsHandled();
        childModel.markAsSkipped();
        // Build the hierarchy: root -> child
        rootModel.addSubModel(childModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        rootModel = null;
        childModel = null;
    }

    /**
     * Provides the two JSON‑driven scenarios:
     *
     * <ul>
     *   <li>Both flags initially {@code true}</li>
     *   <li>Both flags initially {@code false}</li>
     * </ul>
     */
    private static Stream<Arguments> soloModelScenarios() {
        return Stream.of(// case 1 – flags true before reset
        arguments(// handled initially
        true, // skipped initially
        true, // expected handled after reset
        false, // expected skipped after reset
        false, "A Model instance with no sub‑models and both flags initially true. " + "After invoking resetForReuse() the handled and skipped flags must be cleared " + "and the sub‑model collection must remain empty."), // case 2 – flags already false before reset
        arguments(false, false, false, false, "A Model instance with no sub‑models and both flags already false. " + "The method should leave the flags unchanged (still false) and not affect the empty sub‑model list."));
    }

    @Test
    void resetForReuse_clearsHandledAndSkippedFlagsOnSelfAndSubModels() {
        // GIVEN: a model hierarchy where both root and child are marked handled & skipped
        assertTrue(rootModel.isHandled(), "pre‑condition: root should be handled");
        assertTrue(rootModel.isSkipped(), "pre‑condition: root should be skipped");
        assertTrue(childModel.isHandled(), "pre‑condition: child should be handled");
        assertTrue(childModel.isSkipped(), "pre‑condition: child should be skipped");
        // WHEN: resetForReuse is invoked on the root model
        rootModel.resetForReuse();
        // THEN: the flags on the root model are cleared
        assertFalse(rootModel.isHandled(), "root handled flag should be cleared");
        assertFalse(rootModel.isSkipped(), "root skipped flag should be cleared");
        // AND: the flags on the child model are also cleared
        assertFalse(childModel.isHandled(), "child handled flag should be cleared");
        assertFalse(childModel.isSkipped(), "child skipped flag should be cleared");
    }

    @Test
    void resetForReuse_onModelWithoutSubModels_resetsOnlySelf() {
        // GIVEN: a model with no sub‑models, already marked handled & skipped
        Model solo = new Model();
        solo.markAsHandled();
        solo.markAsSkipped();
        assertTrue(solo.isHandled());
        assertTrue(solo.isSkipped());
        // WHEN: resetForReuse is called
        solo.resetForReuse();
        // THEN: the model's own flags are cleared
        assertFalse(solo.isHandled());
        assertFalse(solo.isSkipped());
        // AND: getSubModels returns an empty list (no side‑effects)
        assertTrue(solo.getSubModels().isEmpty(), "sub‑model list should remain empty");
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("soloModelScenarios")
    void resetForReuse_withoutSubModels_variousFlagStates(boolean initiallyHandled, boolean initiallySkipped, boolean expectedHandled, boolean expectedSkipped, String description) {
        // GIVEN: a fresh Model with no sub‑models
        Model solo = new Model();
        // Apply the initial flag state as described by the test case
        if (initiallyHandled) {
            solo.markAsHandled();
        }
        if (initiallySkipped) {
            solo.markAsSkipped();
        }
        // Verify pre‑conditions match the scenario description
        assertEquals(initiallyHandled, solo.isHandled(), "pre‑condition: handled flag should match the scenario setup");
        assertEquals(initiallySkipped, solo.isSkipped(), "pre‑condition: skipped flag should match the scenario setup");
        assertTrue(solo.getSubModels().isEmpty(), "pre‑condition: sub‑model list must be empty");
        // WHEN: resetForReuse is called
        solo.resetForReuse();
        // THEN: flags must be in the expected state
        assertEquals(expectedHandled, solo.isHandled(), "handled flag after reset does not match expectation");
        assertEquals(expectedSkipped, solo.isSkipped(), "skipped flag after reset does not match expectation");
        // AND: the sub‑model collection must remain unchanged (still empty)
        assertTrue(solo.getSubModels().isEmpty(), "sub‑model list should remain empty after reset");
    }
}