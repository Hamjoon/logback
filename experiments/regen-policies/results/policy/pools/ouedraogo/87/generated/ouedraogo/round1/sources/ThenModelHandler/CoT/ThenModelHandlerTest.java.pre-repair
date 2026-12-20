package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Helper method to create a ThenModelHandler with a {@code null} Context.
     * The Context is not used inside the methods we test, so a null value is sufficient.
     */
    private ThenModelHandler createHandler() {
        return new ThenModelHandler(null);
    }

    /**
     * Helper method to create a ModelInterpretationContext with a {@code null} Context.
     * The stack‑related operations (push/peek) work without needing a real Context.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext((Context) null);
    }

    // -------------------------------------------------------------------------
    //  Public method signatures extracted from ThenModelHandler
    // -------------------------------------------------------------------------
    // public ThenModelHandler(Context context)
    // public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        ThenModelHandler handler = new ThenModelHandler(null);
        assertNotNull("Handler should be instantiated", handler);
    }

    @Test
    public void testMakeInstanceReturnsThenModelHandler() {
        ModelHandlerBase mhb = ThenModelHandler.makeInstance(null, createMic());
        assertTrue("makeInstance should return a ThenModelHandler", mhb instanceof ThenModelHandler);
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        ThenModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic(); // stack is empty
        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when stack is empty", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        ThenModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic();

        // Push a generic Model (not an IfModel) onto the stack
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not an IfModel", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsElse() throws ModelHandlerException {
        ThenModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic();

        // Prepare an IfModel whose branch state is ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        // deepMarkAsSkipped also marks the model as skipped
        assertTrue("ThenModel should be deep‑skipped when IfModel branch state is not IF_BRANCH", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsInError() throws ModelHandlerException {
        ThenModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic();

        // Prepare an IfModel whose branch state is IN_ERROR
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IN_ERROR);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be deep‑skipped when IfModel branch state is IN_ERROR", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsIfBranch() throws ModelHandlerException {
        ThenModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic();

        // Prepare an IfModel whose branch state is IF_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        assertFalse("ThenModel should NOT be skipped when IfModel branch state is IF_BRANCH", thenModel.isSkipped());
    }

    @Test(expected = ClassCastException.class)
    public void testHandleWithWrongModelTypeThrowsClassCastException() throws ModelHandlerException {
        ThenModelHandler handler = createHandler();
        ModelInterpretationContext mic = createMic();

        // Push a proper IfModel so that code reaches the cast
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        // Pass a Model that is NOT a ThenModel – the handler will cast it and fail
        Model notThenModel = new Model();
        handler.handle(mic, notThenModel);
    }
}
