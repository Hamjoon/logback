package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftProcessor}.
 *
 * <p>The tests focus on the only public behaviour of the class:
 *
 * <ul>
 *   <li>Constructor – how it wires the supplied {@link Context} and {@link ModelInterpretationContext}
 *       to the superclass {@link DefaultProcessor}.</li>
 *   <li>{@link SiftProcessor#getModelInterpretationContext()} – should return the exact instance
 *       passed to the constructor.</li>
 * </ul>
 *
 * <p>Because {@code Context} is an interface and the library does not provide a concrete implementation,
 * a minimal in‑test stub {@code SimpleContext} is created.  It implements all methods with no‑op or
 * simple return values – sufficient for the constructor and the inherited {@code getContext()} call.
 *
 * <p>Three experts’ perspectives are represented by three independent test methods:
 *
 * <ol>
 *   <li>Normal construction – verifies that the processor’s context equals the one stored inside
 *       the provided {@code ModelInterpretationContext} and that {@code getModelInterpretationContext()}
 *       returns the exact object.</li>
 *   <li>Constructor argument mismatch – supplies a {@code Context} that differs from the one inside
 *       the {@code ModelInterpretationContext} and confirms that the processor adopts the latter,
 *       demonstrating the subtle behaviour of the super‑call.</li>
 *   <li>Null handling – ensures that passing {@code null} for the {@code ModelInterpretationContext}
 *       results in a {@link NullPointerException} as the code dereferences it immediately.</li>
 * </ol>
 *
 * All tests use real objects; no mocking frameworks are employed, respecting the constraints.
 */
public class SiftProcessorTest {

    /**
     * Very small {@link Context} implementation used only for testing.
     *
     * <p>All methods either return {@code null} or benign defaults.  The test suite does not depend
     * on any real logging infrastructure.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Expert 1 – Normal construction.
     *
     * Verifies that:
     * <ul>
     *   <li>The processor’s inherited {@code Context} equals the one stored inside the supplied
     *       {@code ModelInterpretationContext}.</li>
     *   <li>{@link SiftProcessor#getModelInterpretationContext()} returns the exact instance passed.</li>
     * </ul>
     */
    @Test
    public void testConstructorAndGetter_normalCase() {
        // Arrange: create a real Context and a ModelInterpretationContext that wraps it.
        SimpleContext realContext = new SimpleContext();
        ModelInterpretContextWrapper mic = new ModelInterpretContextWrapper(realContext);

        // Act: instantiate SiftProcessor.
        SiftProcessor<Object> processor = new SiftProcessor<>(realContext, mic);

        // Assert: the ContextAwareBase part of SiftProcessor should expose the same Context as mic.
        assertSame("Processor should expose the Context from ModelInterpretationContext",
                realContext, processor.getContext());

        // Assert: getter must return the exact same MIC instance.
        assertSame("Getter should return the MIC supplied to the constructor",
                mic, processor.getModelInterpretationContext());
    }

    /**
     * Expert 2 – Context mismatch edge case.
     *
     * The constructor receives two {@code Context} objects, but only the one inside {@code mic}
     * is forwarded to {@link DefaultProcessor}. This test confirms that the first argument is ignored.
     */
    @Test
    public void testConstructor_ignoresSuppliedContextWhenDifferentFromMic() {
        // Arrange: two distinct Context instances.
        SimpleContext contextPassedDirectly = new SimpleContext();
        SimpleContext contextInsideMic = new SimpleContext(); // different object
        ModelInterpretContextWrapper mic = new ModelInterpretContextWrapper(contextInsideMic);

        // Act: create the processor.
        SiftProcessor<Object> processor = new SiftProcessor<>(contextPassedDirectly, mic);

        // Assert: the processor’s context must be the one from mic, not the first argument.
        assertSame("Processor should use the Context from the ModelInterpretationContext, not the first argument",
                contextInsideMic, processor.getContext());
    }

    /**
     * Expert 3 – Null handling.
     *
     * Supplying {@code null} for {@code ModelInterpretationContext} should raise a
     * {@link NullPointerException} because the constructor dereferences it immediately.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_nullModelInterpretationContext_throwsNPE() {
        // Arrange: a valid Context but a null MIC.
        SimpleContext ctx = new SimpleContext();

        // Act: this must throw NPE.
        new SiftProcessor<>(ctx, null);
    }

    /**
     * Helper subclass exposing the protected {@code mic} field.
     *
     * <p>Since {@code SiftProcessor#getModelInterpretationContext()} already returns the field,
     * this subclass is only needed to construct the object without additional library code.
     */
    private static class ModelInterpretContextWrapper extends ModelInterpretationContext {
        ModelInterpretContextWrapper(Context ctx) {
            super(ctx);
        }
    }
}
