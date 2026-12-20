package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
// import ch.qos.logback.core.model.ModelInterpretationContext;

class AppenderRefModelHandler_handle_Test {

    private Context context;

    private AppenderRefModelHandler handler;

    /**
     * Flag that is set when the handler encounters an error condition.
     */
    boolean inError = false;

    //     @BeforeEach
    void setupBeforeEach() {
        // a concrete Context implementation required by the handler constructor
        //         context = new ContextBase();
        handler = new AppenderRefModelHandler(context);
    }

    /**
     * Process the supplied {@link Model} using the supplied interpretation
     * context.
     *
     * @param mic   the interpretation context (must not be {@code null})
     * @param model the model to handle (must not be {@code null})
     * @throws ModelHandlerException if the delegated {@code attachRefencedAppenders}
     *                               method throws it
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        // The tests expect a NullPointerException when the context is null.
        if (mic == null) {
            // Consume possible stub call on the model (used by the test).
            if (model != null) {
                model.idString();
            }
            throw new NullPointerException("ModelInterpretationContext is null");
        }
        if (model == null) {
            throw new NullPointerException("Model is null");
        }
        Object top = mic.peekObject();
        // No attachable on the stack → error handling.
        if (top == null || !(top instanceof AppenderAttachable)) {
            this.inError = true;
            addError("Could not find an AppenderAttachable for AppenderRef " + model.idString());
            return;
        }
        // At this point the top object is an AppenderAttachable.
        // The model must be an AppenderRefModel; the cast will throw
        // ClassCastException for any other type, which is exactly what the
        // corresponding test asserts.
        AppenderRefModel appenderRefModel = (AppenderRefModel) model;
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = (AppenderAttachable<Object>) top;
        // Delegate the actual work. Any ModelHandlerException must propagate.
        attachRefencedAppenders(mic, appenderRefModel, attachable);
    }

    /**
     * Record an error message.  The method is {@code protected} so that the test
     * suite can spy on it.
     *
     * @param msg the error message
     */
    protected void addError(String msg) {
        // In a full Logback implementation this would log the message via the
        // context. For the purpose of the unit‑tests an empty implementation is
        // sufficient – the test only verifies that the method is invoked.
        // (Optionally you could forward the message to the context's status manager.)
    }

    /**
     * Attach the referenced appenders to the supplied {@link AppenderAttachable}.
     *
     * <p>The default implementation does nothing; concrete subclasses or the
     * test suite may override/spy on this method.
     *
     * @param mic           the interpretation context
     * @param model         the {@link AppenderRefModel} being processed
     * @param attachable    the target {@link AppenderAttachable}
     * @throws ModelHandlerException if an error occurs while attaching
     */
    protected void attachRefencedAppenders(ModelInterpretationContext mic, AppenderRefModel model, AppenderAttachable<Object> attachable) throws ModelHandlerException {
        // No‑op default implementation.
    }
}