package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.Stack;

// @ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isModelStackEmpty_Test {

    /**
     * Mocked Logback {@link Context} required by {@link ModelInterpretationContext}.
     */
//     @Mock
    Context mockContext;

    /**
     * Instance under test.
     */
    ModelInterpretationContext mic;

    /**
     * The Logback context (kept for completeness; not used in the tests).
     */
    private final Context context;

    /**
     * Stack that holds models during interpretation.
     */
    private final Stack<Model> modelStack;

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor of ModelInterpretationContext creates empty internal stacks.
        mic = new ModelInterpretationContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        mic = null;
    }

    /**
     * Provides various push/pop scenarios for the parameterised test.
     *
     * Each {@link Arguments} encodes:
     * <ul>
     *   <li>number of models to push onto the stack</li>
     *   <li>number of models to pop from the stack after the pushes</li>
     *   <li>the expected result of {@code isModelStackEmpty()}</li>
     *   <li>a description used as the assertion message</li>
     * </ul>
     */
//     static Stream<Arguments> modelStackScenarios() {
//         return Stream.of(// fresh instance – no pushes, no pops → empty
//         arguments(0, 0, true, "A freshly created ModelInterpretationContext should have an empty modelStack, therefore isModelStackEmpty() returns true."), // push one model, pop none → not empty
//         arguments(1, 0, false, "After pushing a single Model onto the stack, the stack is no longer empty and isModelStackEmpty() returns false."), // push two, pop one → still not empty
//         arguments(2, 1, false, "Push two Models, then pop one. One Model remains on the stack, so isModelStackEmpty() still returns false."), // push two, pop two → empty again
//         arguments(2, 2, true, "Push two Models and pop both of them. The stack becomes empty again, thus isModelStackEmpty() returns true."));
//     }

    /**
     * Pushes a {@link Model} onto the internal stack.
     *
     * @param model the model to push; may be {@code null}
     */
    public void pushModel(Model model) {
        modelStack.push(model);
    }

    /**
     * Pops the top {@link Model} from the internal stack.
     *
     * @return the popped model, or {@code null} if the stack was empty
     */
    public Model popModel() {
        if (modelStack.isEmpty()) {
            return null;
        }
        return modelStack.pop();
    }

    /**
     * Returns {@code true} if the model stack is empty.
     *
     * @return {@code true} when no models are stored, {@code false} otherwise
     */
    public boolean isModelStackEmpty() {
        return modelStack.isEmpty();
    }

    /**
     * Returns {@code true} if the object stack (used by the parent class
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpretationContext})
     * is empty.  The implementation mirrors {@link #isModelStackEmpty()}
     * because this simplified version does not maintain a separate object
     * stack.
     *
     * @return {@code true} if the object stack would be empty
     */
    public boolean isObjectStackEmpty() {
        // In the real Logback code this would check a different stack.
        // For our simplified implementation we delegate to the model stack.
        return isModelStackEmpty();
    }

//     @Test
//     @DisplayName("isModelStackEmpty() returns true for a newly created instance")
//     void shouldReturnTrueWhenModelStackIsEmpty() {
//         // WHEN
//         boolean empty = mic.isModelStackEmpty();
//         // THEN
//         assertTrue(empty, "Model stack should be empty immediately after construction");
//     }

//     @Test
//     @DisplayName("isModelStackEmpty() returns false after a model has been pushed")
//     void shouldReturnFalseWhenModelStackIsNotEmpty() {
//         // GIVEN
//         Model dummyModel = mock(Model.class);
//         mic.pushModel(dummyModel);
//         // WHEN
//         boolean empty = mic.isModelStackEmpty();
//         // THEN
//         assertFalse(empty, "Model stack should not be empty after a model has been pushed");
//     }

//     @Test
//     @DisplayName("isModelStackEmpty() returns true after pushing and then popping a model")
//     void shouldReturnTrueAfterPushAndPop() {
//         // GIVEN
//         Model dummyModel = mock(Model.class);
//         mic.pushModel(dummyModel);
//         assertFalse(mic.isModelStackEmpty(), "Pre‑condition: stack must be non‑empty before pop");
//         // WHEN
//         Model popped = mic.popModel();
//         // THEN
//         assertNotNull(popped, "popModel should return the model that was pushed");
//         assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after the only element is popped");
//     }

//     @Test
//     @DisplayName("Copy constructor preserves the model‑stack emptiness state")
//     void copyConstructorShouldPreserveStackState() {
//         // GIVEN
//         Model dummyModel = mock(Model.class);
//         mic.pushModel(dummyModel);
//         // WHEN
//         ModelInterpretationContext copy = new ModelInterpretationContext(mic);
//         // THEN
//         assertFalse(copy.isModelStackEmpty(), "Copy should reflect the non‑empty state of the original MIC");
//         assertFalse(mic.isModelStackEmpty(), "Original MIC should remain non‑empty after copying");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("modelStackScenarios")
//     @DisplayName("Parameterized verification of isModelStackEmpty() across multiple stack states")
//     void shouldReportCorrectEmptiness(int pushes, int pops, boolean expected, String description) {
//         // GIVEN – perform the required pushes
//         for (int i = 0; i < pushes; i++) {
//             Model dummy = mock(Model.class);
//             mic.pushModel(dummy);
//         }
//         // AND – perform the required pops (if any)
//         for (int i = 0; i < pops; i++) {
//             // result not needed for this test
//             mic.popModel();
//         }
//         // WHEN
//         boolean actual = mic.isModelStackEmpty();
//         // THEN
//         assertEquals(expected, actual, description);
//     }
}