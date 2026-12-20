package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ModelHandlerBaseTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  Only the methods
     *  required for the tests are implemented; the rest return harmless
     *  defaults.
     * ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private String name = "SimpleContext";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for our tests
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
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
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

        @Override
        public void addImport(String stem, String fqcn) {
            // no‑op
        }

        @Override
        public Map<String, String> getImportMapCopy() {
            return Collections.emptyMap();
        }

        @Override
        public String getImport(String stem) {
            return null;
        }

        @Override
        public java.util.function.Supplier<? extends ch.qos.logback.core.joran.GenericXMLConfigurator> getConfiguratorSupplier() {
            return null;
        }

        @Override
        public void setConfiguratorSupplier(java.util.function.Supplier<? extends ch.qos.logback.core.joran.GenericXMLConfigurator> configuratorSupplier) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // The following methods are part of PropertyContainer (a super‑interface of
        // Context).  They are not used by the code under test, therefore they are
        // implemented as simple no‑ops.
        // -----------------------------------------------------------------
        @Override
        public void putObject(String key, Object value, boolean safe) {
            // no‑op
        }

        @Override
        public Object getObject(String key, boolean safe) {
            return null;
        }

        @Override
        public void putProperty(String key, String value, boolean safe) {
            // no‑op
        }

        @Override
        public String getProperty(String key, boolean safe) {
            return null;
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap(boolean safe) {
            return Collections.emptyMap();
        }
    }

    /** -----------------------------------------------------------------
     *  A concrete subclass of {@link ModelHandlerBase} that exposes the
     *  protected methods for testing and records any error messages.
     * ----------------------------------------------------------------- */
    private static class TestHandler extends ModelHandlerBase {

        private String lastErrorMessage = null;
        private boolean handleCalled = false;

        TestHandler(Context context) {
            super(context);
        }

        /** expose protected {@code getSupportedModelClass()} */
        public Class<? extends Model> exposeSupportedClass() {
            return super.getSupportedModelClass();
        }

        /** expose protected {@code isSupportedModelType(Model)} */
        public boolean exposeIsSupported(Model model) {
            return super.isSupportedModelType(model);
        }

        /** expose {@code postHandle} (default does nothing) */
        public void exposePostHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            super.postHandle(mic, model);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            handleCalled = true;
        }

        public boolean isHandleCalled() {
            return handleCalled;
        }

        @Override
        public void addError(String msg) {
            // capture the error message for assertions instead of delegating to the real
            // StatusManager (which would require a full logging context)
            lastErrorMessage = msg;
            // also keep the original behaviour (which would add a Status) for completeness
            super.addError(msg);
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /** -----------------------------------------------------------------
     *  A handler that pretends to support only {@link SpecificModel}.
     * ----------------------------------------------------------------- */
    private static class SpecificModel extends Model {
        // No extra behaviour required for the test
    }

    private static class SpecificHandler extends ModelHandlerBase {

        private String lastErrorMessage = null;

        SpecificHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }

        /* expose the protected method for the test */
        public boolean checkSupported(Model m) {
            return super.isSupportedModelType(m);
        }

        @Override
        public void addError(String msg) {
            lastErrorMessage = msg;
            super.addError(msg);
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // noop for this test
        }
    }

    /** -----------------------------------------------------------------
     *  Simple concrete subclass of {@link ModelInterpretationContext}
     *  – the real class already provides a public constructor that needs a
     *  {@link Context}.  We can use it directly.
     * ----------------------------------------------------------------- */
    private static ModelInterpretationContext createMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    // -----------------------------------------------------------------
    //  Test cases
    // -----------------------------------------------------------------

    @Test
    public void constructorShouldSetContext() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertSame("Context set by constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void defaultSupportedModelClassIsModel() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("Default supported model class should be Model.class",
                Model.class, handler.exposeSupportedClass());
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForModelInstance() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        Model model = new Model(); // concrete Model instance
        assertTrue("isSupportedModelType should return true for a Model instance", handler.exposeIsSupported(model));
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());
    }

    @Test
    public void isSupportedModelTypeReturnsFalseWhenModelNotSupported() {
        SimpleContext ctx = new SimpleContext();
        SpecificHandler handler = new SpecificHandler(ctx);
        Model genericModel = new Model(); // not a SpecificModel
        boolean result = handler.checkSupported(genericModel);
        assertFalse("Handler should reject a generic Model when it only supports SpecificModel", result);
        assertNotNull("Error message must be recorded when model type is unsupported", handler.getLastErrorMessage());
        assertThat(handler.getLastErrorMessage(),
                containsString(SpecificModel.class.getName()));
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForExactSupportedSubclass() {
        SimpleContext ctx = new SimpleContext();
        SpecificHandler handler = new SpecificHandler(ctx);
        SpecificModel specificModel = new SpecificModel();
        assertTrue("Handler should accept an instance of its declared supported subclass",
                handler.checkSupported(specificModel));
        assertNull("No error should be recorded when model is supported", handler.getLastErrorMessage());
    }

    @Test
    public void postHandleDoesNothingByDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        Model model = new Model();

        // The method should simply return without throwing.
        handler.exposePostHandle(mic, model);
        // No state change to verify; the absence of an exception is sufficient.
    }

    @Test
    public void toStringReturnsFullyQualifiedClassName() {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("toString should return the class's fully qualified name",
                TestHandler.class.getName(),
                handler.toString());
    }

    @Test
    public void handleMethodCanBeInvokedInConcreteSubclass() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = createMic(ctx);
        Model model = new Model();

        // invoke the concrete implementation
        handler.handle(mic, model);
        assertTrue("Concrete handle implementation should set the flag", handler.isHandleCalled());
    }
}
