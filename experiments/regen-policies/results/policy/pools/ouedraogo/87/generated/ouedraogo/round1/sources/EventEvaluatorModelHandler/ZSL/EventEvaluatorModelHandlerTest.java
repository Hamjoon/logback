package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandlerTest {

    /** Simple in‑memory implementation of {@link Context}. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that records messages for assertions. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) {
            // not used directly in tests
        }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex.getMessage()); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex.getMessage()); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getMessage()); }

        // The remaining methods are not needed for the current tests.
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public void reset() {}
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void clear() {}
        @Override public void setLevel(ch.qos.logback.core.spi.StatusListener.Level level) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }

        List<String> getInfos() { return infos; }
        List<String> getWarns() { return warns; }
        List<String> getErrors() { return errors; }
    }

    /** Minimal concrete {@link EventEvaluator} used by the tests. */
    public static class TestEvaluator implements EventEvaluator<Object>, LifeCycle {
        private Context context;
        private String name;
        private boolean started = false;

        @Override public boolean evaluate(Object event) { return true; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
        // The remaining ContextAware methods are delegated to the context's StatusManager in real code,
        // but they are not needed for the assertions.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /** Registry that returns a fixed default class name for a given tag. */
    private static class FixedDefaultRegistry extends DefaultNestedComponentRegistry {
        private final String defaultClassName;

        FixedDefaultRegistry(String defaultClassName) {
            this.defaultClassName = defaultClassName;
        }

        @Override
        public String findDefaultComponentTypeByTag(String tagName) {
            return defaultClassName;
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
    }

    /** Helper to create an {@link EventEvaluatorModel} with the supplied properties. */
    private EventEvaluatorModel createModel(String className, String name, String tag) throws Exception {
        EventEvaluatorModel model = new EventEvaluatorModel();
        // Use reflection because the real setters are package‑private / protected in the library.
        java.lang.reflect.Field classNameField = EventEvaluatorModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, className);
        java.lang.reflect.Field nameField = EventEvaluatorModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);
        model.setTag(tag);
        return model;
    }

    @Test
    public void testHandleWithExplicitClassName() throws Exception {
        String fqcn = TestEvaluator.class.getName();
        // make the import map return the same name (no shortening)
        mic.addImport(fqcn, fqcn);

        EventEvaluatorModel model = createModel(fqcn, "myEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue("Evaluator should be on the object stack", top instanceof TestEvaluator);
        TestEvaluator eval = (TestEvaluator) top;
        assertEquals("myEval", eval.getName());
        assertSame(context, eval.getContext());
        assertFalse("handler should not be in error state", handler.inError);
    }

    @Test
    public void testHandleWithMissingClassNameAndDefault() throws Exception {
        // Registry that supplies TestEvaluator as the default class for the "evaluator" tag
        mic = new ModelInterpretationContext(context) {
            @Override
            public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
                return new FixedDefaultRegistry(TestEvaluator.class.getName());
            }
        };

        EventEvaluatorModel model = createModel(null, "defaultEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof TestEvaluator);
        TestEvaluator eval = (TestEvaluator) top;
        assertEquals("defaultEval", eval.getName());
        assertFalse(handler.inError);
    }

    @Test
    public void testHandleWithMissingClassNameNoDefault() throws Exception {
        // Registry that returns null → no default class available
        mic = new ModelInterpretationContext(context) {
            @Override
            public DefaultNestedComponentRegistry getDefaultNestedComponentRegistry() {
                return new FixedDefaultRegistry(null);
            }
        };

        EventEvaluatorModel model = createModel(null, "noEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        assertTrue("Handler should be in error state", handler.inError);
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getErrors().stream().anyMatch(m -> m.contains("Mandatory \"class\" attribute missing")));
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleSuccessful() throws Exception {
        // Prepare a successful handle first
        String fqcn = TestEvaluator.class.getName();
        mic.addImport(fqcn, fqcn);
        EventEvaluatorModel model = createModel(fqcn, "postEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // Prepare evaluator map in the context
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, map);

        handler.postHandle(mic, model);

        // Verify that the evaluator was started and placed into the map
        TestEvaluator eval = (TestEvaluator) map.get("postEval");
        assertNotNull("Evaluator should be stored in the map", eval);
        assertTrue("Evaluator.start() should have been called", eval.isStarted());

        // The object stack must be empty after postHandle
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleTopObjectMismatch() throws Exception {
        // Successful handle
        String fqcn = TestEvaluator.class.getName();
        mic.addImport(fqcn, fqcn);
        EventEvaluatorModel model = createModel(fqcn, "mismatchEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // Push a different object on top of the stack
        Object other = new Object();
        mic.pushObject(other);

        // Prepare evaluator map (won't be used because of the mismatch)
        context.putObject(CoreConstants.EVALUATOR_MAP, new HashMap<>());

        handler.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getWarns().stream().anyMatch(m -> m.contains("The object on the top the of the stack is not the evaluator")));

        // The original evaluator should still be present under the other object
        assertEquals(other, mic.peekObject());
    }

    @Test
    public void testPostHandleMissingEvaluatorMap() throws Exception {
        // Successful handle
        String fqcn = TestEvaluator.class.getName();
        mic.addImport(fqcn, fqcn);
        EventEvaluatorModel model = createModel(fqcn, "noMapEval", "evaluator");
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);
        handler.handle(mic, model);

        // Do NOT put an evaluator map into the context
        handler.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getErrors().stream().anyMatch(m -> m.contains("Could not find EvaluatorMap")));
    }
}
