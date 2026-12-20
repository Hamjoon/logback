package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ThenModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a ThenModelHandler and a mock ModelInterpretationContext
        // --------------------------------------------------------------------
        ThenModelHandler handler = new ThenModelHandler();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // --------------------------------------------------------------------
        // Scenario 1 – the enclosing IfModel is in the TRUE branch.
        // The handler must push the ThenModel onto the context stack.
        // --------------------------------------------------------------------
        IfModel ifTrue = Mockito.mock(IfModel.class);
        Mockito.when(ifTrue.getBranchState()).thenReturn(IfModel.BranchState.TRUE);
        Mockito.when(mic.peekObject()).thenReturn(ifTrue);

        ThenModel thenModel = new ThenModel(); // concrete model instance
        handler.handle(mic, thenModel);

        // Verify that the ThenModel was pushed and no error was recorded.
        Mockito.verify(mic).pushObject(thenModel);
        Mockito.verify(mic, Mockito.never())
               .addModelInterpretationError(Mockito.anyInt(), Mockito.anyString());

        // Reset the mock to isolate the next scenario.
        Mockito.reset(mic);

        // --------------------------------------------------------------------
        // Scenario 2 – the enclosing IfModel is in the FALSE branch.
        // The handler must *not* push the ThenModel.
        // --------------------------------------------------------------------
        IfModel ifFalse = Mockito.mock(IfModel.class);
        Mockito.when(ifFalse.getBranchState()).thenReturn(IfModel.BranchState.FALSE);
        Mockito.when(mic.peekObject()).thenReturn(ifFalse);

        handler.handle(mic, thenModel);

        // Verify that nothing was pushed and no error was recorded.
        Mockito.verify(mic, Mockito.never()).pushObject(Mockito.any());
        Mockito.verify(mic, Mockito.never())
               .addModelInterpretationError(Mockito.anyInt(), Mockito.anyString());
    }
}
