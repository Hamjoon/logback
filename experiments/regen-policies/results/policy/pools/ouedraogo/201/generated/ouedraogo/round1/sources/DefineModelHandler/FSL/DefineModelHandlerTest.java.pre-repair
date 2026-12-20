package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class DefineModelHandlerTest {

    /**
     * Very small {@link Context} implementation that stores properties
     * and records status messages.
     */
    static class TestContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }

        // -----------------------------------------------------------------
        // Helper to expose recorded messages for assertions
        // -----------------------------------------------------------------
        static class TestStatusManager implements StatusManager {
            private final List<String> errors = new ArrayList<>();
            private final List<String> warnings = new ArrayList<>();
            private final List<String> infos = new ArrayList<>();

            @Override public void add(Status status) {
                switch (status.getLevel()) {
                    case Status.ERROR: errors.add(status.getMessage()); break;
                    case Status.WARN:  warnings.add(status.getMessage()); break;
                    case Status.INFO:  infos.add(status.getMessage()); break;
                }
            }

            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
            @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
            @Override public void addInfo(String msg) { infos.add(msg); }
            @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
            @Override public void addWarn(String msg) { warnings.add(msg); }
            @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg + " : " + ex); }
            @Override public void addError(String msg) { errors.add(msg); }
            @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }

            List<String> getErrors()   { return errors; }
            List<String> getWarnings() { return warnings; }
            List<String> getInfos()    { return infos; }
        }

        TestStatusManager getTestStatusManager() { return statusManager; }
    }

    /**
     * Simple {@link PropertyDefiner} that also implements {@link LifeCycle}.
     * It returns a constant property value and records whether {@code start()}
     * has been invoked.
     */
    public static class TestPropertyDefiner implements PropertyDefiner, LifeCycle {

        private Context context;
        private boolean started = false;
        private final String value;

        public TestPropertyDefiner() {
            this.value = "generatedValue";
        }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public String getPropertyValue() { return value; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /**
     * Minimal concrete {@link DefineModel} that allows us to set the fields
     * required by {@link DefineModelHandler}.
     */
    public static class TestDefineModel extends DefineModel {
        private String name;
        private String className;
        private String scopeStr;
        private String tag = "define";
        private int lineNumber = 1;

        public void setName(String name) { this.name = name; }
        @Override public String getName() { return name; }

        public void setClassName(String className) { this.className = className; }
        public String getClassName() { return className; }

        @Override public String getScopeStr() { return scopeStr; }
        public void setScopeStr(String scopeStr) { this.scopeStr = scopeStr; }

        @Override public String getTag() { return tag; }
        @Override public void setTag(String tag) { this.tag = tag; }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh handler + MIC for each test
    // -----------------------------------------------------------------
    private DefineModelHandler newHandler(TestContext ctx) {
        return new DefineModelHandler(ctx);
    }

    private ModelInterpretationContext newMic(TestContext ctx) {
        return new ModelInterpretationContext(ctx);
    }

    // -----------------------------------------------------------------
    // 1. Successful handling + post‑handling
    // -----------------------------------------------------------------
    @Test
    public void testHandleAndPostHandleSuccessful() throws Exception {
        TestContext context = new TestContext();
        DefineModelHandler handler = newHandler(context);
        ModelInterpretationContext mic = newMic(context);

        TestDefineModel model = new TestDefineModel();
        model.setName("myProp");
        model.setClassName(TestPropertyDefiner.class.getName());
        model.setScopeStr("local");          // ActionUtil.stringToScope will map to LOCAL
        model.setTag("define");
        model.setLineNumber(10);

        // --- handle ----------------------------------------------------
        handler.handle(mic, model);
        // after handle the definer must be on the MIC stack
        Object top = mic.peekObject();
        assertTrue(top instanceof TestPropertyDefiner);
        TestPropertyDefiner definer = (TestPropertyDefiner) top;
        assertFalse(definer.isStarted()); // not started yet

        // --- postHandle ------------------------------------------------
        handler.postHandle(mic, model);

        // the definer should have been popped and started
        assertTrue(mic.isObjectStackEmpty());
        assertTrue(definer.isStarted());

        // property must be present in the context
        assertEquals("generatedValue", context.getProperty("myProp"));
    }

    // -----------------------------------------------------------------
    // 2. Missing property name -> error, no further processing
    // -----------------------------------------------------------------
    @Test
    public void testMissingPropertyNameStopsProcessing() throws Exception {
        TestContext context = new TestContext();
        DefineModelHandler handler = newHandler(context);
        ModelInterpretationContext mic = newMic(context);

        TestDefineModel model = new TestDefineModel();
        model.setName("   ");                     // blank name triggers error
        model.setClassName(TestPropertyDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(20);

        handler.handle(mic, model);
        // error recorded
        assertFalse(handler.inError); // inError is package‑private; we cannot access it directly.
        // Instead we verify that nothing was pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must be a no‑op
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());

        // no property should be set
        assertNull(context.getProperty("any"));
        // verify that an error message was logged
        assertFalse(context.getTestStatusManager().getErrors().isEmpty());
    }

    // -----------------------------------------------------------------
    // 3. Missing class name -> error, no further processing
    // -----------------------------------------------------------------
    @Test
    public void testMissingClassNameStopsProcessing() throws Exception {
        TestContext context = new TestContext();
        DefineModelHandler handler = newHandler(context);
        ModelInterpretationContext mic = newMic(context);

        TestDefineModel model = new TestDefineModel();
        model.setName("prop");
        model.setClassName("   ");               // blank class name
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(30);

        handler.handle(mic, model);
        // No object should be pushed
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must do nothing
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());

        // No property in context
        assertNull(context.getProperty("prop"));
        // error logged
        assertFalse(context.getTestStatusManager().getErrors().isEmpty());
    }

    // -----------------------------------------------------------------
    // 4. Class instantiation failure -> ModelHandlerException
    // -----------------------------------------------------------------
    @Test(expected = ModelHandlerException.class)
    public void testInstantiationFailureThrowsException() throws Exception {
        TestContext context = new TestContext();
        DefineModelHandler handler = newHandler(context);
        ModelInterpretationContext mic = newMic(context);

        TestDefineModel model = new TestDefineModel();
        model.setName("prop");
        model.setClassName("non.existent.ClassName"); // will cause ClassNotFoundException inside OptionHelper
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(40);

        // The handle method is expected to throw ModelHandlerException
        handler.handle(mic, model);
    }

    // -----------------------------------------------------------------
    // 5. postHandle when stack top is not the definer -> warning
    // -----------------------------------------------------------------
    @Test
    public void testPostHandleWarnsWhenStackMismatch() throws Exception {
        TestContext context = new TestContext();
        DefineModelHandler handler = newHandler(context);
        ModelInterpretationContext mic = newMic(context);

        TestDefineModel model = new TestDefineModel();
        model.setName("prop");
        model.setClassName(TestPropertyDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(50);

        // Normal handle – pushes the definer
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // Push a dummy object on top to create mismatch
        mic.pushObject(new Object());

        // Now call postHandle – it should detect the mismatch and log a warning
        handler.postHandle(mic, model);

        // The dummy object remains on the stack (the real definer is still below)
        assertFalse(mic.isObjectStackEmpty());
        assertEquals(Object.class, mic.peekObject().getClass());

        // Verify that a warning was recorded
        assertFalse(context.getTestStatusManager().getWarnings().isEmpty());
        String warning = context.getTestStatusManager().getWarnings().get(0);
        assertTrue(warning.contains("The object at the of the stack is not the property definer"));
    }
}
