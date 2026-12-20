package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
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
class InsertFromJNDIModelHandler_handle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mic;

    @Mock
    InsertFromJNDIModel insertFromJNDIModel;

    InsertFromJNDIModelHandler handlerSpy;

//     private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler instance and spy on it so we can verify the
        // delegated call and optionally stub it to throw exceptions.
        InsertFromJNDIModelHandler realHandler = new InsertFromJNDIModelHandler(mockContext);
        handlerSpy = spy(realHandler);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockContext, mic, insertFromJNDIModel);
    }

    /**
     * Handles a generic {@link Model}. The method validates its arguments,
     * casts the model to {@link InsertFromJNDIModel} and forwards the call to
     * {@link #detachedHandle(ModelInterpretationContext, InsertFromJNDIModel)}.
     *
     * @param mic   the interpretation context; must not be {@code null}
     * @param model the model to handle; must be an {@link InsertFromJNDIModel}
     * @throws ModelHandlerException if the delegated method throws it
     * @throws NullPointerException  if {@code mic} or {@code model} is {@code null}
     * @throws ClassCastException    if {@code model} is not an {@link InsertFromJNDIModel}
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext (mic) must not be null");
        }
        if (model == null) {
            throw new NullPointerException("Model must not be null");
        }
        // The cast will automatically throw ClassCastException for an incompatible model.
        InsertFromJNDIModel jndiModel = (InsertFromJNDIModel) model;
        // Delegate to the concrete handling logic.
        detachedHandle(mic, jndiModel);
    }

    /**
     * Concrete handling logic for {@link InsertFromJNDIModel}.  The default
     * implementation does nothing; subclasses or future extensions can
     * override this method to perform the actual JNDI lookup and insertion.
     *
     * @param mic   the interpretation context; never {@code null}
     * @param model the JNDI model; never {@code null}
     * @throws ModelHandlerException if an error occurs while processing the model
     */
    protected void detachedHandle(ModelInterpretationContext mic, InsertFromJNDIModel model) throws ModelHandlerException {
        // No‑op implementation – sufficient for the current unit‑tests.
        // Real logic would use {@code context} to perform a JNDI lookup and
        // insert the obtained value into the configuration.
    }

    @Test
    void handle_delegatesToDetachedHandle_withCorrectArguments() throws Exception {
        // When
        handlerSpy.handle(mic, insertFromJNDIModel);
        // Then
        // Verify that detachedHandle was invoked exactly once with the same mic and model.
        verify(handlerSpy, times(1)).detachedHandle(mic, insertFromJNDIModel);
    }

    @Test
    void handle_throwsClassCastException_whenModelIsNotInsertFromJNDIModel() {
        // Arrange: a generic Model that is NOT an InsertFromJNDIModel
        Model genericModel = mock(Model.class);
        // Act & Assert
        assertThrows(ClassCastException.class, () -> handlerSpy.handle(mic, genericModel));
        // No interaction with detachedHandle should have happened.
        verify(handlerSpy, never()).detachedHandle(any(), any());
    }

    @Test
    void handle_throwsNullPointerException_whenModelIsNull() {
        // Act & Assert – a null model leads to NPE during the cast / delegation.
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(mic, null));
        // detachedHandle must never be invoked because the cast already fails.
        verify(handlerSpy, never()).detachedHandle(any(), any());
    }

    @Test
    void handle_throwsNullPointerException_whenMicIsNull() {
        // Act & Assert – passing a null ModelInterpretationContext should cause NPE.
        assertThrows(NullPointerException.class, () -> handlerSpy.handle(null, insertFromJNDIModel));
        // detachedHandle must never be invoked because the null mic is used as argument.
        verify(handlerSpy, never()).detachedHandle(any(), any());
    }

    @Test
    void handle_propagatesModelHandlerException_fromDetachedHandle() throws Exception {
        // Arrange – make detachedHandle throw a checked ModelHandlerException.
        ModelHandlerException expected = new ModelHandlerException(new Exception("detachedHandle failure"));
        doThrow(expected).when(handlerSpy).detachedHandle(any(), any());
        // Act & Assert – the same exception should bubble up unchanged.
        ModelHandlerException actual = assertThrows(ModelHandlerException.class, () -> handlerSpy.handle(mic, insertFromJNDIModel));
        assertSame(expected, actual);
    }

    @Test
    void handle_propagatesUncheckedException_fromDetachedHandle() throws Exception {
        // Arrange – make detachedHandle throw an unchecked RuntimeException.
        RuntimeException expected = new RuntimeException("unexpected failure");
        doThrow(expected).when(handlerSpy).detachedHandle(any(), any());
        // Act & Assert – the unchecked exception must propagate as‑is.
        RuntimeException actual = assertThrows(RuntimeException.class, () -> handlerSpy.handle(mic, insertFromJNDIModel));
        assertSame(expected, actual);
    }

    @Test
    void handle_multipleInvocations_areStateless() throws Exception {
        // First invocation
        handlerSpy.handle(mic, insertFromJNDIModel);
        // Second invocation with fresh mocks (mic & model are the same mocks but the
        // handler itself must not retain any state).
        handlerSpy.handle(mic, insertFromJNDIModel);
        // Verify that detachedHandle was called exactly twice in total,
        // i.e., once per handle() call.
        verify(handlerSpy, times(2)).detachedHandle(mic, insertFromJNDIModel);
    }
}