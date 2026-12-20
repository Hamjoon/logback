package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Stack;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ModelHandlerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Constructor behaviour (context assignment)</li>
 *   <li>Default {@code getSupportedModelClass()} and {@code isSupportedModelType(...)} logic</li>
 *   <li>Overridden {@code getSupportedModelClass()} causing a negative match</li>
 *   <li>Handling of {@code null} model argument</li>
 *   <li>{@code postHandle(...)} default implementation (does nothing)</li>
 *   <li>{@code toString()} returns the concrete class name</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete stub
 * implementations that satisfy the required interfaces.
 */
public class ModelHandlerBaseTest {

    /* --------------------------------------------------------------------- */
    /*  Stub implementations required for the test suite                     */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods used by the
     *  tests are given concrete behaviour. All other methods throw
     *  {@link UnsupportedOperationException}. */
    private static class StubContext implements Context {

        private final StatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        // The following methods belong to {@link PropertyContainer} – not needed for tests
        @Override public void putProperty(String key, String value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
    }

    /** Minimal {@link StatusManager} – only stores the received {@link Status}
     *  objects for possible inspection. */
    private static class StubStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        // The remaining methods of the real interface are not needed for the
        // current test suite. They are supplied as no‑ops.
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public List<Status> getStatusList() { return statuses; }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status) { statuses.add(status); }
    }

    /** Simple {@link Model} subclass used to test class‑type matching. */
    private static class MyModel extends Model { }

    /** Another {@link Model} subclass – used to make the supported‑type check fail. */
    private static class AnotherModel extends Model { }

    /**
     * Concrete implementation of {@link ModelHandlerBase} that uses the default
     * {@code getSupportedModelClass()} (i.e. {@link Model}).
     */
    private static class DefaultHandler extends ModelHandlerBase {
        public DefaultHandler(Context context) {
            super(context);
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op – not needed for the tests
        }
    }

    /**
     * Concrete implementation that overrides {@code getSupportedModelClass()}
     * to return {@link AnotherModel}. This allows us to verify the negative
     * path of {@code isSupportedModelType(...)}.
     *
     * The {@code addError(...)} method is overridden to avoid dealing with
     * {@link StatusManager} – the test only cares about the boolean result.
     */
    private static class CustomHandler extends ModelHandlerBase {
        public CustomHandler(Context context) {
            super(context);
        }

        @Override protected Class<? extends Model> getSupportedModelClass() {
            return AnotherModel.class;
        }

        @Override public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op – not needed for the tests
        }

        @Override public void addError(String msg) {
            // Suppress real error handling – we only need the boolean outcome.
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorShouldAssignContext() {
        StubContext ctx = new StubContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        assertSame("Context set via constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void isSupportedModelType_ShouldReturnTrueForDefaultHandler() {
        StubContext ctx = new StubContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        Model model = new Model(); // plain Model instance

        assertTrue("DefaultHandler should accept plain Model instances",
                handler.isSupportedModelType(model));
    }

    @Test
    public void isSupportedModelType_ShouldReturnFalseWhenSubclassSpecifiesDifferentModel() {
        StubContext ctx = new StubContext();
        CustomHandler handler = new CustomHandler(ctx);
        Model model = new Model(); // not an instance of AnotherModel

        assertFalse("CustomHandler expects AnotherModel, so a plain Model must be rejected",
                handler.isSupportedModelType(model));
    }

    @Test
    public void isSupportedModelType_ShouldHandleNullModelGracefully() {
        StubContext ctx = new StubContext();
        DefaultHandler handler = new DefaultHandler(ctx);

        assertFalse("Passing null should result in false (and not throw)",
                handler.isSupportedModelType(null));
    }

    @Test
    public void postHandle_DefaultImplementationDoesNothing() throws Exception {
        StubContext ctx = new StubContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // No exception should be thrown – the method is a no‑op by default.
        handler.postHandle(mic, model);
    }

    @Test
    public void toString_ShouldReturnConcreteClassName() {
        StubContext ctx = new StubContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        assertEquals("toString() must return the fully qualified class name",
                DefaultHandler.class.getName(),
                handler.toString());
    }
}
