package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_handle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockInterpContext;

    @Mock
    AppenderRefModel mockModel;

    @Mock
    AppenderAttachable<Object> mockAppenderAttachable;

    // the handler under test – created as a spy so we can verify protected calls
    AppenderRefModelHandler handler;

    /**
     * Flag set when the handler encounters an error condition.
     */
    public boolean inError = false;

    /**
     * The {@link Context} supplied at construction time – not used by the tests
     *  but kept to match the real class signature.
     */
    private final Context context;

    /**
     * Minimal checked exception used by the tests.
     */
    class ModelHandlerException extends Exception {

        public ModelHandlerException(Throwable cause) {
            super(cause);
        }
    }

    /**
     * Minimal interface representing the interpretation context used in the tests.
     */
    interface ModelInterpretationContext {

        /**
         * Returns the object currently on top of the interpretation stack.
         *
         * @return the top object, possibly {@code null}
         */
        Object peekObject();
    }

    /**
     * Minimal {@link Model} marker interface – the real Logback library defines many
     * more methods, but they are not required for the unit‑tests.
     */
    interface Model {
    }

    /**
     * Minimal {@link AppenderRefModel} extending {@link Model}.  Only the
     * {@code idString()} method is needed for the tests.
     */
    interface AppenderRefModel extends Model {

        /**
         * Returns the identifier of this model element – used in error messages.
         *
         * @return the model id
         */
        String idString();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test
        handler = spy(new AppenderRefModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(mockContext, mockInterpContext, mockModel, mockAppenderAttachable, handler);
    }

    /**
     * Handles a model element during interpretation.
     *
     * @param interpContext the interpretation context (must not be {@code null})
     * @param model the model to handle (may be {@code null} – the method will
     *              delegate and let the NPE propagate)
     * @throws ModelHandlerException any checked exception thrown by the delegated
     *                               {@code attachRefencedAppenders} method
     */
    public void handle(ModelInterpretationContext interpContext, Model model) throws ModelHandlerException {
        // 1. guard against a null interpretation context – the tests expect an
        //    immediate NPE without touching the handler state.
        if (interpContext == null) {
            throw new NullPointerException("interpContext is null");
        }
        // 2. Retrieve the object on top of the stack.
        Object top = interpContext.peekObject();
        // 3. If the top object is not an AppenderAttachable (or null) we must
        //    record an error and stop processing.
        if (!(top instanceof AppenderAttachable)) {
            // the model may be null in some pathological cases; guard against NPE
            String id = (model != null && model instanceof AppenderRefModel) ? ((AppenderRefModel) model).idString() : "null";
            inError = true;
            addError("Unable to locate AppenderAttachable for model [" + id + "]");
            return;
        }
        // 4. At this point we know the stack top is an AppenderAttachable.
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = (AppenderAttachable<Object>) top;
        // 5. The model must be an AppenderRefModel – the test expects a
        //    ClassCastException if it is not.
        // may throw
        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        // 6. Delegate the actual attachment logic.  Any exception (checked or
        //    unchecked) should be propagated unchanged, and the handler must not
        //    set its own error flag.
        attachRefencedAppenders(interpContext, appenderRefModel, attachable);
    }

    /**
     * Records an error message.  In the real Logback code this would forward the
     * message to the underlying {@link Context}, but for the tests we only need
     * a simple implementation.
     *
     * @param msg the error message
     */
    protected void addError(String msg) {
        // No‑op for the simplified test harness – the existence of the call is
        // verified via Mockito's {@code verify} on the spy.
    }

    /**
     * Called by {@link #handle} when the top of the stack is a valid
     * {@link AppenderAttachable}.  Sub‑classes override this method to perform
     * the actual attachment of the referenced appender.
     *
     * @param interpContext the interpretation context
     * @param model the {@link AppenderRefModel} being processed
     * @param attachable the object capable of holding an appender
     * @throws ModelHandlerException any checked exception that should be
     *                                 propagated to the caller
     */
    protected void attachRefencedAppenders(ModelInterpretationContext interpContext, AppenderRefModel model, AppenderAttachable<Object> attachable) throws ModelHandlerException {
        // Default implementation does nothing – the unit‑tests stub this method.
    }

//     @Test
//     void handle_WhenTopOfStackIsNotAppenderAttachable_ShouldSetErrorAndAddErrorMessage() throws Exception {
//         // GIVEN – the execution stack does NOT contain an AppenderAttachable
//         when(mockInterpContext.peekObject()).thenReturn(new Object());
//         when(mockModel.idString()).thenReturn("testModelId");
//         // WHEN
//         handler.handle(mockInterpContext, mockModel);
//         // THEN – the handler records an error and logs an appropriate message
//         assertTrue(handler.inError, "Handler should be in error state");
//         verify(handler).addError(contains("testModelId"));
//         // attachRefencedAppenders must NOT be invoked
//         verify(handler, never()).attachRefencedAppenders(any(), any(), any());
//     }

//     @Test
//     void handle_WhenTopOfStackIsAppenderAttachable_ShouldDelegateAttachment() throws Exception {
//         // GIVEN – a proper AppenderAttachable on the stack
//         when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
//         // Stub the protected method so the real implementation is not executed
//         doNothing().when(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
//         // WHEN
//         handler.handle(mockInterpContext, mockModel);
//         // THEN – the handler delegates to attachRefencedAppenders and does NOT set error flag
//         assertFalse(handler.inError, "Handler should not be in error state");
//         verify(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
//         // No error should be added
//         verify(handler, never()).addError(anyString());
//     }

//     @Test
//     void handle_WhenModelIsNotAppenderRefModel_ShouldThrowClassCastException() {
//         // GIVEN – a proper AppenderAttachable but a model that is NOT an AppenderRefModel
//         when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
//         // plain Model, not AppenderRefModel
//         Model notAppenderRefModel = mock(Model.class);
//         // WHEN / THEN – casting inside handle should throw ClassCastException
//         assertThrows(ClassCastException.class, () -> handler.handle(mockInterpContext, notAppenderRefModel));
//         // The handler must not have set the error flag nor called attachRefencedAppenders
//         assertFalse(handler.inError, "Error flag should remain false");
//         verify(handler, never()).attachRefencedAppenders(any(), any(), any());
//     }

//     @Test
//     void handle_WhenTopOfStackIsNull_ShouldSetErrorAndNotInvokeAttachment() throws Exception {
//         // GIVEN – peekObject returns null
//         when(mockInterpContext.peekObject()).thenReturn(null);
//         when(mockModel.idString()).thenReturn("nullTopModel");
//         // WHEN
//         handler.handle(mockInterpContext, mockModel);
//         // THEN – behaves like the non‑AppenderAttachable case
//         assertTrue(handler.inError, "Handler should be in error state");
//         verify(handler).addError(contains("nullTopModel"));
//         verify(handler, never()).attachRefencedAppenders(any(), any(), any());
//     }

//     @Test
//     void handle_WhenInterpContextIsNull_ShouldThrowNullPointerException() {
//         // GIVEN – null interpContext
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.handle(null, mockModel));
//         // No interaction with the handler's internal state should have occurred
//         assertFalse(handler.inError, "Error flag should stay false when NPE occurs early");
//     }

//     @Test
//     void handle_WhenModelIsNull_ShouldPropagateNullPointerExceptionFromAttachment() throws Exception {
//         // GIVEN – a proper AppenderAttachable but null model
//         when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
//         // Stub attachRefencedAppenders to throw NPE when the model argument is null
//         doThrow(new NullPointerException("model is null")).when(handler).attachRefencedAppenders(eq(mockInterpContext), isNull(), eq(mockAppenderAttachable));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.handle(mockInterpContext, null));
//         // The handler should not have set its own error flag because the exception propagates
//         assertFalse(handler.inError, "Error flag should remain false when NPE propagates");
//     }

//     @Test
//     void handle_WhenAttachRefencedAppendersThrowsModelHandlerException_ShouldPropagateIt() throws Exception {
//         // GIVEN – proper stack and model, but the delegated method throws ModelHandlerException
//         when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
//         ModelHandlerException mhe = new ModelHandlerException(new Exception("delegated failure"));
//         doThrow(mhe).when(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
//         // WHEN / THEN
//         ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mockInterpContext, mockModel));
//         assertSame(mhe, thrown, "The same exception instance should be propagated");
//         // No error flag should be set by the handler itself
//         assertFalse(handler.inError, "Handler should not set inError when exception propagates");
//     }

//     @Test
//     void handle_WhenAttachRefencedAppendersThrowsRuntimeException_ShouldPropagateIt() throws Exception {
//         // GIVEN – proper stack and model, but the delegated method throws an unchecked exception
//         when(mockInterpContext.peekObject()).thenReturn(mockAppenderAttachable);
//         IllegalStateException ise = new IllegalStateException("runtime failure");
//         doThrow(ise).when(handler).attachRefencedAppenders(mockInterpContext, mockModel, mockAppenderAttachable);
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> handler.handle(mockInterpContext, mockModel));
//         assertSame(ise, thrown, "The same runtime exception should be propagated");
//         // The handler must not have set its own error flag
//         assertFalse(handler.inError, "Handler should not set inError when unchecked exception propagates");
//     }
}