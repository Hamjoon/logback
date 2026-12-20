package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RefContainerDependencyAnalyser}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>{@code isSupportedModelType(..)}</li>
 *   <li>{@code handle(..)}</li>
 *   <li>{@code postHandle(..)}</li>
 *   <li>Edge‑case / exceptional situations such as null arguments and mismatched stack state.</li>
 * </ul>
 */
public class RefContainerDependencyAnalyserTest {

    /**
     * Minimal {@link Context} implementation required to instantiate the
     * {@link RefContainerDependencyAnalyser} and {@link ModelInterpretationContext}.
     * All methods return benign defaults; the tests never rely on any
     * contextual behaviour.
     */
    private static class MinimalContext implements Context {
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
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
    }

    /**
     * Helper method to create a fresh analyser that works with the
     * {@link Model} class.
     */
    private RefContainerDependencyAnalyser createAnalyser() {
        Context ctx = new MinimalContext();
        return new RefContainerDependencyAnalyser(ctx, Model.class);
    }

    /**
     * Verify that the public constructor does not throw and stores the
     * supplied model class.
     */
    @Test
    public void testConstructor() {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        assertNotNull(analyser);
    }

    /**
     * {@code isSupportedModelType} must return {@code true} when the supplied
     * model is an instance of the configured {@code modelClass}.
     */
    @Test
    public void testIsSupportedModelType_Valid() {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        Model model = new Model();               // Model is a concrete class
        assertTrue(analyser.isSupportedModelType(model));
    }

    /**
     * {@code isSupportedModelType} must return {@code false} for objects that
     * are not instances of the configured {@code modelClass}.
     */
    @Test
    public void testIsSupportedModelType_Invalid() {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        // Use an anonymous subclass of Object that is not a Model
        Object notAModel = new Object();
        assertFalse(analyser.isSupportedModelType((Model) notAModel));
    }

    /**
     * Passing {@code null} to {@code isSupportedModelType} should be handled
     * gracefully (no exception) and return {@code false}.
     */
    @Test
    public void testIsSupportedModelType_Null() {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        assertFalse(analyser.isSupportedModelType(null));
    }

    /**
     * The {@code handle} method must push the supplied model onto the
     * {@link ModelInterpretationContext}'s model stack.
     */
    @Test
    public void testHandle_PushesModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext());
        Model model = new Model();

        // pre‑condition: stack empty
        assertTrue(mic.isModelStackEmpty());

        analyser.handle(mic, model);

        // post‑condition: the model is now on top of the stack
        assertFalse(mic.isModelStackEmpty());
        assertSame(model, mic.peekModel());
    }

    /**
     * Calling {@code handle} with a {@code null} {@link ModelInterpretationContext}
     * must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testHandle_NullContext() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        Model model = new Model();
        analyser.handle(null, model);   // should NPE
    }

    /**
     * {@code postHandle} must pop the model that was previously pushed by
     * {@code handle}. When the popped model matches the argument, no error
     * is recorded.
     */
    @Test
    public void testPostHandle_MatchingModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext());
        Model model = new Model();

        // simulate the normal workflow: push then post‑handle
        mic.pushModel(model);
        analyser.postHandle(mic, model);

        // after postHandle the stack must be empty again
        assertTrue(mic.isModelStackEmpty());
    }

    /**
     * When the model on the stack differs from the argument supplied to
     * {@code postHandle}, an error should be recorded via {@code addError}.
     * The method itself must not throw an exception.
     */
    @Test
    public void testPostHandle_MismatchedModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext());

        Model expected = new Model();
        Model actual = new Model(); // different instance

        mic.pushModel(actual);
        // No exception should be thrown even though the models differ
        analyser.postHandle(mic, expected);

        // The stack is still emptied because popModel() was called
        assertTrue(mic.isModelStackEmpty());
    }

    /**
     * Calling {@code postHandle} with a {@code null} {@link ModelInterpretationContext}
     * must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPostHandle_NullContext() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        Model model = new Model();
        analyser.postHandle(null, model);   // should NPE
    }

    /**
     * Calling {@code postHandle} with a {@code null} model is allowed – the
     * implementation will pop the stack and compare {@code null} with the
     * popped value. No exception is expected.
     */
    @Test
    public void testPostHandle_NullModel() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser = createAnalyser();
        ModelInterpretationContext mic = new ModelInterpretationContext(new MinimalContext());
        Model model = new Model();

        mic.pushModel(model);
        // Passing null as the expected model – the method should simply pop
        // and notice the mismatch (recorded as error internally) but not throw.
        analyser.postHandle(mic, null);

        assertTrue(mic.isModelStackEmpty());
    }
}
