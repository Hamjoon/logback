package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Stack;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SiftProcessorTest {

    /**
     * A very small {@link Context} implementation that satisfies the compiler.
     * Only the methods required by the tests are given meaningful behaviour;
     * the rest return {@code null} or simple defaults.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            // Not needed for the current tests.
            return null;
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
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override
        public void register(LifeCycle component) {
            // No‑op for the test.
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // No‑op for the test.
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // No‑op for the test.
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // No‑op for the test.
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // No‑op for the test.
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // No‑op for the test.
        }
    }

    /**
     * A minimal {@link Model} subclass – the real library uses many concrete
     * subclasses but for the purpose of these tests an empty concrete class
     * is sufficient.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required.
    }

    /**
     * A tiny {@link ModelHandlerBase} implementation used only to satisfy the
     * type system when exercising inherited {@code addHandler} methods.
     */
    private static class DummyModelHandler extends ModelHandlerBase {
        public DummyModelHandler() {
            super();
        }
    }

    /**
     * Verifies that {@link SiftProcessor#getModelInterpretationContext()} returns
     * the exact instance that was supplied to the constructor.
     */
    @Test
    public void testGetModelInterpretationContext_returnsSuppliedInstance() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<String> processor = new SiftProcessor<>(context, mic);

        // Package‑private accessor – the test resides in the same package.
        assertSame("The MIC returned by the accessor must be the same object passed to the constructor",
                mic, processor.getModelInterpretationContext());
    }

    /**
     * Ensures that the {@link Context} supplied to the constructor is correctly
     * stored in the superclass {@link ContextAwareBase} and can be retrieved via
     * {@code getContext()}.
     */
    @Test
    public void testContextIsPropagatedToSuperClass() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Integer> processor = new SiftProcessor<>(context, mic);

        assertSame("The context stored in ContextAwareBase must be the one supplied to the constructor",
                context, processor.getContext());
    }

    /**
     * Confirms that the processor is indeed a {@link DefaultProcessor} (the
     * direct superclass) and therefore inherits its public API.
     */
    @Test
    public void testProcessorIsInstanceOfDefaultProcessor() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        assertTrue("SiftProcessor must extend DefaultProcessor",
                processor instanceof DefaultProcessor);
    }

    /**
     * Exercise an inherited method ({@code addHandler}) to prove that the
     * object is fully functional after construction. The method does not
     * affect the behaviour under test but demonstrates that the processor can
     * be used without throwing unexpected exceptions.
     */
    @Test
    public void testAddHandlerDoesNotThrow() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        // The factory method simply returns a new DummyModelHandler instance.
        ModelHandlerFactoryMethod factoryMethod = () -> new DummyModelHandler();

        // DummyModel.class is a concrete subclass of Model, satisfying the generic bound.
        processor.addHandler(DummyModel.class, factoryMethod);
        // If no exception is thrown the test passes.
    }

    /**
     * Verify that the processor correctly reports its class name via {@code toString()}
     * inherited from {@link java.lang.Object}. Although {@code toString()} is not
     * overridden in {@code SiftProcessor}, this test guards against accidental
     * changes in the future.
     */
    @Test
    public void testToStringContainsClassName() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<String> processor = new SiftProcessor<>(context, mic);

        String s = processor.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain the class name",
                s.contains(SiftProcessor.class.getName()));
    }
}
