package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class ThenModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Mocks
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        ThenModel thenModel = mock(ThenModel.class);
        IfModel ifModel = mock(IfModel.class);

        // Mic behaviour: stack not empty and parent is an IfModel
        when(mic.isModelStackEmpty()).thenReturn(false);
        when(mic.peekModel()).thenReturn(ifModel);

        // IfModel branch state is NOT IF_BRANCH (use a different enum constant)
        // Assuming the enum has a value ELSE_BRANCH; if not, any value different from IF_BRANCH works.
        when(ifModel.getBranchState()).thenReturn(IfModel.BranchState.ELSE_BRANCH);

        // Spy on the handler to be able to verify protected addError calls
        ThenModelHandler handler = Mockito.spy(new ThenModelHandler());

        // Execute
        handler.handle(mic, thenModel);

        // Verify that deepMarkAsSkipped is invoked because the branch state is not IF_BRANCH
        verify(thenModel, times(1)).deepMarkAsSkipped();

        // Verify that markAsSkipped is NOT invoked (the else‑branch path should not call it)
        verify(thenModel, never()).markAsSkipped();

        // Verify that no error was added (the code path we exercised does not call addError)
        verify(handler, never()).addError(Mockito.anyString());
    }
}
