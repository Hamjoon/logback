package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.LoggerContextModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_end_3_STest {

    @Test
    public void testEnd() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // mock the objects that participate in the end() logic
        ImplicitModel implicitModel = mock(ImplicitModel.class);
        LoggerContextModel parentModel = mock(LoggerContextModel.class);
        InterpretationContext ic = mock(InterpretationContext.class);

        // The first peek should return the ImplicitModel that is on top of the stack.
        // After the pop, a second peek should return the parent Model.
        when(ic.peekObject()).thenReturn(implicitModel, parentModel);
        // popObject should return the ImplicitModel that was on the stack.
        when(ic.popObject()).thenReturn(implicitModel);

        // Spy on the action so we can verify that no error was reported.
        ImplicitModelAction action = spy(new ImplicitModelAction());

        // ----- act -----------------------------------------------------------
        action.end(ic, "implicitModel");

        // ----- assert --------------------------------------------------------
        // The parent model must receive the implicit model via addImplicitModel.
        verify(parentModel, times(1)).addImplicitModel(implicitModel);

        // No error should have been added to the action.
        verify(action, never()).addError(anyString());
    }
}
