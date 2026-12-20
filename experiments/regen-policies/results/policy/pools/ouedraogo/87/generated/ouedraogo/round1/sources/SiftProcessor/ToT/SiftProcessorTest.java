package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SiftProcessorTest {

    /**
     * A very small {@link Context} implementation that is sufficient for the
     * tests.  All methods that are not required for the test simply return
     * harmless defaults.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link StatusManager} that simply stores the {@link Status}
     * objects it receives.  This allows us to verify that {@code addInfo},
     * {@code addWarn} and {@code addError} forward messages to the manager.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        // The remaining methods are not required for the current tests.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, ch.qos.logback.core.spi.Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, ch.qos.logback.core.spi.Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, ch.qos.logback.core.spi.Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, ch.qos.logback.core.spi.Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, ch.qos.logback.core.spi.Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, ch.qos.logback.core.spi.Status.ERROR)); }
        @Override public void add(Status status, ch.qos.logback.core.spi.StatusListener listener) { add(status); }
        @Override public void add(Status status, ch.qos.logback.core.spi.StatusListener... listeners) { add(status); }
        @Override public void remove(StatusListener listener) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
    }

    /**
     * Very small {@link Status} implementation used by {@link SimpleStatusManager}.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(String message, Throwable throwable, int level) {
            this.message = message;
            this.throwable = throwable;
            this.level = level;
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return level; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public ch.qos.logback.core.spi.ContextAware getOrigin() { return null; }
    }

    /**
     * Dummy {@link Model} implementation – the real {@code Model} type is a
     * marker interface in Logback, so an empty implementation is sufficient.
     */
    private static class DummyModel implements Model { }

    /**
     * Verify that the constructor correctly forwards the {@link Context}
     * from the supplied {@link ModelInterpretationContext} to the superclass
     * {@link DefaultProcessor} and that the internal MIC reference can be
     * retrieved via {@code getModelInterpretationContext()}.
     */
    @Test
    public void testConstructorInitialisesContextAndMic() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<String> processor = new SiftProcessor<>(ctx, mic);

        // The processor should expose the same Context that the MIC was built with.
        assertSame("Processor must return the same Context as the supplied one",
                ctx, processor.getContext());

        // The package‑private accessor must return the exact MIC instance.
        assertSame("getModelInterpretationContext should return the mic passed to the ctor",
                mic, processor.getModelInterpretationContext());
    }

    /**
     * Ensure that a {@code null} {@link ModelInterpretationContext} results in a
     * {@link NullPointerException}.  The constructor immediately dereferences the
     * argument (via {@code mic.getContext()}), so this is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenMicIsNull() {
        SimpleContext ctx = new SimpleContext();
        // Passing null for mic – the ctor will call mic.getContext() and throw NPE.
        new SiftProcessor<>(ctx, null);
    }

    /**
     * The class inherits the {@link ContextAwareBase} methods for logging.
     * This test confirms that a call to {@code addInfo} ends up in the
     * {@link StatusManager} attached to the context.
     */
    @Test
    public void testInheritedLoggingAddsStatus() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        processor.addInfo("info message");
        processor.addWarn("warn message");
        processor.addError("error message");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Three status entries should have been recorded", 3, statuses.size());

        // Verify each status level and message.
        assertEquals("First status must be INFO", ch.qos.logback.core.spi.Status.INFO, statuses.get(0).getLevel());
        assertEquals("Info message must match", "info message", statuses.get(0).getMessage());

        assertEquals("Second status must be WARN", ch.qos.logback.core.spi.Status.WARN, statuses.get(1).getLevel());
        assertEquals("Warn message must match", "warn message", statuses.get(1).getMessage());

        assertEquals("Third status must be ERROR", ch.qos.logback.core.spi.Status.ERROR, statuses.get(2).getLevel());
        assertEquals("Error message must match", "error message", statuses.get(2).getMessage());
    }

    /**
     * Verify that the inherited {@code addHandler} method can be called without
     * throwing an exception.  Because the real handler factories are out of scope,
     * we provide a no‑op factory method.
     */
    @Test
    public void testAddHandlerDoesNotThrow() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        // No‑op factory – returns null; the processor does not validate the result.
        ModelHandlerFactoryMethod factory = (model) -> null;
        processor.addHandler(DummyModel.class, factory);
        // If we reach this line, the call succeeded.
    }

    /**
     * Verify that the inherited {@code addAnalyser} method can be called without
     * throwing an exception.  The analyser supplier returns a dummy
     * {@link ModelHandlerBase}.
     */
    @Test
    public void testAddAnalyserDoesNotThrow() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        Supplier<ModelHandlerBase> analyserSupplier = () -> new ModelHandlerBase() {
            @Override public void handle(Model model) { /* no‑op */ }
        };
        processor.addAnalyser(DummyModel.class, analyserSupplier);
        // Successful execution means the method works with our stub.
    }

    /**
     * Exercise the {@code process} method with a dummy model to ensure that the
     * call chain does not raise unexpected exceptions.  The default implementation
     * in {@link DefaultProcessor} walks the model tree; with an empty model it
     * simply returns.
     */
    @Test
    public void testProcessWithDummyModel() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        DummyModel model = new DummyModel();
        // The default processor implementation should handle an empty model without error.
        processor.process(model);
        // No assertions – the absence of an exception is the success condition.
    }
}
