package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPModelHandler}.
 *
 * <p>The test suite is written from the perspective of three “experts”.
 * Each expert contributed one test case per public method; the final
 * suite merges all contributions, adds a few edge‑case checks and
 * respects the constraints (no external mocking, only constructs provided
 * by the public API).</p>
 */
public class NOPModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /*  Minimal concrete implementations of library interfaces               */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Context} implementation needed for object creation. */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { /* no‑op */ }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "simple-context"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }

        // PropertyContainer default methods (if any) are already satisfied.
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases contributed by Expert A                                 */
    /* --------------------------------------------------------------------- */

    /** Expert A – verifies that the constructor stores the supplied {@link Context}. */
    @Test
    public void testConstructorStoresContext() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertSame("Handler should retain the context passed to the constructor", ctx, handler.getContext());
    }

    /** Expert A – checks that {@code makeInstance} creates a fresh handler with the right context. */
    @Test
    public void testMakeInstanceCreatesNewHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertNotSame("Factory should create a new instance each call", handler, NOPModelHandler.makeInstance(ctx, mic));
        assertSame("Context inside the handler must be the one supplied to the factory", ctx, handler.getContext());
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases contributed by Expert B                                 */
    /* --------------------------------------------------------------------- */

    /** Expert B – ensures that {@code handle} does not alter the model state. */
    @Test
    public void testHandleLeavesModelUnchanged() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();               // fresh model, all flags false
        NOPModelHandler handler = new NOPModelHandler(ctx);

        // Capture initial state
        boolean initiallyHandled = model.isHandled();
        boolean initiallySkipped = model.isSkipped();

        handler.handle(mic, model);              // method is a no‑op

        assertEquals("Handled flag must stay unchanged after NOP handle", initiallyHandled, model.isHandled());
        assertEquals("Skipped flag must stay unchanged after NOP handle", initiallySkipped, model.isSkipped());
    }

    /** Expert B – verifies that {@code handle} tolerates null arguments (no NPE). */
    @Test
    public void testHandleAcceptsNullParameters() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        // The method body is empty; it must not throw any exception even when arguments are null.
        handler.handle(null, null);
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases contributed by Expert C                                 */
    /* --------------------------------------------------------------------- */

    /** Expert C – checks that {@code toString} returns a non‑null string containing the class name. */
    @Test
    public void testToStringContainsClassName() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        String s = handler.toString();
        assertNotNull("toString must not return null", s);
        assertTrue("toString should contain the simple class name", s.contains(NOPModelHandler.class.getSimpleName()));
    }

    /** Expert C – asserts that the inherited {@code postHandle} does not throw. */
    @Test
    public void testPostHandleDoesNotThrow() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        // Default implementation is a no‑op; we only verify it does not raise.
        handler.postHandle(mic, model);
    }

    /* --------------------------------------------------------------------- */
    /*  Additional edge‑case validation (not tied to a specific expert)    */
    /* --------------------------------------------------------------------- */

    /** Verify that {@code isSupportedModelType} inherited from {@link ModelHandlerBase}
     *  returns {@code false} for an arbitrary model (NOP handler does not support any model). */
    @Test
    public void testIsSupportedModelTypeIsFalse() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        Model model = new Model();
        // The method is protected; we access it via reflection.
        try {
            java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
            m.setAccessible(true);
            boolean result = (boolean) m.invoke(handler, model);
            assertFalse("NOPModelHandler should not support any model type", result);
        } catch (Exception e) {
            fail("Reflection on isSupportedModelType failed: " + e);
        }
    }

    /** Verify that {@code getSupportedModelClass} (protected) returns {@code null}
     *  because NOP handler does not declare a supported model class. */
    @Test
    public void testGetSupportedModelClassIsNull() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        try {
            java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
            m.setAccessible(true);
            Class<?> cls = (Class<?>) m.invoke(handler);
            assertNull("NOPModelHandler should return null for supported model class", cls);
        } catch (Exception e) {
            fail("Reflection on getSupportedModelClass failed: " + e);
        }
    }
}
