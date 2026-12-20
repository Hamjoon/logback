package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_begin_1_SBTest {

    /**
     * Concrete implementation of {@link BaseModelAction} that allows us to
     * control the abstract behaviour needed for the test.
     */
    private static class TestAction extends BaseModelAction {
        private final boolean preconditionsResult;
        private final Model modelToReturn;
        private final int lineNumber;

        TestAction(boolean preconditionsResult, Model modelToReturn, int lineNumber) {
            this.preconditionsResult = preconditionsResult;
            this.modelToReturn = modelToReturn;
            this.lineNumber = lineNumber;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext context,
                                             String name, Attributes attributes) {
            return preconditionsResult;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                          String name, Attributes attributes) {
            return modelToReturn;
        }

        @Override
        protected int getLineNumber(SaxEventInterpretationContext context) {
            return lineNumber;
        }
    }

    @Test
    public void testBegin() throws Exception {
        // -----------------------------------------------------------------
        // 1) Preconditions succeed, model stack not empty (parent model present)
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);
        Model childModel = mock(Model.class);
        Model parentModel = mock(Model.class);

        // context behaviour
        when(ctx.isModelStackEmpty()).thenReturn(false);
        when(ctx.peekModel()).thenReturn(parentModel);

        // create action that will succeed
        TestAction actionSuccess = new TestAction(true, childModel, 42);

        // invoke begin
        actionSuccess.begin(ctx, "testTag", attrs);

        // verify interactions with the child model
        InOrder inOrder = inOrder(childModel, ctx);
        inOrder.verify(childModel).setTag("testTag");
        inOrder.verify(childModel).setLineNumber(42);
        inOrder.verify(ctx).pushModel(childModel);

        // verify internal state via reflection
        Field parentField = BaseModelAction.class.getDeclaredField("parentModel");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(actionSuccess);
        assertSame("parentModel should be set to the peeked model", parentModel, actualParent);

        Field inErrorField = BaseModelAction.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertFalse("inError must be false when preconditions succeed", (boolean) inErrorField.get(actionSuccess));

        // -----------------------------------------------------------------
        // 2) Preconditions fail – action should set inError and do nothing else
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxFail = mock(SaxEventInterpretationContext.class);
        // No need to stub stack methods because they must not be called

        TestAction actionFail = new TestAction(false, childModel, 99);
        actionFail.begin(ctxFail, "ignoredTag", attrs);

        // verify that no interaction with the model or context occurred
        verifyZeroInteractions(childModel);
        verifyZeroInteractions(ctxFail);

        // verify inError flag is true
        assertTrue("inError must be true when preconditions fail",
                (boolean) inErrorField.get(actionFail));

        // parentModel should remain null
        assertNull("parentModel must stay null when preconditions fail",
                parentField.get(actionFail));
    }
}
