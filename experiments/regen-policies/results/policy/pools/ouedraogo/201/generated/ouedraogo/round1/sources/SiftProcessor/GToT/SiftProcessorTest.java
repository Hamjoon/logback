package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftProcessor}.
 *
 * <p>The class under test has only a public constructor and a package‑private
 * accessor {@code getModelInterpretationContext()}.  The tests therefore focus on:
 *
 * <ul>
 *   <li>Successful construction with valid arguments.</li>
 *   <li>Correctness of the {@code getModelInterpretationContext()} accessor.</li>
 *   <li>Behaviour when {@code null} is supplied for the {@link ModelInterpretationContext}
 *       argument (expected {@link NullPointerException}).</li>
 *   <li>Behaviour when the {@link ModelInterpretationContext} returns {@code null}
 *       for its {@code getContext()} method (the super‑class constructor receives a
 *       {@code null} context – this is allowed by the current implementation).</li>
 * </ul>
 *
 * <p>A minimal concrete {@link Context} implementation is provided in the test
 * suite ( {@code SimpleContext}).  It supplies just enough behaviour for the
 * {@link ModelInterpretationContext} constructor without pulling in any external
 * Logback classes or using mocking frameworks.
 */
public class SiftProcessorTest {

    /**
     * A very small, self‑contained {@link Context} implementation.
     *
     * <p>All methods return either {@code null}, a harmless default value, or
     * a simple in‑memory structure.  This satisfies the contract required by
     * {@link ModelInterpretationContext} while keeping the test code independent
     * from the rest of the Logback framework.
     */
    private static class SimpleContext implements Context {
        private String name = "simple";
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public ExecutorService getAlternateExecutorService() { return executor; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} backed by a
     * {@link SimpleContext}.
     */
    private static ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /**
     * Test that the constructor creates a non‑null instance when given valid
     * arguments.
     */
    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);
        assertNotNull("Processor should be instantiated", processor);
    }

    /**
     * Verify that {@code getModelInterpretationContext()} returns the exact
     * instance supplied to the constructor.
     */
    @Test
    public void testGetModelInterpretationContextReturnsSameInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<String> processor = new SiftProcessor<>(ctx, mic);
        // package‑private accessor – accessible because test class is in the same package
        ModelInterpretationContext returned = processor.getModelInterpretationContext();
        assertSame("Returned MIC should be the same object passed to constructor", mic, returned);
    }

    /**
     * The public constructor does not guard against a {@code null}
     * {@link ModelInterpretationContext}.  According to the source it will
     * immediately dereference the argument, so a {@link NullPointerException}
     * is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMicThrowsNPE() {
        Context ctx = new SimpleContext();
        // This should throw NPE because 'mic' is null and the constructor accesses mic.getContext()
        new SiftProcessor<>(ctx, null);
    }

    /**
     * Edge case: the {@link ModelInterpretationContext} may return {@code null}
     * for {@code getContext()}.  The super‑class {@link DefaultProcessor}
     * constructor accepts a {@code null} context, so the SiftProcessor should
     * be created without throwing an exception.
     */
    @Test
    public void testConstructorWithMicReturningNullContext() {
        // Subclass ModelInterpretationContext to force a null context return
        class MicWithNullContext extends ModelInterpretationContext {
            MicWithNullContext() { super((Context) null); }
            @Override public Context getContext() { return null; }
        }

        MicWithNullContext mic = new MicWithNullContext();
        // Even though the underlying context is null, construction must succeed
        SiftProcessor<Object> processor = new SiftProcessor<>(null, mic);
        assertNotNull("Processor should be created even when MIC returns null context", processor);
        // The accessor should still return the same MIC instance
        assertSame(mic, processor.getModelInterpretationContext());
    }
}
