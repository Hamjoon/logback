package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that satisfies the requirements of the
     * handler under test. Only the methods used by the handler are fully implemented.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private SequenceNumberGenerator sequenceNumberGenerator;
        private final ReentrantLock configurationLock = new ReentrantLock();

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return configurationLock;
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return sequenceNumberGenerator;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        // The remaining methods of PropertyContainer are not used by the handler.
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
        @Override public void putObjectIfAbsent(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public boolean containsKey(String key) { return false; }
    }

    /**
     * Helper to set the {@code className} property on {@link SequenceNumberGeneratorModel}.
     * The real model class provides a public setter, but to stay safe across
     * different library versions we fall back to reflection if needed.
     */
    private static void setClassName(SequenceNumberGeneratorModel model, String className) {
        try {
            // try the public setter first
            model.getClass().getMethod("setClassName", String.class).invoke(model, className);
        } catch (Exception e) {
            // fallback to direct field access
            try {
                java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
                f.setAccessible(true);
                f.set(model, className);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set className on model", ex);
            }
        }
    }

    @Test
    public void testHandleAndPostHandle_NormalFlow() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        String className = BasicSequenceNumberGenerator.class.getName();
        setClassName(model, className);
        // make the import map return the fully qualified name unchanged
        mic.addImport(className, className);

        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Act – handle
        handler.handle(mic, model);

        // Assert – the generator is on the MIC stack
        Object top = mic.peekObject();
        assertNotNull("Generator should have been pushed onto the stack", top);
        assertTrue("Pushed object must be a SequenceNumberGenerator", top instanceof SequenceNumberGenerator);
        SequenceNumberGenerator generator = (SequenceNumberGenerator) top;

        // Act – postHandle
        handler.postHandle(mic, model);

        // Assert – stack is empty and the generator is registered with the context
        assertTrue("Object stack should be empty after postHandle", mic.isObjectStackEmpty());
        assertSame("Context must hold the same generator instance", generator, context.getSequenceNumberGenerator());
    }

    @Test
    public void testHandle_MissingClassName_ShouldEnterErrorState() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel(); // no className set

        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Act
        handler.handle(mic, model);

        // Assert – nothing was pushed onto the stack and error flag is set (reflected via absence of generator)
        assertTrue("Object stack must stay empty when className is missing", mic.isObjectStackEmpty());
        assertNull("Context must not have a generator after error", context.getSequenceNumberGenerator());

        // postHandle should simply return without throwing
        handler.postHandle(mic, model);
        assertTrue("Object stack still empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandle_InvalidClassName_ShouldThrowModelHandlerException() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        String bogusClass = "non.existent.FakeGenerator";
        setClassName(model, bogusClass);
        mic.addImport(bogusClass, bogusClass);

        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Act & Assert
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to invalid class name");
        } catch (ModelHandlerException e) {
            // expected path
        }

        // After exception, nothing should be on the stack and context unchanged
        assertTrue("Stack must be empty after exception", mic.isObjectStackEmpty());
        assertNull("Context must not have a generator after exception", context.getSequenceNumberGenerator());
    }

    @Test
    public void testPostHandle_ObjectMismatch_ShouldWarnAndLeaveStackIntact() throws Exception {
        // Arrange – normal handling first
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        String className = BasicSequenceNumberGenerator.class.getName();
        setClassName(model, className);
        mic.addImport(className, className);

        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        handler.handle(mic, model);

        // Push a different object on top of the stack to cause a mismatch
        Object foreignObject = new Object();
        mic.pushObject(foreignObject);
        assertSame("Top of stack must be the foreign object", foreignObject, mic.peekObject());

        // Act – invoke postHandle
        handler.postHandle(mic, model);

        // Assert – the foreign object should still be on top (generator not popped)
        assertSame("Foreign object must remain on top after warning", foreignObject, mic.peekObject());
        // The generator should still be in the stack just below the foreign object
        assertEquals("Stack size should be 2 (foreign + generator)", 2, mic.getObjectStack().size());
        // Context must NOT have been set because the handler warned
        assertNull("Context must not have registered the generator after mismatch", context.getSequenceNumberGenerator());
    }
}
