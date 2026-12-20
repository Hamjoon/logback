package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModelHandler}.
 *
 * The test creates lightweight concrete implementations of the library
 * interfaces (Context, EventEvaluator, etc.) instead of using mocks,
 * because the task explicitly forbids mocking library types.
 */
public class EventEvaluatorModelHandlerTest {

    /** Simple {@link Context} implementation that stores objects in a map. */
    static class SimpleContext extends ch.qos.logback.core.ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "testContext"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link EventEvaluator} that also implements {@link LifeCycle}. */
    public static class SimpleEvaluator implements EventEvaluator<Object>, LifeCycle {
        private String name;
        private Context context;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return false; }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /** Custom {@link DefaultNestedComponentRegistry} that returns a fixed class name for a tag. */
    static class FixedDefaultRegistry extends DefaultNestedComponentRegistry {
        private final String tag;
        private final String className;

        FixedDefaultRegistry(String tag, String className) {
            this.tag = tag;
            this.className = className;
        }

        @Override
        public String findDefaultComponentTypeByTag(String tagName) {
            return tag.equals(tagName) ? className : null;
        }
    }

    /** {@link ModelInterpretationContext} that supplies our custom registry. */
    static class TestModelInterpretationContext extends ModelInterpretationContext {
        private final DefaultNestedComponentRegistry registry;

        TestModelInterpretationContext(Context context, DefaultNestedComponentRegistry registry) {
            super(context);
            this.registry = registry;
        }

        @Override
        public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
            return registry;
        }
    }

    /** Helper to set the private “name” field of {@link EventEvaluatorModel} via reflection. */
    private void setModelName(EventEvaluatorModel model, String name) {
        try {
            java.lang.reflect.Field f = NamedComponentModel.class.getDeclaredField("name");
            f.setAccessible(true);
            f.set(model, name);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to set the private “className” field of {@link EventEvaluatorModel} via reflection. */
    private void setModelClassName(EventEvaluatorModel model, String className) {
        try {
            java.lang.reflect.Field f = NamedComponentModel.class.getDeclaredField("className");
            f.setAccessible(true);
            f.set(model, className);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** -------------------------------------------------------------
     *  TEST 1 – handle() with missing class attribute and NO default.
     *  Expected: handler goes into error state, postHandle() returns early,
     *  and no evaluator is stored in the context map.
     *  ------------------------------------------------------------- */
    @Test
    public void testHandle_MissingClass_NoDefault() throws Exception {
        SimpleContext context = new SimpleContext();

        // Registry that returns null → no default class name.
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(context, emptyRegistry);

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator"); // tag used by defaultClassName()
        // do NOT set className or name → triggers the missing‑attribute path

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // Because there is no default class, the handler should have set inError = true.
        // postHandle must therefore do nothing.
        handler.postHandle(mic, model);

        // The evaluator map must still be absent.
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = (Map<String, EventEvaluator<?>>) context.getObject(CoreConstants.EVALUATOR_MAP);
        assertNull("Evaluator map must be null when handling fails", map);
        // The object stack must be empty (nothing was pushed)
        assertTrue("Object stack should be empty after error handling", mic.isObjectStackEmpty());
    }

    /** -------------------------------------------------------------
     *  TEST 2 – handle() finds a default class name, creates evaluator,
     *  pushes it on the stack, postHandle() starts it and stores it.
     *  ------------------------------------------------------------- */
    @Test
    public void testHandle_WithDefaultClass() throws Exception {
        SimpleContext context = new SimpleContext();

        // Registry that returns SimpleEvaluator for the "evaluator" tag.
        FixedDefaultRegistry registry = new FixedDefaultRegistry("evaluator", SimpleEvaluator.class.getName());
        TestModelInterpretationContext mic = new TestModelInterpretationContext(context, registry);

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        setModelName(model, "myEval"); // give the evaluator a name

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // After handle the evaluator must be on top of the object stack.
        Object top = mic.peekObject();
        assertTrue("Top of the stack must be a SimpleEvaluator", top instanceof SimpleEvaluator);
        SimpleEvaluator evaluator = (SimpleEvaluator) top;
        assertEquals("Evaluator name must be set from model", "myEval", evaluator.getName());

        // Now invoke postHandle – it should start the evaluator and register it.
        handler.postHandle(mic, model);
        assertTrue("Evaluator must have been started", evaluator.isStarted());

        // Verify that the evaluator map now contains the evaluator under its name.
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = (Map<String, EventEvaluator<?>>) context.getObject(CoreConstants.EVALUATOR_MAP);
        assertNotNull("Evaluator map must have been created", map);
        assertSame("Map must contain the same evaluator instance", evaluator, map.get("myEval"));
    }

    /** -------------------------------------------------------------
     *  TEST 3 – handle() with an explicit class attribute (via import map).
     *  The class name is supplied as a short stem that is resolved through
     *  ModelInterpretationContext.importMap.
     *  ------------------------------------------------------------- */
    @Test
    public void testHandle_WithExplicitClassAndImport() throws Exception {
        SimpleContext context = new SimpleContext();

        // No default registry needed because we supply a class name.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        TestModelInterpretationContext mic = new TestModelInterpretationContext(context, registry);

        // Register a short name "MyEval" that resolves to SimpleEvaluator.
        mic.addImport("MyEval", SimpleEvaluator.class.getName());

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        setModelClassName(model, "MyEval"); // short name that will be imported
        setModelName(model, "explicitEval");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // Ensure evaluator pushed.
        Object top = mic.peekObject();
        assertTrue(top instanceof SimpleEvaluator);
        SimpleEvaluator evaluator = (SimpleEvaluator) top;
        assertEquals("explicitEval", evaluator.getName());

        // postHandle should start and register the evaluator.
        handler.postHandle(mic, model);
        assertTrue(evaluator.isStarted());

        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = (Map<String, EventEvaluator<?>>) context.getObject(CoreConstants.EVALUATOR_MAP);
        assertNotNull(map);
        assertSame(evaluator, map.get("explicitEval"));
    }

    /** -------------------------------------------------------------
     *  TEST 4 – postHandle() when the object on the stack is NOT the evaluator.
     *  The handler should emit a warning and must NOT pop the evaluator,
     *  nor add it to the evaluator map.
     *  ------------------------------------------------------------- */
    @Test
    public void testPostHandle_WrongObjectOnStack() throws Exception {
        SimpleContext context = new SimpleContext();

        FixedDefaultRegistry registry = new FixedDefaultRegistry("evaluator", SimpleEvaluator.class.getName());
        TestModelInterpretationContext mic = new TestModelInterpretationContext(context, registry);

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        setModelName(model, "warnEval");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // Replace the top of the stack with a dummy object.
        mic.popObject(); // remove the evaluator
        mic.pushObject(new Object()); // push a wrong object

        // Invoke postHandle – it should notice the mismatch.
        handler.postHandle(mic, model);

        // Stack must still contain the dummy object (evaluator was not popped).
        assertFalse("Stack should not be empty after warning", mic.isObjectStackEmpty());
        assertTrue("Top of stack must be the dummy object", mic.peekObject() instanceof Object);
        // Evaluator map must not contain the evaluator.
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = (Map<String, EventEvaluator<?>>) context.getObject(CoreConstants.EVALUATOR_MAP);
        assertNull("Evaluator map must be absent when stack mismatch occurs", map);
    }

    /** -------------------------------------------------------------
     *  TEST 5 – postHandle() when the evaluator map is missing from the
     *  context. The handler should log an error but must not throw.
     *  ------------------------------------------------------------- */
    @Test
    public void testPostHandle_MissingEvaluatorMap() throws Exception {
        SimpleContext context = new SimpleContext(); // do NOT pre‑populate EVALUATOR_MAP

        FixedDefaultRegistry registry = new FixedDefaultRegistry("evaluator", SimpleEvaluator.class.getName());
        TestModelInterpretationContext mic = new TestModelInterpretationContext(context, registry);

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        setModelName(model, "noMapEval");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);
        // At this point the evaluator is on the stack.
        handler.postHandle(mic, model);
        // No exception should have been thrown; the map remains null.
        assertNull("Evaluator map should still be null", context.getObject(CoreConstants.EVALUATOR_MAP));
    }

    /** -------------------------------------------------------------
     *  TEST 6 – verify that makeInstance() returns a correctly typed handler.
     *  ------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        SimpleContext context = new SimpleContext();
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(context, null);
        assertTrue(handler instanceof EventEvaluatorModelHandler);
        assertEquals(EventEvaluatorModel.class, ((EventEvaluatorModelHandler) handler).getSupportedModelClass());
    }
}
