package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ElseModelHandler_handle_3_STest {

    /**
     * Helper that reads a private boolean field from {@link ModelInterpretationContext}.
     */
    private static boolean getIgnoreChildren(ModelInterpretationContext mic) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("ignoreChildren");
        f.setAccessible(true);
        return (boolean) f.get(mic);
    }

    /**
     * Helper that reads the private {@code ifBranchStateStack} field from {@link ModelInterpretationContext}.
     */
    @SuppressWarnings("unchecked")
    private static Stack<IfModel.BranchState> getIfBranchStateStack(ModelInterpretationContext mic) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("ifBranchStateStack");
        f.setAccessible(true);
        return (Stack<IfModel.BranchState>) f.get(mic);
    }

    @Test
    public void testHandle() throws Exception {
        // --------------------------------------------------------------------
        // 1) When the preceding <if> condition evaluated to true the <else>
        //    block must be ignored.
        // --------------------------------------------------------------------
        ModelInterpretationContext micTrue = new ModelInterpretationContext(new ContextBase());
        // push a branch state that records a true condition
        micTrue.pushIfBranchState(IfModel.BranchState.TRUE);

        // ElseModelHandler requires a Context in its constructor
        ElseModelHandler handler = new ElseModelHandler(new ContextBase());
        ElseModel elseModel = new ElseModel(); // the model to be handled

        handler.handle(micTrue, elseModel);

        // the interpreter should now be set to ignore children of <else>
        assertTrue("Children of <else> should be ignored when <if> was true",
                getIgnoreChildren(micTrue));

        // the branch state must have been popped
        assertTrue("If‑branch stack must be empty after handling <else>",
                getIfBranchStateStack(micTrue).isEmpty());

        // --------------------------------------------------------------------
        // 2) When the preceding <if> condition evaluated to false the <else>
        //    block must be processed.
        // --------------------------------------------------------------------
        ModelInterpretationContext micFalse = new ModelInterpretationContext(new ContextBase());
        micFalse.pushIfBranchState(IfModel.BranchState.FALSE);

        handler.handle(micFalse, elseModel);

        // the interpreter should now process children of <else>
        assertFalse("Children of <else> should NOT be ignored when <if> was false",
                getIgnoreChildren(micFalse));

        // the branch state must have been popped
        assertTrue("If‑branch stack must be empty after handling <else>",
                getIfBranchStateStack(micFalse).isEmpty());
    }
}
