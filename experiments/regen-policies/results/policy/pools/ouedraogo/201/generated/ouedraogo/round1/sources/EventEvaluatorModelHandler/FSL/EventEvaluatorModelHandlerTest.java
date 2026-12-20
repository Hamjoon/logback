package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.NOPStatusManager;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandlerTest {

    /* --------------------------------------------------------------
     * Minimal test implementations of library interfaces/classes
     * -------------------------------------------------------------- */

    /** Simple {@link Context} implementation that stores objects and properties
     *  and returns a no‑op {@link StatusManager}. */
    static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new NOPStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented with minimal stubs.
        // -----------------------------------------------------------------
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator generator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent event) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
    }

    /** Simple {@link EventEvaluator} that also implements {@link LifeCycle}. */
    static class TestEventEvaluator extends ch.qos.logback.core.status.ContextAwareBase
            implements EventEvaluator<Object>, LifeCycle {

        private String name;
        private boolean started = false;
        private Context context;

        @Override public boolean evaluate(Object event) { return true; }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return this.context; }

        @Override public void start() { this.started = true; }

        @Override public void stop() {}

        @Override public boolean isStarted() { return this.started; }
    }

    /** Registry that returns a configurable default class name for a given tag. */
    static class TestDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {
        private final String defaultClassName;

        TestDefaultNestedComponentRegistry(String defaultClassName) {
            this.defaultClassName = defaultClassName;
        }

        @Override
        public String findDefaultComponentTypeByTag(String tagName) {
            return defaultClassName;
        }
    }

    /** {@link ModelInterpretationContext} that returns a test registry. */
    static class TestModelInterpretationContext extends ModelInterpretationContext {
        private final DefaultNestedComponentRegistry registry;

        TestModelInterpretationContext(Context ctx, DefaultNestedComponentRegistry registry) {
            super(ctx);
            this.registry = registry;
        }

        @Override
        public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
            return registry;
        }
    }

    /** Simple {@link EventEvaluatorModel} whose getters can be set via constructor. */
    static class SimpleEventEvaluatorModel extends EventEvaluatorModel {
        private final String className;
        private final String name;
        private final String tag;

        SimpleEventEvaluatorModel(String className, String name, String tag) {
            this.className = className;
            this.name = name;
            this.tag = tag;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getTag() {
            return tag;
        }
    }

    /* --------------------------------------------------------------
     * Helper methods
     * -------------------------------------------------------------- */

    /** Retrieves the (package‑private) evaluator field from the handler. */
    private EventEvaluator<?> getEvaluator(EventEvaluatorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        f.setAccessible(true);
        return (EventEvaluator<?>) f.get(handler);
    }

    /** Retrieves the (package‑private) inError flag from the handler. */
    private boolean isInError(EventEvaluatorModelHandler handler) throws Exception {
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /* --------------------------------------------------------------
     * Test cases
     * -------------------------------------------------------------- */

    /** 1. Successful handle when the class name attribute is explicitly supplied. */
    @Test
    public void testHandle_WithExplicitClassName() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String evaluatorClass = TestEventEvaluator.class.getName();
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(evaluatorClass, "myEval", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // evaluator must be created and pushed on the stack
        EventEvaluator<?> evaluator = getEvaluator(handler);
        assertNotNull(evaluator);
        assertTrue(evaluator instanceof TestEventEvaluator);
        assertEquals("myEval", evaluator.getName());

        // object stack top must be the evaluator
        assertSame(evaluator, mic.peekObject());
    }

    /** 2. Successful handle when class name is missing but a default is found via the registry. */
    @Test
    public void testHandle_WithDefaultClassName() throws Exception {
        TestContext ctx = new TestContext();

        // Registry that returns TestEventEvaluator as the default for the tag "evaluator"
        TestDefaultNestedComponentRegistry registry = new TestDefaultNestedComponentRegistry(
                TestEventEvaluator.class.getName());

        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx, registry);
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(null, "defaultEval", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        EventEvaluator<?> evaluator = getEvaluator(handler);
        assertNotNull(evaluator);
        assertTrue(evaluator instanceof TestEventEvaluator);
        assertEquals("defaultEval", evaluator.getName());
        assertSame(evaluator, mic.peekObject());
    }

    /** 3. Handle fails because neither class name nor default is available – inError set. */
    @Test
    public void testHandle_MissingClassNameAndNoDefault() throws Exception {
        TestContext ctx = new TestContext();

        // Registry that returns null (no default)
        TestDefaultNestedComponentRegistry registry = new TestDefaultNestedComponentRegistry(null);
        TestModelInterpretationContext mic = new TestModelInterpretationContext(ctx, registry);
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(null, "noEval", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue(isInError(handler));
        // no object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    /** 4. postHandle starts the evaluator (LifeCycle) and registers it in the evaluator map. */
    @Test
    public void testPostHandle_StartsAndRegistersEvaluator() throws Exception {
        TestContext ctx = new TestContext();

        // Prepare evaluator map in the context
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evaluatorMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(TestEventEvaluator.class.getName(),
                "mapEval", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model); // creates and pushes evaluator

        // Now invoke postHandle
        handler.postHandle(mic, model);

        // Evaluator must have been started
        EventEvaluator<?> evaluator = getEvaluator(handler);
        assertTrue(evaluator instanceof LifeCycle);
        assertTrue(((LifeCycle) evaluator).isStarted());

        // Evaluator must have been removed from the object stack
        assertTrue(mic.isObjectStackEmpty());

        // Evaluator map must contain the evaluator under its name
        assertSame(evaluator, evaluatorMap.get("mapEval"));
    }

    /** 5. postHandle detects a mismatched object on top of the stack and issues a warning. */
    @Test
    public void testPostHandle_WarnOnMismatchedStackObject() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(TestEventEvaluator.class.getName(),
                "warnEval", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model); // pushes evaluator

        // Push an unrelated object on top of the stack
        Object stray = new Object();
        mic.pushObject(stray);

        // Capture the current stack size (should be 2)
        int stackSizeBefore = mic.getObjectStack().size();

        handler.postHandle(mic, model);

        // The stray object should still be on top because the evaluator was not popped
        assertSame(stray, mic.peekObject());
        assertEquals(stackSizeBefore, mic.getObjectStack().size());
    }

    /** 6. postHandle returns early when the handler is already in error state. */
    @Test
    public void testPostHandle_EarlyReturnWhenInError() throws Exception {
        TestContext ctx = new TestContext();

        // Force the handler into error state
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.setBoolean(handler, true);

        // Even if we pass a normal model, postHandle must do nothing
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(TestEventEvaluator.class.getName(),
                "ignored", "evaluator");

        // No exception should be thrown
        handler.postHandle(mic, model);

        // Stack must stay empty
        assertTrue(mic.isObjectStackEmpty());
    }

    /** 7. postHandle logs an error when the evaluator map is missing from the context. */
    @Test
    public void testPostHandle_ErrorWhenEvaluatorMapMissing() throws Exception {
        TestContext ctx = new TestContext(); // no evaluator map placed into context
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleEventEvaluatorModel model = new SimpleEventEvaluatorModel(TestEventEvaluator.class.getName(),
                "noMapEval", "evaluator");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);
        // Ensure evaluator is created
        assertNotNull(getEvaluator(handler));

        // postHandle should try to retrieve the map, find it null and add an error.
        // The NOPStatusManager swallows the message, we only verify that no exception is thrown.
        handler.postHandle(mic, model);
    }
}
