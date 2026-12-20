package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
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
        // Arrange – a ThenModelHandler (needs a Context) and a mock
        // ModelInterpretationContext
        // --------------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        ThenModelHandler handler = new ThenModelHandler(context);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // --------------------------------------------------------------------
        // Scenario 1 – the enclosing IfModel is in the TRUE branch.
        // The handler must push the ThenModel onto the context stack.
        // --------------------------------------------------------------------
        IfModel ifTrue = Mockito.mock(IfModel.class);
        // obtain the enum constant by name – works for any enum that defines "TRUE"
        IfModel.BranchState trueState = Enum.valueOf(IfModel.BranchState.class, "TRUE");
        Mockito.when(ifTrue.getBranchState()).thenReturn(trueState);
        Mockito.when(mic.peekObject()).thenReturn(ifTrue);

        ThenModel thenModel = new ThenModel(); // concrete model instance
        handler.handle(mic, thenModel);

        // Verify that the ThenModel was pushed and no error was recorded.
        Mockito.verify(mic).pushObject(thenModel);
        // The current API records errors via addError(String) (or similar). Verify none.
        Mockito.verify(mic, Mockito.never())
               .addError(Mockito.anyString());

        // Reset the mock to isolate the next scenario.
        Mockito.reset(mic);

        // --------------------------------------------------------------------
        // Scenario 2 – the enclosing IfModel is in the FALSE branch.
        // The handler must *not* push the ThenModel.
        // --------------------------------------------------------------------
        IfModel ifFalse = Mockito.mock(IfModel.class);
        // obtain the enum constant by name – works for any enum that defines "FALSE"
        IfModel.BranchState falseState = Enum.valueOf(IfModel.BranchState.class, "FALSE");
        Mockito.when(ifFalse.getBranchState()).thenReturn(falseState);
        Mockito.when(mic.peekObject()).thenReturn(ifFalse);

        handler.handle(mic, thenModel);

        // Verify that nothing was pushed and no error was recorded.
        Mockito.verify(mic, Mockito.never()).pushObject(Mockito.any());
        Mockito.verify(mic, Mockito.never())
               .addError(Mockito.anyString());
    }
}
