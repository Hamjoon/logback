package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_begin_Test {

    // -------------------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext ctx;

    @Mock
    Attributes attrs;

    @Mock
    Model mockCurrentModel;

    @Mock
    Model mockParentModel;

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

    @Test
    void begin_whenPreconditionsFail_setsInErrorTrueAndExitsEarly() throws ActionException {
        // Arrange: an action that reports pre‑condition failure
        TestAction action = new TestAction(null, false);
        // No need to stub ctx because the method should return before touching it
        // Act
        action.begin(ctx, "someTag", attrs);
        // Assert
        assertTrue(action.inError, "inError should be true when pre‑conditions are not satisfied");
        assertNull(action.currentModel, "currentModel must remain null on pre‑condition failure");
        assertNull(action.parentModel, "parentModel must remain null on pre‑condition failure");
        // Verify that the context was not used
        verifyNoInteractions(ctx);
    }

    @Test
    void begin_whenPreconditionsPass_andStackEmpty_setsCurrentModelAndPushes() throws ActionException {
        // Arrange
        when(ctx.isModelStackEmpty()).thenReturn(true);
        TestAction action = new TestAction(mockCurrentModel, true);
        // Act
        action.begin(ctx, "testTag", attrs);
        // Assert
        assertFalse(action.inError, "inError should be false when pre‑conditions are satisfied");
        assertSame(mockCurrentModel, action.currentModel, "currentModel should be the model returned by buildCurrentModel");
        assertNull(action.parentModel, "parentModel should be null when the model stack is empty");
        // Verify interactions with the model (only tag is set – line number handling is not part of the API here)
        verify(mockCurrentModel).setTag("testTag");
        // Verify interaction with the context
        verify(ctx).isModelStackEmpty();
        verify(ctx).pushModel(mockCurrentModel);
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void begin_whenPreconditionsPass_andStackNotEmpty_setsParentModelAndPushes() throws ActionException {
        // Arrange
        when(ctx.isModelStackEmpty()).thenReturn(false);
        when(ctx.peekModel()).thenReturn(mockParentModel);
        TestAction action = new TestAction(mockCurrentModel, true);
        // Act
        action.begin(ctx, "nonEmptyStackTag", attrs);
        // Assert
        assertFalse(action.inError, "inError should be false when pre‑conditions are satisfied");
        assertSame(mockCurrentModel, action.currentModel, "currentModel should be the model returned by buildCurrentModel");
        assertSame(mockParentModel, action.parentModel, "parentModel should be the model on top of the stack");
        // Verify model configuration
        verify(mockCurrentModel).setTag("nonEmptyStackTag");
        // Verify context interaction
        verify(ctx).isModelStackEmpty();
        verify(ctx).peekModel();
        verify(ctx).pushModel(mockCurrentModel);
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void begin_whenBuildCurrentModelReturnsNull_throwsNullPointerException() {
        // Arrange: pre‑conditions succeed but the model is null
        TestAction action = new TestAction(null, true);
        when(ctx.isModelStackEmpty()).thenReturn(true);
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> action.begin(ctx, "nullModelTag", attrs), "Expected NullPointerException when currentModel is null");
        assertEquals("null", npe.getMessage(), "Exception message should be null (default NPE)");
        // State after exception
        assertFalse(action.inError, "inError should remain false after NPE");
        assertNull(action.currentModel, "currentModel must be null");
        assertNull(action.parentModel, "parentModel must be null");
        // No push should have occurred
        verify(ctx).isModelStackEmpty();
        verifyNoMoreInteractions(ctx);
    }

    @Test
    void begin_whenContextIsNull_throwsNullPointerException() {
        // Arrange: a valid action but a null context
        TestAction action = new TestAction(mockCurrentModel, true);
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> action.begin(null, "anyTag", attrs), "Expected NullPointerException when SaxEventInterpretationContext is null");
        // State after exception
        assertFalse(action.inError, "inError should remain false after NPE");
        assertNull(action.currentModel, "currentModel must be null because execution stopped early");
        assertNull(action.parentModel, "parentModel must be null");
        // No interaction with the mock context (it is null)
        // (nothing to verify)
    }
}
