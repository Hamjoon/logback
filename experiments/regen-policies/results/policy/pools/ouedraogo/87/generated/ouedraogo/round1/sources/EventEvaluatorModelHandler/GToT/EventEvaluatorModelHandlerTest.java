package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModelHandler}.
 *
 * The suite covers:
 * <ul>
 *   <li>public API inspection</li>
 *   <li>normal execution paths for {@code handle}</li>
 *   <li>edge‑cases such as missing class name, missing default, and instantiation failures</li>
 *   <li>post‑handle logic (LifeCycle start, stack validation and map registration)</li>
 *   <li>internal error flag handling (via reflection)</li>
 * </ul>
 *
 * No external mocking frameworks are used – only tiny concrete test‑doubles that
 * implement the required Logback interfaces.
 */
public class EventEvaluatorModelHandlerTest {

    /** Simple {@link Context} implementation that stores objects in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Minimal {@link EventEvaluator} that also implements {@link LifeCycle}. */
    private static class SimpleEventEvaluator extends ContextAwareBase implements EventEvaluator<Object>, LifeCycle {
        private boolean started = false;
        private String name;

        @Override public boolean evaluate(Object event) { return true; }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /** Test double for {@link EventEvaluatorModel} exposing the needed getters. */
    private static class TestEventEvaluatorModel extends EventEvaluatorModel {
        private String className;
        private String name;
        private String tag = "evaluator";

        void setClassName(String className) { this.className = className; }
        void setEvaluatorName(String name) { this.name = name; }
        @Override public String getClassName() { return className; }
        @Override public String getName() { return name; }
        @Override public String getTag() { return tag; }
    }

    /** Stub {@link DefaultNestedComponentRegistry} that returns a configurable default class name. */
    private static class StubDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {
        private final String defaultClassName;

        StubDefaultNestedComponentRegistry(String defaultClassName) {
            this.defaultClassName = defaultClassName;
        }

        @Override public String findDefaultComponentTypeByTag(String tagName) {
            return defaultClassName;
        }
    }

    /** Extension of {@link ModelInterpretationContext} that allows us to inject our stub registry. */
    private static class TestModelInterpretationContext extends ModelInterpretationContext {
        private final DefaultNestedComponentRegistry registry;

        TestModelInterpretationContext(Context context, DefaultNestedComponentRegistry registry) {
            super(context);
            this.registry = registry;
        }

        @Override public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
            return registry;
        }
    }

    private SimpleContext context;
    private EventEvaluatorModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        handler = new EventEvaluatorModelHandler(context);
    }

    /** -----------------------------------------------------------------
     *  Public API extraction (step 1) – just a sanity check that the
     *  expected public methods exist.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPublicMethodsExistence() throws NoSuchMethodException {
        // constructor
        EventEvaluatorModelHandler.class.getConstructor(Context.class);

        // static factory
        EventEvaluatorModelHandler.class.getMethod("makeInstance", Context.class,
                ModelInterpretationContext.class);

        // getSupportedModelClass
        EventEvaluatorModelHandler.class.getDeclaredMethod("getSupportedModelClass");

        // handle
        EventEvaluatorModelHandler.class.getMethod("handle", ModelInterpretationContext.class, Model.class);

        // postHandle
        EventEvaluatorModelHandler.class.getMethod("postHandle", ModelInterpretationContext.class, Model.class);
    }

    /** -----------------------------------------------------------------
     *  Basic test for the static factory method.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        ModelHandlerBase mh = EventEvaluatorModelHandler.makeInstance(context,
                new ModelInterpretationContext(context));
        assertTrue(mh instanceof EventEvaluatorModelHandler);
        assertSame(context, mh.getContext());
    }

    /** -----------------------------------------------------------------
     *  Verify that {@code getSupportedModelClass} returns the correct class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        assertEquals(EventEvaluatorModel.class, handler.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------
     *  Scenario A – a fully‑qualified class name is supplied and the
     *  evaluator can be instantiated successfully.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithExplicitClassName() throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel();
        model.setClassName(SimpleEventEvaluator.class.getName());
        model.setEvaluatorName("myEval");

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        // the evaluator must be pushed onto the MIC stack
        Object top = mic.peekObject();
        assertTrue(top instanceof SimpleEventEvaluator);
        SimpleEventEvaluator eval = (SimpleEventEvaluator) top;
        assertEquals("myEval", eval.getName());

        // internal error flag must be false
        assertFalse(getInErrorFlag(handler));
    }

    /** -----------------------------------------------------------------
     *  Scenario B – class name missing, default class name found via the
     *  registry.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleMissingClassNameWithDefault() throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(); // className left null
        model.setEvaluatorName("defaultEval");

        // registry returns our SimpleEventEvaluator as the default type
        StubDefaultNestedComponentRegistry registry =
                new StubDefaultNestedComponentRegistry(SimpleEventEvaluator.class.getName());

        ModelInterpretationContext mic = new TestModelInterpretationContext(context, registry);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof SimpleEventEvaluator);
        SimpleEventEvaluator eval = (SimpleEventEvaluator) top;
        assertEquals("defaultEval", eval.getName());

        assertFalse(getInErrorFlag(handler));
    }

    /** -----------------------------------------------------------------
     *  Scenario C – class name missing and the registry cannot provide a
     *  default → handler goes into error state.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleMissingClassNameNoDefault() throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(); // className null
        model.setEvaluatorName("noDefault");

        StubDefaultNestedComponentRegistry emptyRegistry = new StubDefaultNestedComponentRegistry(null);
        ModelInterpretationContext mic = new TestModelInterpretationContext(context, emptyRegistry);

        handler.handle(mic, model);

        // error flag must be true and nothing should be pushed onto the stack
        assertTrue(getInErrorFlag(handler));
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------
     *  Scenario D – class name supplied but instantiation fails (class does
     *  not implement {@link EventEvaluator}).
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleInstantiationFailure() throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel();
        model.setClassName("java.lang.String"); // not an EventEvaluator
        model.setEvaluatorName("badEval");

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        assertTrue(getInErrorFlag(handler));
        assertTrue(mic.isObjectStackEmpty());
    }

    /** -----------------------------------------------------------------
     *  postHandle – normal flow: evaluator implements LifeCycle, stack is
     *  correct and an evaluator map exists in the context.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleSuccess() throws Exception {
        // prepare a working evaluator on the stack
        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setName("postEval");
        eval.setContext(context);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(eval);

        // place a mutable evaluator map into the context
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, map);

        // invoke postHandle
        handler.postHandle(mic, new TestEventEvaluatorModel());

        // evaluator should have been started
        assertTrue(eval.isStarted());

        // map must contain the evaluator under its name
        assertSame(eval, map.get("postEval"));
    }

    /** -----------------------------------------------------------------
     *  postHandle – error flag set earlier → method must return immediately.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenInError() throws Exception {
        // force the private error flag to true
        setInErrorFlag(handler, true);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // push a dummy object; it should stay untouched
        mic.pushObject(new Object());

        handler.postHandle(mic, new TestEventEvaluatorModel());

        // stack must still contain the dummy object
        assertFalse(mic.isObjectStackEmpty());
        assertTrue(mic.peekObject() instanceof Object);
    }

    /** -----------------------------------------------------------------
     *  postHandle – top of the stack is *not* the evaluator that was pushed
     *  during handle → a warning should be logged (we only verify that the
     *  stack content is unchanged).
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleStackMismatch() throws Exception {
        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setName("mismatchEval");
        eval.setContext(context);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // push a different object *after* the evaluator
        mic.pushObject(eval);
        mic.pushObject(new Object()); // this becomes the top

        // evaluator map so that we reach the branch that checks the stack
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, map);

        handler.postHandle(mic, new TestEventEvaluatorModel());

        // because of the mismatch, the evaluator must still be on the stack
        assertTrue(mic.peekObject() instanceof Object);
        // the evaluator should not have been removed, therefore the map stays empty
        assertTrue(map.isEmpty());
    }

    /** -----------------------------------------------------------------
     *  postHandle – evaluator map missing from the context → error path.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleMissingEvaluatorMap() throws Exception {
        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setName("noMapEval");
        eval.setContext(context);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(eval);

        // do NOT put a map into the context
        handler.postHandle(mic, new TestEventEvaluatorModel());

        // evaluator should have been popped (stack empty) even though map was missing
        assertTrue(mic.isObjectStackEmpty());
    }

    // -----------------------------------------------------------------
    // Helper methods to access the private `inError` flag via reflection.
    // -----------------------------------------------------------------
    private static boolean getInErrorFlag(EventEvaluatorModelHandler h) throws Exception {
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(h);
    }

    private static void setInErrorFlag(EventEvaluatorModelHandler h, boolean value) throws Exception {
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.setBoolean(h, value);
    }
}
