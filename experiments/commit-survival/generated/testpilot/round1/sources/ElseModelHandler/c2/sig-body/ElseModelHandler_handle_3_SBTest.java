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
import static org.mockito.Mockito.*;

public class ElseModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // --------------------------------------------------------------------
        // Scenario 1: parent model is NOT an IfModel -> elseModel.markAsSkipped()
        // --------------------------------------------------------------------
        ModelInterpretationContext mic1 = mock(ModelInterpretationContext.class);
        Model nonIfParent = mock(Model.class);
        ElseModel elseModel1 = mock(ElseModel.class);

        when(mic1.peekModel()).thenReturn(nonIfParent);

        ElseModelHandler handler = new ElseModelHandler();
        handler.handle(mic1, elseModel1);

        // verify that markAsSkipped() was called and deepMarkAsSkipped() was NOT called
        verify(elseModel1, times(1)).markAsSkipped();
        verify(elseModel1, never()).deepMarkAsSkipped();

        // --------------------------------------------------------------------
        // Scenario 2: parent is an IfModel but branch state is NOT ELSE_BRANCH
        // -> elseModel.deepMarkAsSkipped()
        // --------------------------------------------------------------------
        ModelInterpretationContext mic2 = mock(ModelInterpretationContext.class);
        IfModel ifParent = mock(IfModel.class);
        ElseModel elseModel2 = mock(ElseModel.class);

        when(mic2.peekModel()).thenReturn(ifParent);
        // Return a branch state different from ELSE_BRANCH (e.g., THEN_BRANCH)
        when(ifParent.getBranchState()).thenReturn(IfModel.BranchState.THEN_BRANCH);

        handler.handle(mic2, elseModel2);

        // verify that deepMarkAsSkipped() was called and markAsSkipped() was NOT called
        verify(elseModel2, times(1)).deepMarkAsSkipped();
        verify(elseModel2, never()).markAsSkipped();
    }
}
