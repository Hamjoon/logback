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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API surface (constructor, static factory, getters)</li>
 *   <li>Normal handling where a class name is supplied</li>
 *   <li>Handling when the class name is missing and a default is supplied by the registry</li>
 *   <li>Failure paths – missing class name and no default, invalid class name</li>
 *   <li>postHandle() – life‑cycle start, evaluator map registration, stack consistency and error handling</li>
 * </ul>
 *
 * <p>Only concrete classes from the public API are used; no mocking frameworks are employed.
 */
public class EventEvaluatorModelHandlerTest {

    /** Simple in‑memory {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link StatusManager} that records statuses for later inspection. */
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.List<Status> statuses = new java.util.ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public void add(Status status, int i, boolean b) { statuses.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(this, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(this, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(this, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(this, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(this, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(this, msg, ex)); }
    }

    /** Very small {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final StatusManager manager;
        private final String message;
        private final Throwable throwable;
        SimpleStatus(StatusManager m, String msg, Throwable t) { this.manager = m; this.message = msg; this.throwable = t; }
        @Override public int getLevel() { return 0; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimeStamp() { return System.currentTimeMillis(); }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public StatusManager getStatusManager() { return manager; }
    }

    /** Simple {@link EventEvaluator} that also implements {@link LifeCycle}. */
    public static class DummyEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return true; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** A concrete {@link EventEvaluatorModel} that lets us inject class‑name and evaluator name. */
    private static class TestEventEvaluatorModel extends EventEvaluatorModel {
        private String className;
        private String name;

        TestEventEvaluatorModel(String className, String name) {
            this.className = className;
            this.name = name;
        }

        public String getClassName() { return className; }
        public String getName() { return name; }
        @Override public String getTag() { return "evaluator"; }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
    }

    /** --------------------------------------------------------------------- *
     *  1.  Public API sanity checks
     *  --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        assertNotNull(handler);
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandlerType() {
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(context, mic);
        assertThat(handler, instanceOf(EventEvaluatorModelHandler.class));
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        // use reflection because the method is protected
        java.lang.reflect.Method m = EventEvaluatorModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<EventEvaluatorModel> cls = (Class<EventEvaluatorModel>) m.invoke(handler);
        assertEquals(EventEvaluatorModel.class, cls);
    }

    /** --------------------------------------------------------------------- *
     *  2.  Normal handling – explicit class name
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleCreatesEvaluatorAndPushesItWhenClassNameIsGiven()
            throws Exception {
        String evaluatorClass = DummyEvaluator.class.getName();
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(evaluatorClass, "myEval");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // the evaluator should be on top of the object stack
        Object top = mic.peekObject();
        assertThat(top, instanceOf(EventEvaluator.class));
        EventEvaluator<?> eval = (EventEvaluator<?>) top;
        assertEquals("myEval", eval.getName());
        assertSame(context, eval.getContext());

        // internal error flag must be false
        java.lang.reflect.Field err = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        err.setAccessible(true);
        assertFalse((Boolean) err.get(handler));
    }

    /** --------------------------------------------------------------------- *
     *  3.  Handling when class name attribute is missing – default registry
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleUsesDefaultClassWhenClassNameMissing()
            throws Exception {
        // model with empty class name – the handler will look up a default
        TestEventEvaluatorModel model = new TestEventEvaluatorModel("", "defEval");

        // install a custom DefaultNestedComponentRegistry that returns DummyEvaluator
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) {
                return DummyEvaluator.class.getName();
            }
        };
        mic.getDefaultNestedComponentRegistry().duplicate(registry); // copy our registry into mic

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertThat(top, instanceOf(EventEvaluator.class));
        EventEvaluator<?> eval = (EventEvaluator<?>) top;
        assertEquals("defEval", eval.getName());
    }

    /** --------------------------------------------------------------------- *
     *  4.  Failure paths – missing class name and no default
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleSetsErrorWhenClassNameMissingAndNoDefault()
            throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel("", "noDefault");

        // ensure the default registry returns null
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) { return null; }
        };
        mic.getDefaultNestedComponentRegistry().duplicate(emptyRegistry);

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // error flag must be true
        java.lang.reflect.Field err = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        err.setAccessible(true);
        assertTrue((Boolean) err.get(handler));

        // nothing should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  5.  Failure paths – class name that cannot be instantiated
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleSetsErrorWhenClassCannotBeInstantiated()
            throws Exception {
        // supply a class name that does not exist
        TestEventEvaluatorModel model = new TestEventEvaluatorModel("non.existent.Class", "badEval");

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        java.lang.reflect.Field err = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        err.setAccessible(true);
        assertTrue((Boolean) err.get(handler));

        // stack must be unchanged
        assertTrue(mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  6.  postHandle – normal path (evaluator implements LifeCycle)
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleStartsEvaluatorAndRegistersIt()
            throws Exception {
        // first handle to create and push the evaluator
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(DummyEvaluator.class.getName(),
                "postEval");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);
        // now invoke postHandle
        handler.postHandle(mic, model);

        // evaluator should have been started
        Object evalObj = context.getObject(CoreConstants.EVALUATOR_MAP);
        assertNull(evalObj); // map not yet created – we create it now

        // create the map manually to test registration
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, map);

        // re‑run postHandle now that map exists
        handler.postHandle(mic, model);

        assertTrue(map.containsKey("postEval"));
        EventEvaluator<?> stored = map.get("postEval");
        assertTrue(stored instanceof LifeCycle);
        assertTrue(((LifeCycle) stored).isStarted());
    }

    /** --------------------------------------------------------------------- *
     *  7.  postHandle – evaluator map missing (error path)
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleAddsErrorWhenEvaluatorMapIsMissing()
            throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(DummyEvaluator.class.getName(),
                "noMapEval");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // ensure the evaluator map is *not* present in the context
        assertNull(context.getObject(CoreConstants.EVALUATOR_MAP));

        // capture status count before postHandle
        int before = ((SimpleStatusManager) context.getStatusManager()).getCount();

        handler.postHandle(mic, model);

        int after = ((SimpleStatusManager) context.getStatusManager()).getCount();
        assertThat(after, is(greaterThan(before)));
        // the last status should be an error (we cannot guarantee the exact message)
        Status last = ((SimpleStatusManager) context.getStatusManager())
                .getCopyOfStatusList()
                .get(after - 1);
        assertThat(last.getMessage(), containsString("Could not find EvaluatorMap"));
    }

    /** --------------------------------------------------------------------- *
     *  8.  postHandle – stack top is not the evaluator (warn path)
     *  --------------------------------------------------------------------- */

    @Test
    public void testPostHandleWarnsWhenStackTopIsDifferent()
            throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(DummyEvaluator.class.getName(),
                "warnEval");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // push a different object on top of the stack
        mic.pushObject(new Object());

        int before = ((SimpleStatusManager) context.getStatusManager()).getCount();

        handler.postHandle(mic, model);

        int after = ((SimpleStatusManager) context.getStatusManager()).getCount();
        assertThat(after, is(greaterThan(before)));
        Status last = ((SimpleStatusManager) context.getStatusManager())
                .getCopyOfStatusList()
                .get(after - 1);
        assertThat(last.getMessage(), containsString("The object on the top the of the stack is not the evaluator"));
    }

    /** --------------------------------------------------------------------- *
     *  9.  Edge case – class name consists of only spaces (treated as missing)
     *  --------------------------------------------------------------------- */

    @Test
    public void testHandleTreatsAllSpacesAsMissingClassName()
            throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel("   ", "spaceEval");

        // registry returns DummyEvaluator as default
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) {
                return DummyEvaluator.class.getName();
            }
        };
        mic.getDefaultNestedComponentRegistry().duplicate(registry);

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertThat(top, instanceOf(EventEvaluator.class));
        EventEvaluator<?> eval = (EventEvaluator<?>) top;
        assertEquals("spaceEval", eval.getName());
    }
}
