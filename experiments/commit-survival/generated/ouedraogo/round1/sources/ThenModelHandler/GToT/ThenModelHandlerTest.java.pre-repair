package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ThenModelHandler}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (constructor, {@code makeInstance}, {@code handle})</li>
 *   <li>Protected {@code getSupportedModelClass} via reflection</li>
 *   <li>Typical usage as well as edge‑case / error paths</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects from the
 * public API provided in the task description.
 */
public class ThenModelHandlerTest {

    /**
     * Helper to create a {@link ModelInterpretationContext} without needing a real
     * {@link Context}. The {@code Context} argument may be {@code null} because
     * {@code ThenModelHandler.handle(..)} does not touch the context.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void constructor_createsInstance() {
        ThenModelHandler handler = new ThenModelHandler(null);
        assertNotNull("Handler should be created", handler);
    }

    @Test
    public void makeInstance_returnsThenModelHandler() {
        ModelHandlerBase handler = ThenModelHandler.makeInstance(null, null);
        assertTrue("Factory should return a ThenModelHandler",
                handler instanceof ThenModelHandler);
    }

    @Test
    public void getSupportedModelClass_returnsThenModelClass() throws Exception {
        ThenModelHandler handler = new ThenModelHandler(null);
        // The method is protected; use reflection to invoke it.
        Method m = ThenModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ThenModel> clazz = (Class<ThenModel>) m.invoke(handler);
        assertEquals("Supported model class must be ThenModel",
                ThenModel.class, clazz);
    }

    @Test
    public void handle_whenModelStackEmpty_marksThenModelSkipped() throws Exception {
        ModelInterpretationContext mic = createMic();
        ThenModel thenModel = new ThenModel();

        // Ensure the stack is empty
        assertTrue("Model stack must be empty for this test", mic.isModelStackEmpty());

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped", thenModel.isSkipped());
        // The error code is added via addError; we cannot inspect the StatusManager
        // without a concrete Context, but the skip flag confirms the error path.
    }

    @Test
    public void handle_whenParentNotIfModel_marksThenModelSkipped() throws Exception {
        ModelInterpretationContext mic = createMic();
        ThenModel thenModel = new ThenModel();

        // Push a generic Model (not an IfModel) onto the stack
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not IfModel",
                thenModel.isSkipped());
    }

    @Test
    public void handle_whenIfModelBranchStateElse_deepMarksThenModelSkipped() throws Exception {
        ModelInterpretationContext mic = createMic();
        ThenModel thenModel = new ThenModel();

        // Prepare an IfModel with branch state ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        // deepMarkAsSkipped also results in the model being marked as skipped
        assertTrue("ThenModel should be deep‑marked as skipped when IF branch not active",
                thenModel.isSkipped());
    }

    @Test
    public void handle_whenIfModelBranchStateIf_doesNotSkipThenModel() throws Exception {
        ModelInterpretationContext mic = createMic();
        ThenModel thenModel = new ThenModel();

        // Prepare an IfModel with branch state IF_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, thenModel);

        assertFalse("ThenModel should NOT be skipped when IF branch is active",
                thenModel.isSkipped());
    }

    @Test
    public void handle_multipleScenarios_sequentialCallsRespectStack() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Scenario 1: empty stack – should skip
        ThenModel then1 = new ThenModel();
        ThenModelHandler handler = new ThenModelHandler(null);
        handler.handle(mic, then1);
        assertTrue(then1.isSkipped());

        // Scenario 2: push non‑IfModel – should skip
        ThenModel then2 = new ThenModel();
        mic.pushModel(new Model()); // generic parent
        handler.handle(mic, then2);
        assertTrue(then2.isSkipped());
        mic.popModel(); // clean stack for next scenario

        // Scenario 3: IF_BRANCH – should NOT skip
        ThenModel then3 = new ThenModel();
        IfModel ifModelIf = new IfModel();
        ifModelIf.setBranchState(IfModel.BranchState.IF_BRANCH);
        mic.pushModel(ifModelIf);
        handler.handle(mic, then3);
        assertFalse(then3.isSkipped());
        mic.popModel();

        // Scenario 4: ELSE_BRANCH – should deep‑skip
        ThenModel then4 = new ThenModel();
        IfModel ifModelElse = new IfModel();
        ifModelElse.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        mic.pushModel(ifModelElse);
        handler.handle(mic, then4);
        assertTrue(then4.isSkipped());
    }
}
