package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ModelHandlerBaseTest {

    /**
     * Minimal {@link Context} implementation – only the methods required for the
     * tests are given real behaviour; the rest return harmless defaults.
     */
    private static class DummyContext implements Context {

        private final Map<String, Object> objectMap = Collections.emptyMap();

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(
                ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(
                ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(
                ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} that provides a trivial
     * implementation of the abstract {@code handle} method and exposes the
     * protected helpers for testing.
     */
    private static class DummyHandler extends ModelHandlerBase {

        DummyHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model)
                throws ModelHandlerException {
            // empty – not needed for the current tests
        }

        /** expose protected method for the test suite */
        Class<? extends Model> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        /** expose protected method for the test suite */
        boolean exposeIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    /**
     * Same as {@link DummyHandler} but overrides the supported model class to
     * simulate a handler that only accepts a specific subclass of {@link Model}.
     */
    private static class SpecificModelHandler extends DummyHandler {

        SpecificModelHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecialModel.class;
        }
    }

    /** a distinct {@link Model} subclass used to test unsupported‑type handling */
    private static class SpecialModel extends Model {
        // no additional behaviour required
    }

    @Test
    public void constructorShouldStoreContext() {
        DummyContext ctx = new DummyContext();
        DummyHandler handler = new DummyHandler(ctx);
        assertSame("Context passed to the constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void defaultSupportedModelClassIsModel() {
        DummyContext ctx = new DummyContext();
        DummyHandler handler = new DummyHandler(ctx);
        assertEquals("Default implementation must return Model.class",
                Model.class, handler.exposeSupportedModelClass());
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForModelInstance() {
        DummyContext ctx = new DummyContext();
        DummyHandler handler = new DummyHandler(ctx);
        Model model = new Model();
        assertTrue("A plain Model instance should be accepted by the default handler",
                handler.exposeIsSupportedModelType(model));
    }

    @Test
    public void isSupportedModelTypeReturnsFalseWhenModelIsNotOfSupportedSubclass() {
        DummyContext ctx = new DummyContext();
        SpecificModelHandler handler = new SpecificModelHandler(ctx);
        Model model = new Model(); // not a SpecialModel
        assertFalse("Handler that only supports SpecialModel must reject plain Model",
                handler.exposeIsSupportedModelType(model));
    }

    @Test
    public void isSupportedModelTypeHandlesNullGracefully() {
        DummyContext ctx = new DummyContext();
        DummyHandler handler = new DummyHandler(ctx);
        // According to the implementation a null model is not an instance of the supported class
        assertFalse("null should be treated as unsupported model type",
                handler.exposeIsSupportedModelType(null));
    }

    @Test
    public void postHandleDoesNothingByDefault() throws Exception {
        DummyContext ctx = new DummyContext();
        DummyHandler handler = new DummyHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        // The default implementation must not throw any exception
        handler.postHandle(mic, model);
    }

    @Test
    public void toStringReturnsFullyQualifiedClassName() {
        DummyContext ctx = new DummyContext();
        DummyHandler handler = new DummyHandler(ctx);
        assertEquals("toString should return the fully qualified class name",
                DummyHandler.class.getName(), handler.toString());
    }
}
