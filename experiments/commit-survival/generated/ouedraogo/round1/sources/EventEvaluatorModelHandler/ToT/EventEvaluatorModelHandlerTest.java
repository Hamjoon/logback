package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>static factory {@code makeInstance}</li>
 *   <li>{@code getSupportedModelClass}</li>
 *   <li>normal {@code handle} flow (class name supplied)</li>
 *   <li>error handling when class attribute is missing and no default can be found</li>
 *   <li>{@code postHandle} when the evaluator implements {@link LifeCycle}</li>
 *   <li>{@code postHandle} when the object on top of the stack is not the evaluator (warning path)</li>
 *   <li>{@code postHandle} when the evaluator map is absent (error path)</li>
 * </ul>
 *
 * <p>Only public APIs listed in the prompt are used.  No external mocking frameworks are employed;
 * instead lightweight concrete test doubles are created for {@link Context},
 * {@link StatusManager} and {@link EventEvaluator}.
 */
public class EventEvaluatorModelHandlerTest {

    /** Simple {@link Context} implementation that stores objects in a map and records statuses. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) {}

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "test-context"; }

        @Override public void setName(String name) {}

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return this; }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) {}

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that records messages for later assertions. */
    private static class TestStatusManager implements StatusManager {
        final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // The remaining methods are not required for the tests.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
        @Override public void add(Status status, String origin) { add(status); }
        @Override public void add(Status status, Throwable t) { add(status); }
        @Override public void add(Status status, String origin, Throwable t) { add(status); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void add(Status status, String origin, String origin2) { add(status); }
        @Override public void addInfo(Status status, String origin) { add(status); }
        @Override public void addWarn(Status status, String origin) { add(status); }
        @Override public void addError(Status status, String origin) { add(status); }
        @Override public void addInfo(Status status, String origin, String origin2) { add(status); }
        @Override public void addWarn(Status status, String origin, String origin2) { add(status); }
        @Override public void addError(Status status, String origin, String origin2) { add(status); }
        @Override public void addInfo(Status status, Throwable t) { add(status); }
        @Override public void addWarn(Status status, Throwable t) { add(status); }
        @Override public void addError(Status status, Throwable t) { add(status); }
        @Override public void addInfo(Status status, String origin, Throwable t) { add(status); }
        @Override public void addWarn(Status status, String origin, Throwable t) { add(status); }
        @Override public void addError(Status status, String origin, Throwable t) { add(status); }
    }

    /** Minimal {@link Status} implementation used by {@link TestStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(String message, Throwable throwable, int level) {
            this.message = message;
            this.throwable = throwable;
            this.level = level;
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return level; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public String getLoggerContextVO() { return null; }
        @Override public String getOrigin() { return null; }
        @Override public void setOrigin(String origin) {}
    }

    /** Simple evaluator used for the successful path.  Implements both EventEvaluator and LifeCycle. */
    public static class SimpleEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
        @Override public boolean evaluate(Object event) { return true; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
    }

    private TestContext testContext;
    private ModelInterpretationContext mic;
    private EventEvaluatorModelHandler handler;

    @Before
    public void setUp() {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
        handler = new EventEvaluatorModelHandler(testContext);
    }

    /** Helper to retrieve the private {@code inError} flag via reflection. */
    private boolean getInErrorFlag(EventEvaluatorModelHandler h) throws Exception {
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(h);
    }

    /** Helper to retrieve the private {@code evaluator} field via reflection. */
    @SuppressWarnings("unchecked")
    private EventEvaluator<Object> getEvaluator(EventEvaluatorModelHandler h) throws Exception {
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("evaluator");
        f.setAccessible(true);
        return (EventEvaluator<Object>) f.get(h);
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        ModelHandlerBase mh = EventEvaluatorModelHandler.makeInstance(testContext, null);
        assertTrue(mh instanceof EventEvaluatorModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(EventEvaluatorModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWithValidClassNameCreatesEvaluatorAndPushesIt() throws Exception {
        // Prepare model with explicit class name and a name
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        model.setClassName(SimpleEvaluator.class.getName());
        model.setName("myEval");

        // Execute handle
        handler.handle(mic, model);

        // No error flag
        assertFalse(getInErrorFlag(handler));

        // Evaluator must be instantiated and placed on the MIC stack
        EventEvaluator<Object> eval = getEvaluator(handler);
        assertNotNull(eval);
        assertEquals("myEval", eval.getName());
        assertSame(eval, mic.peekObject());

        // Context must be set
        assertSame(testContext, eval.getContext());
    }

    @Test
    public void testHandleMissingClassAndNoDefaultSetsError() throws Exception {
        // Model without class attribute
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");   // tag is irrelevant because DefaultNestedComponentRegistry will be empty
        model.setName("noClass");

        // Ensure the MIC's default registry returns null (its default state does)
        handler.handle(mic, model);

        // The handler should have entered error state
        assertTrue(getInErrorFlag(handler));

        // No object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // Verify that two error messages were recorded (missing attribute + no default)
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statuses.size());
        assertTrue(statuses.get(0).getMessage().contains("Mandatory"));
        assertTrue(statuses.get(1).getMessage().contains("No default classname"));
    }

    @Test
    public void testPostHandleStartsEvaluatorAndRegistersInMap() throws Exception {
        // First, run a successful handle to set up the evaluator and stack
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        model.setClassName(SimpleEvaluator.class.getName());
        model.setName("evalForPost");

        handler.handle(mic, model);
        assertFalse(getInErrorFlag(handler));

        // Prepare evaluator map in the context
        Map<String, EventEvaluator<?>> evalMap = new HashMap<>();
        testContext.putObject(CoreConstants.EVALUATOR_MAP, evalMap);

        // Execute postHandle
        handler.postHandle(mic, model);

        // Evaluator should have been started
        EventEvaluator<Object> eval = getEvaluator(handler);
        assertTrue(((LifeCycle) eval).isStarted());

        // Evaluator map must contain the evaluator under its name
        assertTrue(evalMap.containsKey("evalForPost"));
        assertSame(eval, evalMap.get("evalForPost"));
    }

    @Test
    public void testPostHandleWarnsWhenTopOfStackIsNotEvaluator() throws Exception {
        // Set up a normal evaluator via handle
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        model.setClassName(SimpleEvaluator.class.getName());
        model.setName("warnEval");
        handler.handle(mic, model);
        assertFalse(getInErrorFlag(handler));

        // Push a different object on top of the stack to break the invariant
        mic.pushObject(new Object());

        // Prepare evaluator map (required to avoid the "Could not find EvaluatorMap" error)
        testContext.putObject(CoreConstants.EVALUATOR_MAP, new HashMap<>());

        // Invoke postHandle – it should notice the mismatch and emit a warning
        handler.postHandle(mic, model);

        // Verify warning recorded
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        boolean warningFound = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("not the evaluator"));
        assertTrue("Expected a warning about stack mismatch", warningFound);
    }

    @Test
    public void testPostHandleErrorWhenEvaluatorMapMissing() throws Exception {
        // Normal handle
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        model.setClassName(SimpleEvaluator.class.getName());
        model.setName("missingMapEval");
        handler.handle(mic, model);
        assertFalse(getInErrorFlag(handler));

        // Ensure the context does NOT contain an evaluator map
        assertNull(testContext.getObject(CoreConstants.EVALUATOR_MAP));

        // Invoke postHandle – should log an error about missing map
        handler.postHandle(mic, model);

        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        boolean errorFound = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not find EvaluatorMap"));
        assertTrue("Expected an error about missing evaluator map", errorFound);
    }
}
