package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

public class ImplicitModelAction_end_3_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange – create a mock interpretation context and the objects it should return
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        ImplicitModel implicitModel = new ImplicitModel();               // the object that should be on the stack
        Model model = Mockito.mock(Model.class);                         // the current model held by the context

        // The action expects the top‑most object on the stack to be an ImplicitModel
        Mockito.when(ic.peekObject()).thenReturn(implicitModel);
        // When the action pops the object it should receive the same instance
        Mockito.when(ic.popObject()).thenReturn(implicitModel);
        // The action will retrieve the current model from the context; we provide a mock to avoid NPE
        Mockito.when(ic.getModel()).thenReturn(model);

        // Act – invoke the method under test
        ImplicitModelAction action = new ImplicitModelAction();
        action.end(ic, "implicitModel");

        // Assert – verify the expected interactions
        // The object must have been popped exactly once
        Mockito.verify(ic, Mockito.times(1)).popObject();
        // The model should have been informed about the implicit model
        Mockito.verify(model, Mockito.times(1)).setImplicitModel(implicitModel);
    }
}
