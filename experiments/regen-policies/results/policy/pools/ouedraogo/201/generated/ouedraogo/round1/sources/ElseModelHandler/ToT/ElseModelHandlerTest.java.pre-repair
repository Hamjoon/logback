package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /**
     * Helper that creates a ModelInterpretationContext with a {@code null} Context.
     * The real {@code ElseModelHandler} does not depend on the Context for the
     * logic we are testing, therefore a {@code null} Context is sufficient.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        ElseModelHandler handler = (ElseModelHandler) ElseModelHandler.makeInstance(null, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        ElseModelHandler handler = new ElseModelHandler(null);
        assertEquals(ElseModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = createMic();
        Model wrongParent = new Model();               // not an IfModel
        mic.pushModel(wrongParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // The handler should have marked the ElseModel as skipped.
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel", elseModel.isSkipped());

        // The parent model on the stack should remain unchanged.
        assertSame("Parent model on stack must be unchanged", wrongParent, mic.peekModel());
    }

    @Test
    public void testHandleWhenParentIfModelAndBranchStateIsElseBranch() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // When the parent IfModel is already in ELSE_BRANCH state, the ElseModel must stay active.
        assertFalse("ElseModel should NOT be marked as skipped when branch state is ELSE_BRANCH", elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIfModelAndBranchStateIsIfBranch() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // The ElseModel must be deep‑marked as skipped because the parent is not in ELSE_BRANCH.
        assertTrue("ElseModel should be marked as skipped when parent branch state is IF_BRANCH", elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIfModelAndBranchStateIsInError() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IN_ERROR);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // Any state other than ELSE_BRANCH causes deepMarkAsSkipped.
        assertTrue("ElseModel should be marked as skipped when parent branch state is IN_ERROR", elseModel.isSkipped());
    }

    @Test
    public void testHandleDoesNotAlterStackWhenParentIsIfModel() throws ModelHandlerException {
        // This test ensures that the handler does not pop or replace the parent model.
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);
        handler.handle(mic, elseModel);

        // The parent model must still be on top of the stack.
        assertSame("Parent IfModel must remain on the stack after handling", ifModel, mic.peekModel());
    }
}
