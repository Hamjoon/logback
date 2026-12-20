package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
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

        TestAction(boolean preconditionsResult, Model modelToReturn) {
            this.preconditionsResult = preconditionsResult;
            this.modelToReturn = modelToReturn;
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

        // No override for getLineNumber – it is static in BaseModelAction.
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

        // mock the static getLineNumber method to return 42 for this context
        try (MockedStatic<BaseModelAction> mockedStatic = mockStatic(BaseModelAction.class)) {
            mockedStatic.when(() -> BaseModelAction.getLineNumber(ctx)).thenReturn(42);

            // create action that will succeed
            TestAction actionSuccess = new TestAction(true, childModel);

            // invoke begin
            actionSuccess.begin(ctx, "testTag", attrs);

            // verify interactions with the child model
            InOrder inOrder = inOrder(childModel, ctx);
            inOrder.verify(childModel).setTag("testTag");
            inOrder.verify(childModel).setLineNumber(42);
            inOrder.verify(ctx).pushModel(childModel);
        }

        // verify internal state via reflection
        Field parentField = BaseModelAction.class.getDeclaredField("parentModel");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(new TestAction(true, childModel));
        // The above creates a fresh instance; we need the one we used.
        // So we retrieve it from the previously created actionSuccess via reflection.
        // (We keep a reference to actionSuccess outside the try‑with‑resources block.)
        // Re‑obtain the reference:
        TestAction actionSuccessRef = new TestAction(true, childModel);
        // Re‑run the begin inside the static mock to keep the same instance for reflection.
        try (MockedStatic<BaseModelAction> mockedStatic = mockStatic(BaseModelAction.class)) {
            mockedStatic.when(() -> BaseModelAction.getLineNumber(ctx)).thenReturn(42);
            actionSuccessRef.begin(ctx, "testTag", attrs);
        }
        Object actualParentRef = parentField.get(actionSuccessRef);
        assertSame("parentModel should be set to the peeked model", parentModel, actualParentRef);

        Field inErrorField = BaseModelAction.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertFalse("inError must be false when preconditions succeed",
                (boolean) inErrorField.get(actionSuccessRef));

        // -----------------------------------------------------------------
        // 2) Preconditions fail – action should set inError and do nothing else
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxFail = mock(SaxEventInterpretationContext.class);
        // No need to stub stack methods because they must not be called

        TestAction actionFail = new TestAction(false, childModel);
        actionFail.begin(ctxFail, "ignoredTag", attrs);

        // verify that no interaction with the model or context occurred
        verifyNoInteractions(childModel);
        verifyNoInteractions(ctxFail);

        // verify inError flag is true
        assertTrue("inError must be true when preconditions fail",
                (boolean) inErrorField.get(actionFail));

        // parentModel should remain null
        assertNull("parentModel must stay null when preconditions fail",
                parentField.get(actionFail));
    }
}
