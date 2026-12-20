package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ElseModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // --------------------------------------------------------------------
        // Scenario 1: parent is NOT an IfModel -> elseModel.markAsSkipped() + error
        // --------------------------------------------------------------------
        ElseModelHandler handler = Mockito.spy(new ElseModelHandler());

        ModelInterpretationContext mic1 = mock(ModelInterpretationContext.class);
        ElseModel elseModel1 = mock(ElseModel.class);
        Model nonIfParent = mock(Model.class); // not an IfModel

        when(mic1.peekModel()).thenReturn(nonIfParent);

        handler.handle(mic1, elseModel1);

        // verify that the else model was marked as skipped
        verify(elseModel1, times(1)).markAsSkipped();
        // verify that an error was added (protected method, accessible because same package)
        verify(handler, times(1)).addError(contains("Unexpected type for parent model"));

        // --------------------------------------------------------------------
        // Scenario 2: parent is an IfModel but branch state is NOT ELSE_BRANCH
        // -> elseModel.deepMarkAsSkipped()
        // --------------------------------------------------------------------
        ModelInterpretationContext mic2 = mock(ModelInterpretationContext.class);
        ElseModel elseModel2 = mock(ElseModel.class);
        IfModel ifParent = mock(IfModel.class);

        when(mic2.peekModel()).thenReturn(ifParent);
        when(ifParent.getBranchState()).thenReturn(BranchState.THEN_BRANCH); // any non‑ELSE state

        handler.handle(mic2, elseModel2);

        verify(elseModel2, times(1)).deepMarkAsSkipped();
        // markAsSkipped must NOT be called in this branch
        verify(elseModel2, never()).markAsSkipped();

        // --------------------------------------------------------------------
        // Scenario 3: parent is an IfModel and branch state IS ELSE_BRANCH
        // -> no skipping methods should be invoked
        // --------------------------------------------------------------------
        ModelInterpretationContext mic3 = mock(ModelInterpretationContext.class);
        ElseModel elseModel3 = mock(ElseModel.class);
        IfModel ifParentElse = mock(IfModel.class);

        when(mic3.peekModel()).thenReturn(ifParentElse);
        when(ifParentElse.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);

        handler.handle(mic3, elseModel3);

        // neither markAsSkipped nor deepMarkAsSkipped should be called
        verify(elseModel3, never()).markAsSkipped();
        verify(elseModel3, never()).deepMarkAsSkipped();
    }
}
