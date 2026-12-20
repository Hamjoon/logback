package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class IfModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create a real Context and ModelInterpretationContext
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);

        // Create an IfModel with a condition that evaluates to true
        IfModel ifModel = new IfModel();
        ifModel.setCondition("true"); // simple literal condition

        // Use the first enum constant as the branch state (avoids hard‑coding the name)
        IfModel.BranchState branchState = IfModel.BranchState.values()[0];
        ifModel.setBranchState(branchState);

        // The handler under test – it requires a Context in its constructor
        IfModelHandler handler = new IfModelHandler(context);

        // Act: invoke postHandle
        handler.postHandle(mic, ifModel);

        // Assert: the branch state pushed onto the object stack must be the one from the IfModel
        Object top = mic.getObjectStack().peek();
        assertEquals(branchState, top);
    }
}
