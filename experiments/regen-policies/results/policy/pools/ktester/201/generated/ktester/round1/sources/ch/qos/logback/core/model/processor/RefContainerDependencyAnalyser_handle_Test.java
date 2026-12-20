package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.ArrayDeque;
import java.util.Deque;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_handle_Test {

    // collaborators
    @Mock
    Context mockContext;

    // objects under test
    RefContainerDependencyAnalyser analyser;

    // test data
    Model mockModel;

    ModelInterpretationContext micSpy;

//     private final Context context;

    /**
     * Stack that holds the models currently being interpreted.
     */
    private final Deque<Model> modelStack = new ArrayDeque<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a real MIC and spy on it – this gives us a real object with the ability
        // to verify method calls and to stub exceptions for particular arguments.
        ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
        micSpy = spy(realMic);
        // Mock a Model – the implementation details are not important for the handle() method.
        mockModel = mock(Model.class);
        // Initialise the analyser with the mock Context and the Model class we are interested in.
        analyser = new RefContainerDependencyAnalyser(mockContext, Model.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockModel);
    }

    /**
     * Pushes the supplied {@link Model} onto the internal model stack.
     *
     * @param model the model to push; must not be {@code null}
     * @throws ModelHandlerException if the underlying implementation cannot
     *                               handle the model for any reason.
     * @throws NullPointerException  if {@code model} is {@code null}
     */
    public void pushModel(Model model) throws ModelHandlerException {
        if (model == null) {
            throw new NullPointerException("model is null");
        }
        modelStack.push(model);
    }

    /**
     * Returns the model currently on top of the stack without removing it.
     *
     * @return the current model or {@code null} if the stack is empty
     */
    public Model peekModel() {
        return modelStack.peek();
    }

    /**
     * Pops the current model from the stack.
     *
     * @return the popped model or {@code null} if the stack was empty
     */
    public Model popModel() {
        return modelStack.pollLast();
    }

    /**
     * Provides access to the underlying Logback {@link Context}.
     *
     * @return the context supplied at construction time (may be {@code null})
     */
    public Context getContext() {
        return context;
    }

    @Test
    void handle_ShouldPushModelOntoMic() throws ModelHandlerException {
        // WHEN
        analyser.handle(micSpy, mockModel);
        // THEN
        // Verify that ModelInterpretationContext.pushModel was invoked exactly once with the supplied model
        verify(micSpy, times(1)).pushModel(mockModel);
    }

    /**
     * Group: handle_nullMic
     * When the {@code ModelInterpretationContext} argument is {@code null},
     * a {@link NullPointerException} should be thrown because the method attempts
     * to call {@code pushModel} on a null reference.
     */
    @Test
    void handle_NullMic_ThrowsNullPointerException() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> analyser.handle(nullMic, mockModel), "Expected NullPointerException when mic is null");
    }

    /**
     * Group: handle_nullModel
     * If the {@code Model} argument is {@code null}, the underlying MIC will receive a
     * {@code null} value. Most implementations of {@code pushModel} reject null and throw
     * {@link NullPointerException}. We stub the spy to throw NPE for a null argument
     * to emulate this behaviour.
     */
    @Test
    void handle_NullModel_PropagatesNullPointerException() throws ModelHandlerException {
        // GIVEN: configure the spy to throw NPE when pushModel(null) is called
        doThrow(new NullPointerException("model is null")).when(micSpy).pushModel(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> analyser.handle(micSpy, null), "Expected NullPointerException when model is null");
    }

    /**
     * Group: handle_micThrowsModelHandlerException
     * Simulates a MIC that throws a checked {@link ModelHandlerException} during
     * {@code pushModel}. The analyser does not catch this exception, so it should
     * propagate unchanged.
     */
    @Test
    void handle_MicThrowsModelHandlerException_PropagatesException() throws ModelHandlerException {
        // GIVEN: stub pushModel to throw ModelHandlerException
        ModelHandlerException mhe = new ModelHandlerException(new Exception("simulated failure"));
        doThrow(mhe).when(micSpy).pushModel(any(Model.class));
        // WHEN / THEN
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> analyser.handle(micSpy, mockModel), "Expected ModelHandlerException to propagate");
        assertSame(mhe, thrown, "The same exception instance should be propagated");
    }

    /**
     * Group: handle_micThrowsRuntimeException
     * Simulates a MIC that throws an unchecked {@link RuntimeException} during
     * {@code pushModel}. The analyser should let the exception bubble up unchanged.
     */
    @Test
    void handle_MicThrowsRuntimeException_PropagatesRuntimeException() throws ModelHandlerException {
        // GIVEN: stub pushModel to throw RuntimeException
        RuntimeException rte = new RuntimeException("runtime failure");
        doThrow(rte).when(micSpy).pushModel(any(Model.class));
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> analyser.handle(micSpy, mockModel), "Expected RuntimeException to propagate");
        assertSame(rte, thrown, "The same RuntimeException instance should be propagated");
    }
}