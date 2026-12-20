package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandlerTest {

    /**
     * Minimal implementation of {@link Context} that only supports the
     * operations needed by the tests (sequence number generator handling
     * and property storage). All other methods throw {@link UnsupportedOperationException}
     * because they are not exercised by the code under test.
     */
    private static class MinimalContext implements Context {
        private SequenceNumberGenerator sequenceNumberGenerator;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutorService; }
        @Override public ExecutorService getExecutorService() { return scheduledExecutorService; }
        @Override public ExecutorService getAlternateExecutorService() { return scheduledExecutorService; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { this.sequenceNumberGenerator = sequenceNumberGenerator; }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Helper that creates a {@link SequenceNumberGeneratorModel} and injects the
     * desired class name via reflection (the real Logback model exposes a
     * {@code setClass(String)} method, but it is not part of the public API
     * listed in the task description).
     */
    private static SequenceNumberGeneratorModel createModelWithClassName(String className) throws Exception {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // Try the public setter first; if it does not exist, fall back to reflection.
        try {
            model.getClass().getMethod("setClass", String.class).invoke(model, className);
        } catch (NoSuchMethodException e) {
            // Fallback – the field name used by Logback is "className".
            java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
            f.setAccessible(true);
            f.set(model, className);
        }
        return model;
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        MinimalContext context = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Model with a null class name
        SequenceNumberGeneratorModel model = createModelWithClassName(null);

        // Invoke handle – should set internal error flag and not push anything on the stack
        handler.handle(mic, model);
        assertTrue("Object stack should be empty after handling a model with missing className",
                mic.isObjectStackEmpty());

        // postHandle must return without touching the context
        handler.postHandle(mic, model);
        assertNull("SequenceNumberGenerator should not be registered in the context",
                context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandleSuccessfulInstantiationAndPostHandle() throws Exception {
        MinimalContext context = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Use the concrete BasicSequenceNumberGenerator class which implements the required interface
        String className = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = createModelWithClassName(className);

        // handle should instantiate the generator and push it onto the MIC stack
        handler.handle(mic, model);
        assertFalse("Object stack must contain the generator after successful handle()", mic.isObjectStackEmpty());
        Object top = mic.peekObject();
        assertTrue("Pushed object must be a SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);
        assertEquals("Pushed object must be the same instance that the handler keeps internally",
                top, getInternalGenerator(handler));

        // postHandle should pop the object and register it with the context
        handler.postHandle(mic, model);
        assertTrue("Object stack must be empty after postHandle()", mic.isObjectStackEmpty());
        assertSame("Context must hold the same SequenceNumberGenerator instance after postHandle()",
                top, context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandleInstantiationError() throws Exception {
        MinimalContext context = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Provide a class name that does NOT implement SequenceNumberGenerator (java.lang.String)
        String badClassName = String.class.getName();
        SequenceNumberGeneratorModel model = createModelWithClassName(badClassName);

        // Expect a ModelHandlerException because OptionHelper cannot cast the instance
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to incompatible class");
        } catch (ModelHandlerException e) {
            // expected
        }

        // After an error the internal flag is set; postHandle must simply return
        handler.postHandle(mic, model);
        assertTrue("Object stack must stay unchanged (still empty) after error handling",
                mic.isObjectStackEmpty());
        assertNull("Context must not have a SequenceNumberGenerator after error",
                context.getSequenceNumberGenerator());
    }

    @Test
    public void testPostHandleMismatchedObject() throws Exception {
        MinimalContext context = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Normal successful handling first
        String className = BasicSequenceNumberGenerator.class.getName();
        SequenceNumberGeneratorModel model = createModelWithClassName(className);
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // Replace the generator on the stack with a different object
        mic.popObject(); // remove the correct generator
        Object other = new Object();
        mic.pushObject(other);

        // Now invoke postHandle – it should detect the mismatch and leave the stack untouched
        handler.postHandle(mic, model);
        assertFalse("Stack should still contain the mismatched object after postHandle()", mic.isObjectStackEmpty());
        assertSame("The object left on the stack must be the one we inserted", other, mic.peekObject());

        // Context must still be empty because the generator was never registered
        assertNull("Context must not have a SequenceNumberGenerator after mismatched postHandle()", context.getSequenceNumberGenerator());
    }

    /**
     * Reflectively obtain the private {@code sequenceNumberGenerator} field from the handler.
     * This is needed only for assertions; the production code does not expose this field.
     */
    private static SequenceNumberGenerator getInternalGenerator(SequenceNumberGeneratorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        f.setAccessible(true);
        return (SequenceNumberGenerator) f.get(handler);
    }
}
