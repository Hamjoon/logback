package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ElseModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // -------------------------------------------------
        // Scenario 1: the IF condition evaluated to FALSE,
        // so the ELSE block must be processed (pushObject called)
        // -------------------------------------------------
        ModelInterpretationContext micFalse = Mockito.mock(ModelInterpretationContext.class);
        IfModel.BranchState branchStateFalse = Mockito.mock(IfModel.BranchState.class);
        Mockito.when(micFalse.getIfBranchState()).thenReturn(branchStateFalse);
        Mockito.when(branchStateFalse.isConditionTrue()).thenReturn(false);

        ElseModel elseModelFalse = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler();

        handler.handle(micFalse, elseModelFalse);

        // The handler should push the ElseModel onto the context stack
        Mockito.verify(micFalse, Mockito.times(1)).pushObject(elseModelFalse);

        // -------------------------------------------------
        // Scenario 2: the IF condition evaluated to TRUE,
        // so the ELSE block must be ignored (pushObject NOT called)
        // -------------------------------------------------
        ModelInterpretationContext micTrue = Mockito.mock(ModelInterpretationContext.class);
        IfModel.BranchState branchStateTrue = Mockito.mock(IfModel.BranchState.class);
        Mockito.when(micTrue.getIfBranchState()).thenReturn(branchStateTrue);
        Mockito.when(branchStateTrue.isConditionTrue()).thenReturn(true);

        ElseModel elseModelTrue = new ElseModel();

        handler.handle(micTrue, elseModelTrue);

        // The handler must NOT push the ElseModel when the IF condition was true
        Mockito.verify(micTrue, Mockito.never()).pushObject(Mockito.any());
    }
}
