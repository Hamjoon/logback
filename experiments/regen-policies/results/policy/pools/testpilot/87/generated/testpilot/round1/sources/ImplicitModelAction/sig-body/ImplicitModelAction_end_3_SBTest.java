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
import static org.mockito.Mockito.*;

public class ImplicitModelAction_end_3_SBTest {

    @Test
    public void testEnd() throws ActionException, NoSuchFieldException, IllegalAccessException {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Create a spy of the action so we can verify calls to protected methods
        ImplicitModelAction action = Mockito.spy(new ImplicitModelAction());

        // Obtain the (private) stack that holds the current implicit model.
        // The source snippet uses the name `currentImplicitModelStack`; the real
        // Logback class may use a different name, so we try both.
        Field stackField;
        try {
            stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        } catch (NoSuchFieldException e) {
            stackField = ImplicitModelAction.class.getDeclaredField("implicitModelStack");
        }
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> implicitModelStack = (Stack<Model>) stackField.get(action);
        assertNotNull("implicit model stack should be present", implicitModelStack);

        // Prepare the implicit model that will be pushed onto the stack and also
        // returned by the interpretation context.
        ImplicitModel implicitModel = new ImplicitModel();
        implicitModelStack.push(implicitModel);

        // Mock the interpretation context.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        // popModel must return the same instance that is on the stack.
        when(ctx.popModel()).thenReturn(implicitModel);
        // peekModel must return a parent model (non‑null) to exercise the
        // successful addition branch.
        Model parentModel = mock(Model.class);
        when(ctx.peekModel()).thenReturn(parentModel);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        action.end(ctx, "anyName");

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The parent model should have received the implicit model as a sub‑model.
        verify(parentModel, times(1)).addSubModel(implicitModel);

        // No error or warning should have been logged.
        verify(action, never()).addError(anyString());
        verify(action, never()).addWarn(anyString());

        // The implicit model stack must be empty after the pop.
        assertTrue("implicit model stack should be empty after end()", implicitModelStack.isEmpty());
    }
}
