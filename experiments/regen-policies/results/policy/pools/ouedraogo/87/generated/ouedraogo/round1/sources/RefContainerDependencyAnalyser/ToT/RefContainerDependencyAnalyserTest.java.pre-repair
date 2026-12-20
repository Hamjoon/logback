package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /**
     * A thin test‑specific subclass that captures calls to {@code addError}.
     * By overriding the method we avoid having to provide a real {@link Context}
     * (the super implementation would try to use a {@link StatusManager}).
     */
    private static class TestAnalyser extends RefContainerDependencyAnalyser {

        private final List<String> errorMessages = new ArrayList<>();

        TestAnalyser(Context context, Class<?> modelClass) {
            super(context, modelClass);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} without a real
     * {@link Context}.  All stack‑related operations (push/pop) work independently
     * of the context, so a {@code null} argument is sufficient for our tests.
     */
    private static ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(null);
    }

    /*** 1. isSupportedModelType – happy path (model matches the configured class) ***/
    @Test
    public void testIsSupportedModelType_MatchingModel() {
        TestAnalyser analyser = new TestAnalyser(null, Model.class);
        Model model = new Model();

        boolean result = analyser.isSupportedModelType(model);

        assertTrue("Expected the model to be recognised as supported", result);
        assertTrue("No error should have been recorded for a matching model",
                analyser.getErrorMessages().isEmpty());
    }

    /*** 2. isSupportedModelType – negative path (model does NOT match) ***/
    @Test
    public void testIsSupportedModelType_NonMatchingModel() {
        // Use a class that is definitely not a Model subclass
        TestAnalyser analyser = new TestAnalyser(null, String.class);
        Model model = new Model();

        boolean result = analyser.isSupportedModelType(model);

        assertFalse("Expected the model to be rejected as unsupported", result);
        assertEquals("Exactly one error message should be recorded", 1, analyser.getErrorMessages().size());
        String err = analyser.getErrorMessages().get(0);
        assertTrue("Error message must contain the expected class name",
                err.contains(String.class.getName()));
    }

    /*** 3. handle – should push the supplied model onto the MIC stack ***/
    @Test
    public void testHandle_PushesModel() throws ModelHandlerException {
        TestAnalyser analyser = new TestAnalyser(null, Model.class);
        ModelInterpretationContext mic = newMic();
        Model model = new Model();

        // pre‑condition: stack must be empty
        assertTrue("Stack should be empty before handling", mic.isModelStackEmpty());

        analyser.handle(mic, model);

        // post‑condition: the model is now on top of the stack
        assertFalse("Stack should not be empty after handling", mic.isModelStackEmpty());
        assertSame("The model on the stack must be the one we passed", model, mic.peekModel());
    }

    /*** 4. postHandle – matching model (no error) ***/
    @Test
    public void testPostHandle_MatchingModel_NoError() throws ModelHandlerException {
        TestAnalyser analyser = new TestAnalyser(null, Model.class);
        ModelInterpretationContext mic = newMic();
        Model model = new Model();

        // push the model so that postHandle can pop it
        mic.pushModel(model);
        assertFalse("Stack should contain the model before postHandle", mic.isModelStackEmpty());

        analyser.postHandle(mic, model);

        // After a successful pop the stack must be empty
        assertTrue("Stack must be empty after successful postHandle", mic.isModelStackEmpty());
        assertTrue("No error should have been recorded for matching models",
                analyser.getErrorMessages().isEmpty());
    }

    /*** 5. postHandle – mismatching model (error recorded) ***/
    @Test
    public void testPostHandle_MismatchingModel_RecordsError() throws ModelHandlerException {
        TestAnalyser analyser = new TestAnalyser(null, Model.class);
        ModelInterpretationContext mic = newMic();
        Model expectedModel = new Model();          // the model that postHandle receives
        Model differentModel = new Model();         // the model actually on the stack

        // push a *different* model onto the stack
        mic.pushModel(differentModel);

        analyser.postHandle(mic, expectedModel);

        // The stack is emptied by popModel regardless of the mismatch
        assertTrue("Stack must be empty after postHandle even when mismatched", mic.isModelStackEmpty());

        // Verify that an appropriate error message was captured
        assertEquals("Exactly one error should be recorded for a mismatch", 1, analyser.getErrorMessages().size());
        String err = analyser.getErrorMessages().get(0);
        assertTrue("Error message must mention the popped model",
                err.contains(String.valueOf(differentModel)));
        assertTrue("Error message must mention the expected model",
                err.contains(String.valueOf(expectedModel)));
    }
}
