package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelHandlerBase}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Public API extraction and basic functionality verification.</li>
 *   <li>Edge‑case handling (null arguments, unsupported model types).</li>
 *   <li>Exception pathways (none are thrown by the base class itself, but we
 *   verify that the contract of {@code postHandle} is respected).</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * code or dependency signatures are used – no external helpers or mocking
 * frameworks are employed.
 */
public class ModelHandlerBaseTest {

    /* --------------------------------------------------------------
     *  Minimal concrete implementations required for testing
     * -------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that satisfies the
     * {@link ContextAwareBase} contract used by {@link ModelHandlerBase}.
     * All optional operations are no‑ops; methods returning objects give
     * harmless defaults (null, empty maps, etc.).
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} used for the
     * majority of tests.  It provides a trivial {@code handle} implementation
     * and captures any {@code addError} messages so that they can be asserted.
     */
    private static class TestHandler extends ModelHandlerBase {

        private final List<String> errorMessages = new ArrayList<>();

        public TestHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op – the base class does not prescribe any behaviour.
        }

        // expose the protected method for the test suite
        boolean isSupported(Model model) {
            return isSupportedModelType(model);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg); // keep the original behaviour (which may be a no‑op)
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /**
     * Variant of {@link TestHandler} that pretends to support only a
     * specific subclass of {@link Model}.  This enables testing of the
     * “unsupported model type” branch.
     */
    private static class SpecificModelHandler extends TestHandler {

        public SpecificModelHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }
    }

    /** Simple concrete {@link Model} subclass used to test type‑checking. */
    private static class SpecificModel extends Model {
        // No extra behaviour needed for the test.
    }

    /** Another concrete {@link Model} subclass that is *not* the supported type. */
    private static class OtherModel extends Model {
        // No extra behaviour needed for the test.
    }

    /* --------------------------------------------------------------
     *  Test cases – one per public (or protected) method of ModelHandlerBase
     * -------------------------------------------------------------- */

    @Test
    public void constructorShouldStoreContext() {
        Context ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertSame("Context provided to the constructor must be retrievable via getContext()", ctx,
                handler.getContext());
    }

    @Test
    public void getSupportedModelClassReturnsModelByDefault() {
        Context ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        // The method is protected; we access it via reflection.
        Class<?> supported = handler.getSupportedModelClass();
        assertEquals("Default implementation must return Model.class", Model.class, supported);
    }

    @Test
    public void isSupportedModelTypeAcceptsCompatibleModel() {
        Context ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        Model model = new Model(); // plain Model instance
        assertTrue("A plain Model instance should be supported by default", handler.isSupported(model));
        assertTrue("No error messages should have been recorded", handler.getErrorMessages().isEmpty());
    }

    @Test
    public void isSupportedModelTypeRejectsIncompatibleModel() {
        Context ctx = new SimpleContext();
        SpecificModelHandler handler = new SpecificModelHandler(ctx);
        // Pass a model that is NOT an instance of SpecificModel
        OtherModel other = new OtherModel();
        assertFalse("OtherModel should not be accepted by SpecificModelHandler", handler.isSupported(other));
        assertEquals("Exactly one error message should be recorded", 1, handler.getErrorMessages().size());
        String expectedPrefix = "This handler can only handle models of type [";
        assertTrue("Error message should contain the expected prefix",
                handler.getErrorMessages().get(0).startsWith(expectedPrefix));
    }

    @Test
    public void isSupportedModelTypeHandlesNullGracefully() {
        Context ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertFalse("null model should be reported as unsupported", handler.isSupported(null));
        assertEquals("Error should be logged for null argument", 1, handler.getErrorMessages().size());
    }

    @Test
    public void postHandleDoesNothingByDefault() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        // The default implementation is empty; we simply verify that no exception is thrown.
        handler.postHandle(mic, model);
    }

    @Test
    public void toStringReturnsFullyQualifiedClassName() {
        Context ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("toString should return the concrete class name",
                TestHandler.class.getName(), handler.toString());
    }
}
