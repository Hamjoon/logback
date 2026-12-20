package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;

public class IfModelHandlerTest {

    /**
     * Helper method that creates a fresh {@link ModelInterpretationContext}
     * with a simple {@link ContextBase}.
     */
    private ModelInterpretationContext createMic() {
        Context context = new ContextBase();
        context.setName("test-context");
        return new ModelInterpretationContext(context);
    }

    /**
     * Helper method that creates an {@link IfModel} with the supplied
     * condition string and a dummy line number.
     */
    private IfModel createIfModel(String condition) {
        IfModel ifModel = new IfModel();
        ifModel.setCondition(condition);
        ifModel.setLineNumber(42); // arbitrary non‑zero line number
        return ifModel;
    }

    /**
     * Verify that a simple condition that evaluates to {@code true}
     * results in the {@link IfModel} being put into the {@code IF_BRANCH}
     * state.
     */
    @Test
    public void testHandleTrueCondition() throws Exception {
        // Janino must be present for the script to be compiled.
        Assume.assumeTrue("Janino library not available – skipping test", EnvUtil.isJaninoAvailable());

        ModelInterpretationContext mic = createMic();
        IfModel ifModel = createIfModel("true");
        IfModelHandler handler = new IfModelHandler(mic.getContext());

        handler.handle(mic, ifModel);

        // The model should have been pushed on the stack.
        assertSame("Model stack top should be the IfModel", ifModel, mic.peekModel());

        // The condition evaluated to true → IF_BRANCH.
        assertEquals("BranchState should be IF_BRANCH for true condition",
                BranchState.IF_BRANCH, ifModel.getBranchState());

        // Clean up using postHandle.
        handler.postHandle(mic, ifModel);
        assertTrue("Model stack should be empty after postHandle", mic.isModelStackEmpty());
    }

    /**
     * Verify that a simple condition that evaluates to {@code false}
     * results in the {@link IfModel} being put into the {@code ELSE_BRANCH}
     * state.
     */
    @Test
    public void testHandleFalseCondition() throws Exception {
        Assume.assumeTrue("Janino library not available – skipping test", EnvUtil.isJaninoAvailable());

        ModelInterpretationContext mic = createMic();
        IfModel ifModel = createIfModel("false");
        IfModelHandler handler = new IfModelHandler(mic.getContext());

        handler.handle(mic, ifModel);

        // The condition evaluated to false → ELSE_BRANCH.
        assertEquals("BranchState should be ELSE_BRANCH for false condition",
                BranchState.ELSE_BRANCH, ifModel.getBranchState());

        // Verify stack handling.
        handler.postHandle(mic, ifModel);
        assertTrue("Model stack should be empty after postHandle", mic.isModelStackEmpty());
    }

    /**
     * The handler must reject any condition containing the forbidden
     * {@code new} operator. In this case the model's branch state must
     * remain untouched (null) and the model stays on the stack.
     */
    @Test
    public void testHandleConditionWithNewOperator() throws Exception {
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = createIfModel("new java.lang.Object()");
        IfModelHandler handler = new IfModelHandler(mic.getContext());

        handler.handle(mic, ifModel);

        // No branch state should have been set because the condition is illegal.
        assertNull("BranchState must remain null when 'new' operator is present",
                ifModel.getBranchState());

        // The model should still be on the stack (postHandle will pop it).
        assertSame("Model should be on the stack after handle", ifModel, mic.peekModel());

        // postHandle should clean the stack.
        handler.postHandle(mic, ifModel);
        assertTrue("Model stack should be empty after postHandle", mic.isModelStackEmpty());
    }

    /**
     * When {@link ModelInterpretationContext#popModel()} is not called because
     * the top of the stack is *not* the expected {@link IfModel},
     * the handler must emit a warning and leave the stack untouched.
     * We verify the stack behaviour (the warning itself is sent to the
     * StatusManager, which we do not inspect here).
     */
    @Test
    public void testPostHandleWithMismatchedModel() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Push a dummy model that is *not* the IfModel.
        Model dummy = new Model() {};
        mic.pushModel(dummy);

        // Push the real IfModel afterwards (as would happen in normal handle()).
        IfModel ifModel = createIfModel("true");
        mic.pushModel(ifModel);

        // At this point the top of the stack is the IfModel.
        // We invoke postHandle with a *different* model reference to trigger the warning.
        IfModelHandler handler = new IfModelHandler(mic.getContext());

        // Simulate a mismatched call: pass a new IfModel instance.
        IfModel anotherIfModel = createIfModel("true");
        handler.postHandle(mic, anotherIfModel);

        // The original IfModel should still be on the stack because the handler
        // did not pop it when the top element differed.
        assertSame("The original IfModel must remain on the stack after mismatched postHandle",
                ifModel, mic.peekModel());

        // Clean up the stack for completeness.
        mic.popModel(); // removes the original IfModel
        mic.popModel(); // removes the dummy model
        assertTrue("Stack should be empty after cleanup", mic.isModelStackEmpty());
    }

    /**
     * Ensure that when the condition attribute is missing or empty,
     * the handler does not change the branch state and simply pushes
     * the model onto the stack.
     */
    @Test
    public void testHandleMissingCondition() throws Exception {
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = createIfModel(null); // no condition attribute
        IfModelHandler handler = new IfModelHandler(mic.getContext());

        handler.handle(mic, ifModel);

        // No branch state should be set.
        assertNull("BranchState must be null when condition is missing", ifModel.getBranchState());

        // Model should be on the stack.
        assertSame("Model should be on the stack after handling missing condition",
                ifModel, mic.peekModel());

        handler.postHandle(mic, ifModel);
        assertTrue("Model stack should be empty after postHandle", mic.isModelStackEmpty());
    }
}
