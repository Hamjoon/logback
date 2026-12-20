package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    private Context context;
    private ModelInterpretationContext mic;
    private ElseModelHandler handler;

    @Before
    public void setUp() {
        // ContextBase is a concrete implementation of the Context interface provided by Logback.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        handler = new ElseModelHandler(context);
    }

    @Test
    public void testMakeInstanceReturnsElseModelHandler() {
        ModelHandlerBase instance = ElseModelHandler.makeInstance(context, mic);
        assertNotNull("Factory method should not return null", instance);
        assertTrue("Factory should return an ElseModelHandler", instance instanceof ElseModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Class<? extends Model> supported = handler.getSupportedModelClass();
        assertEquals("Supported model class must be ElseModel", ElseModel.class, supported);
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        // Push a generic Model (not an IfModel) onto the stack.
        Model genericParent = new Model(); // Model is concrete.
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // The handler should have marked the ElseModel as skipped.
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel", elseModel.isSkipped());

        // Clean up the stack for other tests.
        mic.popModel();
    }

    @Test
    public void testHandleWhenParentIfModelBranchIsNotElse() throws ModelHandlerException {
        // Create an IfModel whose branch state is IF_BRANCH (the default after creation).
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH); // Explicit for clarity.

        mic.pushModel(ifModel);
        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // Since the branch state is not ELSE_BRANCH, the ElseModel must be deep‑marked as skipped.
        assertTrue("ElseModel should be deep‑marked as skipped when branch state is not ELSE_BRANCH",
                elseModel.isSkipped());

        mic.popModel();
    }

    @Test
    public void testHandleWhenParentIfModelBranchIsElse() throws ModelHandlerException {
        // Create an IfModel whose branch state is ELSE_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);

        mic.pushModel(ifModel);
        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // When the branch state is ELSE_BRANCH, the ElseModel must remain un‑skipped.
        assertFalse("ElseModel should NOT be marked as skipped when branch state is ELSE_BRANCH",
                elseModel.isSkipped());

        mic.popModel();
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        // Ensure the model stack is empty (no parent at all).
        assertTrue("Model stack should be empty before handling", mic.isModelStackEmpty());

        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // With no parent, the handler should treat it as an unexpected type and skip the model.
        assertTrue("ElseModel should be marked as skipped when there is no parent model",
                elseModel.isSkipped());
    }
}
