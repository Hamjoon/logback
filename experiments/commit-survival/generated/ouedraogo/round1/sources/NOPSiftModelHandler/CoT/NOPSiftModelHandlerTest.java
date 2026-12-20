package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors and factory method.</li>
 *   <li>Behaviour of {@code handle(..)} with normal and edge‑case arguments.</li>
 *   <li>Verification that the supplied {@link Context} is stored correctly.</li>
 * </ul>
 *
 * Only the public API that is visible in the supplied source code and its
 * declared dependencies is used – no external concrete Logback classes or
 * mocking frameworks are required.
 */
public class NOPSiftModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods return harmless defaults (null, empty collections,
     * zero, etc.) because the class under test does not interact with the
     * context beyond storing a reference.
     */
    private static class SimpleContext implements Context {

        private String name;

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { /* no‑op */ }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return 0L; }

        @Override public Object getConfigurationLock() { return new Object(); }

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

    /**
     * Helper to create a fresh {@link ModelInterpretationContext}
     * backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext createMic() {
        Context ctx = new SimpleContext();
        return new ModelInterpretationContext(ctx);
    }

    /** ------------------------------------------------------------
     *  1. Constructor – the supplied Context must be stored.
     *  ------------------------------------------------------------ */
    @Test
    public void constructorShouldStoreContext() {
        Context ctx = new SimpleContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Handler should keep the exact Context instance supplied to the constructor",
                ctx, handler.getContext());
    }

    /** ------------------------------------------------------------
     *  2. makeInstance – static factory creates a non‑null handler
     *     and propagates the Context.
     *  ------------------------------------------------------------ */
    @Test
    public void makeInstanceShouldCreateHandlerWithGivenContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(); // mic may be null, but we pass a real one
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertSame("Factory‑created handler must hold the supplied Context",
                ctx, handler.getContext());
    }

    /** ------------------------------------------------------------
     *  3. handle – normal usage (non‑null MIC and Model).  The method
     *     does nothing and must not throw.
     *  ------------------------------------------------------------ */
    @Test
    public void handleWithValidArgumentsDoesNotThrow() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        ModelInterpretationContext mic = createMic();
        Model model = new SiftModel();               // a supported model type
        // No exception expected
        handler.handle(mic, model);
    }

    /** ------------------------------------------------------------
     *  4. handle – edge case: both arguments are null.
     *     The implementation is empty, therefore it must silently
     *     accept nulls without throwing.
     *  ------------------------------------------------------------ */
    @Test
    public void handleWithNullArgumentsDoesNotThrow() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        // Both parameters are null – still must not raise an exception
        handler.handle(null, null);
    }

    /** ------------------------------------------------------------
     *  5. handle – edge case: a Model that is **not** a SiftModel.
     *     The method is a no‑op, so it should also succeed.
     *  ------------------------------------------------------------ */
    @Test
    public void handleWithNonSiftModelDoesNotThrow() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        ModelInterpretationContext mic = createMic();
        Model genericModel = new Model();            // plain Model, not a SiftModel
        handler.handle(mic, genericModel);
    }

    /** ------------------------------------------------------------
     *  6. getSupportedModelClass – although protected, we can verify
     *     its contract via reflection to ensure the handler reports the
     *     correct class (SiftModel).
     *  ------------------------------------------------------------ */
    @Test
    public void getSupportedModelClassReturnsSiftModelClass() throws Exception {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        // Use reflection because the method is protected
        java.lang.reflect.Method m = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SiftModel> result = (Class<SiftModel>) m.invoke(handler);
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, result);
    }

    /** ------------------------------------------------------------
     *  7. toString – inherited from ModelHandlerBase.  The default
     *     implementation returns a non‑null string; we simply assert
     *     that it does not crash.
     *  ------------------------------------------------------------ */
    @Test
    public void toStringShouldReturnNonNullString() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new SimpleContext());
        assertNotNull("toString() must never return null", handler.toString());
    }
}
