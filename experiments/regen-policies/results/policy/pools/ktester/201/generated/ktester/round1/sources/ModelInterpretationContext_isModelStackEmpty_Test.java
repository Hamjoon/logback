package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isModelStackEmpty_Test {

    /**
     * The context required by {@link ModelInterpretationContext}.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test.
     */
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for every test – the constructor initialises empty stacks.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        mic = null;
    }

    /**
     * Provides the different stack manipulation scenarios described in the JSON test cases.
     *
     * <p>Each {@link Arguments} instance encodes:
     * <ul>
     *   <li>number of models to push onto the stack</li>
     *   <li>number of models to pop from the stack after the pushes</li>
     *   <li>the expected result of {@code isModelStackEmpty()}</li>
     *   <li>a human‑readable description (used as the assertion message)</li>
     * </ul>
     */
    static Stream<Arguments> modelStackScenarios() {
        return Stream.of(// fresh instance – no pushes, no pops → empty
        arguments(0, 0, true, "A freshly created ModelInterpretationContext should have an empty modelStack, therefore isModelStackEmpty() returns true."), // push one model, pop none → not empty
        arguments(1, 0, false, "After pushing a single Model onto the stack, the stack is no longer empty and isModelStackEmpty() returns false."), // push two, pop one → still not empty
        arguments(2, 1, false, "Push two Models, then pop one. One Model remains on the stack, so isModelStackEmpty() still returns false."), // push two, pop two → empty again
        arguments(2, 2, true, "Push two Models and pop both of them. The stack becomes empty again, thus isModelStackEmpty() returns true."));
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true for a newly created instance")
    void shouldReturnTrueWhenModelStackIsEmpty() {
        // GIVEN – a freshly constructed ModelInterpretationContext (handled in @BeforeEach)
        // WHEN
        boolean empty = mic.isModelStackEmpty();
        // THEN
        assertTrue(empty, "Model stack should be empty immediately after construction");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns false after a model has been pushed")
    void shouldReturnFalseWhenModelStackIsNotEmpty() {
        // GIVEN
        Model dummyModel = mock(Model.class);
        // push a model onto the internal stack
        mic.pushModel(dummyModel);
        // WHEN
        boolean empty = mic.isModelStackEmpty();
        // THEN
        assertFalse(empty, "Model stack should not be empty after a model has been pushed");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true after pushing and then popping a model")
    void shouldReturnTrueAfterPushAndPop() {
        // GIVEN
        Model dummyModel = mock(Model.class);
        mic.pushModel(dummyModel);
        // Ensure the stack is not empty before the pop
        assertFalse(mic.isModelStackEmpty(), "Pre‑condition: stack must be non‑empty before pop");
        // WHEN
        // remove the model we just added
        Model popped = mic.popModel();
        // THEN
        assertNotNull(popped, "popModel should return the model that was pushed");
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after the only element is popped");
    }

    @Test
    @DisplayName("Copy constructor preserves the model‑stack emptiness state")
    void copyConstructorShouldPreserveStackState() {
        // GIVEN
        Model dummyModel = mock(Model.class);
        // make the original non‑empty
        mic.pushModel(dummyModel);
        // WHEN
        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        // THEN
        assertFalse(copy.isModelStackEmpty(), "Copy should reflect the non‑empty state of the original MIC");
        // The original should still be non‑empty as well
        assertFalse(mic.isModelStackEmpty(), "Original MIC should remain non‑empty after copying");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("modelStackScenarios")
    @DisplayName("Parameterized verification of isModelStackEmpty() across multiple stack states")
    void shouldReportCorrectEmptiness(int pushes, int pops, boolean expected, String description) {
        // GIVEN – perform the required pushes
        for (int i = 0; i < pushes; i++) {
            Model dummy = mock(Model.class);
            mic.pushModel(dummy);
        }
        // AND – perform the required pops (if any)
        for (int i = 0; i < pops; i++) {
            // popModel returns the popped Model; we ignore it here because the test focuses on emptiness.
            mic.popModel();
        }
        // WHEN
        boolean actual = mic.isModelStackEmpty();
        // THEN
        assertEquals(expected, actual, description);
    }
}
