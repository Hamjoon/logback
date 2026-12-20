package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /**
     * Helper method to create a RefContainerDependencyAnalyser with a given
     * model class.  The {@link Context} argument is allowed to be {@code null}
     * because the class under test does not dereference the context in any
     * of the exercised code paths.
     */
    private RefContainerDependencyAnalyser createAnalyser(Class<?> modelClass) {
        return new RefContainerDependencyAnalyser(null, modelClass);
    }

    /**
     * Helper method to create a fresh {@link ModelInterpretationContext}
     * that uses a {@code null} {@link Context}.  This is sufficient for the
     * push/pop stack operations that are exercised by the tests.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(null);
    }

    /**
     * Verify that {@code isSupportedModelType} returns {@code true}
     * when the supplied model is an instance of the configured {@code modelClass}.
     */
    @Test
    public void testIsSupportedModelType_WithSupportedModel_ReturnsTrue() {
        RefContainerDependencyAnalyser analyser = createAnalyser(Model.class);
        Model model = new Model();

        boolean result = analyser.isSupportedModelType(model);
        assertTrue("Expected model to be supported", result);
    }

    /**
     * Verify that {@code isSupportedModelType} returns {@code false}
     * when the supplied model is not an instance of the configured {@code modelClass}.
     * The method also logs an error; we simply assert the boolean result here
     * because accessing the internal status manager would require additional
     * library classes that are outside the allowed API surface.
     */
    @Test
    public void testIsSupportedModelType_WithUnsupportedModel_ReturnsFalse() {
        RefContainerDependencyAnalyser analyser = createAnalyser(String.class); // String is not a Model
        Model model = new Model();

        boolean result = analyser.isSupportedModelType(model);
        assertFalse("Expected model to be unsupported", result);
    }

    /**
     * The {@code handle} method should push the supplied model onto the
     * {@link ModelInterpretationContext}'s model stack.
     */
    @Test
    public void testHandle_PushesModelOntoStack() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser(Model.class);
        ModelInterpretationContext mic = createMic();
        Model model = new Model();

        analyser.handle(mic, model);

        // After handling, the top of the stack must be the model we passed.
        Model peeked = mic.peekModel();
        assertSame("The model pushed by handle should be on top of the stack", model, peeked);
        assertFalse("The model stack should not be empty after handle", mic.isModelStackEmpty());
    }

    /**
     * The {@code postHandle} method should pop the model that was previously
     * pushed by {@code handle}.  When the popped model matches the expected
     * model, no error is logged and the stack becomes empty.
     */
    @Test
    public void testPostHandle_PopsMatchingModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser(Model.class);
        ModelInterpretationContext mic = createMic();
        Model model = new Model();

        // Simulate the normal workflow: handle then postHandle.
        analyser.handle(mic, model);
        analyser.postHandle(mic, model);

        // After postHandle the stack must be empty.
        assertTrue("The model stack should be empty after postHandle", mic.isModelStackEmpty());
    }

    /**
     * When {@code postHandle} pops a model that does *not* match the model
     * argument, the analyser records an error via {@code addError}.  The
     * contract of the class is to call {@code addError} but does not throw
     * an exception.  This test verifies that the method still completes
     * without throwing and that the stack is emptied (the mismatched model
     * is still removed).
     */
    @Test
    public void testPostHandle_WithMismatchedModel_LogsErrorButDoesNotThrow() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser(Model.class);
        ModelInterpretationContext mic = createMic();

        Model expectedModel = new Model();
        Model differentModel = new Model();

        // Push a *different* model onto the stack.
        mic.pushModel(differentModel);

        // Invoke postHandle with the *expected* model.  No exception should be thrown.
        analyser.postHandle(mic, expectedModel);

        // The stack should now be empty because the mismatched model was popped.
        assertTrue("The model stack should be empty after mismatched postHandle", mic.isModelStackEmpty());
        // No further assertions about the logged error are made because accessing
        // the internal status manager would require library classes outside the
        // permitted API surface.
    }
}
