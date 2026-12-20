package ch.qos.logback.core.sift;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPSiftModelHandler}.
 *
 * <p>All tests use only the public API that is listed in the problem statement.
 * No external mocking frameworks are used – a tiny concrete {@link SimpleContext}
 * implementation supplies the required {@link Context} contract.</p>
 */
public class NOPSiftModelHandlerTest {

    /** Minimal {@link Context} implementation that satisfies the compiler
     *  and provides harmless defaults for all required methods. */
    private static class SimpleContext implements Context {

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
            return "simple-context";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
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

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // default method – nothing to implement
        }
    }

    /** Helper to create a fresh handler together with a fresh context and MIC. */
    private static class Fixture {
        final SimpleContext context = new SimpleContext();
        final NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        final ModelInterpretationContext mic = new ModelInterpretationContext(context);
        final SiftModel siftModel = new SiftModel();
    }

    /** --------------------------------------------------------------------- *
     *  1. Constructor & basic inheritance contract
     *  --------------------------------------------------------------------- */
    @Test
    public void constructor_ShouldStoreProvidedContext() {
        Fixture f = new Fixture();

        // the handler inherits ContextAwareBase, therefore getContext() must return the same instance
        assertSame("Context supplied to constructor must be retrievable via getContext()", f.context, f.handler.getContext());

        // toString() is defined in ModelHandlerBase – it must not be null and should contain the class name
        String s = f.handler.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain simple class name", s.contains(NOPSiftModelHandler.class.getSimpleName()));
    }

    /** --------------------------------------------------------------------- *
     *  2. Static factory method {@code makeInstance}
     *  --------------------------------------------------------------------- */
    @Test
    public void makeInstance_ShouldReturnNewHandlerWithSameContext() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler h = NOPSiftModelHandler.makeInstance(ctx, mic);

        assertNotNull("Factory must not return null", h);
        assertSame("Factory must preserve the supplied context", ctx, h.getContext());
        assertNotSame("Factory should create a fresh instance each call", h,
                NOPSiftModelHandler.makeInstance(ctx, mic));
    }

    /** --------------------------------------------------------------------- *
     *  3. getSupportedModelClass – the handler only supports {@link SiftModel}
     *  --------------------------------------------------------------------- */
    @Test
    public void getSupportedModelClass_ShouldReturnSiftModelClass() {
        Fixture f = new Fixture();
        Class<SiftModel> cls = f.handler.getSupportedModelClass();
        assertEquals("Supported model class must be SiftModel", SiftModel.class, cls);
    }

    /** --------------------------------------------------------------------- *
     *  4. isSupportedModelType – protected helper from ModelHandlerBase
     *  --------------------------------------------------------------------- */
    @Test
    public void isSupportedModelType_ShouldRecogniseSiftModelOnly() throws Exception {
        Fixture f = new Fixture();

        // Use reflection to access the protected method
        java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        m.setAccessible(true);

        // Positive case: SiftModel instance
        boolean ok = (Boolean) m.invoke(f.handler, f.siftModel);
        assertTrue("SiftModel must be reported as supported", ok);

        // Negative case: generic Model (not a SiftModel)
        Model generic = new Model();
        boolean notOk = (Boolean) m.invoke(f.handler, generic);
        assertFalse("Plain Model must be reported as unsupported", notOk);
    }

    /** --------------------------------------------------------------------- *
     *  5. handle – no‑op implementation
     *  --------------------------------------------------------------------- */
    @Test
    public void handle_ShouldDoNothingAndNotThrow() throws ModelHandlerException {
        Fixture f = new Fixture();

        // Record a property of the model before invoking handle
        f.siftModel.setTag("originalTag");
        f.siftModel.setLineNumber(42);

        // Invoke handle – it must not throw and must not modify the model nor the MIC
        f.handler.handle(f.mic, f.siftModel);

        // Verify model unchanged
        assertEquals("Tag must remain unchanged after handle()", "originalTag", f.siftModel.getTag());
        assertEquals("Line number must remain unchanged after handle()", 42, f.siftModel.getLineNumber());

        // Verify MIC unchanged (no objects pushed/popped)
        assertTrue("Object stack must stay empty after handle()", f.mic.isObjectStackEmpty());
        assertTrue("Model stack must stay empty after handle()", f.mic.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  6. handle with null arguments – still a no‑op (should not NPE)
     *  --------------------------------------------------------------------- */
    @Test
    public void handle_WithNullArguments_ShouldNotThrow() {
        Fixture f = new Fixture();
        try {
            f.handler.handle(null, null);
        } catch (Exception e) {
            fail("handle(null,null) must not throw any exception, but got: " + e);
        }
    }

    /** --------------------------------------------------------------------- *
     *  7. postHandle – default implementation in ModelHandlerBase is a no‑op
     *  --------------------------------------------------------------------- */
    @Test
    public void postHandle_ShouldNotThrow() {
        Fixture f = new Fixture();
        try {
            f.handler.postHandle(f.mic, f.siftModel);
        } catch (Exception e) {
            fail("postHandle must not throw any exception, but got: " + e);
        }
    }
}
