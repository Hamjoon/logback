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
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftProcessor}.
 *
 * The class under test only exposes a constructor and a single accessor
 * {@code getModelInterpretationContext()}.  The tests therefore focus on
 * verifying that the constructor correctly stores the supplied {@link Context}
 * and {@link ModelInterpretationContext}, and that the accessor returns the
 * exact instance that was passed in.
 *
 * Because {@link Context} is an interface, a minimal concrete implementation
 * is provided inside the test file ( {@code SimpleContext} ).  This implementation
 * supplies only the methods required for the test scenario – all other
 * operations throw {@link UnsupportedOperationException}.
 *
 * No mocking frameworks are used; all objects are real instances created via
 * their public constructors as required by the problem statement.
 */
public class SiftProcessorTest {

    /**
     * Simple {@link Context} implementation sufficient for the tests.
     * It stores objects and properties in maps and provides no‑op
     * implementations for lifecycle‑related methods.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new java.util.concurrent.ConcurrentHashMap<>();
        private final Map<String, String> propertyMap = new java.util.concurrent.ConcurrentHashMap<>();
        private String name = "simple-context";
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public StatusManager getStatusManager() {
            // Return a dummy StatusManager that does nothing.
            return new StatusManager() {
                @Override public void add(Status status) {}
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg) {}
                @Override public void addError(String msg, Throwable ex) {}
                @Override public void add(Status status, int i) {}
                @Override public void addInfo(String msg, int i) {}
                @Override public void addWarn(String msg, int i) {}
                @Override public void addError(String msg, int i) {}
                @Override public void addInfo(String msg, Throwable ex, int i) {}
                @Override public void addWarn(String msg, Throwable ex, int i) {}
                @Override public void addError(String msg, Throwable ex, int i) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg, Throwable ex) {}
                @Override public void addInfo(String msg, Throwable ex, int i) {}
                @Override public void addWarn(String msg, Throwable ex, int i) {}
                @Override public void addError(String msg, Throwable ex, int i) {}
                @Override public void addInfo(String msg, int i) {}
                @Override public void addWarn(String msg, int i) {}
                @Override public void addError(String msg, int i) {}
                @Override public void addInfo(String msg) {}
                @Override public void addWarn(String msg) {}
                @Override public void addError(String msg) {}
                @Override public void add(Status status, int i) {}
            };
        }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // The default method removeConfigurationEventListener() is inherited
        // from the interface; no implementation needed for the tests.
    }

    /**
     * Test that the constructor correctly stores the supplied {@link Context}
     * and {@link ModelInterpretationContext}.  The test also verifies that the
     * inherited {@code getContext()} method (from {@link ContextAwareBase})
     * returns the same {@code Context} instance.
     */
    @Test
    public void constructorInitialisesContextAndMic() {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act
        SiftProcessor<String> processor = new SiftProcessor<>(context, mic);

        // Assert
        assertSame("Processor should return the same ModelInterpretationContext that was passed in",
                mic, processor.getModelInterpretationContext());

        assertSame("Processor's Context (inherited from ContextAwareBase) must be the Context supplied to the constructor",
                context, processor.getContext());
    }

    /**
     * Test that repeated calls to {@code getModelInterpretationContext()} always
     * return the exact same instance (no defensive copying is performed).
     */
    @Test
    public void getModelInterpretationContextReturnsSameInstance() {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SiftProcessor<Integer> processor = new SiftProcessor<>(context, mic);

        // Act
        ModelInterpretationContext firstCall = processor.getModelInterpretationContext();
        ModelInterpretationContext secondCall = processor.getModelInterpretationContext();

        // Assert
        assertSame("Multiple invocations should return the identical ModelInterpretationContext instance",
                firstCall, secondCall);
    }
}
