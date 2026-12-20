package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional verification of each public method</li>
 *   <li>Edge‑case handling (null arguments, repeated calls, etc.)</li>
 *   <li>Verification that the {@code handle} method truly performs a no‑op</li>
 * </ul>
 * </p>
 *
 * <p>A tiny {@link SimpleContext} implementation is provided because the
 * library supplies only the {@code Context} interface.  The implementation
 * fulfills the contract sufficiently for the purposes of these tests while
 * avoiding any form of mocking or subclassing of library abstract classes.</p>
 */
public class NOPModelHandlerTest {

    /**
     * Minimal, functional implementation of {@link Context}.
     * Only the methods required for construction and basic getters are
     * meaningfully implemented; the rest return harmless defaults.
     */
    private static class SimpleContext implements Context {

        private String name = "simpleContext";
        private final Map<String, String> properties = Collections.emptyMap();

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
        public Map<String, String> getCopyOfPropertyMap() {
            return properties;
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
        public ExecutorService getAlternateExecutorService() {
            return getExecutorService();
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
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Utility method to create a fresh {@link SimpleContext}.
     */
    private Context createContext() {
        return new SimpleContext();
    }

    /**
     * Utility method to create a {@link ModelInterpretationContext}
     * backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(createContext());
    }

    /**
     * Utility method to create a plain {@link Model} instance.
     */
    private Model createModel() {
        return new Model();
    }

    // -----------------------------------------------------------------------
    // 1. Constructor tests
    // -----------------------------------------------------------------------

    @Test
    public void constructor_WithNonNullContext_ShouldCreateInstance() {
        Context ctx = createContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertNotNull("Handler should not be null", handler);
        // The handler inherits getContext() from ContextAwareBase
        assertSame("Handler should retain the supplied context", ctx, handler.getContext());
    }

    @Test
    public void constructor_WithNullContext_ShouldCreateInstance() {
        // The library does not explicitly forbid a null context.
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNotNull("Handler should be created even with null context", handler);
        assertNull("Context should be null when constructed with null", handler.getContext());
    }

    // -----------------------------------------------------------------------
    // 2. Static factory method tests (makeInstance)
    // -----------------------------------------------------------------------

    @Test
    public void makeInstance_WithValidArguments_ShouldReturnNewHandler() {
        Context ctx = createContext();
        ModelInterpretationContext mic = createMic();

        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory should return a non‑null handler", handler);
        assertSame("Handler should retain the supplied context", ctx, handler.getContext());
    }

    @Test
    public void makeInstance_WithNullContext_ShouldReturnHandlerWithNullContext() {
        ModelInterpretationContext mic = createMic();
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, mic);
        assertNotNull("Factory should still return a handler when context is null", handler);
        assertNull("Handler's context should be null", handler.getContext());
    }

    @Test
    public void makeInstance_WithNullInterpretationContext_ShouldIgnoreAndCreateHandler() {
        Context ctx = createContext();
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, null);
        assertNotNull("Factory should ignore a null MIC and still create a handler", handler);
        assertSame("Handler should retain the supplied context", ctx, handler.getContext());
    }

    // -----------------------------------------------------------------------
    // 3. handle(...) method tests
    // -----------------------------------------------------------------------

    @Test
    public void handle_WithValidMicAndModel_ShouldPerformNoOp() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        ModelInterpretationContext mic = createMic();
        Model model = createModel();

        // Record a property of the model that we expect to stay unchanged.
        model.setTag("originalTag");
        boolean wasHandledBefore = model.isHandled();

        // Invoke handle – it should not throw and must not modify the model.
        handler.handle(mic, model);

        assertEquals("Model tag must remain unchanged after handle()", "originalTag", model.getTag());
        assertEquals("Model handled flag must remain unchanged after handle()", wasHandledBefore, model.isHandled());
    }

    @Test
    public void handle_WithNullInterpretationContext_ShouldNotThrow() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        Model model = createModel();

        // The method body is empty; passing null should be safe.
        handler.handle(null, model);
        // No exception => test passes.
    }

    @Test
    public void handle_WithNullModel_ShouldNotThrow() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        ModelInterpretationContext mic = createMic();

        // Passing a null model must not cause any exception.
        handler.handle(mic, null);
        // No exception => test passes.
    }

    @Test
    public void handle_WithBothArgumentsNull_ShouldNotThrow() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        handler.handle(null, null);
        // No exception => test passes.
    }

    // -----------------------------------------------------------------------
    // 4. Inherited behaviour sanity checks (optional but useful)
    // -----------------------------------------------------------------------

    @Test
    public void toString_ShouldReturnNonNullString() {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        String s = handler.toString();
        assertNotNull("toString() must never return null", s);
    }

    @Test
    public void postHandle_InheritedDefault_ShouldDoNothingAndNotThrow() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        ModelInterpretationContext mic = createMic();
        Model model = createModel();

        // The default implementation in ModelHandlerBase is a no‑op.
        handler.postHandle(mic, model);
        // No exception => test passes.
    }

    @Test
    public void getSupportedModelClass_InheritedDefault_ShouldReturnNullByDefault() {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        // ModelHandlerBase's default implementation returns null (as per source code contracts).
        assertNull("Default getSupportedModelClass() should return null", handler.getSupportedModelClass());
    }

    @Test
    public void isSupportedModelType_InheritedDefault_ShouldReturnFalseWhenModelIsNull() {
        NOPModelHandler handler = new NOPModelHandler(createContext());
        assertFalse("Default isSupportedModelType(null) should return false", handler.isSupportedModelType(null));
    }
}
