package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImplicitModelAction_end_3_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange ------------------------------------------------------------
        ImplicitModelAction action = new ImplicitModelAction();

        // Mock the interpretation context (the class that actually provides the stack API)
        InterpretationContext ctx = Mockito.mock(InterpretationContext.class);

        // Create a concrete ImplicitModel instance that the action will work with
        ImplicitModel implicitModel = new ImplicitModel();

        // The action expects the model to be on top of the object stack
        Mockito.when(ctx.peekObject()).thenReturn(implicitModel);
        // popObject is called after the model has been processed
        Mockito.when(ctx.popObject()).thenReturn(implicitModel);

        // Act ----------------------------------------------------------------
        action.end(ctx, "implicit");

        // Assert -------------------------------------------------------------
        // The model should be set on the context
        Mockito.verify(ctx).setModel(Mockito.eq(implicitModel));

        // The model should be removed from the object stack
        Mockito.verify(ctx).popObject();
    }
}
