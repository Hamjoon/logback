package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors and factory method signatures.</li>
 *   <li>Basic functional behaviour (the class is a no‑op).</li>
 *   <li>Edge‑case handling such as {@code null} arguments.</li>
 *   <li>Inherited public API (e.g., {@code getContext()} and {@code toString()}).</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete stub implementations of
 * {@link Context} and {@link ModelInterpretationContext} are provided inside the test
 * class.
 */
public class NOPModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods return benign defaults; the implementation purposefully
     * avoids any side‑effects.
     */
    private static class SimpleContext implements Context {

        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Helper method that creates a fresh {@link ModelInterpretationContext}
     * backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /**
     * Helper method that creates a simple {@link Model} instance.
     */
    private Model newModel() {
        return new Model();
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Constructor tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_setsContext_correctly() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testCtx");

        NOPModelHandler handler = new NOPModelHandler(ctx);
        // The handler inherits getContext() from ContextAwareBase
        assertSame("Context passed to constructor should be stored", ctx, handler.getContext());
    }

    @Test
    public void constructor_allowsNullContext() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNull("Context should be null when constructor receives null", handler.getContext());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Factory method tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeInstance_createsNonNullHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = newMic();

        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertSame("Handler must retain the context supplied to factory", ctx, handler.getContext());
        assertTrue("Handler should be an instance of ModelHandlerBase", handler instanceof ModelHandlerBase);
    }

    @Test
    public void makeInstance_acceptsNullArguments() {
        // Both arguments are allowed to be null – the implementation ignores them.
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, null);
        assertNotNull("Factory method must handle null arguments and still return an instance", handler);
        assertNull("Context should be null when null is supplied", handler.getContext());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  handle(...) method tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void handle_doesNothingAndDoesNotThrow() throws ModelHandlerException {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        ModelInterpretationContext mic = newMic();
        Model model = newModel();

        // The method is a no‑op; we simply ensure it returns normally.
        handler.handle(mic, model);
    }

    @Test
    public void handle_acceptsNullArgumentsWithoutException() throws ModelHandlerException {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());

        // Both arguments are null – still a no‑op.
        handler.handle(null, null);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Inherited public API tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_returnsNonNullString() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        String s = handler.toString();
        assertNotNull("toString() must never return null", s);
        // The default implementation includes the class name; a minimal sanity check:
        assertTrue("toString() should contain the class name", s.contains(NOPModelHandler.class.getSimpleName()));
    }

    /* --------------------------------------------------------------------- */
    /* 5.  Edge‑case verification for isSupportedModelType (protected)      */
    /* --------------------------------------------------------------------- */
    // The method is protected in ModelHandlerBase; we can verify its behaviour
    // indirectly via reflection, ensuring that NOPModelHandler does not claim
    // support for any Model type (the base implementation returns false).

    @Test
    public void isSupportedModelType_isFalseForAnyModel() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        Model model = newModel();

        // Use reflection to access the protected method.
        java.lang.reflect.Method m = ModelHandlerBase.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(handler, model);
        assertFalse("NOPModelHandler should not support any specific Model type", result);
    }
}
