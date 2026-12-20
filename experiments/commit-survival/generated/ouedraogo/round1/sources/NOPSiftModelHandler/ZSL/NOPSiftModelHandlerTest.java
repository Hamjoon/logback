package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and context handling</li>
 *   <li>Factory method {@code makeInstance}</li>
 *   <li>Supported model class reporting</li>
 *   <li>Protected {@code isSupportedModelType} behaviour (via a test‑specific subclass)</li>
 *   <li>Empty {@code handle} implementation – it must not throw</li>
 *   <li>Inherited {@code toString}</li>
 * </ul>
 *
 * No external mocking frameworks are used; a minimal {@link StubContext}
 * implementation satisfies the {@link Context} contract for the purposes
 * of these tests.
 */
public class NOPSiftModelHandlerTest {

    /**
     * A very small stub implementation of {@link Context}.  Only the methods
     * required by the classes under test are given concrete (mostly no‑op)
     * implementations.  All other methods return {@code null} or sensible
     * defaults.
     */
    private static class StubContext implements Context {

        private String name = "stub";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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
     * Subclass that exposes the protected members of {@link NOPSiftModelHandler}
     * for testing.
     */
    private static class TestableNOPSiftModelHandler extends NOPSiftModelHandler {
        TestableNOPSiftModelHandler(Context context) {
            super(context);
        }

        /** expose protected method */
        @Override
        public Class<SiftModel> getSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        /** expose protected method */
        public boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    /** Helper to create a fresh stub context for each test. */
    private Context newStubContext() {
        return new StubContext();
    }

    /** Helper to create a fresh {@link ModelInterpretationContext}. */
    private ModelInterpretationContext newMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    @Test
    public void constructorShouldStoreContext() {
        Context ctx = newStubContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Context passed to constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void makeInstanceShouldReturnNonNullHandlerWithSameContext() {
        Context ctx = newStubContext();
        ModelInterpretationContext mic = newMic(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should not return null", handler);
        assertSame("Factory‑created handler must hold the provided context", ctx, handler.getContext());
    }

    @Test
    public void getSupportedModelClassReturnsSiftModelClass() {
        Context ctx = newStubContext();
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(ctx);
        assertEquals("Supported model class must be SiftModel.class",
                SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForSiftModel() {
        Context ctx = newStubContext();
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(ctx);
        SiftModel siftModel = new SiftModel();
        assertTrue("SiftModel should be reported as supported",
                handler.isSupported(siftModel));
    }

    @Test
    public void isSupportedModelTypeReturnsFalseForOtherModel() {
        Context ctx = newStubContext();
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(ctx);
        Model genericModel = new Model(); // plain Model, not a SiftModel
        assertFalse("Plain Model should NOT be reported as supported",
                handler.isSupported(genericModel));
    }

    @Test
    public void handleDoesNotThrowWhenGivenSupportedModel() throws Exception {
        Context ctx = newStubContext();
        ModelInterpretationContext mic = newMic(ctx);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        SiftModel model = new SiftModel();

        // The method is empty; we just verify that no exception bubbles up.
        handler.handle(mic, model);
    }

    @Test
    public void handleDoesNotThrowWhenGivenUnsupportedModel() throws Exception {
        Context ctx = newStubContext();
        ModelInterpretationContext mic = newMic(ctx);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        Model model = new Model(); // not a SiftModel

        // Even though the model type is not supported, the overridden method does nothing.
        handler.handle(mic, model);
    }

    @Test
    public void toStringShouldContainClassName() {
        Context ctx = newStubContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        String description = handler.toString();
        assertNotNull("toString must not return null", description);
        assertTrue("toString should contain simple class name",
                description.contains(NOPSiftModelHandler.class.getSimpleName()));
    }
}
