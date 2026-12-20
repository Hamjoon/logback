package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * JUnit‑4 test suite for {@link DefineModelHandler}.
 *
 * The suite follows the steps requested:
 *   1. list public methods,
 *   2. basic tests for each method,
 *   3. identification of edge‑cases / exception scenarios,
 *   4. dedicated tests for those scenarios,
 *   5. a single merged test class.
 *
 * No external mocking frameworks are used – all collaborators are real
 * lightweight test doubles defined inside this file.
 */
public class DefineModelHandlerTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Public API of DefineModelHandler (extracted from the source)       */
    /* ---------------------------------------------------------------------- */
    // public DefineModelHandler(Context context)
    // public static DefineModelHandler makeInstance(Context context,
    //                                                ModelInterpretationContext ic)
    // protected Class<DefineModel> getSupportedModelClass()
    // public void handle(ModelInterpretationContext interpretationContext,
    //                    Model model) throws ModelHandlerException
    // public void postHandle(ModelInterpretationContext interpretationContext,
    //                        Model model) throws ModelHandlerException

    /* ---------------------------------------------------------------------- */
    /* Helper test doubles                                                   */
    /* ---------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that just records messages. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        // The remaining methods are not needed for the tests and are left as no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** A test {@link PropertyDefiner} that can return a configurable value
     *  and also implements {@link LifeCycle} so that the start() hook can be verified. */
    private static class TestPropertyDefiner implements PropertyDefiner, LifeCycle {
        private Context context;
        private String value;
        private boolean started = false;

        public TestPropertyDefiner(String value) { this.value = value; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public String getPropertyValue() { return value; }

        // LifeCycle ---------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Dummy class that does NOT implement {@link PropertyDefiner}. Used to provoke a
     *  ClassCastException inside {@link DefineModelHandler#handle(...)}. */
    public static class NotAPropertyDefiner { }

    /** A concrete {@link DefineModel} that lets the test set the fields
     *  required by {@link DefineModelHandler}. */
    private static class TestDefineModel extends DefineModel {
        private String name;
        private String className;
        private String scopeStr;
        private String tag = "define";
        private int lineNumber = 1;

        public TestDefineModel(String name, String className, String scopeStr) {
            this.name = name;
            this.className = className;
            this.scopeStr = scopeStr;
        }

        // methods required by the handler
        @Override public String getName() { return name; }
        @Override public String getClassName() { return className; }
        @Override public String getScopeStr() { return scopeStr; }

        // Model API needed for error messages
        @Override public String getTag() { return tag; }
        @Override public int getLineNumber() { return lineNumber; }
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Basic test cases for each public method                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_and_makeInstance_shouldCreateHandler() {
        Context ctx = new SimpleContext();
        DefineModelHandler h1 = new DefineModelHandler(ctx);
        assertNotNull(h1);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModelHandler h2 = DefineModelHandler.makeInstance(ctx, mic);
        assertNotNull(h2);
        assertEquals(DefineModel.class, h2.getSupportedModelClass());
    }

    @Test
    public void getSupportedModelClass_returnsDefineModelClass() {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        assertEquals(DefineModel.class, handler.getSupportedModelClass());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case / exception identification                                 */
    /* ---------------------------------------------------------------------- */
    // - missing property name
    // - missing class name
    // - class that cannot be instantiated as PropertyDefiner
    // - postHandle with inError flag set
    // - postHandle when stack top is not the definer
    // - property value is null (nothing should be set)

    /* ---------------------------------------------------------------------- */
    /* 4. Tests for the identified edge cases                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void handle_missingPropertyName_setsErrorAndStopsProcessing() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestDefineModel model = new TestDefineModel(null, TestPropertyDefiner.class.getName(), "LOCAL");

        handler.handle(mic, model);

        // Error should be recorded
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Missing property name")));

        // inError flag prevents further actions – stack must stay empty
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void handle_missingClassName_setsErrorAndStopsProcessing() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestDefineModel model = new TestDefineModel("myProp", null, "LOCAL");

        handler.handle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Missing class name")));

        assertTrue(mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void handle_classDoesNotImplementPropertyDefiner_throwsException() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // use a class that exists but does NOT implement PropertyDefiner
        TestDefineModel model = new TestDefineModel("myProp",
                NotAPropertyDefiner.class.getName(),
                "LOCAL");

        handler.handle(mic, model);
        // exception expected – test will fail if not thrown
    }

    @Test
    public void postHandle_whenInError_isNoOp() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        // simulate inError = true by calling handle with missing name
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestDefineModel model = new TestDefineModel(null, TestPropertyDefiner.class.getName(), "LOCAL");
        handler.handle(mic, model); // this will set inError true

        // now call postHandle – nothing should happen, no property set
        handler.postHandle(mic, model);
        assertNull(ctx.getProperty("any"));
        // also no warnings should be added
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream()
                .noneMatch(s -> s.getMessage().contains("The object at the of the stack")));
    }

    @Test
    public void postHandle_objectOnStackIsNotDefiner_logsWarn() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Normal successful handle
        TestDefineModel model = new TestDefineModel("myProp",
                TestPropertyDefiner.class.getName(),
                "LOCAL");
        handler.handle(mic, model);
        // Replace the object on the stack with something else
        mic.popObject(); // remove the definer
        mic.pushObject(new Object()); // push a wrong object

        handler.postHandle(mic, model);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("The object at the of the stack is not the property definer")));
    }

    @Test
    public void postHandle_propertyValueIsNull_doesNotSetProperty() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Definer that returns null
        class NullValueDefiner implements PropertyDefiner {
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public String getPropertyValue() { return null; }
        }
        // Register this class name via import (interpretationContext does this implicitly)
        TestDefineModel model = new TestDefineModel("myProp",
                NullValueDefiner.class.getName(),
                "LOCAL");
        handler.handle(mic, model);
        handler.postHandle(mic, model);
        // No property should be added to the context
        assertNull(ctx.getProperty("myProp"));
    }

    @Test
    public void postHandle_successfulFlow_setsPropertyAndStartsLifecycle() throws Exception {
        Context ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Definer that returns a concrete value and implements LifeCycle
        TestPropertyDefiner definer = new TestPropertyDefiner("theValue");
        // Register the definer class name via import map (the handler uses
        // interpretationContext.getImport(className) – we simply rely on the default
        // behaviour which returns the same name if no import is defined)
        TestDefineModel model = new TestDefineModel("myProp",
                TestPropertyDefiner.class.getName(),
                "CONTEXT");
        handler.handle(mic, model);
        // At this point the definer instance is on the stack
        assertTrue(definer.isStarted() == false); // not started yet

        handler.postHandle(mic, model);

        // property must be set in the context (CONTEXT scope stores it in the context)
        assertEquals("theValue", ctx.getProperty("myProp"));
        // lifecycle start should have been invoked
        assertTrue(definer.isStarted());

        // No warning should have been emitted
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue(sm.getCopyOfStatusList().stream()
                .noneMatch(s -> s.getMessage().contains("The object at the of the stack")));
    }

    /* ---------------------------------------------------------------------- */
    /* 5. Full merged test class (already presented)                         */
    /* ---------------------------------------------------------------------- */
}
