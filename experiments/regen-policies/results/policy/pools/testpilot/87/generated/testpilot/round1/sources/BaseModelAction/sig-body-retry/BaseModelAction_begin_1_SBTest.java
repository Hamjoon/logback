package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_begin_1_SBTest {

    /**
     * Concrete implementation of {@link BaseModelAction} that exposes the protected
     * {@code parentModel}, {@code model} (the current model) and {@code inError}
     * fields for verification.
     */
    private static class TestAction extends BaseModelAction {

        private final Model childModel;

        TestAction(Model childModel) {
            this.childModel = childModel;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
            // Always true for the happy‑path test
            return true;
        }

        @Override
        protected Model buildModel(SaxEventInterpretationContext context,
                                   String name,
                                   Attributes attributes) {
            // The test injects the mock model via the constructor
            return childModel;
        }

        @Override
        protected int getLineNumber(SaxEventInterpretationContext context) {
            // Fixed line number for deterministic verification
            return 123;
        }

        // expose the protected fields for assertions
        Model getParentModel() {
            return this.parentModel;
        }

        Model getCurrentModel() {
            return this.model;
        }

        boolean isInError() {
            return this.inError;
        }
    }

    @Test
    public void testBegin() throws ActionException {
        // Mocks
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);
        Model childModel = mock(Model.class);
        Model parentModel = mock(Model.class);

        // Context behaviour: there is already a model on the stack
        when(ctx.isModelStackEmpty()).thenReturn(false);
        when(ctx.peekModel()).thenReturn(parentModel);
        // pushModel should accept the child model – we just verify the call later
        doNothing().when(ctx).pushModel(childModel);

        // Create the concrete action
        TestAction action = new TestAction(childModel);

        // Execute the method under test
        action.begin(ctx, "testTag", attrs);

        // Verify that the child model received the correct tag and line number
        verify(childModel).setTag("testTag");
        verify(childModel).setLineNumber(123);

        // Verify that the child model was pushed onto the context stack
        verify(ctx).pushModel(childModel);

        // Verify that the parent model was recorded correctly
        assertSame("parentModel should be set from context.peekModel()", parentModel, action.getParentModel());

        // Verify that the current model reference is the child model we supplied
        assertSame("model (currentModel) should be the model returned by buildModel()", childModel, action.getCurrentModel());

        // Ensure that no error flag was set
        assertFalse("inError must be false for successful execution", action.isInError());
    }
}
