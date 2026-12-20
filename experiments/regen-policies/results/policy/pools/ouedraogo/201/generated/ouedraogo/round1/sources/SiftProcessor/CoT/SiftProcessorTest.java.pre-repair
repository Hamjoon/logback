package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SiftProcessorTest {

    /**
     * A very small {@link Context} implementation that satisfies the interface
     * contract for the purpose of unit testing.  Only the methods that are
     * exercised by {@link ModelInterpretationContext} and {@link SiftProcessor}
     * are given a concrete implementation; the rest return {@code null} or
     * benign defaults.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name;

        @Override
        public ch.qos.logback.core.status.StatusManager getStatusManager() {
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
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op for test
        }
    }

    /**
     * Basic sanity test: the constructor should store the {@link ModelInterpretationContext}
     * instance and the getter must return exactly the same object.
     */
    @Test
    public void testConstructorAndGetter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<String> processor = new SiftProcessor<>(ctx, mic);

        assertSame("The getter must return the same MIC that was supplied to the constructor",
                mic, processor.getModelInterpretationContext());
    }

    /**
     * Passing a {@code null} {@link ModelInterpretationContext} must result in a
     * {@link NullPointerException} because the super constructor dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMicThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        // mic is null – the constructor should immediately throw NPE
        new SiftProcessor<>(ctx, null);
    }

    /**
     * The {@code context} argument of the constructor is not used directly by
     * {@link SiftProcessor}; it forwards {@code mic.getContext()} to the super
     * class. Supplying {@code null} for this argument must therefore not affect
     * the successful creation of the object as long as {@code mic} itself is
     * valid.
     */
    @Test
    public void testConstructorWithNullContextArgument() {
        SimpleContext realCtx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(realCtx);
        // The first argument (Context) is null but the MIC contains a non‑null context.
        SiftProcessor<String> processor = new SiftProcessor<>(null, mic);

        assertSame("Getter should still return the MIC supplied", mic, processor.getModelInterpretationContext());
    }

    /**
     * Edge case: a {@link ModelInterpretationContext} that was created with a
     * {@code null} underlying {@link Context}. The constructor of
     * {@link SiftProcessor} will call {@code mic.getContext()}, which will
     * return {@code null}. This situation should not cause an exception in the
     * constructor itself (the superclass accepts a {@code null} context), but
     * the stored MIC must be the one we passed.
     */
    @Test
    public void testConstructorWithMicHavingNullContext() {
        ModelInterpretationContext micWithNullCtx = new ModelInterpretationContext((Context) null);
        // The outer Context argument can be any object; we use a dummy SimpleContext.
        SimpleContext dummy = new SimpleContext();
        SiftProcessor<String> processor = new SiftProcessor<>(dummy, micWithNullCtx);

        assertSame("MIC with null internal context must be returned unchanged",
                micWithNullCtx, processor.getModelInterpretationContext());
    }
}
