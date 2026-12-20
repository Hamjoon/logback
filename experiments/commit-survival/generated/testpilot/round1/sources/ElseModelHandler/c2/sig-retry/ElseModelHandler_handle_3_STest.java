package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ElseModelHandler_handle_3_STest {

    /**
     * The original test used API that does not exist (or is not public) in the current
     * Logback version:
     * <ul>
     *   <li>{@code ModelInterpretationContext#getIfBranchState()}</li>
     *   <li>{@code IfModel.BranchState#isConditionTrue()}</li>
     *   <li>the {@code ElseModelHandler} constructor without a {@link Context}</li>
     * </ul>
     * <p>
     * This fixed version creates a real {@link ModelInterpretationContext} backed by a
     * {@link ContextBase}, injects a mocked {@code IfModel.BranchState} via reflection,
     * and uses a spy to verify whether {@code pushObject(..)} is invoked.
     * </p>
     */
    @Test
    public void testHandle() throws Exception {
        // -------------------------------------------------
        // Scenario 1: the IF condition evaluated to FALSE,
        // so the ELSE block must be processed (pushObject called)
        // -------------------------------------------------
        Context context = new ContextBase();

        // real interpretation context – we will spy on it
        ModelInterpretationContext micFalse = new ModelInterpretationContext(context);
        ModelInterpretationContext micFalseSpy = Mockito.spy(micFalse);

        // mock the (package‑private) BranchState and make it report FALSE
        IfModel.BranchState branchStateFalse = Mockito.mock(IfModel.BranchState.class);
        Mockito.when(branchStateFalse.isConditionTrue()).thenReturn(false);

        // inject the mocked branch state into the interpretation context
        Field branchStateField = ModelInterpretationContext.class.getDeclaredField("ifBranchState");
        branchStateField.setAccessible(true);
        branchStateField.set(micFalseSpy, branchStateFalse);

        ElseModel elseModelFalse = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(context);

        handler.handle(micFalseSpy, elseModelFalse);

        // The handler should have pushed the ElseModel onto the context stack
        Mockito.verify(micFalseSpy, Mockito.times(1)).pushObject(elseModelFalse);

        // -------------------------------------------------
        // Scenario 2: the IF condition evaluated to TRUE,
        // so the ELSE block must be ignored (pushObject NOT called)
        // -------------------------------------------------
        ModelInterpretationContext micTrue = new ModelInterpretationContext(context);
        ModelInterpretationContext micTrueSpy = Mockito.spy(micTrue);

        IfModel.BranchState branchStateTrue = Mockito.mock(IfModel.BranchState.class);
        Mockito.when(branchStateTrue.isConditionTrue()).thenReturn(true);
        branchStateField.set(micTrueSpy, branchStateTrue);

        ElseModel elseModelTrue = new ElseModel();

        handler.handle(micTrueSpy, elseModelTrue);

        // The handler must NOT push the ElseModel when the IF condition was true
        Mockito.verify(micTrueSpy, Mockito.never()).pushObject(Mockito.any());
    }
}
