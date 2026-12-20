package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /**
     * A simple concrete subclass of {@link Model} used only for testing.
     */
    private static class TestModel extends Model {
        // No extra behaviour required.
    }

    /**
     * A second concrete subclass of {@link Model} used to create a model
     * that is *not* an instance of the class supplied to the analyser.
     */
    private static class OtherModel extends Model {
        // No extra behaviour required.
    }

    /**
     * Helper method to create a {@link ModelInterpretationContext} with a
     * {@code null} {@link Context}. The Logback implementation tolerates a
     * {@code null} context for the purpose of these unit tests because the
     * analyser does not use the context directly.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testIsSupportedModelTypeReturnsTrueWhenInstanceMatches() {
        // Arrange
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, TestModel.class);
        Model model = new TestModel();

        // Act
        boolean result = analyser.isSupportedModelType(model);

        // Assert
        assertTrue("The analyser should support a model that is an instance of the supplied class", result);
    }

    @Test
    public void testIsSupportedModelTypeReturnsFalseWhenInstanceDoesNotMatch() {
        // Arrange
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, TestModel.class);
        Model model = new OtherModel();

        // Act
        boolean result = analyser.isSupportedModelType(model);

        // Assert
        assertFalse("The analyser should reject a model that is not an instance of the supplied class", result);
        // The method also logs an error via addError – we cannot inspect the log,
        // but the return value is sufficient to prove the branch was taken.
    }

    @Test
    public void testHandlePushesModelOntoStack() throws ModelHandlerException {
        // Arrange
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, TestModel.class);
        ModelInterpretationContext mic = createMic();
        Model model = new TestModel();

        // Pre‑condition: the stack must be empty
        assertTrue("Model stack should be empty before handle()", mic.isModelStackEmpty());

        // Act
        analyser.handle(mic, model);

        // Assert
        assertFalse("Model stack should contain the model after handle()", mic.isModelStackEmpty());
        assertSame("The model on top of the stack must be the one we pushed", model, mic.peekModel());
    }

    @Test
    public void testPostHandleWithMatchingModelLeavesStackEmpty() throws ModelHandlerException {
        // Arrange
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, TestModel.class);
        ModelInterpretationContext mic = createMic();
        Model model = new TestModel();

        // Push the model manually to mimic the state after handle()
        mic.pushModel(model);
        assertFalse("Stack should not be empty after manual push", mic.isModelStackEmpty());

        // Act
        analyser.postHandle(mic, model);

        // Assert
        assertTrue("Stack should be empty after successful postHandle", mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandleWithMismatchedModelAddsErrorButDoesNotThrow() throws ModelHandlerException {
        // Arrange
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, TestModel.class);
        ModelInterpretationContext mic = createMic();
        Model expectedModel = new TestModel();
        Model differentModel = new OtherModel();

        // Push the *expected* model onto the stack
        mic.pushModel(expectedModel);
        assertFalse("Stack should contain the expected model", mic.isModelStackEmpty());

        // Act – pass a different model to postHandle()
        analyser.postHandle(mic, differentModel);

        // Assert – the stack is now empty because the model was popped,
        // and no exception was thrown.
        assertTrue("Stack should be empty after postHandle even when models differ", mic.isModelStackEmpty());
        // The error message is recorded via addError(); we cannot inspect it
        // directly without a concrete Context implementation, but the
        // method’s contract guarantees that it does not propagate an exception.
    }

    @Test
    public void testConstructorStoresModelClass() {
        // Arrange & Act
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(null, OtherModel.class);

        // Use reflection to verify the private final field holds the expected value.
        try {
            java.lang.reflect.Field field = RefContainerDependencyAnalyser.class.getDeclaredField("modelClass");
            field.setAccessible(true);
            Object stored = field.get(analyser);
            assertEquals("The constructor should store the supplied modelClass", OtherModel.class, stored);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }
}
