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
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandlerTest {

    /** Simple in‑memory Context implementation used by the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    /** Simple StatusManager that records messages for later inspection. */
    private static class TestStatusManager implements StatusManager {
        final List<String> errors = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        @Override public void add(Status status) {
            if (status.getLevel() == Status.ERROR) {
                errors.add(status.getMessage());
            } else if (status.getLevel() == Status.WARN) {
                warnings.add(status.getMessage());
            } else {
                infos.add(status.getMessage());
            }
        }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { warnings.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg + " : " + ex); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public boolean isErrorFree() { return errors.isEmpty(); }
        @Override public void reset() {}
    }

    /** Minimal EventEvaluator implementation used for reflection‑based instantiation. */
    public static class SimpleEvaluator extends ContextAwareBase implements EventEvaluator<Object>, LifeCycle {
        private boolean started = false;
        private String name;

        @Override public boolean evaluate(Object event) { return false; }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Helper subclass that records messages instead of delegating to a real StatusManager. */
    private static class TestableEventEvaluatorModelHandler extends EventEvaluatorModelHandler {
        final List<String> errors = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        TestableEventEvaluatorModelHandler(Context ctx) {
            super(ctx);
        }

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { warnings.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg + " : " + ex); }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
    }

    private TestContext context;
    private ModelInterpretationContext mic;
    private TestableEventEvaluatorModelHandler handler;

    @Before
    public void setUp() {
        context = new TestContext();
        mic = new ModelInterpretationContext(context);
        handler = new TestableEventEvaluatorModelHandler(context);
    }

    /** Utility to create a minimal EventEvaluatorModel with given attributes. */
    private EventEvaluatorModel createModel(String className, String name) {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        // The NamedComponentModel superclass provides setName and setClassName via reflection‑like methods.
        // For the purpose of the test we set the fields directly via reflection.
        try {
            java.lang.reflect.Field fClass = model.getClass().getSuperclass().getDeclaredField("className");
            fClass.setAccessible(true);
            fClass.set(model, className);
            java.lang.reflect.Field fName = model.getClass().getSuperclass().getDeclaredField("name");
            fName.setAccessible(true);
            fName.set(model, name);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return model;
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(EventEvaluatorModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        ModelHandlerBase instance = EventEvaluatorModelHandler.makeInstance(context, null);
        assertTrue(instance instanceof EventEvaluatorModelHandler);
    }

    @Test
    public void testHandle_MissingClass_NoDefault() throws Exception {
        // Registry will return null => no default class name.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) { return null; }
        };
        mic.getObjectStack().clear(); // ensure empty
        mic.getDefaultNestedComponentRegistry(); // not used directly, we inject via reflection
        // inject our registry into the mic
        java.lang.reflect.Field regField = ModelInterpretationContext.class.getDeclaredField("defaultNestedComponentRegistry");
        regField.setAccessible(true);
        regField.set(mic, registry);

        EventEvaluatorModel model = createModel(null, "myEval");
        handler.handle(mic, model);
        // because of missing class name and no default, handler should be in error state
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("Mandatory \"class\" attribute missing")));
        // postHandle should exit early and not add anything to the evaluator map
        handler.postHandle(mic, model);
        assertNull(context.getObject(CoreConstants.EVALUATOR_MAP));
    }

    @Test
    public void testHandle_WithDefaultClass() throws Exception {
        // Registry returns the fully qualified name of SimpleEvaluator
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) {
                return SimpleEvaluator.class.getName();
            }
        };
        java.lang.reflect.Field regField = ModelInterpretationContext.class.getDeclaredField("defaultNestedComponentRegistry");
        regField.setAccessible(true);
        regField.set(mic, registry);

        EventEvaluatorModel model = createModel(null, "defaultEval");
        handler.handle(mic, model);
        // No errors expected
        assertTrue(handler.errors.isEmpty());
        // Evaluator should be on top of the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof SimpleEvaluator);
        SimpleEvaluator eval = (SimpleEvaluator) top;
        assertEquals("defaultEval", eval.getName());

        // Prepare evaluator map in context
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, map);

        // postHandle should start the evaluator and register it in the map
        handler.postHandle(mic, model);
        assertTrue(eval.isStarted());
        assertEquals(eval, map.get("defaultEval"));
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandle_WithExplicitClassAndImport() throws Exception {
        // No default needed; we will provide a class name and an import mapping
        String shortName = "MyEval";
        mic.addImport(shortName, SimpleEvaluator.class.getName());

        EventEvaluatorModel model = createModel(shortName, "importedEval");
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof SimpleEvaluator);
        SimpleEvaluator eval = (SimpleEvaluator) top;
        assertEquals("importedEval", eval.getName());

        // postHandle
        Map<String, EventEvaluator<?>> map = new HashMap<>();
        context.putObject(CoreConstants.EVALUATOR_MAP, map);
        handler.postHandle(mic, model);
        assertTrue(eval.isStarted());
        assertEquals(eval, map.get("importedEval"));
    }

    @Test
    public void testHandle_InstantiationFailure() throws Exception {
        // Provide a non‑existent class name
        String bogus = "non.existent.ClassXYZ";
        EventEvaluatorModel model = createModel(bogus, "bogusEval");
        handler.handle(mic, model);
        // error should be recorded
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("Could not create evaluator")));
        // postHandle should do nothing
        handler.postHandle(mic, model);
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("Could not create evaluator")));
    }

    @Test
    public void testPostHandle_StackMismatch() throws Exception {
        // Normal creation path
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) {
                return SimpleEvaluator.class.getName();
            }
        };
        java.lang.reflect.Field regField = ModelInterpretationContext.class.getDeclaredField("defaultNestedComponentRegistry");
        regField.setAccessible(true);
        regField.set(mic, registry);
        EventEvaluatorModel model = createModel(null, "mismatchEval");
        handler.handle(mic, model);
        // Push a different object on top of the stack
        mic.pushObject("someOtherObject");

        handler.postHandle(mic, model);
        // Expect a warning about the stack mismatch
        assertTrue(handler.warnings.stream().anyMatch(s -> s.contains("The object on the top the of the stack is not the evaluator")));
        // Evaluator should still be in the stack (second element)
        assertEquals(2, mic.getObjectStack().size());
    }

    @Test
    public void testPostHandle_EvaluatorMapMissing() throws Exception {
        // Create evaluator successfully
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) {
                return SimpleEvaluator.class.getName();
            }
        };
        java.lang.reflect.Field regField = ModelInterpretationContext.class.getDeclaredField("defaultNestedComponentRegistry");
        regField.setAccessible(true);
        regField.set(mic, registry);
        EventEvaluatorModel model = createModel(null, "noMapEval");
        handler.handle(mic, model);
        // Do NOT put an evaluator map into the context
        handler.postHandle(mic, model);
        // Expect an error about missing EvaluatorMap
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("Could not find EvaluatorMap")));
    }

    @Test
    public void testPostHandle_EvaluatorMapException() throws Exception {
        // Successful creation
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry() {
            @Override public String findDefaultComponentTypeByTag(String tagName) {
                return SimpleEvaluator.class.getName();
            }
        };
        java.lang.reflect.Field regField = ModelInterpretationContext.class.getDeclaredField("defaultNestedComponentRegistry");
        regField.setAccessible(true);
        regField.set(mic, registry);
        EventEvaluatorModel model = createModel(null, "exceptionEval");
        handler.handle(mic, model);
        // Put a map that throws on put
        Map<String, EventEvaluator<?>> badMap = new HashMap<String, EventEvaluator<?>>() {
            @Override public EventEvaluator<?> put(String key, EventEvaluator<?> value) {
                throw new RuntimeException("boom");
            }
        };
        context.putObject(CoreConstants.EVALUATOR_MAP, badMap);
        handler.postHandle(mic, model);
        // Expect an error about being unable to set evaluator
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("Could not set evaluator")));
    }
}
