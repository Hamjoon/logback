package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;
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
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModelHandler}.
 * <p>
 * The tests purposefully avoid any external mocking frameworks for Logback
 * classes – instead lightweight concrete implementations are supplied in the
 * test file itself (see {@code TestContext}, {@code SimpleEventEvaluator},
 * {@code TestStatusManager} …).  This complies with the requirement to construct
 * real objects through the public constructors / factory methods that appear
 * in the supplied source code.
 */
public class EventEvaluatorModelHandlerTest {

    /** Simple {@link Context} implementation used by all tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();
        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link StatusManager} that records all added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        // The remaining methods of the interface are not required for the tests.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }

        // Helper to retrieve messages for assertions.
        List<String> getMessages(Level level) {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                if (level == Level.INFO && s.getLevel() == Status.INFO) msgs.add(s.getMessage());
                if (level == Level.WARN && s.getLevel() == Status.WARN) msgs.add(s.getMessage());
                if (level == Level.ERROR && s.getLevel() == Status.ERROR) msgs.add(s.getMessage());
            }
            return msgs;
        }

        enum Level { INFO, WARN, ERROR }
    }

    /** Very small {@link Status} implementation used by {@link TestStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(String message, Throwable t) {
            this.message = message;
            this.throwable = t;
            this.level = Status.INFO; // default – the exact level does not matter for our checks.
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return level; }
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
        @Override public void setOrigin(String origin) { }
        @Override public void setLevel(int level) { }
        @Override public void add(Status status) { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
    }

    /** Simple {@link EventEvaluator} implementation that also implements {@link LifeCycle}. */
    private static class SimpleEventEvaluator extends ch.qos.logback.core.ContextAwareBase
            implements EventEvaluator<Object>, LifeCycle {

        private String name;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return false; }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /** Test subclass of {@link EventEvaluatorModel} exposing the needed getters. */
    private static class TestEventEvaluatorModel extends EventEvaluatorModel {
        private final String className;
        private final String name;
        private final String tag;

        TestEventEvaluatorModel(String className, String name, String tag) {
            this.className = className;
            this.name = name;
            this.tag = tag;
        }

        @Override public String getClassName() { return className; }

        @Override public String getName() { return name; }

        @Override public String getTag() { return tag; }
    }

    private TestContext context;
    private ModelInterpretationContext mic;
    private EventEvaluatorModelHandler handler;

    @Before
    public void setUp() {
        context = new TestContext();
        mic = new ModelInterpretationContext(context);
        handler = new EventEvaluatorModelHandler(context);
    }

    /** Helper that creates a model pointing to {@link SimpleEventEvaluator}. */
    private TestEventEvaluatorModel makeValidModel(String evaluatorName) {
        return new TestEventEvaluatorModel(
                SimpleEventEvaluator.class.getName(),
                evaluatorName,
                "evaluator");
    }

    @Test
    public void handleCreatesEvaluatorAndPushesItOnStack() throws Exception {
        TestEventEvaluatorModel model = makeValidModel("myEval");

        handler.handle(mic, model);

        // the evaluator must have been pushed onto the MIC object stack
        Object top = mic.peekObject();
        assertThat(top, instanceOf(EventEvaluator.class));

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> eval = (EventEvaluator<Object>) top;
        assertEquals("myEval", eval.getName());

        // the evaluator must have received the context from the handler
        assertSame(context, eval.getContext());
    }

    @Test
    public void postHandleStartsEvaluatorAndRegistersItInContextMap() throws Exception {
        // arrange – call handle() first so that an evaluator is on the stack
        TestEventEvaluatorModel model = makeValidModel("registeredEval");
        handler.handle(mic, model);

        // pre‑condition: the context does NOT yet contain an evaluator map
        assertNull(context.getObject(CoreConstants.EVALUATOR_MAP));

        // act
        handler.postHandle(mic, model);

        // the evaluator should have been started (LifeCycle.start() called)
        Object obj = context.getObject(CoreConstants.EVALUATOR_MAP);
        assertNotNull("Evaluator map must have been created", obj);
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> map = (Map<String, EventEvaluator<?>>) obj;
        assertTrue("Map must contain the evaluator", map.containsKey("registeredEval"));
        EventEvaluator<?> eval = map.get("registeredEval");
        assertTrue("Evaluator must have been started", ((LifeCycle) eval).isStarted());

        // after postHandle the object stack must be empty (evaluator popped)
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void handleWithMissingClassAttributeSetsErrorAndDoesNotPush() throws Exception {
        // model without a class attribute; default registry will return null → error
        TestEventEvaluatorModel model = new TestEventEvaluatorModel(null, "noClass", "evaluator");

        handler.handle(mic, model);

        // No object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // Verify that an error status was recorded
        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        List<String> errors = sm.getMessages(TestStatusManager.Level.ERROR);
        assertThat(errors, hasItem(containsString("Mandatory \"class\" attribute missing for <evaluator>")));
    }

    @Test
    public void handleWithInvalidClassNameSetsErrorAndPreventsPostHandle() throws Exception {
        TestEventEvaluatorModel model = new TestEventEvaluatorModel("non.existent.ClassXYZ", "badEval", "evaluator");

        handler.handle(mic, model);

        // stack must stay empty because instantiation failed
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must exit early because inError flag is true
        handler.postHandle(mic, model);
        // No evaluator map must have been created
        assertNull(context.getObject(CoreConstants.EVALUATOR_MAP));

        // error status must have been recorded
        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        List<String> errors = sm.getMessages(TestStatusManager.Level.ERROR);
        assertThat(errors, hasItem(containsString("Could not create evaluator of type")));
    }

    @Test
    public void postHandleWarnsWhenStackTopIsNotTheEvaluator() throws Exception {
        // normal handle – pushes evaluator
        TestEventEvaluatorModel model = makeValidModel("warnEval");
        handler.handle(mic, model);

        // push a different object on purpose to create a mismatch
        mic.pushObject("someOtherObject");

        // invoke postHandle – it should notice the mismatch and log a warning
        handler.postHandle(mic, model);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        List<String> warnings = sm.getMessages(TestStatusManager.Level.WARN);
        assertThat(warnings, hasItem(containsString("The object on the top the of the stack is not the evaluator pushed earlier.")));

        // the mismatched object should still be on the stack (evaluator was not popped)
        assertFalse(mic.isObjectStackEmpty());
        assertEquals("someOtherObject", mic.peekObject());
    }

    @Test
    public void postHandleAddsErrorWhenEvaluatorMapIsMissing() throws Exception {
        // Ensure the context returns null for the evaluator map
        // (the default TestContext returns null, we just double‑check)
        assertNull(context.getObject(CoreConstants.EVALUATOR_MAP));

        TestEventEvaluatorModel model = makeValidModel("missingMapEval");
        handler.handle(mic, model);
        handler.postHandle(mic, model);

        // After postHandle an error about missing map must be recorded
        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        List<String> errors = sm.getMessages(TestStatusManager.Level.ERROR);
        assertThat(errors, hasItem(containsString("Could not find EvaluatorMap")));
    }
}
