package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ElseModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws ModelHandlerException {
        // Arrange – create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // ElseModelHandler expects an If‑branch state to be present.  Provide a dummy one.
        // IfModel.BranchState is a static inner class, so it can be instantiated directly.
        IfModel.BranchState dummyBranchState = new IfModel.BranchState();
        Mockito.when(mockIc.getIfBranchState()).thenReturn(dummyBranchState);

        // Act – invoke the static factory method
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mockIc);

        // Assert – a non‑null handler of the correct concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);

        // Verify that the interpretation context was consulted for the branch state
        Mockito.verify(mockIc).getIfBranchState();
    }
}
