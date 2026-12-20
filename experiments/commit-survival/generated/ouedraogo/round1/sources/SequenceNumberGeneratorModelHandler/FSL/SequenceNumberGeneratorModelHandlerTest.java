package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SequenceNumberGeneratorModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful handling of a valid {@link SequenceNumberGeneratorModel}</li>
 *   <li>Graceful handling when the model does not specify a class name</li>
 *   <li>Propagation of an exception when the specified class cannot be instantiated as a {@link SequenceNumberGenerator}</li>
 *   <li>Correct behaviour of {@code postHandle} for both success and error cases</li>
 * </ul>
 *
 * Only the public API that appears in the supplied source files is used.
 * No mocking frameworks are employed – concrete test doubles are provided
 * where an interface must be instantiated.
 */
public class SequenceNumberGeneratorModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Simple test double for the {@link Context} interface.
     *  ---------------------------------------------------------------------*/
    private static class DummyContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private SequenceNumberGenerator sequenceNumberGenerator;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return sequenceNumberGenerator; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** -----------------------------------------------------------------------
     *  Test double for {@link SequenceNumberGeneratorModel} that lets us inject a
     *  class name via a constructor and overrides {@code getClassName()}.
     *  ---------------------------------------------------------------------*/
    private static class TestSeqNumGenModel extends SequenceNumberGeneratorModel {
        private final String className;

        TestSeqNumGenModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that creates a fresh {@link ModelInterpretationContext} backed by
     *  a {@link DummyContext}.
     *  ---------------------------------------------------------------------*/
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new DummyContext());
    }

    /** -----------------------------------------------------------------------
     *  1. Successful handling – a valid SequenceNumberGenerator class name is
     *     supplied.  After {@code handle} the generator must be on the MIC stack,
     *     and after {@code postHandle} the generator must be registered with the
     *     context and removed from the stack.
     *  ---------------------------------------------------------------------*/
    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        // Arrange
        DummyContext context = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Use the built‑in BasicSequenceNumberGenerator – it implements the required interface.
        TestSeqNumGenModel model = new TestSeqNumGenModel(BasicSequenceNumberGenerator.class.getName());

        // Act – handle
        handler.handle(mic, model);

        // The generator should now be the top object on the MIC stack.
        Object top = mic.peekObject();
        assertNotNull("Generator should have been pushed onto the MIC stack", top);
        assertTrue("Pushed object must implement SequenceNumberGenerator",
                top instanceof SequenceNumberGenerator);

        SequenceNumberGenerator generator = (SequenceNumberGenerator) top;

        // Act – postHandle
        handler.postHandle(mic, model);

        // After postHandle the stack must be empty.
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // The context must now hold the same generator instance.
        assertSame("Context must have been registered with the same generator",
                generator, context.getSequenceNumberGenerator());
    }

    /** -----------------------------------------------------------------------
     *  2. Missing class name – the model returns {@code null}.  The handler must
     *     set its internal error flag and leave the MIC untouched.  {@code postHandle}
     *     must be a no‑op.
     *  ---------------------------------------------------------------------*/
    @Test
    public void testHandleMissingClassName() throws Exception {
        // Arrange
        DummyContext context = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        TestSeqNumGenModel model = new TestSeqNumGenModel(null); // missing class name

        // Act
        handler.handle(mic, model);

        // No object should have been pushed.
        assertTrue("Object stack must stay empty when className is missing",
                mic.isObjectStackEmpty());

        // postHandle must simply return without touching the context.
        handler.postHandle(mic, model);
        assertNull("Context must not have a generator after error case",
                context.getSequenceNumberGenerator());
    }

    /** -----------------------------------------------------------------------
     *  3. Instantiation failure – the supplied class name does not denote a
     *     {@link SequenceNumberGenerator}.  The handler must throw a
     *     {@link ModelHandlerException} and set its error flag.
     *  ---------------------------------------------------------------------*/
    @Test
    public void testHandleInstantiationFailure() {
        // Arrange
        DummyContext context = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // java.lang.Object does not implement SequenceNumberGenerator; instantiation will succeed
        // but the cast performed inside the handler will fail, resulting in a ClassCastException.
        TestSeqNumGenModel model = new TestSeqNumGenModel(Object.class.getName());

        // Act & Assert
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because Object does not implement SequenceNumberGenerator");
        } catch (ModelHandlerException e) {
            // Expected path – the handler should have wrapped the underlying exception.
            assertNotNull("Cause should be present", e.getCause());
        }

        // After failure the MIC stack must still be empty.
        assertTrue("Object stack must be empty after failed instantiation",
                mic.isObjectStackEmpty());

        // postHandle must be a no‑op.
        try {
            handler.postHandle(mic, model);
        } catch (Exception e) {
            fail("postHandle must not throw even when an earlier error occurred");
        }

        assertNull("Context must not have a generator after failed instantiation",
                context.getSequenceNumberGenerator());
    }

    /** -----------------------------------------------------------------------
     *  4. Verify that a model with a class name that resolves to a subclass of
     *     {@link BasicSequenceNumberGenerator} (i.e. a concrete generator) is
     *     correctly instantiated and registered.  This test reinforces that the
     *     handler works with user‑defined generators as well as the built‑in one.
     *  ---------------------------------------------------------------------*/
    @Test
    public void testHandleWithCustomGenerator() throws Exception {
        // Arrange
        DummyContext context = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Define a tiny custom generator that extends BasicSequenceNumberGenerator.
        class MyGenerator extends BasicSequenceNumberGenerator {
            private long counter = 0L;
            @Override public long nextSequenceNumber() { return ++counter; }
        }

        TestSeqNumGenModel model = new TestSeqNumGenModel(MyGenerator.class.getName());

        // Act
        handler.handle(mic, model);
        handler.postHandle(mic, model);

        // Assert
        Object registered = context.getSequenceNumberGenerator();
        assertNotNull("Custom generator must be registered in the context", registered);
        assertTrue("Registered object must be an instance of MyGenerator",
                registered instanceof MyGenerator);
    }
}
