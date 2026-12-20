package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * A tiny helper that overrides {@code addError} so we can capture error messages
     * without needing a real {@link Context} or {@link ch.qos.logback.core.spi.StatusManager}.
     */
    private static class TestableThenModelHandler extends ThenModelHandler {
        private final List<String> errorMessages = new ArrayList<>();

        public TestableThenModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " - " + ex);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /**
     * Utility method to create a {@link ModelInterpretationContext}
     * with a {@code null} context – the context is not used by the
     * code paths we are testing.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(null);
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic(); // empty stack
        ThenModel thenModel = new ThenModel();
        TestableThenModelHandler handler = new TestableThenModelHandler(null);

        // Act
        handler.handle(mic, thenModel);

        // Assert
        assertTrue("ThenModel should be marked as skipped when the stack is empty", thenModel.isSkipped());
        assertFalse("No additional errors should be recorded besides the expected one",
                handler.getErrorMessages().isEmpty());
        assertTrue("The recorded error should contain the specific error code",
                handler.getErrorMessages().get(0).contains(String.valueOf(ch.qos.logback.core.spi.ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK)));
    }

    @Test
    public void testHandleWithUnexpectedParentModel() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        Model unexpectedParent = new Model(); // plain Model, not an IfModel
        mic.pushModel(unexpectedParent);

        ThenModel thenModel = new ThenModel();
        TestableThenModelHandler handler = new TestableThenModelHandler(null);

        // Act
        handler.handle(mic, thenModel);

        // Assert
        assertTrue("ThenModel should be marked as skipped when parent is not an IfModel", thenModel.isSkipped());
        assertFalse("An error message should be recorded for unexpected parent type", handler.getErrorMessages().isEmpty());
        assertTrue("Error message should mention 'Unexpected type for parent model'",
                handler.getErrorMessages().get(0).contains("Unexpected type for parent model"));
    }

    @Test
    public void testHandleIfBranchStateNotIfBranch() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        // Set a branch state that is *not* IF_BRANCH (e.g., ELSE_BRANCH)
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();
        TestableThenModelHandler handler = new TestableThenModelHandler(null);

        // Act
        handler.handle(mic, thenModel);

        // Assert
        assertTrue("ThenModel should be deep‑marked as skipped when branch state is not IF_BRANCH",
                thenModel.isSkipped());
        assertTrue("No error should be recorded for this branch‑state path", handler.getErrorMessages().isEmpty());
    }

    @Test
    public void testHandleIfBranchStateIsIfBranch() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();
        TestableThenModelHandler handler = new TestableThenModelHandler(null);

        // Act
        handler.handle(mic, thenModel);

        // Assert
        assertFalse("ThenModel should NOT be marked as skipped when branch state is IF_BRANCH", thenModel.isSkipped());
        assertTrue("No error should be recorded when processing a correct IF_BRANCH", handler.getErrorMessages().isEmpty());
    }
}
