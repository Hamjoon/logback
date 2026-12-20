package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Helper to create a ModelInterpretationContext with a {@code null} Context.
     * The {@code null} Context is acceptable because the handler only uses the
     * model stack; it never dereferences the Context.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext((Context) null);
    }

    /**
     * Verify that when the model stack is empty the handler records an error
     * (via {@code addError}) and marks the {@link ThenModel} as skipped.
     */
    @Test
    public void testHandleWhenModelStackEmpty() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(null);
        ModelInterpretationContext mic = newMic();
        ThenModel thenModel = new ThenModel();

        // The stack is empty at this point.
        assertTrue(mic.isModelStackEmpty());

        handler.handle(mic, thenModel);

        // The handler must have marked the thenModel as skipped.
        assertTrue("ThenModel should be marked as skipped when stack is empty", thenModel.isSkipped());
    }

    /**
     * Verify that when the parent model is not an {@link IfModel} the handler
     * adds an error and marks the {@link ThenModel} as skipped.
     */
    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(null);
        ModelInterpretationContext mic = newMic();

        // Push a generic Model (not an IfModel) onto the stack.
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        // The thenModel must be skipped because the parent type is unexpected.
        assertTrue("ThenModel should be marked as skipped when parent is not IfModel", thenModel.isSkipped());
    }

    /**
     * Verify that when the parent is an {@link IfModel} but its branch state is
     * not {@code IF_BRANCH}, the handler invokes {@code deepMarkAsSkipped()} on
     * the {@link ThenModel}.
     */
    @Test
    public void testHandleWhenIfModelBranchStateNotIfBranch() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(null);
        ModelInterpretationContext mic = newMic();

        // Create an IfModel whose branch state is ELSE_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        // deepMarkAsSkipped() also marks the model as skipped.
        assertTrue("ThenModel should be deep‑skipped when IfModel is not in IF_BRANCH", thenModel.isSkipped());
    }

    /**
     * Verify the normal (non‑error) path: the parent is an {@link IfModel}
     * whose branch state is {@code IF_BRANCH}. In this case the handler must
     * leave the {@link ThenModel} untouched (i.e. not skipped).
     */
    @Test
    public void testHandleWhenIfModelBranchStateIfBranch() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(null);
        ModelInterpretationContext mic = newMic();

        // Create an IfModel with the correct branch state.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        // The thenModel must remain unskipped.
        assertFalse("ThenModel should NOT be skipped when IfModel is in IF_BRANCH", thenModel.isSkipped());
    }

    /**
     * Additional sanity test: after a successful handling the model stack
     * must remain unchanged (the handler does not pop the parent model).
     */
    @Test
    public void testModelStackUnchangedAfterHandle() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(null);
        ModelInterpretationContext mic = newMic();

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        // The parent model should still be on top of the stack.
        assertSame("Parent IfModel should still be on the stack after handling",
                ifModel, mic.peekModel());
    }
}
