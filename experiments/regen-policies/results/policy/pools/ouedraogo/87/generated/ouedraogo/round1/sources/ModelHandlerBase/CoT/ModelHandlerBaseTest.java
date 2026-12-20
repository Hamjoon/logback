package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ModelHandlerBase}.
 * <p>
 * The tests verify:
 * <ul>
 *   <li>Public API signatures are correctly exposed.</li>
 *   <li>Default behaviour of the base class (supported model class, {@code toString()}, etc.).</li>
 *   <li>Edge‑case handling of {@code isSupportedModelType} (null model, unsupported type).</li>
 *   <li>That {@code postHandle} does nothing by default and does not throw.</li>
 *   <li>Propagation of a {@link ModelHandlerException} from an implementation of {@code handle}.</li>
 * </ul>
 * </p>
 */
public class ModelHandlerBaseTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests.
     *  ---------------------------------------------------------------------*/

    /** Minimal {@link Context} implementation – all methods are no‑ops or return null. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Simple concrete subclass of {@link ModelHandlerBase} used for the majority of tests. */
    private static class TestHandler extends ModelHandlerBase {
        String lastErrorMessage = null;   // captures the most recent call to addError

        TestHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // No‑op implementation – used only to make the class concrete.
        }

        @Override
        public void addError(String msg) {
            // capture the error message instead of delegating to the real StatusManager
            this.lastErrorMessage = msg;
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            super.addError(msg, ex);
        }

        /** Helper to reset captured error state between tests. */
        void resetError() {
            lastErrorMessage = null;
        }
    }

    /** Subclass that restricts supported model type to {@link DummyModel}. */
    private static class SpecificHandler extends TestHandler {
        SpecificHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return DummyModel.class;
        }
    }

    /** Dummy {@link Model} subclass used to test unsupported‑type handling. */
    private static class DummyModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    /** -----------------------------------------------------------------------
     *  1.  List of public methods (extracted from the source)
     *  ---------------------------------------------------------------------*/
    // Constructor: ModelHandlerBase(Context)
    // protected Class<? extends Model> getSupportedModelClass()
    // protected boolean isSupportedModelType(Model)
    // public abstract void handle(ModelInterpretationContext, Model) throws ModelHandlerException
    // public void postHandle(ModelInterpretationContext, Model) throws ModelHandlerException
    // public String toString()

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void constructorShouldStoreContext() {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        assertSame("Context passed to constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void defaultSupportedModelClassIsModel() {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("Default supported model class should be Model.class",
                Model.class, handler.getSupportedModelClass());
    }

    @Test
    public void isSupportedModelTypeReturnsTrueForSupportedModel() {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        Model model = new Model(); // plain Model instance
        boolean result = handler.isSupportedModelType(model);
        assertTrue("isSupportedModelType should return true for a Model instance", result);
        assertNull("No error should be recorded for a supported model", handler.lastErrorMessage);
    }

    @Test
    public void postHandleDoesNothingByDefault() throws ModelHandlerException {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        // Should not throw any exception
        handler.postHandle(mic, model);
    }

    @Test
    public void toStringReturnsClassName() {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("toString() must return the fully qualified class name",
                TestHandler.class.getName(), handler.toString());
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void isSupportedModelTypeReturnsFalseWhenModelIsNotInstanceOfSupportedClass() {
        Context ctx = new DummyContext();
        SpecificHandler handler = new SpecificHandler(ctx);
        Model regularModel = new Model(); // not an instance of DummyModel
        boolean result = handler.isSupportedModelType(regularModel);
        assertFalse("isSupportedModelType should return false for an unsupported model type", result);
        assertNotNull("Error message should be recorded when model type is unsupported", handler.lastErrorMessage);
        assertTrue("Error message must contain the expected supported class name",
                handler.lastErrorMessage.contains(DummyModel.class.getName()));
    }

    @Test
    public void isSupportedModelTypeHandlesNullModelGracefully() {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        boolean result = handler.isSupportedModelType(null);
        assertFalse("Passing null should result in false", result);
        assertNotNull("An error message must be recorded when model is null", handler.lastErrorMessage);
        assertTrue("Error message should mention the supported class",
                handler.lastErrorMessage.contains(Model.class.getName()));
    }

    @Test
    public void handlePropagatesModelHandlerException() {
        Context ctx = new DummyContext();
        // Create a handler that deliberately throws the exception
        ModelHandlerBase throwingHandler = new ModelHandlerBase(ctx) {
            @Override
            public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                throw new ModelHandlerException(new IllegalArgumentException("boom"));
            }
        };
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        try {
            throwingHandler.handle(mic, model);
            fail("Expected ModelHandlerException to be thrown");
        } catch (ModelHandlerException e) {
            assertTrue("Root cause should be IllegalArgumentException",
                    e.getCause() instanceof IllegalArgumentException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    /** -----------------------------------------------------------------------
     *  4.  Additional sanity checks for overridden methods
     *  ---------------------------------------------------------------------*/

    @Test
    public void overriddenAddErrorCapturesMessage() {
        Context ctx = new DummyContext();
        TestHandler handler = new TestHandler(ctx);
        handler.addError("custom error");
        assertEquals("custom error", handler.lastErrorMessage);
    }
}
