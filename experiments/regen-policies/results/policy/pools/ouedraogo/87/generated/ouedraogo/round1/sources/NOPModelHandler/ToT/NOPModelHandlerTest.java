package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.List;
import java.util.Stack;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class NOPModelHandlerTest {

    /**
     * Very small stub implementation of {@link Context}.  Only the methods that are
     * required for the tests are given a functional implementation; the rest return
     * harmless defaults.
     */
    private static class StubContext implements Context {
        private String name;
        private final Map<String, String> propertyMap = new java.util.HashMap<>();
        private final Map<String, Object> objectMap = new java.util.HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new java.util.HashMap<>(propertyMap);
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
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op (default method in the interface)
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} backed by the stub
     * {@link Context}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new StubContext());
    }

    /**
     * Test that the constructor correctly stores the supplied {@link Context}
     * and that the inherited {@code getContext()} method returns the same instance.
     */
    @Test
    public void constructor_shouldStoreContext() {
        StubContext ctx = new StubContext();
        ctx.setName("test-context");

        NOPModelHandler handler = new NOPModelHandler(ctx);

        assertSame("The context returned by getContext() must be the one supplied to the constructor",
                ctx, handler.getContext());
    }

    /**
     * Test the static factory method {@code makeInstance}.  It must return a
     * non‑null {@link NOPModelHandler} whose context equals the one passed in.
     * The {@code ModelInterpretationContext} argument is not used by the
     * implementation, but we still pass a valid object to verify that the method
     * tolerates it.
     */
    @Test
    public void makeInstance_shouldCreateHandlerWithGivenContext() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = newMic();

        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, mic);

        assertNotNull("Factory must not return null", handler);
        assertSame("Handler must retain the supplied context", ctx, handler.getContext());
        assertTrue("Handler must be an instance of ModelHandlerBase",
                handler instanceof ModelHandlerBase);
    }

    /**
     * Verify that {@code handle} does nothing and does not modify the supplied
     * {@link Model}.  The method must also not throw any exception, even when
     * {@code null} arguments are given (the implementation is empty).
     */
    @Test
    public void handle_shouldDoNothing_andNotThrow() {
        NOPModelHandler handler = new NOPModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        // Prepare a model with a distinct state
        Model model = new Model();
        model.setTag("initialTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // Call handle – it should not change the model
        handler.handle(mic, model);

        assertEquals("Tag must stay unchanged", "initialTag", model.getTag());
        assertEquals("Line number must stay unchanged", 42, model.getLineNumber());
        assertEquals("Body text must stay unchanged", "some body text", model.getBodyText());

        // Also verify that passing nulls does not cause NPE
        try {
            handler.handle(null, null);
        } catch (Exception e) {
            fail("handle(null, null) must not throw any exception, but threw: " + e);
        }
    }

    /**
     * Even though {@code NOPModelHandler} does not override {@code toString},
     * the inherited implementation from {@link ModelHandlerBase} should return a
     * non‑null, human‑readable description that contains the class name.
     */
    @Test
    public void toString_shouldContainClassName() {
        NOPModelHandler handler = new NOPModelHandler(new StubContext());
        String description = handler.toString();

        assertNotNull("toString must not return null", description);
        assertThat("toString should contain the simple class name",
                description, org.hamcrest.Matchers.containsString(NOPModelHandler.class.getSimpleName()));
    }
}
