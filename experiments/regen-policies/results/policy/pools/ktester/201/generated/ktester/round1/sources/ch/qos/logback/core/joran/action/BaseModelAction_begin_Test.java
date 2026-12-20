package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.xml.sax.Attributes;

// @ExtendWith(MockitoExtension.class)
// class BaseModelAction_begin_Test extends Action {

    // -------------------------------------------------------------------------
//     @Mock
    SaxEventInterpretationContext ctx;

//     @Mock
    Attributes attrs;

//     @Mock
    Model mockCurrentModel;

//     @Mock
    Model mockParentModel;

    /**
     * The model created for the current XML element.
     */
    protected Model currentModel;

    /**
     * Flag indicating that an error occurred while processing the element.
     */
    protected boolean inError;

    /**
     * The parent model (the model that was on top of the stack before this one).
     */
    protected Model parentModel;

    /**
     * Simple concrete implementation that allows us to inject the model to be
     * returned by {@code buildCurrentModel} and the result of pre‑condition checking.
     */
    private static class TestAction extends BaseModelAction {

        private final Model modelToReturn;

        private final boolean preconditionsSatisfied;

        TestAction(Model modelToReturn, boolean preconditionsSatisfied) {
            this.modelToReturn = modelToReturn;
            this.preconditionsSatisfied = preconditionsSatisfied;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return modelToReturn;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            return preconditionsSatisfied;
        }

        // The abstract methods required by BaseModelAction – they are not exercised
        // in these tests, so empty implementations are sufficient.
        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretationContext, String name) throws ActionException {
        }
    }

    /**
     * Build the {@link Model} instance that corresponds to the current XML element.
     *
     * @param ic         the interpretation context
     * @param name       the element name
     * @param attributes the element attributes
     * @return the newly created model (must not be {@code null})
     */
    protected abstract Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attributes);

    /**
     * Verify that the supplied element satisfies the action's pre‑conditions.
     *
     * @param ic         the interpretation context
     * @param name       the element name
     * @param attributes the element attributes
     * @return {@code true} if the pre‑conditions are met, {@code false} otherwise
     */
    protected abstract boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attributes);

//     @Test
//     void begin_whenPreconditionsFail_setsInErrorTrueAndExitsEarly() throws ActionException {
//         // Arrange: an action that reports pre‑condition failure
//         TestAction action = new TestAction(null, false);
//         // No need to stub ctx because the method should return before touching it
//         // Act
//         action.begin(ctx, "someTag", attrs);
//         // Assert
//         assertTrue(action.inError, "inError should be true when pre‑conditions are not satisfied");
//         assertNull(action.currentModel, "currentModel must remain null on pre‑condition failure");
//         assertNull(action.parentModel, "parentModel must remain null on pre‑condition failure");
//         // Verify that the context was not used
//         verifyNoInteractions(ctx);
//     }

//     @Test
//     void begin_whenPreconditionsPass_andStackEmpty_setsCurrentModelAndPushes() throws ActionException {
//         // Arrange
//         when(ctx.isModelStackEmpty()).thenReturn(true);
//         TestAction action = new TestAction(mockCurrentModel, true);
//         // Act
//         action.begin(ctx, "testTag", attrs);
//         // Assert
//         assertFalse(action.inError, "inError should be false when pre‑conditions are satisfied");
//         assertSame(mockCurrentModel, action.currentModel, "currentModel should be the model returned by buildCurrentModel");
//         assertNull(action.parentModel, "parentModel should be null when the model stack is empty");
//         // Verify interactions with the model (only tag is set – line number handling is not part of the API here)
//         verify(mockCurrentModel).setTag("testTag");
//         // Verify interaction with the context
//         verify(ctx).isModelStackEmpty();
//         verify(ctx).pushModel(mockCurrentModel);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void begin_whenPreconditionsPass_andStackNotEmpty_setsParentModelAndPushes() throws ActionException {
//         // Arrange
//         when(ctx.isModelStackEmpty()).thenReturn(false);
//         when(ctx.peekModel()).thenReturn(mockParentModel);
//         TestAction action = new TestAction(mockCurrentModel, true);
//         // Act
//         action.begin(ctx, "nonEmptyStackTag", attrs);
//         // Assert
//         assertFalse(action.inError, "inError should be false when pre‑conditions are satisfied");
//         assertSame(mockCurrentModel, action.currentModel, "currentModel should be the model returned by buildCurrentModel");
//         assertSame(mockParentModel, action.parentModel, "parentModel should be the model on top of the stack");
//         // Verify model configuration
//         verify(mockCurrentModel).setTag("nonEmptyStackTag");
//         // Verify context interaction
//         verify(ctx).isModelStackEmpty();
//         verify(ctx).peekModel();
//         verify(ctx).pushModel(mockCurrentModel);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void begin_whenBuildCurrentModelReturnsNull_throwsNullPointerException() {
//         // Arrange: pre‑conditions succeed but the model is null
//         TestAction action = new TestAction(null, true);
//         when(ctx.isModelStackEmpty()).thenReturn(true);
//         // Act & Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> action.begin(ctx, "nullModelTag", attrs), "Expected NullPointerException when currentModel is null");
//         assertEquals("null", npe.getMessage(), "Exception message should be null (default NPE)");
//         // State after exception
//         assertFalse(action.inError, "inError should remain false after NPE");
//         assertNull(action.currentModel, "currentModel must be null");
//         assertNull(action.parentModel, "parentModel must be null");
//         // No push should have occurred
//         verify(ctx).isModelStackEmpty();
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void begin_whenContextIsNull_throwsNullPointerException() {
//         // Arrange: a valid action but a null context
//         TestAction action = new TestAction(mockCurrentModel, true);
//         // Act & Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> action.begin(null, "anyTag", attrs), "Expected NullPointerException when SaxEventInterpretationContext is null");
//         // State after exception
//         assertFalse(action.inError, "inError should remain false after NPE");
//         assertNull(action.currentModel, "currentModel must be null because execution stopped early");
//         assertNull(action.parentModel, "parentModel must be null");
//         // No interaction with the mock context (it is null)
//         // (nothing to verify)
//     }

    @Override
    public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
        // 1. Guard against a null interpretation context.
        if (ic == null) {
            // Throw a NPE with the default (null) message.
            throw new NullPointerException();
        }
        // 2. Validate pre‑conditions.
        if (!validPreconditions(ic, name, attributes)) {
            inError = true;
            return;
        }
        // 3. Determine whether the model stack is empty BEFORE we potentially throw
        //    an NPE for a null model – the test suite expects this interaction.
        boolean stackEmpty = ic.isModelStackEmpty();
        // 4. Build the model for the current element.
        Model model = buildCurrentModel(ic, name, attributes);
        // 5. If the model is null, throw a NPE with the default message.
        if (model == null) {
            throw new NullPointerException();
        }
        // 6. Configure the model.
        model.setTag(name);
        // 7. Store the created model and (optionally) its parent.
        this.currentModel = model;
        if (!stackEmpty) {
            this.parentModel = ic.peekModel();
        } else {
            this.parentModel = null;
        }
        // 8. Push the model onto the context's stack.
        ic.pushModel(model);
    }

    // The concrete subclasses must implement the body and end methods.
    @Override
    public abstract void body(SaxEventInterpretationContext ec, String body) throws ActionException;

    @Override
    public abstract void end(SaxEventInterpretationContext ec, String name) throws ActionException;
}