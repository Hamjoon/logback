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

public class ModelHandlerBaseTest {

    /* -----------------------------------------------------------------------
     * Helper / stub implementations
     * ----------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all methods return null or no‑op. */
    private static class StubContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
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

    /** Concrete subclass of {@link ModelHandlerBase} used for testing. */
    private static class TestHandler extends ModelHandlerBase {

        /** Captured error message from overridden addError. */
        String lastErrorMessage = null;

        /** Flag to verify that handle() was invoked. */
        boolean handleInvoked = false;

        TestHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            handleInvoked = true;
        }

        /* expose protected methods for testing */
        public Class<? extends Model> publicGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        public boolean publicIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }

        @Override
        public void addError(String msg) {
            // capture the error instead of delegating to the real StatusManager
            lastErrorMessage = msg;
        }
    }

    /** Simple concrete Model implementation – behaves like the base Model. */
    private static class SimpleModel extends Model {
        // No additional behaviour needed for the tests
    }

    /** A class that is *not* a Model – used to test unsupported‑type handling. */
    private static class NotAModel {
        // empty
    }

    /* -----------------------------------------------------------------------
     * 1.  List of public methods (including constructor) – extracted from the
     *     source of ModelHandlerBase
     * -----------------------------------------------------------------------
     *
     *   public ModelHandlerBase(Context context)
     *   public void handle(ModelInterpretationContext mic, Model model)
     *          throws ModelHandlerException
     *   public void postHandle(ModelInterpretationContext mic, Model model)
     *          throws ModelHandlerException
     *   public String toString()
     *
     * ----------------------------------------------------------------------- */

    /* -----------------------------------------------------------------------
     * Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructorSetsContext() {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        assertSame("Context set by constructor should be retrievable via getContext()",
                ctx, handler.getContext());
    }

    @Test
    public void testToStringReturnsClassName() {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("toString() should return the fully‑qualified class name",
                TestHandler.class.getName(), handler.toString());
    }

    @Test
    public void testPostHandleDoesNothingByDefault() throws ModelHandlerException {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new SimpleModel();

        // Should not throw any exception and simply return
        handler.postHandle(mic, model);
    }

    @Test
    public void testHandleIsInvoked() throws ModelHandlerException {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new SimpleModel();

        assertFalse("handleInvoked flag must be false before call", handler.handleInvoked);
        handler.handle(mic, model);
        assertTrue("handleInvoked flag must be true after call", handler.handleInvoked);
    }

    /* -----------------------------------------------------------------------
     * Tests for the protected helper methods (exposed via the TestHandler)
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClassReturnsModelClassByDefault() {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        assertEquals("Default supported model class should be Model.class",
                Model.class, handler.publicGetSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelTypeWithSupportedModel() {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        Model model = new SimpleModel();

        boolean result = handler.publicIsSupportedModelType(model);
        assertTrue("A Model instance should be reported as supported", result);
        assertNull("No error should be recorded for a supported model", handler.lastErrorMessage);
    }

    @Test
    public void testIsSupportedModelTypeWithUnsupportedModel() {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);
        // NotAModel does NOT extend Model, therefore unsupported
        Model fakeModel = null; // we need a Model reference to pass, but we will pass an object that is NOT a Model via reflection
        // Since the method signature expects Model, we create a subclass of Model that we will trick the check into failing.
        // The easiest way is to override getSupportedModelClass in a derived handler – but we keep default behaviour.
        // Instead we pass a Model instance but change the handler to claim a different supported class.
        // For this test we will create an anonymous subclass that pretends to support a different class.

        TestHandler customHandler = new TestHandler(ctx) {
            @Override
            public Class<? extends Model> getSupportedModelClass() {
                // Pretend we only support a different (non‑existent) subclass
                return DummySupportedModel.class;
            }
        };
        Model model = new SimpleModel();

        boolean result = customHandler.publicIsSupportedModelType(model);
        assertFalse("Model should be reported as unsupported when handler expects another type", result);
        assertNotNull("Error message must be recorded for unsupported model", customHandler.lastErrorMessage);
        assertTrue("Error message should contain the expected class name",
                customHandler.lastErrorMessage.contains(DummySupportedModel.class.getName()));
    }

    /** Dummy class used only to change the expected supported model type. */
    private static class DummySupportedModel extends Model { }

    @Test
    public void testIsSupportedModelTypeWithNullModel() {
        StubContext ctx = new StubContext();
        TestHandler handler = new TestHandler(ctx);

        boolean result = handler.publicIsSupportedModelType(null);
        assertFalse("null model should be reported as unsupported", result);
        assertNotNull("Error message must be recorded when model is null", handler.lastErrorMessage);
        assertTrue("Error message should contain the supported class name",
                handler.lastErrorMessage.contains(Model.class.getName()));
    }
}
