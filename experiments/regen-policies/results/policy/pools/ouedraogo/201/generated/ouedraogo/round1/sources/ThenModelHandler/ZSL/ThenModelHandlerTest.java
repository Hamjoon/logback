package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Helper that creates a {@link ModelInterpretationContext} with a mocked {@link Context}
     * and a mocked {@link StatusManager}. The mocks are lenient – they merely avoid NPEs
     * when {@link ModelHandlerBase} calls {@code addError(...)}.
     */
    private ModelInterpretationContext createMic() {
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        return new ModelInterpretationContext(mockContext);
    }

    @Test
    public void testMakeInstanceReturnsThenModelHandler() {
        ModelInterpretationContext mic = createMic();
        ModelHandlerBase handler = ThenModelHandler.makeInstance(Mockito.mock(Context.class), mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ThenModelHandler);
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic(); // stack is empty
        ThenModel thenModel = new ThenModel();

        // pre‑condition
        assertFalse(thenModel.isSkipped());

        ThenModelHandler handler = new ThenModelHandler(Mockito.mock(Context.class));
        handler.handle(mic, thenModel);

        // thenModel must be marked as skipped
        assertTrue("ThenModel should be marked as skipped when model stack is empty", thenModel.isSkipped());
        // The model stack must still be empty
        assertTrue(mic.isModelStackEmpty());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();
        Model dummyParent = new Model();          // not an IfModel
        ThenModel thenModel = new ThenModel();

        mic.pushModel(dummyParent);               // parent on the stack
        assertFalse(mic.isModelStackEmpty());

        ThenModelHandler handler = new ThenModelHandler(Mockito.mock(Context.class));
        handler.handle(mic, thenModel);

        // The thenModel must be marked as skipped because the parent type is unexpected
        assertTrue("ThenModel should be marked as skipped when parent is not an IfModel", thenModel.isSkipped());

        // The stack should remain unchanged (the parent is still on top)
        assertEquals("Parent model must remain on the stack", dummyParent, mic.peekModel());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsElse() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        // Simulate that the IF condition evaluated to false → ELSE_BRANCH
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        ThenModel thenModel = new ThenModel();

        mic.pushModel(ifModel);   // push the IfModel as the current parent

        ThenModelHandler handler = new ThenModelHandler(Mockito.mock(Context.class));
        handler.handle(mic, thenModel);

        // In the ELSE_BRANCH the then block must be deep‑skipped
        assertTrue("ThenModel should be deep‑skipped when IF model is not in IF_BRANCH", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsIf() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        // Simulate that the IF condition evaluated to true → IF_BRANCH
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);

        ThenModel thenModel = new ThenModel();

        mic.pushModel(ifModel);   // push the IfModel as the current parent

        ThenModelHandler handler = new ThenModelHandler(Mockito.mock(Context.class));
        handler.handle(mic, thenModel);

        // When the branch state is IF_BRANCH the then block must *not* be skipped
        assertFalse("ThenModel should NOT be skipped when IF_MODEL is in IF_BRANCH", thenModel.isSkipped());
    }
}
