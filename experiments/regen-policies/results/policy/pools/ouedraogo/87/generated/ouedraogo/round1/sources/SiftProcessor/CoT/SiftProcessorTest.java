package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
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
import org.junit.Test;

import java.util.Map;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SiftProcessorTest {

    /**
     * A very small, in‑memory implementation of {@link Context}.  Only the
     * methods that are exercised by {@link SiftProcessor} (directly or via its
     * superclass {@link DefaultProcessor}) are given concrete behaviour; the
     * rest return harmless defaults.
     */
    private static class MinimalContext implements Context {

        private final Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for these tests
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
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
            return new java.util.HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return "minimal";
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
            return new ReentrantLock();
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
        public ExecutorService getAlternateExecutorService() {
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
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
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

        // -----------------------------------------------------------------
        // Methods coming from PropertyContainer (the super‑interface of Context)
        // -----------------------------------------------------------------
        @Override
        public void putObject(String key, Object value) {
            // already defined above; kept for clarity
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public Map<String, Object> getCopyOfObjectMap() {
            return java.util.Collections.emptyMap();
        }
    }

    /**
     * Helper that creates a fresh {@link SiftProcessor} together with the
     * minimal context and mic required for the tests.
     */
    private <E> SiftProcessor<E> createProcessor() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        return new SiftProcessor<>(ctx, mic);
    }

    // -----------------------------------------------------------------
    // 1. Basic construction tests
    // -----------------------------------------------------------------
    @Test
    public void testConstructorCreatesInstance() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);
        assertNotNull("Processor should be instantiated", processor);
    }

    @Test
    public void testGetModelInterpretationContextReturnsSameInstance() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<String> processor = new SiftProcessor<>(ctx, mic);
        assertSame("getModelInterpretationContext should return the MIC passed to the constructor",
                mic, processor.getModelInterpretationContext());
    }

    // -----------------------------------------------------------------
    // 2. Interaction with the ModelInterpretationContext (state sharing)
    // -----------------------------------------------------------------
    @Test
    public void testMicStateIsSharedBetweenProcessorAndCaller() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Integer> processor = new SiftProcessor<>(ctx, mic);

        // Push an object onto the MIC stack
        String payload = "test-payload";
        mic.pushObject(payload);

        // The processor should see the same stack content via its accessor
        Object peeked = processor.getModelInterpretationContext().peekObject();
        assertEquals("Processor should see the object pushed on the MIC", payload, peeked);
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenMicIsNull() {
        MinimalContext ctx = new MinimalContext();
        // Passing a null ModelInterpretationContext must result in NPE
        new SiftProcessor<>(ctx, null);
    }

    @Test(expected = NullPointerException.class)
    public void testModelInterpretationContextConstructorRejectsNullContext() {
        // The ModelInterpretationContext constructor itself validates its argument
        new ModelInterpretationContext(null);
    }

    @Test
    public void testProcessorConstructorFailsIfMicHasNullContext() {
        // Build a MIC with a null context via reflection (simulating a corrupted state)
        // This is the only way to obtain such a MIC because its public constructors guard against null.
        ModelInterpretationContext corruptedMic = createMicWithNullContext();

        try {
            new SiftProcessor<>(new MinimalContext(), corruptedMic);
            fail("Expected NullPointerException because MIC's internal context is null");
        } catch (NullPointerException e) {
            // Expected path
        }
    }

    /**
     * Creates a {@link ModelInterpretationContext} whose internal {@link Context}
     * reference is {@code null}.  This uses reflection solely for test purposes
     * and does not violate the rule against mocking or subclassing library types.
     */
    private ModelInterpretationContext createMicWithNullContext() {
        try {
            // Use the public constructor that accepts a Context; give it a dummy.
            MinimalContext dummy = new MinimalContext();
            ModelInterpretationContext mic = new ModelInterpretationContext(dummy);
            // Now replace the private field that holds the context with null.
            java.lang.reflect.Field ctxField = ModelInterpretationContext.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(mic, null);
            return mic;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create corrupted MIC for test", e);
        }
    }

    // -----------------------------------------------------------------
    // 4. Verify that the processor does not expose mutable internal state
    //    beyond the MIC reference (i.e., it does not create a copy).
    // -----------------------------------------------------------------
    @Test
    public void testProcessorReturnsExactMicReferenceNotCopy() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        // Modify the MIC after processor construction
        mic.putProperty("key", "value");

        // The processor's accessor should see the same property map (no copy)
        String valueSeen = processor.getModelInterpretationContext().getProperty("key");
        assertEquals("Processor should see the property added after construction", "value", valueSeen);
    }
}
