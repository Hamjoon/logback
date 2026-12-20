package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RefContainerDependencyAnalyser}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>type checking in {@code isSupportedModelType}</li>
 *   <li>correct stack manipulation in {@code handle}</li>
 *   <li>correct behaviour of {@code postHandle} for matching and non‑matching models</li>
 *   <li>edge cases such as {@code null} model arguments</li>
 * </ul>
 *
 * <p>Only public APIs that appear in the supplied class list are used.
 * No mocking or custom implementations of library interfaces are performed;
 * a {@code null} {@link Context} is sufficient because the class under test
 * does not dereference the context.
 */
public class RefContainerDependencyAnalyserTest {

    /**
     * Helper factory method – creates a {@link RefContainerDependencyAnalyser}
     * that expects {@link Model} instances.
     *
     * @return a new analyser instance
     */
    private RefContainerDependencyAnalyser createAnalyser() {
        // The constructor requires a Context, but the analyser does not use it,
        // so passing {@code null} is safe for the purpose of these tests.
        return new RefContainerDependencyAnalyser(null, Model.class);
    }

    /**
     * Verify that {@code isSupportedModelType} returns {@code true}
     * when the supplied model is an instance of the configured {@code modelClass}.
     */
    @Test
    public void testIsSupportedModelType_MatchingInstance() {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        Model model = new Model(); // plain Model instance

        assertTrue("Expected model to be supported", analyser.isSupportedModelType(model));
    }

    /**
     * Verify that {@code isSupportedModelType} returns {@code false}
     * when the supplied model is NOT an instance of the configured {@code modelClass}.
     */
    @Test
    public void testIsSupportedModelType_NonMatchingInstance() {
        // Use an anonymous subclass of Model to make the instance NOT assignable
        // to the exact {@code Model.class} type used by the analyser.
        class SubModel extends Model {}
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, Model.class);
        Model subModel = new SubModel();

        assertFalse("Expected sub‑model to be rejected", analyser.isSupportedModelType(subModel));
    }

    /**
     * Verify that {@code isSupportedModelType} safely handles a {@code null}
     * argument and returns {@code false}.
     */
    @Test
    public void testIsSupportedModelType_NullModel() {
        RefContainerDependencyAnalyser analyser = createAnalyser();

        assertFalse("null model should not be supported", analyser.isSupportedModelType(null));
    }

    /**
     * The {@code handle} method must push the supplied model onto the
     * {@link ModelInterpretationContext} stack.
     */
    @Test
    public void testHandle_PushesModelOntoStack() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Model model = new Model();

        analyser.handle(mic, model);

        // After handling, the model should be on top of the stack.
        assertSame("Model should be on top of the stack after handle()", model, mic.peekModel());
    }

    /**
     * When {@code postHandle} is called with the same model that is on the top
     * of the stack, it should pop it without reporting an error.
     */
    @Test
    public void testPostHandle_MatchingModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Model model = new Model();

        // Simulate the normal flow: push via handle, then postHandle.
        mic.pushModel(model);
        analyser.postHandle(mic, model);

        // The stack must be empty after a successful pop.
        assertTrue("Model stack should be empty after matching postHandle", mic.isModelStackEmpty());
    }

    /**
     * When {@code postHandle} receives a model that differs from the one on
     * the stack, it should still pop the top element and internally record an
     * error (the error is logged via {@code addError}; we only verify that no
     * exception propagates and the stack becomes empty).
     */
    @Test
    public void testPostHandle_NonMatchingModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Model modelOnStack = new Model(); // the model that will be popped
        Model differentModel = new Model(); // the model passed to postHandle

        mic.pushModel(modelOnStack);
        analyser.postHandle(mic, differentModel);

        // The stack must be empty even though the models differed.
        assertTrue("Model stack should be empty after non‑matching postHandle", mic.isModelStackEmpty());
    }
}
