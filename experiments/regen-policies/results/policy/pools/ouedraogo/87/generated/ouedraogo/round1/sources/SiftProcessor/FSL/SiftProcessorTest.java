package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class SiftProcessorTest {

    /**
     * A very small {@link Context} implementation that satisfies the interface
     * contract but does not perform any real work.  It is sufficient for the
     * construction of {@link ModelInterpretationContext} and {@link SiftProcessor}
     * instances used in the tests.
     */
    private static class MinimalContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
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
            return null;
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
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
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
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
            // no‑op (default method in interface)
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    @Test
    public void constructorStoresMicAndContextCorrectly() {
        // Arrange
        MinimalContext context = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act
        SiftProcessor<Object> processor = new SiftProcessor<>(context, mic);

        // Assert
        // The processor should expose the same ModelInterpretationContext that was passed in.
        assertSame("getModelInterpretationContext should return the MIC supplied to the constructor",
                mic, processor.getModelInterpretationContext());

        // The ContextAwareBase part of the processor should hold the Context supplied as the first argument.
        assertSame("Processor's context must be the Context supplied to the constructor",
                context, processor.getContext());

        // The processor must be an instance of DefaultProcessor (its direct superclass).
        assertTrue("Processor should be an instance of DefaultProcessor", processor instanceof DefaultProcessor);
    }

    @Test
    public void getModelInterpretationContextReturnsSameInstanceOnRepeatedCalls() {
        MinimalContext context = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<String> processor = new SiftProcessor<>(context, mic);

        ModelInterpretationContext firstCall = processor.getModelInterpretationContext();
        ModelInterpretationContext secondCall = processor.getModelInterpretationContext();

        assertSame("Repeated calls must return the identical MIC instance", firstCall, secondCall);
    }

    @Test
    public void constructorUsesSuppliedContextEvenIfMicWasCreatedWithAnotherContext() {
        // Two distinct contexts
        MinimalContext contextForProcessor = new MinimalContext();
        MinimalContext contextForMic = new MinimalContext();

        // MIC is built with a different context than the one we will give to the processor.
        ModelInterpretationContext mic = new ModelInterpretationContext(contextForMic);
        SiftProcessor<Object> processor = new SiftProcessor<>(contextForProcessor, mic);

        // The processor's own context (inherited from ContextAwareBase) must be the one passed as the first argument.
        assertSame("Processor must keep the Context supplied to its constructor, not the MIC's Context",
                contextForProcessor, processor.getContext());

        // The MIC stored inside the processor must be exactly the one we passed.
        assertSame("Processor must keep the exact ModelInterpretationContext instance passed to the constructor",
                mic, processor.getModelInterpretationContext());
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsNPEWhenMicIsNull() {
        MinimalContext context = new MinimalContext();
        // Passing null for the ModelInterpretationContext should result in an NPE
        // because DefaultProcessor's constructor dereferences the MIC to obtain its context.
        new SiftProcessor<>(context, null);
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsNPEWhenContextIsNull() {
        // Create a valid MIC first (it needs a non‑null Context)
        MinimalContext micContext = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(micContext);

        // Passing null for the Context argument must cause an NPE when DefaultProcessor
        // attempts to store the context.
        new SiftProcessor<>(null, mic);
    }
}
