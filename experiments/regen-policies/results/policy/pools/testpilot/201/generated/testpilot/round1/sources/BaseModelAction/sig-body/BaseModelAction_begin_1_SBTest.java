package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BaseModelAction_begin_1_SBTest {

    /**
     * Concrete subclass of {@link BaseModelAction} that allows us to control the
     * abstract behaviour and to expose the protected state for assertions.
     */
    private static class TestAction extends BaseModelAction {
        private boolean preconditionsResult = true;
        private int lineNumber = 0;

        /** Allows the test to decide whether {@link #validPreconditions} succeeds. */
        void setPreconditionsResult(boolean result) {
            this.preconditionsResult = result;
        }

        /** Allows the test to decide which line number is reported. */
        void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        Model getCurrentModel() {
            return this.currentModel;
        }

        Model getParentModel() {
            return this.parentModel;
        }

        boolean isInError() {
            return this.inError;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
            return preconditionsResult;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                          String name,
                                          Attributes attributes) {
            // Minimal concrete Model implementation sufficient for the test.
            return new Model() {
                // No additional behaviour required.
            };
        }

        @Override
        protected int getLineNumber(SaxEventInterpretationContext context) {
            return lineNumber;
        }
    }

    @Test
    public void testBegin() throws ActionException {
        // --------------------------------------------------------------------
        // Scenario 1 – preconditions succeed, model stack is empty.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctx.isModelStackEmpty()).thenReturn(true);

        TestAction action = new TestAction();
        action.setPreconditionsResult(true);
        action.setLineNumber(42);

        // invoke the method under test
        action.begin(ctx, "myTag", Mockito.mock(Attributes.class));

        // verify state changes
        assertFalse("inError must be false when preconditions succeed", action.isInError());
        assertNotNull("currentModel must be created", action.getCurrentModel());
        assertEquals("Tag must be set on the model", "myTag", action.getCurrentModel().getTag());
        assertEquals("Line number must be set on the model", 42, action.getCurrentModel().getLineNumber());
        assertNull("parentModel must be null when stack is empty", action.getParentModel());

        // verify interaction with the context
        Mockito.verify(ctx, Mockito.times(1)).pushModel(action.getCurrentModel());

        // --------------------------------------------------------------------
        // Scenario 2 – preconditions fail, no model should be pushed and inError set.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx2 = Mockito.mock(SaxEventInterpretationContext.class);
        // No need to stub stack methods because they must not be called.

        TestAction action2 = new TestAction();
        action2.setPreconditionsResult(false); // force failure
        action2.setLineNumber(99); // line number should be ignored

        action2.begin(ctx2, "ignoredTag", Mockito.mock(Attributes.class));

        // Verify that the action recorded the error condition.
        assertTrue("inError must be true when preconditions fail", action2.isInError());

        // No model should have been created/pushed.
        assertNull("currentModel must remain null when preconditions fail", action2.getCurrentModel());
        assertNull("parentModel must remain null when preconditions fail", action2.getParentModel());

        // Ensure that pushModel was never invoked.
        Mockito.verify(ctx2, Mockito.never()).pushModel(Mockito.any(Model.class));
        // Also ensure that the stack‑inspection methods were never called.
        Mockito.verify(ctx2, Mockito.never()).isModelStackEmpty();
        Mockito.verify(ctx2, Mockito.never()).peekModel();
    }
}
