package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_peekModel_Test {

    private ModelInterpretationContext mic;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation; ContextBase is the standard concrete class
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    /**
     * Supplies the arguments for {@link #testPeekModelBehavior(String, boolean, Class)}.
     *
     * @return a stream of arguments representing each test case.
     */
    private static Stream<Arguments> peekModelTestCases() {
        return Stream.of(// Case 1 – normal behaviour: a model is on the stack, peek returns it.
        Arguments.of("Push a mock Model onto the ModelInterpretationContext, then call peekModel(). " + "The returned Model should be the same instance that was pushed, and the size of the modelStack should remain unchanged.", true, null), // Case 2 – exceptional behaviour: stack is empty, peek throws EmptyStackException.
        Arguments.of("Do not push any Model onto the ModelInterpretationContext (modelStack is empty). " + "Invoking peekModel() should throw an EmptyStackException.", false, EmptyStackException.class));
    }

    /**
     * Uses reflection to obtain the current size of the private {@code modelStack} field.
     *
     * @param mic the {@link ModelInterpretationContext} instance under test
     * @return the number of elements currently stored in {@code modelStack}
     * @throws Exception if reflection fails (should never happen in this test suite)
     */
    private static int getModelStackSize(ModelInterpretationContext mic) throws Exception {
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> stack = (Stack<Model>) stackField.get(mic);
        return stack.size();
    }

    @Test
    void peekModelReturnsTopModelWhenStackIsNotEmpty() {
        // GIVEN
        Model mockModel = mock(Model.class);
        mic.pushModel(mockModel);
        // WHEN
        Model result = mic.peekModel();
        // THEN
        assertSame(mockModel, result, "peekModel should return the model that is on top of the stack");
    }

    @Test
    void peekModelThrowsEmptyStackExceptionWhenStackIsEmpty() {
        // GIVEN – the model stack is empty (default state)
        // WHEN / THEN
        assertThrows(EmptyStackException.class, () -> mic.peekModel(), "peekModel should throw EmptyStackException when the model stack is empty");
    }

    /**
     * Parameterized test that covers both valid and exceptional scenarios of {@code peekModel()}.
     *
     * @param description       Human‑readable description of the test case (used only for readability).
     * @param pushModelFirst    If {@code true}, a mock {@link Model} is pushed onto the context before invoking {@code peekModel()}.
     * @param expectedException The type of exception that should be thrown, or {@code null} if no exception is expected.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("peekModelTestCases")
    void testPeekModelBehavior(String description, boolean pushModelFirst, Class<? extends Throwable> expectedException) throws Exception {
        Model mockModel = null;
        if (pushModelFirst) {
            // GIVEN a non‑empty model stack
            mockModel = mock(Model.class);
            mic.pushModel(mockModel);
        }
        if (expectedException != null) {
            // WHEN/THEN an EmptyStackException is expected
            assertThrows(expectedException, mic::peekModel, "peekModel should throw " + expectedException.getSimpleName() + " when the stack state is inappropriate");
        } else {
            // WHEN the stack is non‑empty
            Model result = mic.peekModel();
            // THEN the same instance is returned
            assertSame(mockModel, result, "peekModel must return the model that is on top of the stack");
            // AND the stack size is unchanged (peek does not pop)
            int sizeAfterPeek = getModelStackSize(mic);
            assertEquals(1, sizeAfterPeek, "peekModel must not modify the size of the modelStack");
        }
    }
}