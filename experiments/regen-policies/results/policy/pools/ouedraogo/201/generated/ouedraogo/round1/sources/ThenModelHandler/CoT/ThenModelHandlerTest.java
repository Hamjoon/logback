package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Helper method to create a ModelInterpretationContext with a null Context.
     * The methods used in the tests (stack handling) do not depend on the
     * underlying Context, therefore a null value is sufficient.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testConstructorAndSupportedModelClass() {
        ThenModelHandler handler = new ThenModelHandler(null);
        assertNotNull(handler);
        assertEquals(ThenModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        ModelInterpretationContext mic = createMic();
        ModelHandlerBase instance = ThenModelHandler.makeInstance(null, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof ThenModelHandler);
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        ModelInterpretationContext mic = createMic(); // stack is empty
        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        // When the stack is empty the handler must mark the ThenModel as skipped
        assertTrue("ThenModel should be marked as skipped when model stack is empty",
                thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws Exception {
        ModelInterpretationContext mic = createMic();
        // push a generic Model (not an IfModel)
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        // The handler should skip the ThenModel because the parent type is unexpected
        assertTrue("ThenModel should be marked as skipped when parent is not an IfModel",
                thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateElse() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Prepare an IfModel whose branch state is ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        // In the ELSE_BRANCH case the handler must deep‑mark the ThenModel as skipped
        assertTrue("ThenModel should be deep‑marked as skipped when IfModel is in ELSE_BRANCH",
                thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIf() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Prepare an IfModel whose branch state is IF_BRANCH (the normal case)
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        // The ThenModel should remain *not* skipped because the IF branch is active
        assertFalse("ThenModel should NOT be marked as skipped when IfModel is in IF_BRANCH",
                thenModel.isSkipped());
    }

    @Test
    public void testHandleWithWrongModelTypeThrowsClassCastException() {
        ModelInterpretationContext mic = createMic();
        // push a valid IfModel so the handler proceeds past the stack checks
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        // Pass a Model that is NOT a ThenModel – the handler casts it internally
        Model notThenModel = new Model();

        ThenModelHandler handler = new ThenModelHandler(null);
        try {
            handler.handle(mic, notThenModel);
            fail("Expected ClassCastException because the model is not a ThenModel");
        } catch (ClassCastException e) {
            // expected outcome
        } catch (ModelHandlerException e) {
            fail("Did not expect ModelHandlerException: " + e.getMessage());
        }
    }
}
