package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * A thin subclass of {@link ThenModelHandler} that records error messages
     * instead of delegating to {@link ch.qos.logback.core.spi.ContextAwareBase},
     * which would require a real {@link Context} implementation.
     */
    private static class RecordingThenModelHandler extends ThenModelHandler {
        private final List<String> recordedErrors = new ArrayList<>();

        public RecordingThenModelHandler(Context context) {
            super(context);
        }

        @Override
        protected void addError(String msg) {
            recordedErrors.add(msg);
            // do NOT call super.addError(msg) – it would need a real Context
        }

        public List<String> getRecordedErrors() {
            return recordedErrors;
        }
    }

    /**
     * Helper that creates a fresh {@link ModelInterpretationContext} with a
     * {@code null} {@link Context}. The handler does not use the context,
     * therefore this is safe.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic(); // empty stack
        RecordingThenModelHandler handler = new RecordingThenModelHandler(null);
        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        // The model should be marked as skipped
        assertTrue("ThenModel must be marked as skipped when stack is empty", thenModel.isSkipped());

        // The appropriate error code should be recorded
        assertEquals(1, handler.getRecordedErrors().size());
        assertEquals(String.valueOf(ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK),
                handler.getRecordedErrors().get(0));
    }

    @Test
    public void testHandleWithUnexpectedParentModel() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        RecordingThenModelHandler handler = new RecordingThenModelHandler(null);
        ThenModel thenModel = new ThenModel();

        // Push a generic Model (not an IfModel) as the parent
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        handler.handle(mic, thenModel);

        // The ThenModel must be marked as skipped
        assertTrue("ThenModel must be skipped when parent is not an IfModel", thenModel.isSkipped());

        // An error message describing the unexpected parent type should be recorded
        assertEquals(1, handler.getRecordedErrors().size());
        assertTrue("Error should contain the unexpected parent description",
                handler.getRecordedErrors().get(0).contains("Unexpected type for parent model"));
    }

    @Test
    public void testHandleWhenIfBranchStateIsElse() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        RecordingThenModelHandler handler = new RecordingThenModelHandler(null);
        ThenModel thenModel = new ThenModel();

        // Prepare an IfModel whose branch state is ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        handler.handle(mic, thenModel);

        // The ThenModel should be deep‑marked as skipped
        assertTrue("ThenModel must be deep‑skipped when IF branch state is not IF_BRANCH", thenModel.isSkipped());

        // No error should be recorded for this valid control‑flow path
        assertTrue("No error should be recorded when branch state is ELSE_BRANCH", handler.getRecordedErrors().isEmpty());
    }

    @Test
    public void testHandleWhenIfBranchStateIsIfBranch() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        RecordingThenModelHandler handler = new RecordingThenModelHandler(null);
        ThenModel thenModel = new ThenModel();

        // Prepare an IfModel whose branch state is IF_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        handler.handle(mic, thenModel);

        // The ThenModel must remain unskipped
        assertFalse("ThenModel must NOT be skipped when IF branch state is IF_BRANCH", thenModel.isSkipped());

        // No error should be recorded
        assertTrue("No error should be recorded for the happy path", handler.getRecordedErrors().isEmpty());
    }
}
