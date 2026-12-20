package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelHandlerBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>default behaviour of {@code getSupportedModelClass()}</li>
 *   <li>the {@code isSupportedModelType(Model)} method for supported, unsupported and {@code null} models</li>
 *   <li>the {@code toString()} implementation</li>
 *   <li>that a concrete subclass can successfully invoke {@code handle(...)} without throwing</li>
 *   <li>error handling – the error message produced when an unsupported model is supplied</li>
 * </ul>
 *
 * <p>Only the public API shown in the problem statement is used.  No external
 * mocking frameworks are employed; instead, tiny concrete stub implementations
 * of {@link Context} and a custom {@link Model} subclass are provided inside the
 * test class.
 */
public class ModelHandlerBaseTest {

    /* --------------------------------------------------------------------- *
     *  Minimal stub implementation of the {@link Context} interface.
     *  Only the methods that are required for construction of the base class
     *  are implemented; the rest return benign defaults.
     * --------------------------------------------------------------------- */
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

    /* --------------------------------------------------------------------- *
     *  A concrete subclass of {@link ModelHandlerBase} used in the tests.
     *  It records the last error message received via {@code addError(...)}.
     * --------------------------------------------------------------------- */
    private static class TestHandler extends ModelHandlerBase {
        private String lastErrorMessage = null;

        TestHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            // No‑op implementation – the purpose of the test is not the handling logic.
        }

        @Override
        protected void addError(String msg) {
            // Capture the message for assertions.
            lastErrorMessage = msg;
            // Still delegate to the super implementation (which would forward to the StatusManager).
            super.addError(msg);
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /* --------------------------------------------------------------------- *
     *  A custom {@link Model} subclass to exercise the “unsupported model”
     *  branch of {@code isSupportedModelType(...)}.
     * --------------------------------------------------------------------- */
    private static class SpecificModel extends Model {
        private static final long serialVersionUID = 1L;
        // No additional behaviour – the class identity is sufficient.
    }

    /* --------------------------------------------------------------------- *
     *  A handler that overrides {@code getSupportedModelClass()} to return
     *  {@link SpecificModel}.  This enables us to test both the true and false
     *  paths of {@code isSupportedModelType(...)}.
     * --------------------------------------------------------------------- */
    private static class CustomHandler extends TestHandler {
        CustomHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper that creates a ready‑to‑use {@link ModelInterpretationContext}
     *  backed by a {@link SimpleContext}.
     * --------------------------------------------------------------------- */
    private static ModelInterpretationContext mic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /* --------------------------------------------------------------------- *
     *  TEST 1 – toString() must return the fully qualified class name.
     * --------------------------------------------------------------------- */
    @Test
    public void toStringReturnsClassName() {
        TestHandler handler = new TestHandler(new SimpleContext());
        assertEquals(TestHandler.class.getName(), handler.toString());
    }

    /* --------------------------------------------------------------------- *
     *  TEST 2 – default implementation supports any {@link Model} instance.
     * --------------------------------------------------------------------- */
    @Test
    public void defaultSupportedModelTypeIsTrue() {
        TestHandler handler = new TestHandler(new SimpleContext());
        Model genericModel = new Model();
        assertTrue("Default handler should accept a plain Model instance",
                handler.isSupportedModelType(genericModel));
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());
    }

    /* --------------------------------------------------------------------- *
     *  TEST 3 – custom supported class: passing a matching model yields true.
     * --------------------------------------------------------------------- */
    @Test
    public void customSupportedModelTypeTrue() {
        CustomHandler handler = new CustomHandler(new SimpleContext());
        SpecificModel specificModel = new SpecificModel();
        assertTrue("Handler should accept its declared SpecificModel", handler.isSupportedModelType(specificModel));
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());
    }

    /* --------------------------------------------------------------------- *
     *  TEST 4 – custom supported class: passing a non‑matching model yields false
     *            and records an appropriate error message.
     * --------------------------------------------------------------------- */
    @Test
    public void customSupportedModelTypeFalseRecordsError() {
        CustomHandler handler = new CustomHandler(new SimpleContext());
        Model genericModel = new Model(); // not an instance of SpecificModel
        assertFalse("Handler should reject a plain Model when expecting SpecificModel",
                handler.isSupportedModelType(genericModel));

        String error = handler.getLastErrorMessage();
        assertNotNull("An error message must be recorded for unsupported model", error);
        assertTrue("Error message should contain the expected class name",
                error.contains(SpecificModel.class.getName()));
    }

    /* --------------------------------------------------------------------- *
     *  TEST 5 – passing {@code null} to isSupportedModelType must return false
     *            without throwing and must record an error.
     * --------------------------------------------------------------------- */
    @Test
    public void nullModelIsHandledGracefully() {
        TestHandler handler = new TestHandler(new SimpleContext());
        assertFalse("null model should be considered unsupported", handler.isSupportedModelType(null));
        assertNotNull("Error message should be recorded when model is null", handler.getLastErrorMessage());
    }

    /* --------------------------------------------------------------------- *
     *  TEST 6 – concrete subclass can invoke handle(...) without throwing.
     * --------------------------------------------------------------------- */
    @Test
    public void handleDoesNotThrow() throws Exception {
        TestHandler handler = new TestHandler(new SimpleContext());
        Model model = new Model();
        ModelInterpretationContext mic = mic();

        // The method is declared to throw ModelHandlerException; we verify that
        // no exception is actually thrown for the trivial implementation.
        handler.handle(mic, model);
    }

    /* --------------------------------------------------------------------- *
     *  TEST 7 – postHandle default implementation does nothing and does not
     *            throw.  (Covered implicitly by invoking the method.)
     * --------------------------------------------------------------------- */
    @Test
    public void postHandleDefaultDoesNotThrow() throws Exception {
        TestHandler handler = new TestHandler(new SimpleContext());
        Model model = new Model();
        ModelInterpretationContext mic = mic();

        // The base class provides an empty implementation.
        handler.postHandle(mic, model);
    }
}
