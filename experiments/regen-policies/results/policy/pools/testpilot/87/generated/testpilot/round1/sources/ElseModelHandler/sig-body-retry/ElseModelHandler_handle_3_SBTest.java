package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ElseModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ---------- Scenario 1: parent is NOT an IfModel ----------
        Context ctx1 = mock(Context.class);
        ElseModelHandler handler1 = spy(new ElseModelHandler(ctx1));
        ModelInterpretationContext mic1 = mock(ModelInterpretationContext.class);
        ElseModel elseModel1 = mock(ElseModel.class);
        Model nonIfParent = mock(Model.class); // not an IfModel
        when(mic1.peekModel()).thenReturn(nonIfParent);

        handler1.handle(mic1, elseModel1);

        // should mark as skipped and log an error
        verify(elseModel1, times(1)).markAsSkipped();
        verify(elseModel1, never()).deepMarkAsSkipped();
        verify(handler1, times(1)).addError(argThat((String s) -> s.contains("Unexpected type")));

        // ---------- Scenario 2: parent is IfModel but NOT in ELSE_BRANCH ----------
        Context ctx2 = mock(Context.class);
        ElseModelHandler handler2 = spy(new ElseModelHandler(ctx2));
        ModelInterpretationContext mic2 = mock(ModelInterpretationContext.class);
        ElseModel elseModel2 = mock(ElseModel.class);
        IfModel ifParent2 = mock(IfModel.class);
        when(ifParent2.getBranchState()).thenReturn(BranchState.IF_BRANCH); // any non‑ELSE state
        when(mic2.peekModel()).thenReturn(ifParent2);

        handler2.handle(mic2, elseModel2);

        // should deep‑mark as skipped, no error, no simple markAsSkipped
        verify(elseModel2, times(1)).deepMarkAsSkipped();
        verify(elseModel2, never()).markAsSkipped();
        verify(handler2, never()).addError(anyString());

        // ---------- Scenario 3: parent is IfModel in ELSE_BRANCH ----------
        Context ctx3 = mock(Context.class);
        ElseModelHandler handler3 = spy(new ElseModelHandler(ctx3));
        ModelInterpretationContext mic3 = mock(ModelInterpretationContext.class);
        ElseModel elseModel3 = mock(ElseModel.class);
        IfModel ifParent3 = mock(IfModel.class);
        when(ifParent3.getBranchState()).thenReturn(BranchState.ELSE_BRANCH);
        when(mic3.peekModel()).thenReturn(ifParent3);

        handler3.handle(mic3, elseModel3);

        // should NOT mark as skipped in any way and no error should be added
        verify(elseModel3, never()).deepMarkAsSkipped();
        verify(elseModel3, never()).markAsSkipped();
        verify(handler3, never()).addError(anyString());
    }
}
