package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link EventEvaluatorModelHandler}.
 *
 * The tests use only the public API that is listed in the problem statement.
 * No external mocking frameworks are used – concrete test doubles are
 * implemented inline.
 */
public class EventEvaluatorModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Simple {@link Context} implementation used by the tests.
     *  ----------------------------------------------------------------- */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------------------------------------------------
     *  Simple {@link StatusManager} implementation that records all statuses.
     *  ----------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) { statuses.add(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { statuses.add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { statuses.add(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { statuses.add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { statuses.add(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { statuses.add(new SimpleStatus(Status.ERROR, msg, ex)); }

        // The remaining methods are not needed for the tests.
        @Override public void addStatus(Status status) { add(status); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public boolean isErrorFree() { return statuses.stream().noneMatch(s -> s.getLevel() == Status.ERROR); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg, Throwable ex, int noAppender) {}
        @Override public void addWarn(String msg, Throwable ex, int noAppender) {}
        @Override public void addError(String msg, Throwable ex, int noAppender) {}
        @Override public void addInfo(String msg, int noAppender) {}
        @Override public void addWarn(String msg, int noAppender) {}
        @Override public void addError(String msg, int noAppender) {}
        @Override public void addInfo(String msg, Throwable ex, int noAppender, String logName) {}
        @Override public void addWarn(String msg, Throwable ex, int noAppender, String logName) {}
        @Override public void addError(String msg, Throwable ex, int noAppender, String logName) {}
    }

    /** Minimal {@link Status} implementation used by {@link TestStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }
        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return "test"; }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public String toString() { return "SimpleStatus[level=" + level + ",msg=" + message + "]"; }
    }

    /** --------------------------------------------------------------------
     *  A very small {@link EventEvaluator} implementation used for the happy‑path
     *  tests. It also implements {@link LifeCycle} so that the handler can start it.
     *  ----------------------------------------------------------------- */
    public static class TestEvaluator extends ContextAwareBase implements EventEvaluator<Object>, LifeCycle {
        private String name;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return false; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** --------------------------------------------------------------------
     *  Helper that creates an {@link EventEvaluatorModel} and populates the
     *  private fields via reflection (className, name, tag).
     *  ----------------------------------------------------------------- */
    private EventEvaluatorModel createModel(String className, String name, String tag) throws Exception {
        EventEvaluatorModel model = new EventEvaluatorModel();
        // The concrete fields are not part of the public API, therefore we set them
        // reflectively. The names correspond to the actual Logback source.
        setField(model, "className", className);
        setField(model, "name", name);
        setField(model, "tag", tag);
        return model;
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** --------------------------------------------------------------------
     *  Test that a valid evaluator class name results in a correctly instantiated
     *  evaluator and that the object is pushed onto the MIC stack.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleCreatesEvaluatorAndPushesIt() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        String fqcn = TestEvaluator.class.getName();
        EventEvaluatorModel model = createModel(fqcn, "myEval", "evaluator");

        handler.handle(mic, model);

        // The evaluator should be on top of the MIC object stack
        Object top = mic.peekObject();
        assertTrue("Top of stack must be an EventEvaluator", top instanceof EventEvaluator);
        EventEvaluator<?> eval = (EventEvaluator<?>) top;
        assertEquals("myEval", eval.getName());
    }

    /** --------------------------------------------------------------------
     *  After a successful {@code handle}, {@code postHandle} must start the
     *  evaluator (because it implements {@link LifeCycle}) and store it in the
     *  evaluator map that lives in the {@link Context}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleStartsEvaluatorAndRegistersIt() throws Exception {
        TestContext context = new TestContext();
        // Prepare the evaluator map that the handler expects
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, evaluatorMap);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        String fqcn = TestEvaluator.class.getName();
        EventEvaluatorModel model = createModel(fqcn, "myEval", "evaluator");

        // first stage – create and push evaluator
        handler.handle(mic, model);
        // second stage – start it and register
        handler.postHandle(mic, model);

        // The evaluator must have been started
        Object topAfterPost = mic.peekObject();
        assertNull("Object stack should be empty after postHandle", topAfterPost);

        EventEvaluator<?> stored = evaluatorMap.get("myEval");
        assertNotNull("Evaluator must be registered in context map", stored);
        assertTrue("Stored evaluator must be started", ((LifeCycle) stored).isStarted());
    }

    /** --------------------------------------------------------------------
     *  When the class attribute is missing and the default component registry
     *  cannot supply a class name, the handler must go into error state and
     *  record appropriate error messages.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleMissingClassAttributeAndNoDefaultProducesError() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretContextWithEmptyRegistry(context);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // className == null triggers default lookup
        EventEvaluatorModel model = createModel(null, "noClassEval", "evaluator");

        handler.handle(mic, model);

        // Verify that the handler is in error state (private field 'inError')
        boolean inError = (boolean) getField(handler, "inError");
        assertTrue("Handler should be in error state", inError);

        // Verify that two error messages have been recorded
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
        assertEquals("Two error messages expected", 2, errorCount);
    }

    /** --------------------------------------------------------------------
     *  When an invalid class name is supplied, instantiation fails and the handler
     *  records an error.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleInvalidClassNameResultsInError() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        EventEvaluatorModel model = createModel("non.existing.ClassName", "badEval", "evaluator");

        handler.handle(mic, model);

        boolean inError = (boolean) getField(handler, "inError");
        assertTrue("Handler should be in error state after invalid class name", inError);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
        assertTrue("At least one error should be logged", errorCount >= 1);
    }

    /** --------------------------------------------------------------------
     *  If the evaluator map is missing from the context, {@code postHandle}
     *  must log an error but must not throw.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenEvaluatorMapMissingLogsError() throws Exception {
        TestContext context = new TestContext(); // no evaluator map added
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        String fqcn = TestEvaluator.class.getName();
        EventEvaluatorModel model = createModel(fqcn, "evalNoMap", "evaluator");

        handler.handle(mic, model);
        handler.postHandle(mic, model);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean found = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not find EvaluatorMap"));
        assertTrue("Error about missing EvaluatorMap must be logged", found);
    }

    /** --------------------------------------------------------------------
     *  Helper to read private fields via reflection.
     *  ----------------------------------------------------------------- */
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** --------------------------------------------------------------------
     *  A {@link ModelInterpretationContext} whose default nested component
     *  registry always returns {@code null} for {@code findDefaultComponentTypeByTag}.
     *  This lets us test the “no default class name” branch without touching the
     *  internal registry implementation.
     *  ----------------------------------------------------------------- */
    private static class ModelInterpretContextWithEmptyRegistry extends ModelInterpretationContext {
        ModelInterpretContextWithEmptyRegistry(Context context) {
            super(context);
        }

        @Override
        public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
            return new DefaultNestedComponentRegistry() {
                @Override public String findDefaultComponentTypeByTag(String tagName) {
                    return null; // simulate missing default
                }
                // other methods are not used by the test
                @Override public void duplicate(DefaultNestedComponentRegistry other) {}
                @Override public void add(Class<?> hostClass, String propertyName, Class<?> componentClass) {}
                @Override public Class<?> findDefaultComponentType(Class<?> hostClass, String propertyName) { return null; }
            };
        }
    }
}
