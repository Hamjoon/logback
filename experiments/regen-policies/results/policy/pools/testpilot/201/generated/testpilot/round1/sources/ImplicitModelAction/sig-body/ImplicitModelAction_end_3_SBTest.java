package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ImplicitModelAction_end_3_SBTest {

    /**
     * Tests the successful execution path of {@link ImplicitModelAction#end(SaxEventInterpretationContext, String)}.
     * <p>
     * The method should:
     * <ul>
     *   <li>pop the current {@link ImplicitModel} from its internal stack,</li>
     *   <li>verify that the popped model matches the model returned by {@code interpretationContext.popModel()},</li>
     *   <li>add the implicit model as a sub‑model of the parent model (if any),</li>
     *   <li>and finally remove the implicit model from the internal stack without logging any errors or warnings.</li>
     * </ul>
     */
    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Create a testable subclass that records calls to addError / addWarn.
        TestableImplicitModelAction action = new TestableImplicitModelAction();

        // Access the protected stack field via reflection.
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) stackField.get(action);

        // Prepare the implicit model that will be on the stack.
        ImplicitModel implicitModel = new ImplicitModel();
        stack.push(implicitModel);

        // Mock the interpretation context.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        // The context should return the same model when popModel() is called.
        Mockito.when(ctx.popModel()).thenReturn(implicitModel);
        // Provide a parent model that will receive the implicit model as a sub‑model.
        Model parentModel = Mockito.mock(Model.class);
        Mockito.when(ctx.peekModel()).thenReturn(parentModel);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        action.end(ctx, "someName");

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that the parent model received the implicit model.
        Mockito.verify(parentModel).addSubModel(implicitModel);

        // The internal stack must be empty after a successful end().
        assertTrue("The internal implicit model stack should be empty", stack.isEmpty());

        // No error or warning should have been recorded.
        assertFalse("addError should not have been called", action.errorCalled);
        assertFalse("addWarn should not have been called", action.warnCalled);
    }

    /**
     * A thin wrapper around {@link ImplicitModelAction} that records calls to the
     * protected {@code addError} and {@code addWarn} methods.
     */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        boolean errorCalled = false;
        String errorMessage = null;
        boolean warnCalled = false;
        String warnMessage = null;

        @Override
        protected void addError(String msg) {
            errorCalled = true;
            errorMessage = msg;
        }

        @Override
        protected void addWarn(String msg) {
            warnCalled = true;
            warnMessage = msg;
        }

        @Override
        protected void addWarn(int errorCode) {
            warnCalled = true;
            warnMessage = "code:" + errorCode;
        }
    }
}
