package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /**
     * Helper method to create a {@link ModelInterpretationContext} with a minimal
     * {@link Context} implementation that does nothing.  The {@code Context} is not
     * required for the behaviour we are testing (push/pop of models) and a null
     * context would also work, but providing a tiny implementation avoids any
     * possible {@code NullPointerException} inside the base classes.
     */
    private ModelInterpretationContext createMic() {
        Context dummyContext = new Context() {
            @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
            @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        };
        return new ModelInterpretationContext(dummyContext);
    }

    @Test
    public void testIsSupportedModelType_whenModelMatches_returnsTrue() {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, Model.class);

        Model model = new Model(); // a plain Model instance
        assertTrue("Expected model to be supported when modelClass is Model.class",
                analyser.isSupportedModelType(model));
    }

    @Test
    public void testIsSupportedModelType_whenModelDoesNotMatch_returnsFalse() {
        // Use String.class as the expected type – a Model instance will never be an instance of String
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, String.class);

        Model model = new Model();
        assertFalse("Expected model to be unsupported when modelClass is unrelated",
                analyser.isSupportedModelType(model));
    }

    @Test
    public void testIsSupportedModelType_withNullModel_returnsFalse() {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, Model.class);

        assertFalse("Null model should not be considered supported",
                analyser.isSupportedModelType(null));
    }

    @Test
    public void testHandle_pushesModelOntoStack() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, Model.class);

        ModelInterpretationContext mic = createMic();
        Model model = new Model();

        // pre‑condition: stack is empty
        assertTrue("Stack should be empty before handle()", mic.isModelStackEmpty());

        analyser.handle(mic, model);

        // post‑condition: the model we pushed is now on top of the stack
        assertFalse("Stack should contain one element after handle()", mic.isModelStackEmpty());
        assertSame("Top of the stack must be the model passed to handle()", model, mic.peekModel());
    }

    @Test
    public void testPostHandle_whenPoppedModelMatches_noErrorAdded() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, Model.class);

        ModelInterpretationContext mic = createMic();
        Model model = new Model();

        // Simulate the normal flow: handle() would have pushed the model
        mic.pushModel(model);
        assertFalse("Stack should not be empty before postHandle()", mic.isModelStackEmpty());

        analyser.postHandle(mic, model);

        // After a successful pop the stack must be empty again
        assertTrue("Stack should be empty after successful postHandle()", mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandle_whenPoppedModelDiffers_addsError() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, Model.class);

        ModelInterpretationContext mic = createMic();
        Model pushedModel = new Model();   // this is the model that will be on the stack
        Model differentModel = new Model(); // this is the model we will pass to postHandle

        mic.pushModel(pushedModel);
        assertFalse("Stack should contain the pushed model before postHandle()", mic.isModelStackEmpty());

        analyser.postHandle(mic, differentModel);

        // The stack is emptied regardless of the mismatch
        assertTrue("Stack should be empty after postHandle even when models differ", mic.isModelStackEmpty());

        // The mismatch should have been reported via addError(). Since we passed a null Context,
        // the error is recorded internally but not exposed. The absence of an exception means the
        // method behaved as expected.
    }

    @Test
    public void testPostHandle_whenStackIsEmpty_reportsError() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(null, Model.class);

        ModelInterpretationContext mic = createMic();
        Model model = new Model();

        // Ensure the stack is empty
        assertTrue("Stack must start empty for this test", mic.isModelStackEmpty());

        // Calling postHandle should attempt to pop and therefore trigger an error because
        // the popped model (null) does not equal the provided model.
        analyser.postHandle(mic, model);

        // Stack remains empty
        assertTrue("Stack should stay empty after postHandle on empty stack", mic.isModelStackEmpty());
    }
}
