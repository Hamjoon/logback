package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.action.Action;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelHandlerTest {

    /* -----------------------------------------------------------------------
     * Helper classes – simple concrete implementations required for the tests
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores objects and statuses. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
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

    /** Very small {@link StatusManager} that records messages for assertions. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status.getMessage()); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { messages.add("INFO:" + msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add("INFO:" + msg + " ex:" + ex); }
        @Override public void addWarn(String msg) { messages.add("WARN:" + msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add("WARN:" + msg + " ex:" + ex); }
        @Override public void addError(String msg) { messages.add("ERROR:" + msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add("ERROR:" + msg + " ex:" + ex); }
        @Override public void addStatus(Status status) { add(status); }

        List<String> getMessages() { return messages; }
    }

    /** Simple {@link EventEvaluator} that also implements {@link LifeCycle}. */
    public static class DummyEvaluator implements EventEvaluator<Object>, LifeCycle {

        private String name;
        private boolean started = false;
        private Context context;

        @Override public boolean evaluate(Object event) { return true; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Registry that always returns the fully‑qualified name of {@link DummyEvaluator}. */
    private static class TestDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {
        @Override public String findDefaultComponentTypeByTag(String tagName) {
            // For the purpose of the tests we ignore the tag and always return DummyEvaluator
            return DummyEvaluator.class.getName();
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private EventEvaluatorModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        // inject our test registry
        mic.getDefaultNestedComponentRegistry().duplicate(new TestDefaultNestedComponentRegistry());
        handler = new EventEvaluatorModelHandler(context);
    }

    /* -----------------------------------------------------------------------
     * 1.  Public API extraction (documented in comments)
     * --------------------------------------------------------------------- */

    // public constructors / methods of EventEvaluatorModelHandler
    // ---------------------------------------------------------
    // 1) public EventEvaluatorModelHandler(Context context)
    // 2) public static ModelHandlerBase makeInstance(Context context,
    //                                                ModelInterpretationContext ic)
    // 3) protected Class<EventEvaluatorModel> getSupportedModelClass()
    // 4) public void handle(ModelInterpretationContext intercon,
    //                     Model model) throws ModelHandlerException
    // 5) private String defaultClassName(ModelInterpretationContext mic,
    //                                   EventEvaluatorModel model)
    // 6) public void postHandle(ModelInterpretationContext intercon,
    //                         Model model) throws ModelHandlerException

    /* -----------------------------------------------------------------------
     * 2.  Basic functionality tests
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        ModelHandlerBase mh = EventEvaluatorModelHandler.makeInstance(context, mic);
        assertThat(mh, instanceOf(EventEvaluatorModelHandler.class));
    }

    @Test
    public void testHandleCreatesEvaluatorWhenClassNameIsProvided() throws Exception {
        // Prepare an EventEvaluatorModel with an explicit class name and a name
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName(DummyEvaluator.class.getName());   // explicit class name
        model.setName("myEval");                             // evaluator name

        handler.handle(mic, model);

        // After handle the evaluator should be on the MIC stack
        Object top = mic.peekObject();
        assertTrue(top instanceof EventEvaluator);
        EventEvaluator<?> eval = (EventEvaluator<?>) top;
        assertEquals("myEval", eval.getName());

        // The evaluator must have the same context that we passed to the handler
        assertSame(context, eval.getContext());
    }

    @Test
    public void testHandleUsesDefaultClassWhenClassNameIsMissing() throws Exception {
        EventEvaluatorModel model = new EventEvaluatorModel();
        // No explicit class name – trigger default lookup
        model.setClassName(null);
        model.setName("defaultEval");

        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof EventEvaluator);
        EventEvaluator<?> eval = (EventEvaluator<?>) top;
        assertEquals("defaultEval", eval.getName());
        assertSame(context, eval.getContext());
    }

    @Test
    public void testHandleFailsWhenClassCannotBeInstantiated() throws Exception {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName("non.existing.ClassName");
        model.setName("badEval");

        handler.handle(mic, model);

        // The handler should have recorded an error and not pushed anything on the stack
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.getMessages(), hasItem(startsWith("ERROR:Could not create evaluator of type")));

        // The object stack must be unchanged (still empty)
        assertTrue(mic.isObjectStackEmpty());

        // Verify the private inError flag is true (via reflection)
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((Boolean) f.get(handler));
    }

    @Test
    public void testHandleReportsErrorWhenNoClassNameAndNoDefault() throws Exception {
        // Replace the default registry with one that returns null
        mic.getDefaultNestedComponentRegistry().duplicate(new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) { return null; }
        });

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName(null);
        model.setName("noDefaultEval");

        handler.handle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.getMessages(), hasItem(containsString("Mandatory \"" + Action.CLASS_ATTRIBUTE + "\" attribute missing")));
        assertThat(sm.getMessages(), hasItem(containsString("No default classname could be found")));

        // No evaluator should be pushed
        assertTrue(mic.isObjectStackEmpty());

        // inError flag must be true
        java.lang.reflect.Field f = EventEvaluatorModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((Boolean) f.get(handler));
    }

    /* -----------------------------------------------------------------------
     * 3.  Edge‑case / postHandle tests
     * --------------------------------------------------------------------- */

    @Test
    public void testPostHandleStartsLifeCycleEvaluatorAndRegistersIt() throws Exception {
        // 1) Create and push a DummyEvaluator via handle()
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName(DummyEvaluator.class.getName());
        model.setName("lcEval");
        handler.handle(mic, model);
        assertFalse(((DummyEvaluator) mic.peekObject()).isStarted());

        // 2) Prepare the evaluator map in the context
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, evaluatorMap);

        // 3) Call postHandle()
        handler.postHandle(mic, model);

        // Evaluator must have been started
        DummyEvaluator eval = (DummyEvaluator) evaluatorMap.get("lcEval");
        assertNotNull(eval);
        assertTrue(eval.isStarted());

        // The object stack must be empty after the pop
        assertTrue(mic.isObjectStackEmpty());

        // No warnings or errors should have been recorded
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getMessages().stream().noneMatch(m -> m.startsWith("WARN:") || m.startsWith("ERROR:")));
    }

    @Test
    public void testPostHandleWarnsWhenStackTopIsNotEvaluator() throws Exception {
        // Push a dummy object that is NOT the evaluator
        mic.pushObject("someString");

        // Prepare a model (the content is irrelevant for this test)
        EventEvaluatorModel model = new EventEvaluatorModel();

        // Call postHandle – it should emit a warning
        handler.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.getMessages(), hasItem(startsWith("WARN:The object on the top the of the stack is not the evaluator pushed earlier.")));
    }

    @Test
    public void testPostHandleErrorWhenEvaluatorMapIsMissing() throws Exception {
        // Normal handle to create and push evaluator
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName(DummyEvaluator.class.getName());
        model.setName("noMapEval");
        handler.handle(mic, model);

        // Do NOT put an evaluator map into the context – this triggers the error path
        handler.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.getMessages(), hasItem(startsWith("ERROR:Could not find EvaluatorMap")));
    }

    @Test
    public void testPostHandleCatchesExceptionDuringMapInsertion() throws Exception {
        // Normal handle
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName(DummyEvaluator.class.getName());
        model.setName("exceptionEval");
        handler.handle(mic, model);

        // Insert a map that throws when put is called
        Map<String, EventEvaluator<?>> badMap = new HashMap<String, EventEvaluator<?>>() {
            @Override public EventEvaluator<?> put(String key, EventEvaluator<?> value) {
                throw new RuntimeException("boom");
            }
        };
        context.putObject(CoreConstants.EVALUATOR_MAP, badMap);

        handler.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertThat(sm.getMessages(), hasItem(startsWith("ERROR:Could not set evaluator named [")));
    }

    /* -----------------------------------------------------------------------
     * 4.  Utility – reflection helper to read private fields (used in a few tests)
     * --------------------------------------------------------------------- */

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
