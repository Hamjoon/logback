package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelHandlerBaseTest {

    /**
     * Minimal {@link Context} implementation that satisfies the constructor of
     * {@link ModelHandlerBase}. All methods return {@code null} or harmless defaults
     * because the tests never rely on the real behaviour of a {@link Context}.
     */
    private static class DummyContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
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
        public java.util.Map<String, String> getCopyOfPropertyMap() {
            return java.util.Collections.emptyMap();
        }

        @Override
        public String getName() {
            return null;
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
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} used for the majority of the
     * tests. It exposes the protected methods we want to verify and records any
     * error messages reported via {@code addError}.
     */
    private static class TestHandler extends ModelHandlerBase {

        private String lastErrorMessage = null;

        TestHandler(Context context) {
            super(context);
        }

        /** expose protected method for the test */
        Class<? extends Model> exposeSupportedClass() {
            return getSupportedModelClass();
        }

        /** expose protected method for the test */
        boolean exposeIsSupportedModelType(Model model) {
            return isSupportedModelClass(model);
        }

        /** wrapper that calls the original protected method */
        private boolean isSupportedModelClass(Model model) {
            return super.isSupportedModelType(model);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // No‑op for the test
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            // intentionally do NOT delegate to super to avoid NPEs from a null StatusManager
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Subclass that overrides {@link ModelHandlerBase#getSupportedModelClass()}
     * to return a specific subclass of {@link Model}. Used to verify the
     * negative path of {@code isSupportedModelType}.
     */
    private static class CustomSupportedHandler extends TestHandler {

        CustomSupportedHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return CustomModel.class;
        }
    }

    /** Simple custom model subclass used in the overridden‑support test */
    private static class CustomModel extends Model {
        // No extra behaviour needed
    }

    @Test
    public void constructorShouldStoreContext() {
        DummyContext ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        assertSame("Context passed to constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void defaultSupportedModelClassIsModel() {
        DummyContext ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("Default supported model class must be Model.class",
                Model.class, handler.exposeSupportedClass());
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForDefaultSupportedClass() {
        DummyContext ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        Model model = new Model();
        assertTrue("isSupportedModelType should return true for a plain Model instance",
                handler.exposeIsSupportedModelType(model));
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());
    }

    @Test
    public void isSupportedModelTypeReturnsFalseAndRecordsErrorWhenUnsupported() {
        DummyContext ctx = new DummyContext();
        CustomSupportedHandler handler = new CustomSupportedHandler(ctx);
        // Pass a plain Model which is NOT an instance of CustomModel
        Model model = new Model();

        assertFalse("isSupportedModelType should return false when model type is not supported",
                handler.exposeIsSupportedModelType(model));

        String err = handler.getLastErrorMessage();
        assertNotNull("An error message must be recorded when model type is unsupported", err);
        assertTrue("Error message should contain the expected supported class name",
                err.contains(CustomModel.class.getName()));
    }

    @Test
    public void postHandleDoesNothingByDefault() throws Exception {
        DummyContext ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        // No exception should be thrown and no error should be recorded
        handler.postHandle(null, new Model());
        assertNull("postHandle should not record any error messages", handler.getLastErrorMessage());
    }

    @Test
    public void toStringReturnsFullyQualifiedClassName() {
        DummyContext ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("toString must return the fully qualified class name",
                TestHandler.class.getName(), handler.toString());
    }
}
