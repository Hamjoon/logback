package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_end_3_SBTest {

    @Test
    public void testEnd() throws ActionException, NoSuchFieldException, IllegalAccessException {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);

        // Mock the implicit model that will be on the internal stack
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        // The same instance must be returned by popModel()
        when(ctx.popModel()).thenReturn(implicitModel);

        // Mock a parent model that will receive the implicit model as a sub‑model
        Model parentModel = mock(Model.class);
        when(ctx.peekModel()).thenReturn(parentModel);

        // Create a real instance of the action and spy on it to capture addError/addWarn calls
        ImplicitModelAction action = spy(new ImplicitModelAction());

        // Use reflection to push the implicit model onto the private stack field
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) stackField.get(action);
        stack.push(implicitModel);
        // ---------------------------------------------------------------------

        // ----- Act -----------------------------------------------------------
        action.end(ctx, "anyName");
        // ---------------------------------------------------------------------

        // ----- Assert --------------------------------------------------------
        // 1. The implicit model should have been added to the parent model
        verify(parentModel, times(1)).addSubModel(implicitModel);

        // 2. The internal stack must be empty after the call
        assertTrue("currentImplicitModelStack should be empty after end()", stack.isEmpty());

        // 3. No error or warning should have been logged
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());
        verify(action, never()).addWarn(eq(ErrorCodes.PARENT_MODEL_NOT_FOUND));
        verify(action, never()).addWarn(eq(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));

        // 4. Interaction order: popModel, peekModel, addSubModel, then stack pop
        InOrder inOrder = inOrder(ctx, parentModel);
        inOrder.verify(ctx).popModel();
        inOrder.verify(ctx).peekModel();
        inOrder.verify(parentModel).addSubModel(implicitModel);
        // ---------------------------------------------------------------------
    }
}
