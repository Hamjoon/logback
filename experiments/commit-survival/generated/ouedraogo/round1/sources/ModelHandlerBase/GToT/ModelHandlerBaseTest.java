package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelHandlerBase}.
 *
 * <p>The suite follows the collaborative steps described in the prompt:
 * <ol>
 *   <li>Extract public (or protected) methods.</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases / exceptional paths.</li>
 *   <li>Write dedicated tests for those edge‑cases.</li>
 *   <li>Merge everything into a single test class.</li>
 * </ol>
 *
 * <p>Because {@code ModelHandlerBase} is abstract we create two concrete
 * subclasses inside the test file:
 * <ul>
 *   <li>{@code DefaultHandler} – does not override {@code getSupportedModelClass()},
 *       therefore the default implementation (which returns {@code Model.class})
 *       is used.</li>
 *   <li>{@code SpecificHandler} – overrides {@code getSupportedModelClass()} to
 *       return a custom {@code SpecificModel} class, allowing us to test the
 *       “unsupported model” branch.</li>
 * </ul>
 *
 * <p>Both subclasses also override {@code addError(String)} so that we can
 * capture error messages without needing a real {@link ch.qos.logback.core.status.StatusManager}
 * implementation.
 *
 * <p>A very small {@link DummyContext} implementation is provided because the
 * base class requires a {@code Context} instance, but none of the tests depend
 * on its full behaviour.
 */
public class ModelHandlerBaseTest {

    // -------------------------------------------------------------------------
    // Helper / stub implementations
    // -------------------------------------------------------------------------

    /** Minimal {@link Context} implementation – only the methods required by
     *  {@link ContextAwareBase} are implemented. All other methods throw
     *  {@link UnsupportedOperationException}. */
    private static class DummyContext implements Context {

        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Simple concrete {@link Model} subclass used for “supported‑type” tests. */
    private static class SpecificModel extends Model {
        // No extra behaviour – the class exists solely for type discrimination.
    }

    /** Concrete handler that uses the default {@code getSupportedModelClass()}
     *  implementation (i.e. {@code Model.class}). */
    private static class DefaultHandler extends ModelHandlerBase {

        private String lastError;   // captured via overridden addError()

        public DefaultHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            // No‑op – not needed for the tests that focus on the base class.
        }

        /** Expose the protected {@code getSupportedModelClass()} for testing. */
        public Class<? extends Model> exposeSupportedClass() {
            return super.getSupportedModelClass();
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
            super.addError(msg); // still forward to the base implementation (no‑op in DummyContext)
        }

        public String getLastError() {
            return lastError;
        }
    }

    /** Concrete handler that only supports {@link SpecificModel}. */
    private static class SpecificHandler extends ModelHandlerBase {

        private String lastError;

        public SpecificHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            // No‑op.
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
            super.addError(msg);
        }

        public String getLastError() {
            return lastError;
        }
    }

    // -------------------------------------------------------------------------
    // 1.  Basic tests for each public / protected method
    // -------------------------------------------------------------------------

    @Test
    public void constructor_shouldStoreContext() {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        assertSame("Context passed to constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    @Test
    public void getSupportedModelClass_defaultImplementation_returnsModelClass() {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        assertEquals("Default implementation should return Model.class",
                Model.class, handler.exposeSupportedClass());
    }

    @Test
    public void isSupportedModelType_whenModelMatches_returnsTrueAndNoError() throws Exception {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        Model model = new Model(); // plain Model instance
        boolean result = handler.isSupportedModelType(model);
        assertTrue("Model of type Model should be supported", result);
        assertNull("No error should be recorded for supported model", handler.getLastError());
    }

    @Test
    public void postHandle_defaultImplementation_doesNothing() throws Exception {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        // No exception should be thrown – the method is intentionally empty.
        handler.postHandle(new ModelInterpretationContext(ctx), new Model());
    }

    @Test
    public void toString_returnsFullyQualifiedClassName() {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        assertEquals("toString() must return the class' fully qualified name",
                DefaultHandler.class.getName(),
                handler.toString());
    }

    // -------------------------------------------------------------------------
    // 2.  Edge‑case / exceptional path tests
    // -------------------------------------------------------------------------

    @Test
    public void isSupportedModelType_whenModelIsNull_returnsFalseAndLogsError() {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        boolean result = handler.isSupportedModelType(null);
        assertFalse("null model should not be considered supported", result);
        assertNotNull("An error message should be recorded for null model", handler.getLastError());
        assertTrue("Error message should contain the expected class name",
                handler.getLastError().contains(Model.class.getName()));
    }

    @Test
    public void isSupportedModelType_whenHandlerRestrictsType_returnsFalseAndLogsError() {
        DummyContext ctx = new DummyContext();
        SpecificHandler handler = new SpecificHandler(ctx);
        Model genericModel = new Model(); // not a SpecificModel
        boolean result = handler.isSupportedModelType(genericModel);
        assertFalse("Handler that only supports SpecificModel should reject plain Model", result);
        assertNotNull("Error message must be recorded when model type is unsupported", handler.getLastError());
        assertTrue("Error message should mention the supported class",
                handler.getLastError().contains(SpecificModel.class.getName()));
    }

    @Test
    public void isSupportedModelType_whenHandlerAcceptsSpecificModel_returnsTrue() {
        DummyContext ctx = new DummyContext();
        SpecificHandler handler = new SpecificHandler(ctx);
        SpecificModel specific = new SpecificModel();
        boolean result = handler.isSupportedModelType(specific);
        assertTrue("SpecificModel should be accepted by SpecificHandler", result);
        assertNull("No error should be recorded for a supported specific model", handler.getLastError());
    }

    @Test
    public void handle_isAbstractButCanBeInvokedWithoutException() throws Exception {
        DummyContext ctx = new DummyContext();
        DefaultHandler handler = new DefaultHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        // The concrete implementation does nothing and does not throw.
        handler.handle(mic, model);
    }

    @Test(expected = ModelHandlerException.class)
    public void handle_canPropagateModelHandlerException() throws Exception {
        // Create a handler that deliberately throws the checked exception.
        class ThrowingHandler extends ModelHandlerBase {
            ThrowingHandler(Context ctx) { super(ctx); }
            @Override public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
                throw new ModelHandlerException("forced");
            }
        }
        DummyContext ctx = new DummyContext();
        ThrowingHandler handler = new ThrowingHandler(ctx);
        handler.handle(new ModelInterpretationContext(ctx), new Model());
    }

    // -------------------------------------------------------------------------
    // 3.  Summary – all public/protected methods exercised
    // -------------------------------------------------------------------------
    // Methods covered:
    //   - ModelHandlerBase(Context)               → constructor test
    //   - protected Class<? extends Model> getSupportedModelClass()
    //                                            → default & overridden tests
    //   - protected boolean isSupportedModelType(Model)
    //                                            → true, false, null, specific‑type tests
    //   - abstract void handle(... )              → no‑op and exception‑propagation tests
    //   - public void postHandle(... )            → no‑op test
    //   - public String toString()                → class‑name test
}
