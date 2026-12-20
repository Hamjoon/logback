package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ElseModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // Scenario 1: parent model is NOT an IfModel -> elseModel.markAsSkipped()
        // -----------------------------------------------------------------
        ModelInterpretationContext mic1 = mock(ModelInterpretationContext.class);
        ElseModel elseModel1 = mock(ElseModel.class);
        Model nonIfParent = mock(Model.class); // some random model, not an IfModel

        when(mic1.peekModel()).thenReturn(nonIfParent);

        // ElseModelHandler requires a Context in its constructor
        Context context = mock(Context.class);
        ElseModelHandler handler = new ElseModelHandler(context);

        handler.handle(mic1, elseModel1);

        // verify that markAsSkipped() was called and deepMarkAsSkipped() was NOT called
        verify(elseModel1, times(1)).markAsSkipped();
        verify(elseModel1, never()).deepMarkAsSkipped();

        // -----------------------------------------------------------------
        // Scenario 2: parent is an IfModel but branch state is NOT ELSE_BRANCH
        // -> elseModel.deepMarkAsSkipped()
        // -----------------------------------------------------------------
        ModelInterpretationContext mic2 = mock(ModelInterpretationContext.class);
        ElseModel elseModel2 = mock(ElseModel.class);
        IfModel ifParent = mock(IfModel.class);

        when(mic2.peekModel()).thenReturn(ifParent);
        // simulate a branch state that is NOT ELSE_BRANCH (e.g., IF_BRANCH)
        when(ifParent.getBranchState()).thenReturn(BranchState.IF_BRANCH);

        handler.handle(mic2, elseModel2);

        // verify that deepMarkAsSkipped() was called and markAsSkipped() was NOT called
        verify(elseModel2, times(1)).deepMarkAsSkipped();
        verify(elseModel2, never()).markAsSkipped();

        // -----------------------------------------------------------------
        // Scenario 3: parent is an IfModel with ELSE_BRANCH -> nothing should be skipped
        // -----------------------------------------------------------------
        ModelInterpretationContext mic3 = mock(ModelInterpretationContext.class);
        ElseModel elseModel3 = mock(ElseModel.class);
        IfModel ifParentElse = mock(IfModel.class);

        when(mic3.peekModel()).thenReturn(ifParentElse);
        when(ifParentElse.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);

        handler.handle(mic3, elseModel3);

        // verify that neither skip method was invoked
        verify(elseModel3, never()).markAsSkipped();
        verify(elseModel3, never()).deepMarkAsSkipped();
    }
}
