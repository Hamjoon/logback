package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link AppenderModelHandler}.
 *
 * The tests cover the three logical branches inside {@code handle()} and {@code postHandle()}:
 *
 * <ul>
 *   <li>Appender is skipped because it has no dependers.</li>
 *   <li>Appender instantiation fails – the handler records an error and propagates a {@link ModelHandlerException}.</li>
 *   <li>Successful creation, start and registration of an appender.</li>
 * </ul>
 *
 * Only the public API listed in the specification is used.  Simple concrete test doubles
 * for {@link Context} and {@link Appender} are provided inside the test file – they do not
 * extend any abstract Logback classes, they merely implement the required interfaces.
 */
public class AppenderModelHandlerTest {

    /** Minimal {@link Context} implementation required for the tests. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link Appender} implementation used for successful instantiation tests. */
    static class TestAppender<E> implements Appender<E>, LifeCycle, FilterAttachable<E> {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(E event) throws LogbackException { /* no‑op */ }

        // FilterAttachable – empty implementations for the purpose of the test
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public void setThreshold(ch.qos.logback.core.spi.FilterReply threshold) { }
    }

    /** Helper method to create an {@link AppenderModel} with the required attributes using reflection. */
    private AppenderModel createModel(String name, String className) throws Exception {
        AppenderModel model = new AppenderModel();

        // The underlying fields are defined in NamedComponentModel (the superclass of AppenderModel).
        // They are named "name" and "className" in the real Logback sources.
        // Reflection is used because the API does not expose setters.
        java.lang.reflect.Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);

        java.lang.reflect.Field classNameField = NamedComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, className);

        return model;
    }

    /** A {@link ModelInterpretationContext} that allows us to control the result of {@code hasDependers}. */
    static class MicWithDependerControl extends ModelInterpretationContext {
        private final boolean hasDependersResult;

        public MicWithDependerControl(Context ctx, boolean hasDependersResult) {
            super(ctx);
            this.hasDependersResult = hasDependersResult;
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return hasDependersResult;
        }
    }

    /**
     * Test that when the appender has no dependers the handler marks the model as skipped
     * and does not attempt instantiation.
     */
    @Test
    public void testHandleWhenNoDependers() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new MicWithDependerControl(ctx, false);
        mic.createAppenderBags(); // prepares the APPENDER_BAG map

        AppenderModel model = createModel("myAppender", TestAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);

        // The handler should have set the "skipped" flag and marked the model as skipped.
        java.lang.reflect.Field skippedField = AppenderModelHandler.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        assertTrue("Handler should have set skipped = true", (boolean) skippedField.get(handler));

        assertTrue("Model should be marked as skipped", model.isSkipped());

        // postHandle must be a no‑op when skipped
        handler.postHandle(mic, model);
        // The APPENDER_BAG must stay empty
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must stay empty when handler is skipped", bag.isEmpty());
    }

    /**
     * Test the successful path: the appender is instantiated, started, placed in the appender bag,
     * and the object stack is correctly cleaned up.
     */
    @Test
    public void testSuccessfulHandleAndPostHandle() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new MicWithDependerControl(ctx, true);
        mic.createAppenderBags(); // creates APPENDER_BAG map

        // Register the class name in the import map so that the handler can resolve it.
        mic.addImport("myAppender", TestAppender.class.getName());

        AppenderModel model = createModel("myAppender", "myAppender"); // className will be resolved via import map

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        handler.handle(mic, model);

        // Verify that the appender instance is on the object stack
        Object topOfStack = mic.peekObject();
        assertNotNull("Object stack should contain the newly created appender", topOfStack);
        assertTrue("Object on stack must be an Appender", topOfStack instanceof Appender);

        // Now invoke postHandle and verify side‑effects
        handler.postHandle(mic, model);

        // The appender must have been started (LifeCycle.start() called)
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) topOfStack;
        assertTrue("Appender must be started after postHandle", ((LifeCycle) appender).isStarted());

        // The appender must be registered in the APPENDER_BAG under its name
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertEquals("Appender bag must contain exactly one entry", 1, bag.size());
        assertSame("Bag entry must be the same appender instance", appender, bag.get(appender.getName()));

        // The object stack must have been popped (the stack becomes empty)
        assertTrue("Object stack must be empty after successful postHandle", mic.isObjectStackEmpty());
    }

    /**
     * Test the error branch: an invalid class name causes instantiation to fail,
     * the handler records an error and throws {@link ModelHandlerException}.
     */
    @Test
    public void testHandleInstantiationFailure() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new MicWithDependerControl(ctx, true);
        mic.createAppenderBags();

        // Use a class name that does not exist
        AppenderModel model = createModel("badAppender", "non.existent.ClassName");

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(ctx);
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to class‑loading failure");
        } catch (ModelHandlerException e) {
            // Expected path
        }

        // After a failure the handler must have set inError = true
        java.lang.reflect.Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertTrue("Handler should have set inError = true after failure", (boolean) inErrorField.get(handler));

        // postHandle must be a no‑op when inError is true
        handler.postHandle(mic, model);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must stay empty after instantiation failure", bag.isEmpty());
    }
}
