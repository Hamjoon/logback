package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // --------------------------------------------------------------------
        // 1) When the preceding <if> condition evaluated to true the <else>
        //    block must be ignored.
        // --------------------------------------------------------------------
        ModelInterpretationContext micTrue = new ModelInterpretationContext(new ContextBase());
        // push a branch state that records a true condition
        micTrue.pushIfBranchState(new IfModel.BranchState(true));

        ElseModelHandler handler = new ElseModelHandler();
        ElseModel elseModel = new ElseModel(); // the model to be handled

        handler.handle(micTrue, elseModel);

        // the interpreter should now be set to ignore children of <else>
        assertTrue("Children of <else> should be ignored when <if> was true", micTrue.isIgnoreChildren());
        // the branch state must have been popped
        assertTrue("If‑branch stack must be empty after handling <else>", micTrue.getIfBranchStateStack().isEmpty());

        // --------------------------------------------------------------------
        // 2) When the preceding <if> condition evaluated to false the <else>
        //    block must be processed.
        // --------------------------------------------------------------------
        ModelInterpretationContext micFalse = new ModelInterpretationContext(new ContextBase());
        micFalse.pushIfBranchState(new IfModel.BranchState(false));

        handler.handle(micFalse, elseModel);

        // the interpreter should now process children of <else>
        assertFalse("Children of <else> should NOT be ignored when <if> was false", micFalse.isIgnoreChildren());
        // the branch state must have been popped
        assertTrue("If‑branch stack must be empty after handling <else>", micFalse.getIfBranchStateStack().isEmpty());
    }
}
