package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_end_3_SBTest {

    @Test
    public void testEnd() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Create the action under test
        ImplicitModelAction action = new ImplicitModelAction();

        // Access the private stack that holds the current implicit models
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> implicitModelStack = (Stack<ImplicitModel>) stackField.get(action);
        assertNotNull("implicitModelStack should be initialised", implicitModelStack);

        // Prepare an implicit model and push it onto the action's stack
        ImplicitModel implicitModel = new ImplicitModel();
        implicitModelStack.push(implicitModel);
        assertEquals(1, implicitModelStack.size());

        // Mock the interpretation context
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);

        // The context should return the same implicit model when popModel() is called
        when(ctx.popModel()).thenReturn(implicitModel);

        // Create a mock parent model that will receive the implicit model as a sub‑model
        Model parentModel = mock(Model.class);
        when(ctx.peekModel()).thenReturn(parentModel);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        action.end(ctx, "anyName");

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the parent model received the implicit model
        verify(parentModel, times(1)).addSubModel(implicitModel);

        // Verify that the stack has been popped (i.e., is now empty)
        assertTrue("implicitModelStack should be empty after end()", implicitModelStack.isEmpty());

        // Verify that no unexpected interactions occurred with the context
        verify(ctx, times(1)).popModel();
        verify(ctx, times(1)).peekModel();
        verifyNoMoreInteractions(ctx);
    }
}
