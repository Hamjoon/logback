package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public constructors and factory method signatures.</li>
 *   <li>Basic behaviour (no‑op handling).</li>
 *   <li>Edge cases such as {@code null} arguments.</li>
 * </ul>
 */
public class NOPModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * Only the methods that are invoked indirectly by the class under test are
     * implemented; the rest return harmless defaults.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";
        private final long birthTime = System.currentTimeMillis();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = new java.util.concurrent.ScheduledThreadPoolExecutor(1);
        private final ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return birthTime; }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /*** 1. Extracted public methods of NOPModelHandler ***/
    // public NOPModelHandler(Context context)
    // public static NOPModelHandler makeInstance(Context context, ModelInterpretationContext ic)
    // public void handle(ModelInterpretationContext interpretationContext, Model model)

    /*** 2. Basic test for the constructor ***/
    @Test
    public void testConstructorSetsContext() {
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        assertNotNull("Handler should be created", handler);
        assertSame("Handler must retain the supplied context", ctx, handler.getContext());
    }

    /*** 2. Constructor edge case – null context ***/
    @Test
    public void testConstructorWithNullContext() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNotNull("Handler should be created even with null context", handler);
        assertNull("Context should be null when passed null", handler.getContext());
    }

    /*** 3. Basic test for the static factory method ***/
    @Test
    public void testMakeInstanceCreatesHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should return a handler", handler);
        assertSame("Handler must retain the supplied context", ctx, handler.getContext());
    }

    /*** 3. Factory method edge case – null context ***/
    @Test
    public void testMakeInstanceWithNullContext() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, mic);
        assertNotNull("Handler should be created even when context is null", handler);
        assertNull("Context should be null when factory receives null", handler.getContext());
    }

    /*** 4. Basic test for handle – it should be a no‑op ***/
    @Test
    public void testHandleDoesNothing() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();               // a fresh model instance
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some text");

        NOPModelHandler handler = new NOPModelHandler(ctx);
        // invoke handle – expect no exception
        handler.handle(mic, model);

        // verify that the model state is unchanged
        assertEquals("Tag must stay unchanged", "testTag", model.getTag());
        assertEquals("Line number must stay unchanged", 42, model.getLineNumber());
        assertEquals("Body text must stay unchanged", "some text", model.getBodyText());
        // the handled flag should still be false because NOP handler does nothing
        assertFalse("Model should not be marked as handled", model.isHandled());
    }

    /*** 5. Edge case – handle called with null arguments ***/
    @Test
    public void testHandleWithNullParameters() {
        NOPModelHandler handler = new NOPModelHandler(new SimpleContext());
        // No exception must be thrown when both arguments are null
        handler.handle(null, null);
        // Also test each argument null individually
        Model model = new Model();
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        handler.handle(mic, null);   // model null
        handler.handle(null, model); // mic null
        // If we reach here, the method behaved as a true no‑op
    }

    /*** 6. Verify that postHandle inherited from ModelHandlerBase does not interfere ***/
    @Test
    public void testPostHandleInheritedNoOp() throws Exception {
        // ModelHandlerBase provides a default implementation that does nothing.
        // We simply ensure that invoking it on NOPModelHandler does not throw.
        Context ctx = new SimpleContext();
        NOPModelHandler handler = new NOPModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();
        handler.postHandle(mic, model); // should be a no‑op and not throw
    }
}
