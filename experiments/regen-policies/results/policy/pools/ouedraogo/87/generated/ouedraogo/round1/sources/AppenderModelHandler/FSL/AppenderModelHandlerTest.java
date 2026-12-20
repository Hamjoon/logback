package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderModelHandlerTest {

    /**
     * Minimal {@link Context} implementation – only the methods used by the
     * handler are provided.
     */
    static class SimpleContext implements Context {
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
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Very small {@link StatusManager} that just records the messages.
     */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // The remaining methods are not required for the tests.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, null)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, null)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, null)); }
        @Override public boolean contains(Status status) { return statuses.contains(status); }
        @Override public void clear() { statuses.clear(); }
        @Override public void reset() { clear(); }
    }

    static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final String origin;

        SimpleStatus(String message, Throwable throwable, String origin) {
            this.message = message;
            this.throwable = throwable;
            this.origin = origin;
        }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public String getOrigin() { return origin; }
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public Level getLevel() { return Level.INFO; }
    }

    /**
     * A tiny {@link Appender} implementation that records whether {@link #start()}
     * has been invoked.
     */
    public static class TestAppender extends ContextAwareBase implements Appender<String> {
        private String name;
        private boolean started = false;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(String event) { /* no‑op */ }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // FilterAttachable methods – not needed for the tests
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public List<ch.qos.logback.core.filter.Filter<String>> getCopyOfFilterList() { return Collections.emptyList(); }
        @Override public void setContext(Context context) { super.setContext(context); }
    }

    /**
     * A {@link ModelInterpretationContext} that allows us to control the
     * outcome of {@link #hasDependers(String)} and to expose the internal
     * object stack and maps.
     */
    static class TestMIC extends ModelInterpretationContext {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Stack<Object> objectStack = new Stack<>();
        private final Set<String> startedDependees = new HashSet<>();
        private final Map<String, String> importMap = new HashMap<>();
        private final boolean dependersPresent;

        TestMIC(Context context, boolean dependersPresent) {
            super(context);
            this.dependersPresent = dependersPresent;
        }

        @Override public Map<String, Object> getObjectMap() { return objectMap; }

        @Override public void createAppenderBags() {
            objectMap.put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender<?>>());
        }

        @Override public void pushObject(Object o) { objectStack.push(o); }

        @Override public Object popObject() { return objectStack.pop(); }

        @Override public Object peekObject() { return objectStack.peek(); }

        @Override public boolean isObjectStackEmpty() { return objectStack.isEmpty(); }

        @Override public void addImport(String stem, String fqcn) { importMap.put(stem, fqcn); }

        @Override public String getImport(String stem) { return importMap.get(stem); }

        @Override public boolean hasDependers(String dependeeName) { return dependersPresent; }

        @Override public void markStartOfNamedDependee(String name) { startedDependees.add(name); }

        @Override public boolean isNamedDependeeStarted(String name) { return startedDependees.contains(name); }

        @Override public String subst(String ref) { return ref; } // no substitution needed for tests
    }

    /**
     * Helper that builds a minimal {@link AppenderModel} with the supplied
     * name and class name.
     */
    private AppenderModel buildAppenderModel(String name, String className) {
        AppenderModel model = new AppenderModel();
        // The real AppenderModel extends NamedComponentModel which provides
        // setName and setClassName – those methods are not part of the public
        // API, but they are reachable via reflection for the test.
        try {
            java.lang.reflect.Method setName = AppenderModel.class.getSuperclass()
                    .getDeclaredMethod("setName", String.class);
            setName.setAccessible(true);
            setName.invoke(model, name);
            java.lang.reflect.Method setClassName = AppenderModel.class.getSuperclass()
                    .getDeclaredMethod("setClassName", String.class);
            setClassName.setAccessible(true);
            setClassName.invoke(model, className);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return model;
    }

    @Test
    public void testHandleWhenNoDependersShouldSkip() throws Exception {
        Context ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, false); // dependersPresent = false
        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        AppenderModel model = buildAppenderModel("myAppender", "TestAppender");
        // register import so that OptionHelper can resolve the class name
        mic.addImport("TestAppender", TestAppender.class.getName());

        handler.handle(mic, model);

        // The model must be marked as skipped
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // No object should have been pushed onto the stack
        assertTrue("Object stack must be empty after skipping", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        Context ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, true); // dependersPresent = true
        mic.createAppenderBags(); // initialise the appender bag map

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        AppenderModel model = buildAppenderModel("myAppender", "TestAppender");
        mic.addImport("TestAppender", TestAppender.class.getName());

        // ----- handle -----
        handler.handle(mic, model);

        // after handle the appender must be on the object stack
        Object top = mic.peekObject();
        assertTrue("Top of stack must be an Appender", top instanceof Appender);
        Appender<?> appender = (Appender<?>) top;
        assertEquals("myAppender", appender.getName());

        // ----- postHandle -----
        handler.postHandle(mic, model);

        // the appender must have been started
        assertTrue("Appender should have been started", ((LifeCycle) appender).isStarted());

        // the named dependee must be marked as started
        assertTrue("Dependee should be marked as started", mic.isNamedDependeeStarted("myAppender"));

        // the appender bag must contain the appender under its name
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> bag = (Map<String, Appender<?>>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag must exist", bag);
        assertSame("Bag must contain the same appender instance", appender, bag.get("myAppender"));

        // the object stack must be empty (appender popped)
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenStackObjectMismatchLogsWarn() throws Exception {
        Context ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, true);
        mic.createAppenderBags();

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        AppenderModel model = buildAppenderModel("myAppender", "TestAppender");
        mic.addImport("TestAppender", TestAppender.class.getName());

        // Normal handle – pushes the correct appender
        handler.handle(mic, model);

        // Replace the top of the stack with a dummy object to force a mismatch
        mic.popObject(); // remove the correct appender
        mic.pushObject(new Object()); // push a different object

        // Capture warnings via the status manager
        SimpleStatusManager statusMgr = (SimpleStatusManager) ctx.getStatusManager();
        int warningsBefore = statusMgr.getCopyOfStatusList().size();

        handler.postHandle(mic, model);

        // Verify that a warning has been added
        int warningsAfter = statusMgr.getCopyOfStatusList().size();
        assertEquals("One warning should have been added for stack mismatch",
                warningsBefore + 1, warningsAfter);

        // The mismatched object must still be on the stack (not popped)
        assertFalse("Object stack should not be empty after mismatch", mic.isObjectStackEmpty());
        assertTrue("Top of stack must be the dummy object", mic.peekObject() instanceof Object);
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleWhenInstantiationFailsThrowsException() throws Exception {
        Context ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, true);
        // No import for the class – OptionHelper will fail to load it
        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);
        AppenderModel model = buildAppenderModel("badAppender", "NonExistentClass");
        // invoke handle – should throw ModelHandlerException
        handler.handle(mic, model);
    }
}
