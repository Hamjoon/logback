package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // ------------------------------------------------------------
        // Arrange – create the objects that the static factory needs.
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // a real ThenModel instance (the model that the handler will process)
        ThenModel thenModel = new ThenModel();

        // an IfModel whose branch state we can toggle
        IfModel ifModel = new IfModel();
        // the enum BranchState is nested inside IfModel
        // we will first set it to TRUE and later to FALSE
        // (IfModel provides a public setter for the state)
        ifModel.setBranchState(IfModel.BranchState.TRUE);

        // ------------------------------------------------------------
        // Mock the ModelInterpretationContext – the handler only queries
        // two methods: getModel() (the current model) and getIfModel()
        // (the surrounding IfModel).  All other interactions are irrelevant
        // for this test.
        // ------------------------------------------------------------
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getModel()).thenReturn(thenModel);
        Mockito.when(mockIC.getIfModel()).thenReturn(ifModel);

        // ------------------------------------------------------------
        // Act – invoke the static factory with a TRUE branch.
        // ------------------------------------------------------------
        ModelHandlerBase handlerTrue = ThenModelHandler.makeInstance(mockContext, mockIC);

        // ------------------------------------------------------------
        // Assert – a TRUE branch must yield a concrete ThenModelHandler.
        // ------------------------------------------------------------
        assertNotNull("Handler should not be null when branch is TRUE", handlerTrue);
        assertTrue("Handler should be an instance of ThenModelHandler when branch is TRUE",
                handlerTrue instanceof ThenModelHandler);

        // ------------------------------------------------------------
        // Now repeat the test with a FALSE branch.
        // ------------------------------------------------------------
        ifModel.setBranchState(IfModel.BranchState.FALSE);
        // re‑program the mock to return the updated IfModel (same reference, new state)
        Mockito.when(mockIC.getIfModel()).thenReturn(ifModel);

        ModelHandlerBase handlerFalse = ThenModelHandler.makeInstance(mockContext, mockIC);

        // ------------------------------------------------------------
        // Assert – a FALSE branch must NOT return a ThenModelHandler.
        // The implementation returns a generic ModelHandlerBase that simply
        // discards the children, so we only check that the concrete type is
        // different from ThenModelHandler.
        // ------------------------------------------------------------
        assertNotNull("Handler should not be null when branch is FALSE", handlerFalse);
        assertFalse("Handler must NOT be an instance of ThenModelHandler when branch is FALSE",
                handlerFalse instanceof ThenModelHandler);
    }
}
