package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link EventEvaluatorModelHandler}.
 *
 * The tests are written without any external mocking framework – only concrete
 * helper classes that are defined inside this test file are used to fulfil the
 * required interfaces.
 */
public class EventEvaluatorModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper / Stub implementations
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores objects in a map. */
    static class SimpleContext implements Context {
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
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** Very small {@link EventEvaluator} implementation used for successful
     *  instantiation tests. */
    static class SimpleEventEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return true; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // ----- ContextAware -------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }

        // ----- LifeCycle ----------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Stub {@link DefaultNestedComponentRegistry} that returns a configurable
     *  default class name. */
    static class StubDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {
        private final String defaultClassName;

        StubDefaultNestedComponentRegistry(String defaultClassName) {
            this.defaultClassName = defaultClassName;
        }

        @Override
        public String findDefaultComponentTypeByTag(String tagName) {
            return defaultClassName;
        }
    }

    /** Subclass of {@link ModelInterpretationContext} that returns our stub
     *  {@link DefaultNestedComponentRegistry}. */
    static class StubModelInterpretationContext extends ModelInterpretationContext {
        private final DefaultNestedComponentRegistry registry;

        StubModelInterpretationContext(Context ctx, DefaultNestedComponentRegistry registry) {
            super(ctx);
            this.registry = registry;
        }

        @Override
        public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
            return registry;
        }
    }

    /** Minimal concrete {@link EventEvaluatorModel}. The original class
     *  provides getters for class name and component name – we expose setters
     *  via a subclass for test convenience. */
    static class TestEventEvaluatorModel extends EventEvaluatorModel {
        private String className;
        private String name;
        private String tag = "evaluator";

        TestEventEvaluatorModel(String className, String name) {
            this.className = className;
            this.name = name;
        }

        public String getClassName() { return className; }
        public String getName() { return name; }
        @Override public String getTag() { return tag; }
    }

    /** Subclass of the handler that captures messages sent via
     *  {@code addInfo / addWarn / addError}. */
    static class RecordingEventEvaluatorModelHandler extends EventEvaluatorModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        RecordingEventEvaluatorModelHandler(Context ctx) {
            super(ctx);
        }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex.getMessage()); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex.getMessage()); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getMessage()); }

        boolean isInError() {
            try {
                java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
                f.setAccessible(true);
                return f.getBoolean(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        EventEvaluator<?> getEvaluator() {
            try {
                java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
                f.setAccessible(true);
                return (EventEvaluator<?>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* -------------------------------------------------------------
     *  1.  Public API extraction (for documentation / verification)
     * ------------------------------------------------------------- */

    /**
     * Public methods of {@link EventEvaluatorModelHandler}.
     *
     * <pre>
     * public EventEvaluatorModelHandler(Context context)
     * public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
     * protected Class<EventEvaluatorModel> getSupportedModelClass()
     * public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     * public void postHandle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     * </pre>
     */

    /* -------------------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(ctx, mic);
        assertTrue(handler instanceof EventEvaluatorModelHandler);
    }

    @Test
    public void testHandleCreatesEvaluatorWhenClassNameIsProvided() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // use the fully‑qualified name of SimpleEventEvaluator
        String evaluatorClass = SimpleEventEvaluator.class.getName();
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(evaluatorClass, "myEval");

        handler.handle(mic, model);

        // No error flag should be set
        assertFalse(handler.isInError());

        // Evaluator must be on the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof SimpleEventEvaluator);
        SimpleEventEvaluator eval = (SimpleEventEvaluator) top;
        assertEquals("myEval", eval.getName());
        assertSame(ctx, eval.getContext());

        // internal evaluator reference should be the same instance
        assertSame(eval, handler.getEvaluator());
    }

    @Test
    public void testHandleUsesDefaultClassNameWhenAttributeMissing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);

        // Registry returns SimpleEventEvaluator as the default class for the <evaluator> tag
        StubDefaultNestedComponentRegistry registry = new StubDefaultNestedComponentRegistry(SimpleEventEvaluator.class.getName());
        StubModelInterpretationContext mic = new StubModelInterpretationContext(ctx, registry);

        // className is null (simulating missing attribute)
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(null, "defaultEval");

        handler.handle(mic, model);

        assertFalse(handler.isInError());
        assertTrue(mic.peekObject() instanceof SimpleEventEvaluator);
        SimpleEventEvaluator eval = (SimpleEventEvaluator) mic.peekObject();
        assertEquals("defaultEval", eval.getName());
    }

    @Test
    public void testHandleReportsErrorWhenNoClassNameAndNoDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        StubDefaultNestedComponentRegistry registry = new StubDefaultNestedComponentRegistry(null);
        StubModelInterpretationContext mic = new StubModelInterpretationContext(ctx, registry);

        TestEventEvaluatorModel model = new TestEventEvaluatorModel(null, "badEval");

        handler.handle(mic, model);

        assertTrue(handler.isInError());
        assertTrue(handler.errors.stream().anyMatch(msg -> msg.contains("Mandatory \"class\" attribute missing")));
        assertTrue(mic.isObjectStackEmpty()); // nothing was pushed
    }

    @Test
    public void testHandleReportsErrorWhenInstantiationFails() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Provide a non‑existent class name
        TestEventEvaluatorModel model = new TestEventEvaluatorModel("non.existent.ClassName", "badEval");

        handler.handle(mic, model);

        assertTrue(handler.isInError());
        assertTrue(handler.errors.stream().anyMatch(msg -> msg.contains("Could not create evaluator")));
        assertTrue(mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests for postHandle()
     * ------------------------------------------------------------- */

    @Test
    public void testPostHandleStartsEvaluatorAndRegistersItInMap() throws Exception {
        SimpleContext ctx = new SimpleContext();
        // Prepare an empty evaluator map in the context
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evaluatorMap);

        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Create and push a SimpleEventEvaluator manually (bypassing handle)
        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setContext(ctx);
        eval.setName("registeredEval");
        mic.pushObject(eval);

        // Inject the evaluator into the handler via reflection (as handle would have done)
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        f.setAccessible(true);
        f.set(handler, eval);

        // Execute postHandle
        handler.postHandle(mic, null);

        // Evaluator must have been started
        assertTrue(eval.isStarted());

        // Map must contain the evaluator
        assertSame(eval, evaluatorMap.get("registeredEval"));
    }

    @Test
    public void testPostHandleWarnsWhenStackTopIsNotEvaluator() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Push a dummy object instead of the evaluator
        mic.pushObject(new Object());

        // Inject a dummy evaluator (so inError is false)
        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setName("dummy");
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        f.setAccessible(true);
        f.set(handler, eval);

        handler.postHandle(mic, null);

        assertTrue(handler.warns.stream().anyMatch(msg -> msg.contains("The object on the top the of the stack is not the evaluator")));
        // The stack should remain unchanged (the dummy object stays)
        assertFalse(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleLogsErrorWhenEvaluatorMapIsMissing() throws Exception {
        SimpleContext ctx = new SimpleContext(); // No evaluator map put into the context
        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setName("noMapEval");
        mic.pushObject(eval);
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        f.setAccessible(true);
        f.set(handler, eval);

        handler.postHandle(mic, null);

        assertTrue(handler.errors.stream().anyMatch(msg -> msg.contains("Could not find EvaluatorMap")));
    }

    @Test
    public void testPostHandleHandlesExceptionDuringMapInsertion() throws Exception {
        SimpleContext ctx = new SimpleContext();
        // Provide a map that throws when put is called
        Map<String, EventEvaluator<?>> badMap = new HashMap<String, EventEvaluator<?>>() {
            @Override public EventEvaluator<?> put(String key, EventEvaluator<?> value) {
                throw new RuntimeException("boom");
            }
        };
        ctx.putObject(CoreConstants.EVALUATOR_MAP, badMap);

        RecordingEventEvaluatorModelHandler handler = new RecordingEventEvaluatorModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        SimpleEventEvaluator eval = new SimpleEventEvaluator();
        eval.setName("exceptionEval");
        mic.pushObject(eval);
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        f.setAccessible(true);
        f.set(handler, eval);

        handler.postHandle(mic, null);

        assertTrue(handler.errors.stream().anyMatch(msg -> msg.contains("Could not set evaluator named")));
    }
}
