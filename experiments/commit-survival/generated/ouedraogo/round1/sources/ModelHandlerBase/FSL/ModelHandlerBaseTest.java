package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ModelHandlerBase}.
 *
 * The tests use minimal concrete implementations of {@link Context},
 * {@link StatusManager} and {@link Model} that are defined below.
 *
 * The test suite verifies:
 * <ul>
 *   <li>Constructor correctly stores the supplied {@link Context}.</li>
 *   <li>Default {@code getSupportedModelClass()} returns {@link Model}.</li>
 *   <li>{@code isSupportedModelType(Model)} returns {@code true} for supported models
 *       and {@code false} for unsupported ones, while emitting an error status.</li>
 *   <li>Behaviour when a {@code null} model is supplied.</li>
 *   <li>{@code toString()} returns the fully‑qualified class name.</li>
 *   <li>{@code postHandle(...)} does not throw and does not modify state.</li>
 * </ul>
 */
public class ModelHandlerBaseTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /** Very small {@link Context} implementation that only supplies a {@link StatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) { }
        @Override public void add(OnConsoleStatusListener listener) { }
        @Override public void remove(OnConsoleStatusListener listener) { }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void clear() { statuses.clear(); }

        /** Returns the messages of all recorded error statuses. */
        List<String> getErrorMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                if (s.getLevel() == Status.ERROR) {
                    msgs.add(s.getMessage());
                }
            }
            return msgs;
        }
    }

    /** A concrete subclass of {@link ModelHandlerBase} that does **not** override
     *  {@code getSupportedModelClass()}, thus inherits the default implementation. */
    private static class DefaultSupportedHandler extends ModelHandlerBase {
        public DefaultSupportedHandler(Context ctx) { super(ctx); }

        @Override public void handle(ModelInterpretationContext mic, Model model) { /* no‑op */ }

        /** Expose the protected method for testing via a public wrapper. */
        public Class<? extends Model> exposeSupportedClass() {
            return super.getSupportedModelClass();
        }
    }

    /** A concrete subclass that restricts handling to {@link SpecificModel}. */
    private static class SpecificSupportedHandler extends ModelHandlerBase {
        public SpecificSupportedHandler(Context ctx) { super(ctx); }

        @Override public void handle(ModelInterpretationContext mic, Model model) { /* no‑op */ }

        @Override protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }

        public Class<? extends Model> exposeSupportedClass() {
            return super.getSupportedModelClass();
        }
    }

    /** A simple subclass of {@link Model} used to test type‑restriction logic. */
    private static class SpecificModel extends Model {
        // No extra behaviour required for the tests.
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    @Test
    public void constructorShouldStoreContext() {
        TestContext ctx = new TestContext();
        DefaultSupportedHandler handler = new DefaultSupportedHandler(ctx);
        assertSame("Context passed to constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void defaultSupportedClassShouldBeModel() {
        TestContext ctx = new TestContext();
        DefaultSupportedHandler handler = new DefaultSupportedHandler(ctx);
        assertEquals("Default implementation should support Model.class",
                Model.class, handler.exposeSupportedClass());
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForSupportedModel() {
        TestContext ctx = new TestContext();
        DefaultSupportedHandler handler = new DefaultSupportedHandler(ctx);
        Model model = new Model(); // plain Model instance

        boolean result = handler.isSupportedModelType(model);
        assertTrue("Plain Model should be supported by the default handler", result);

        // No error status must have been recorded
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertTrue("No error messages should be recorded for a supported model",
                sm.getErrorMessages().isEmpty());
    }

    @Test
    public void isSupportedModelTypeReturnsFalseAndLogsErrorForUnsupportedModel() {
        TestContext ctx = new TestContext();
        SpecificSupportedHandler handler = new SpecificSupportedHandler(ctx);
        Model genericModel = new Model(); // not an instance of SpecificModel

        boolean result = handler.isSupportedModelType(genericModel);
        assertFalse("Handler that expects SpecificModel should reject a plain Model", result);

        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        List<String> errors = sm.getErrorMessages();
        assertEquals("Exactly one error message should be recorded", 1, errors.size());
        assertThat(errors.get(0), Matchers.containsString(SpecificModel.class.getName()));
    }

    @Test
    public void isSupportedModelTypeAcceptsSpecificModelWhenExpected() {
        TestContext ctx = new TestContext();
        SpecificSupportedHandler handler = new SpecificSupportedHandler(ctx);
        SpecificModel specific = new SpecificModel();

        boolean result = handler.isSupportedModelType(specific);
        assertTrue("SpecificModel should be accepted by handler that declares it supported", result);

        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertTrue("No error should be logged for a supported specific model", sm.getErrorMessages().isEmpty());
    }

    @Test
    public void isSupportedModelTypeHandlesNullModelGracefully() {
        TestContext ctx = new TestContext();
        DefaultSupportedHandler handler = new DefaultSupportedHandler(ctx);

        boolean result = handler.isSupportedModelType(null);
        assertFalse("null model should be considered unsupported", result);

        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        List<String> errors = sm.getErrorMessages();
        assertEquals("An error must be logged when model is null", 1, errors.size());
        assertThat(errors.get(0), Matchers.containsString(Model.class.getName()));
    }

    @Test
    public void toStringShouldReturnFullyQualifiedClassName() {
        TestContext ctx = new TestContext();
        DefaultSupportedHandler handler = new DefaultSupportedHandler(ctx);
        assertEquals("toString must return the class's fully qualified name",
                DefaultSupportedHandler.class.getName(),
                handler.toString());
    }

    @Test
    public void postHandleDoesNotThrowAndLeavesStateUntouched() throws Exception {
        TestContext ctx = new TestContext();
        DefaultSupportedHandler handler = new DefaultSupportedHandler(ctx);
        Model model = new Model();

        // The default implementation is empty; we simply verify that it does not
        // throw and does not modify the context's status manager.
        TestStatusManager smBefore = (TestStatusManager) ctx.getStatusManager();
        int errorCountBefore = smBefore.getErrorMessages().size();

        handler.postHandle(null, model); // passing null for MIC is allowed – method does nothing

        TestStatusManager smAfter = (TestStatusManager) ctx.getStatusManager();
        assertEquals("postHandle must not add any status entries", errorCountBefore,
                smAfter.getErrorMessages().size());
    }
}
