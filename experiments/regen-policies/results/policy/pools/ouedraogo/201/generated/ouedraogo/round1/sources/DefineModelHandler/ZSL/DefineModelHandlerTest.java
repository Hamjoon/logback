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
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class DefineModelHandlerTest {

    /** Simple in‑memory Context implementation used by the tests. */
    static class SimpleContext implements Context {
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
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal StatusManager that records messages for later inspection. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // Unused methods – provide empty implementations
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void addInfo(String msg, int i) { addInfo(msg); }
        @Override public void addWarn(String msg, int i) { addWarn(msg); }
        @Override public void addError(String msg, int i) { addError(msg); }
        @Override public void addInfo(String msg, Throwable ex, int i) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i) { addError(msg, ex); }
        @Override public void add(Status status, int i, int j) { add(status); }
        @Override public void addInfo(String msg, int i, int j) { addInfo(msg); }
        @Override public void addWarn(String msg, int i, int j) { addWarn(msg); }
        @Override public void addError(String msg, int i, int j) { addError(msg); }
        @Override public void addInfo(String msg, Throwable ex, int i, int j) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i, int j) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i, int j) { addError(msg, ex); }
        @Override public void add(Status status, int i, int j, int k) { add(status); }
        @Override public void addInfo(String msg, int i, int j, int k) { addInfo(msg); }
        @Override public void addWarn(String msg, int i, int j, int k) { addWarn(msg); }
        @Override public void addError(String msg, int i, int j, int k) { addError(msg); }
        @Override public void addInfo(String msg, Throwable ex, int i, int j, int k) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i, int j, int k) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i, int j, int k) { addError(msg, ex); }
        @Override public void add(Status status, int i, int j, int k, int l) { add(status); }
        @Override public void addInfo(String msg, int i, int j, int k, int l) { addInfo(msg); }
        @Override public void addWarn(String msg, int i, int j, int k, int l) { addWarn(msg); }
        @Override public void addError(String msg, int i, int j, int k, int l) { addError(msg); }
        @Override public void addInfo(String msg, Throwable ex, int i, int j, int k, int l) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i, int j, int k, int l) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i, int j, int k, int l) { addError(msg, ex); }
        @Override public void addInfo(String msg, Throwable ex, int i, int j, int k, int l, int m) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i, int j, int k, int l, int m) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i, int j, int k, int l, int m) { addError(msg, ex); }
        @Override public void addInfo(String msg, Throwable ex, int i, int j, int k, int l, int m, int n) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i, int j, int k, int l, int m, int n) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i, int j, int k, int l, int m, int n) { addError(msg, ex); }
        @Override public void addInfo(String msg, Throwable ex, int i, int j, int k, int l, int m, int n, int o) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i, int j, int k, int l, int m, int n, int o) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i, int j, int k, int l, int m, int n, int o) { addError(msg, ex); }
    }

    /** Very small Status implementation – only needed to store the message. */
    static class SimpleStatus implements Status {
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
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public String getCallerData() { return null; }
    }

    /** PropertyDefiner that also implements LifeCycle – used to verify start() is called. */
    public static class SimpleDefiner extends ContextAwareBase implements PropertyDefiner, LifeCycle {
        private final String value;
        private boolean started = false;

        public SimpleDefiner() {
            this.value = "generatedValue";
        }

        public SimpleDefiner(String value) {
            this.value = value;
        }

        @Override public String getPropertyValue() { return value; }

        // LifeCycle
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Helper to create a DefineModel with the required attributes. */
    private DefineModel createDefineModel(String name, String className, String scopeStr) {
        DefineModel dm = new DefineModel();
        dm.setName(name);
        dm.setClassName(className);
        dm.setScopeStr(scopeStr);
        dm.setTag("define");
        dm.setLineNumber(42);
        return dm;
    }

    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertSame(ctx, handler.getContext());
    }

    @Test
    public void testHandleMissingPropertyName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModel dm = createDefineModel(null, SimpleDefiner.class.getName(), "local");

        handler.handle(mic, dm);

        // internal flags
        assertTrue(handler.inError);
        assertNull(handler.propertyName);
        assertNull(handler.definer);
        // object stack must stay empty
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModel dm = createDefineModel("myProp", null, "local");

        handler.handle(mic, dm);

        assertTrue(handler.inError);
        assertEquals("myProp", handler.propertyName);
        assertNull(handler.definer);
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleSuccessfulInstantiation() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModel dm = createDefineModel("myProp", SimpleDefiner.class.getName(), "local");

        handler.handle(mic, dm);

        assertFalse(handler.inError);
        assertEquals("myProp", handler.propertyName);
        assertNotNull(handler.definer);
        assertSame(handler.definer, mic.peekObject());
        // ensure the definer received the context
        assertSame(ctx, handler.definer.getContext());
    }

    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Force error state
        handler.inError = true;
        handler.propertyName = "prop";
        handler.definer = null;

        // push a dummy object to see that it is not touched
        Object dummy = new Object();
        mic.pushObject(dummy);

        handler.postHandle(mic, null);

        // stack unchanged
        assertEquals(dummy, mic.peekObject());
        // no property set
        assertNull(ctx.getProperty("prop"));
    }

    @Test
    public void testPostHandleWithWrongObjectOnStack() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModel dm = createDefineModel("myProp", SimpleDefiner.class.getName(), "local");

        // normal handle – pushes the definer
        handler.handle(mic, dm);
        assertFalse(handler.inError);
        assertNotNull(handler.definer);
        // push another object on top
        Object other = new Object();
        mic.pushObject(other);
        int stackSizeBefore = mic.getObjectStack().size();

        handler.postHandle(mic, dm);

        // Warn should have been added – we can check status manager messages contain the warning text
        boolean warnFound = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("The object at the of the stack is not the property definer"));
        assertTrue("Expected a warning about wrong object on stack", warnFound);

        // Stack size must stay the same because the handler did not pop the definer
        assertEquals(stackSizeBefore, mic.getObjectStack().size());
        // The top of the stack should still be the 'other' object
        assertSame(other, mic.peekObject());
    }

    @Test
    public void testPostHandleLifecycleAndPropertySet() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModel dm = createDefineModel("generatedProp", SimpleDefiner.class.getName(), "local");

        // 1) handle – creates and pushes the definer
        handler.handle(mic, dm);
        assertFalse(handler.inError);
        assertNotNull(handler.definer);
        assertTrue(handler.definer instanceof SimpleDefiner);
        SimpleDefiner def = (SimpleDefiner) handler.definer;
        assertFalse(def.isStarted());

        // 2) postHandle – should start lifecycle and set property
        handler.postHandle(mic, dm);

        // Lifecycle start called
        assertTrue(def.isStarted());

        // Property should be present in the context
        assertEquals("generatedValue", ctx.getProperty("generatedProp"));

        // Stack should be empty after pop
        assertTrue(mic.isObjectStackEmpty());
    }
}
