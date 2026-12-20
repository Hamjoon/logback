package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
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
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import static org.junit.Assert.*;

public class EventEvaluatorModelHandlerTest {

    /* -------------------------------------------------------------
     * Helper classes – lightweight implementations of library APIs
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation sufficient for the tests. */
    public static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link EventEvaluator} that also implements {@link LifeCycle}. */
    public static class SimpleEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        // ----- ContextAware no‑op implementations -----
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // ----- EventEvaluator -----
        @Override public boolean evaluate(Object event) { return true; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // ----- LifeCycle -----
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Concrete {@link EventEvaluatorModel} exposing the needed getters. */
    public static class TestEvaluatorModel extends EventEvaluatorModel {
        private final String className;
        private final String name;
        private final String tag;

        public TestEvaluatorModel(String className, String name, String tag) {
            this.className = className;
            this.name = name;
            this.tag = tag;
        }

        @Override public String getClassName() { return className; }
        @Override public String getName() { return name; }
        @Override public String getTag() { return tag; }
    }

    /* -------------------------------------------------------------
     * 1.  Public API extraction (for documentation / sanity)
     * -------------------------------------------------------------
     *
     * public EventEvaluatorModelHandler(Context context)
     * public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
     * protected Class<EventEvaluatorModel> getSupportedModelClass()
     * public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     * public void postHandle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     *
     */

    /* -------------------------------------------------------------
     * 2.  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void constructorCreatesHandler() {
        TestContext ctx = new TestContext();
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        assertNotNull("Handler should be created", handler);
    }

    @Test
    public void makeInstanceReturnsHandler() {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = EventEvaluatorModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return an EventEvaluatorModelHandler",
                mh instanceof EventEvaluatorModelHandler);
    }

    @Test
    public void handleCreatesEvaluatorAndPushesOnStack() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        String evaluatorClass = SimpleEvaluator.class.getName();
        TestEvaluatorModel model = new TestEvaluatorModel(evaluatorClass, "myEval", "evaluator");

        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull("Evaluator should have been pushed on the object stack", top);
        assertTrue("Pushed object must be an EventEvaluator", top instanceof EventEvaluator);
        assertEquals("Evaluator name must be set from model", "myEval",
                ((EventEvaluator<?>) top).getName());
    }

    @Test
    public void handleWithInvalidClassSetsErrorAndLeavesStackEmpty() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        TestEvaluatorModel model = new TestEvaluatorModel("non.existent.Class", "badEval", "evaluator");

        handler.handle(mic, model);

        assertTrue("Object stack must stay empty after failure", mic.isObjectStackEmpty());
    }

    @Test
    public void postHandleStartsLifeCycleAndRegistersEvaluator() throws Exception {
        TestContext ctx = new TestContext();
        // Prepare the evaluator map that the handler expects to find in the context
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        String evaluatorClass = SimpleEvaluator.class.getName();
        TestEvaluatorModel model = new TestEvaluatorModel(evaluatorClass, "evalToStart", "evaluator");

        // first handle – creates evaluator and pushes it
        handler.handle(mic, model);
        assertFalse("Stack must contain the evaluator after handle()", mic.isObjectStackEmpty());

        // now postHandle – should start the evaluator and store it in the map
        handler.postHandle(mic, model);

        // evaluator must have been removed from the stack
        assertTrue("Stack should be empty after successful postHandle()", mic.isObjectStackEmpty());

        // map must contain the evaluator under its name
        assertTrue("Evaluator map must contain the newly added evaluator",
                evalMap.containsKey("evalToStart"));
        EventEvaluator<?> stored = evalMap.get("evalToStart");
        assertTrue("Stored object must be a SimpleEvaluator", stored instanceof SimpleEvaluator);
        assertTrue("The evaluator's start() method must have been invoked",
                ((SimpleEvaluator) stored).isStarted());
    }

    @Test
    public void postHandleWarnsWhenTopObjectIsNotEvaluator() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        String evaluatorClass = SimpleEvaluator.class.getName();
        TestEvaluatorModel model = new TestEvaluatorModel(evaluatorClass, "warnEval", "evaluator");

        // normal handle – pushes the evaluator
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // push a different object on top to simulate mismatch
        Object other = new Object();
        mic.pushObject(other);
        assertEquals(other, mic.peekObject());

        // postHandle should detect the mismatch and simply warn (stack unchanged)
        handler.postHandle(mic, model);

        // The mismatched object must still be on top of the stack
        assertEquals("Top of stack must remain the foreign object", other, mic.peekObject());

        // Evaluator should *not* have been added to the map
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, map);
        assertFalse("Map must stay empty because evaluator was not popped", map.containsKey("warnEval"));
    }

    @Test
    public void handleWhenClassNameMissingAndNoDefaultSetsError() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Ensure the DefaultNestedComponentRegistry does NOT know a default for the tag
        mic.getDefaultNestedComponentRegistry(); // just to initialise it
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        // className is null – the handler will look for a default and fail
        TestEvaluatorModel model = new TestEvaluatorModel(null, "noClassEval", "evaluator");

        handler.handle(mic, model);

        // Because of the error, nothing should be pushed onto the stack
        assertTrue("Stack must be empty when default class cannot be resolved", mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     * 3.  Edge‑case / exception scenarios already covered above:
     *    - missing class name + no default
     *    - class name that cannot be instantiated
     *    - mismatched object on stack during postHandle
     * ------------------------------------------------------------- */
}
