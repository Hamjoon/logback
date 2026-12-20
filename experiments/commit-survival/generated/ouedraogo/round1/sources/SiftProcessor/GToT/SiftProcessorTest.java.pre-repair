package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;

public class SiftProcessorTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of the tests.
     * It provides just enough behaviour to satisfy the constructors of the classes
     * under test. All methods return benign defaults (null, empty collections, etc.).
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
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Very small {@link StatusManager} implementation – it merely stores statuses
     * in a list so that the test can verify that no unexpected errors are added
     * during construction.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status, int i) { /* no‑op */ }
        @Override public void add(Status status, int i, int j) { /* no‑op */ }
        @Override public void add(Status status, int i, int j, boolean b) { /* no‑op */ }
        @Override public void add(Status status, boolean b) { /* no‑op */ }
        @Override public void add(Status status, int i, boolean b) { /* no‑op */ }
        @Override public void add(Status status, int i, int j, boolean b, boolean b2) { /* no‑op */ }
        @Override public void add(Status status, int i, int j, boolean b, boolean b2, boolean b3) { /* no‑op */ }
        @Override public void add(Status status, int i, boolean b, boolean b2) { /* no‑op */ }
    }

    /*** 1. BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        assertNotNull("Processor should not be null", processor);
        // The processor inherits ContextAwareBase, so its context must be the one passed in.
        assertSame("Context stored in processor must be the same as the one supplied",
                ctx, processor.getContext());
    }

    @Test
    public void testGetModelInterpretationContextReturnsSuppliedMic() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        // getModelInterpretationContext() is package‑private, but the test class lives in the same package.
        ModelInterpretationContext returned = processor.getModelInterpretationContext();
        assertSame("Returned ModelInterpretationContext must be the same instance supplied to the constructor",
                mic, returned);
    }

    /*** 2. EDGE‑CASE & EXCEPTION TESTS ***/

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenContextIsNull() {
        // The DefaultProcessor constructor ultimately calls ContextAwareBase.setContext(context);
        // Passing a null context should result in a NullPointerException.
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        new SiftProcessor<>(null, mic);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenMicIsNull() {
        // The super constructor requires a non‑null ModelInterpretationContext.
        Context ctx = new SimpleContext();
        new SiftProcessor<>(ctx, null);
    }

    @Test
    public void testProcessorDoesNotAddUnexpectedErrorsOnConstruction() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWithErrorInjection(ctx);
        // The custom MIC does not add any errors itself.
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        // Verify that the status manager has not received any error statuses during construction.
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertTrue("No statuses should be recorded during normal construction", statuses.isEmpty());
    }

    /*** 3. SUPPORTING CLASSES FOR EDGE CASES ***/

    /**
     * A tiny subclass of {@link ModelInterpretationContext} that pretends to add an error
     * during construction (simulating a mis‑behaving MIC). It is used to ensure that the
     * SiftProcessor does not swallow or generate extra errors beyond what the MIC provides.
     */
    private static class ModelInterpretContextWithErrorInjection extends ModelInterpretationContext {
        public ModelInterpretContextWithErrorInjection(Context context) {
            super(context);
            // Simulate an error during MIC preparation.
            addError("Injected error for testing");
        }
    }
}
