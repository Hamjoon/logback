package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_pushModel_Test {

    /**
     * The object under test.
     */
    private ModelInterpretationContext mic;

    /**
     * A mock {@link Context} required by the {@link ModelInterpretationContext} constructor.
     */
    @Mock
    private Context mockContext;

    /**
     * A mock {@link Model} that will be pushed onto the MIC.
     */
    @Mock
    private Model mockModel;

    /**
     * A {@link Stack} subclass that throws {@link UnsupportedOperationException}
     * on every {@code push} operation. Used to verify exception propagation.
     */
    private static class ThrowingStack<E> extends Stack<E> {

        @Override
        public E push(E item) {
            throw new UnsupportedOperationException("push not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for every test to guarantee isolation.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        mic = null;
    }

    /**
     * Supplies the argument sets for {@link #pushModel_normalCases}.
     */
    private static Stream<Arguments> pushModelNormalCases() {
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        Model modelC = mock(Model.class);
        // used for the third‑push scenario
        Model modelD = mock(Model.class);
        return Stream.of(// 1. Push a regular non‑null Model onto an empty stack
        Arguments.of("Push a regular non‑null Model onto an initially empty stack", new Model[] {}, modelA, 1, modelA, new Model[] { modelA }), // 2. Push a null Model reference
        Arguments.of("Push a null Model reference – stack permits null values", new Model[] {}, null, 1, null, new Model[] { null }), // 3. Push a second Model onto a stack that already contains one Model
        Arguments.of("Push a second Model onto a stack that already contains one Model", new Model[] { modelA }, modelB, 2, modelB, new Model[] { modelB, modelA }), // 4. Push a third Model after two previous pushes
        Arguments.of("Push a third Model after two previous pushes", new Model[] { modelA, modelB }, modelD, 3, modelD, new Model[] { modelD, modelB, modelA }), // 5. After clearing the stack, push a new Model
        Arguments.of("Push a new Model after the stack has been cleared", new Model[] {}, modelC, 1, modelC, new Model[] { modelC }));
    }

    /**
     * Uses reflection to replace the private {@code modelStack} field of the
     * {@link ModelInterpretationContext} instance under test.
     *
     * @param newStack the stack to inject; may be {@code null}
     * @throws Exception if reflection fails
     */
    private void setModelStackViaReflection(Stack<Model> newStack) throws Exception {
        Field field = ModelInterpretationContext.class.getDeclaredField("modelStack");
        field.setAccessible(true);
        field.set(mic, newStack);
    }

    @Test
    @DisplayName("pushModel adds a model to an empty stack")
    void pushModelAddsModelToEmptyStack() {
        // GIVEN – the model stack is initially empty
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty before push");
        // WHEN – we push a model
        mic.pushModel(mockModel);
        // THEN – the stack is no longer empty and the top element is the pushed model
        assertFalse(mic.isModelStackEmpty(), "Model stack should contain an element after push");
        assertSame(mockModel, mic.peekModel(), "The model on top of the stack should be the one that was pushed");
        assertSame(mockModel, mic.popModel(), "popModel should return the same instance that was pushed");
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after popping the only element");
    }

    @Test
    @DisplayName("pushModel preserves order when multiple models are pushed")
    void pushModelPreservesOrderForMultiplePushes() {
        // GIVEN – two distinct mock models
        // reuse the injected mock as first
        Model firstModel = mockModel;
        Model secondModel = org.mockito.Mockito.mock(Model.class);
        // WHEN – push them in sequence
        mic.pushModel(firstModel);
        mic.pushModel(secondModel);
        // THEN – the stack reflects LIFO order
        assertFalse(mic.isModelStackEmpty(), "Stack should not be empty after two pushes");
        assertSame(secondModel, mic.peekModel(), "The most recently pushed model should be on top");
        assertSame(secondModel, mic.popModel(), "popModel should return the second model first");
        assertSame(firstModel, mic.peekModel(), "After popping, the first model should now be on top");
        assertSame(firstModel, mic.popModel(), "popModel should now return the first model");
        assertTrue(mic.isModelStackEmpty(), "Stack should be empty after popping both models");
    }

    @Test
    @DisplayName("pushModel does not affect object stack")
    void pushModelDoesNotAffectObjectStack() {
        // GIVEN – object stack is empty
        assertTrue(mic.isObjectStackEmpty(), "Object stack should start empty");
        // WHEN – a model is pushed
        mic.pushModel(mockModel);
        // THEN – object stack remains unchanged
        assertTrue(mic.isObjectStackEmpty(), "Object stack should remain empty after pushing a model");
    }

    /**
     * Parameterized test that covers the normal {@code pushModel} scenarios
     * described in the JSON test case list.
     *
     * Each argument set contains:
     * <ul>
     *   <li>description – for readability in test reports</li>
     *   <li>initialStack – models that should already be present before the push</li>
     *   <li>modelToPush – the model supplied to {@code pushModel}</li>
     *   <li>expectedSize – stack size after the push</li>
     *   <li>expectedPeek – the model that {@code peekModel()} should return after the push</li>
     *   <li>popSequence – the expected order of models returned by successive {@code popModel()} calls
     *                     (null entries are allowed, they represent a null model on the stack).</li>
     * </ul>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("pushModelNormalCases")
    void pushModel_normalCases(String description, Model[] initialStack, Model modelToPush, int expectedSize, Model expectedPeek, Model[] popSequence) throws Exception {
        // -------------------------------------------------
        // GIVEN – prepare the internal modelStack via reflection
        // -------------------------------------------------
        Stack<Model> stack = new Stack<>();
        for (Model m : initialStack) {
            stack.push(m);
        }
        setModelStackViaReflection(stack);
        // -------------------------------------------------
        // WHEN – push the supplied model
        // -------------------------------------------------
        mic.pushModel(modelToPush);
        // -------------------------------------------------
        // THEN – verify size, peek, and pop order
        // -------------------------------------------------
        assertEquals(expectedSize, stack.size(), "Stack size after push should match expectation");
        assertSame(expectedPeek, mic.peekModel(), "peekModel() should return the model that was just pushed");
        // Verify the pop sequence matches the expected order
        for (Model expected : popSequence) {
            assertSame(expected, mic.popModel(), "popModel() returned unexpected element");
        }
        // After all expected pops, the stack should be empty
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after consuming all expected elements");
    }

    /**
     * When the internal {@code modelStack} field is {@code null},
     * any call to {@code pushModel} must throw a {@link NullPointerException}.
     */
    @Test
    @DisplayName("pushModel throws NPE when internal modelStack is null")
    void pushModel_throwsNPE_whenStackIsNull() throws Exception {
        // GIVEN – set the private field modelStack to null via reflection
        setModelStackViaReflection(null);
        // WHEN / THEN – invoking pushModel should result in NPE
        assertThrows(NullPointerException.class, () -> mic.pushModel(mockModel), "Expected NullPointerException when modelStack is null");
    }

    /**
     * Replace the internal {@code modelStack} with a custom {@link Stack}
     * implementation that throws {@link UnsupportedOperationException} on {@code push}.
     * The exception must propagate unchanged.
     */
    @Test
    @DisplayName("pushModel propagates UnsupportedOperationException from custom stack")
    void pushModel_propagatesUnsupportedOperationException() throws Exception {
        // GIVEN – custom stack that throws on push
        Stack<Model> throwingStack = new ThrowingStack<>();
        setModelStackViaReflection(throwingStack);
        // WHEN / THEN – the exception from push() should bubble up
        assertThrows(UnsupportedOperationException.class, () -> mic.pushModel(mockModel), "Expected UnsupportedOperationException to be propagated");
    }

    /**
     * Even when the argument is {@code null}, a null internal {@code modelStack}
     * still causes a {@link NullPointerException}.
     */
    @Test
    @DisplayName("pushModel(null) throws NPE when internal modelStack is null")
    void pushModel_nullArgument_throwsNPE_whenStackIsNull() throws Exception {
        setModelStackViaReflection(null);
        assertThrows(NullPointerException.class, () -> mic.pushModel(null), "NullPointerException expected even for null argument when stack itself is null");
    }
}