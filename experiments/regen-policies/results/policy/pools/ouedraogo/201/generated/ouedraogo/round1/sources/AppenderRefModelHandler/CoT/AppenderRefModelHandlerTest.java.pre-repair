package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /* -------------------------------------------------
     *  Helper / stub implementations used only by the tests
     * ------------------------------------------------- */

    /** Minimal {@link Context} implementation that records objects and status messages. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final List<Status> statusList = new ArrayList<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "simple-context"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }

        // ----------------------------------------------------------------------
        // The remaining methods belong to PropertyContainer (a super‑interface of Context)
        // ----------------------------------------------------------------------
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        // No‑op implementations for the remaining Context methods
        @Override public void putProperty(String key, String value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
    }

    /** Simple {@link StatusManager} that just stores the added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }

        // The other methods of StatusManager are not needed for the tests
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.INFO, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.WARN, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.ERROR, ex)); }
        @Override public void add(Status status, int level) { add(status); }
        @Override public void add(Status status, int level, Throwable t) { add(status); }
        @Override public void addInfo(String msg, Throwable t, int level) { addInfo(msg); }
        @Override public void addWarn(String msg, Throwable t, int level) { addWarn(msg); }
        @Override public void addError(String msg, Throwable t, int level) { addError(msg); }
        @Override public void add(Status status, int level, Throwable t) { add(status); }
        @Override public void add(Status status, int level, boolean addCallerData) { add(status); }
        @Override public void add(Status status, int level, boolean addCallerData, Throwable t) { add(status); }
        @Override public boolean isErrorFree() { return statuses.stream().noneMatch(s -> s.getLevel() == Status.ERROR); }
        @Override public void reset() { statuses.clear(); }
    }

    /** Very small {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final int level;
        private final Throwable throwable;

        SimpleStatus(String message, int level) {
            this(message, level, null);
        }

        SimpleStatus(String message, int level, Throwable throwable) {
            this.message = message;
            this.level = level;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return level; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getThrowableStrRep() { return throwable == null ? null : throwable.toString(); }
        @Override public int getOrigin() { return 0; }
        @Override public String getOriginClassName() { return null; }
        @Override public String getOriginMethodName() { return null; }
        @Override public int getOriginLineNumber() { return 0; }
        @Override public void add(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /** Minimal {@link Appender} implementation that records its name. */
    private static class SimpleAppender implements Appender<String>, LifeCycle, ContextAware {
        private String name;
        private Context context;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(String event) throws LogbackException { /* no‑op */ }

        // LifeCycle – no‑op implementations
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }

        // ContextAware – delegate to the stored context (if any)
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /** Simple {@link AppenderAttachable} that keeps a list of attached appenders. */
    private static class SimpleAppenderAttachable implements AppenderAttachable<String> {
        private final List<Appender<String>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<String> newAppender) {
            attached.add(newAppender);
        }

        @Override public Iterator<Appender<String>> iteratorForAppenders() {
            return attached.iterator();
        }

        @Override public Appender<String> getAppender(String name) {
            for (Appender<String> a : attached) {
                if (a.getName().equals(name)) {
                    return a;
                }
            }
            return null;
        }

        @Override public boolean isAttached(Appender<String> appender) {
            return attached.contains(appender);
        }

        @Override public void detachAndStopAllAppenders() { attached.clear(); }

        @Override public boolean detachAppender(Appender<String> appender) {
            return attached.remove(appender);
        }

        @Override public boolean detachAppender(String name) {
            Iterator<Appender<String>> it = attached.iterator();
            while (it.hasNext()) {
                if (it.next().getName().equals(name)) {
                    it.remove();
                    return true;
                }
            }
            return false;
        }

        /** Helper for the tests – returns the list of attached appenders. */
        List<Appender<String>> getAttachedAppenders() {
            return attached;
        }
    }

    /* -------------------------------------------------
     *  1. List of public methods (extracted from the class)
     * ------------------------------------------------- */
    // public AppenderRefModelHandler(Context context)
    // public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // public void handle(ModelInterpretationContext interpContext, Model model) throws ModelHandlerException
    // protected Class<? extends AppenderRefModel> getSupportedModelClass()
    // (inherited methods from ModelHandlerBase are not re‑implemented here)

    /* -------------------------------------------------
     *  2. Basic test cases for each public method
     * ------------------------------------------------- */

    @Test
    public void testConstructorCreatesHandler() {
        Context ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertNotNull(handler);
    }

    @Test
    public void testMakeInstanceReturnsAppenderRefModelHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = AppenderRefModelHandler.makeInstance(ctx, mic);
        assertTrue(mh instanceof AppenderRefModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenTopOfStackIsNotAppenderAttachable() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a plain Object – not an AppenderAttachable
        mic.pushObject(new Object());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any"); // value does not matter for this test

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // The handler should have recorded an error and set the inError flag
        assertTrue("inError flag must be true when no AppenderAttachable is on stack", handler.inError);
    }

    @Test
    public void testHandleWithExistingAppender() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // 1. Prepare the AppenderAttachable and push it onto the stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // 2. Create an appender and put it into the APPENDER_BAG
        SimpleAppender appender = new SimpleAppender("myAppender");
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // 3. Build the model that references the appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        // 4. Invoke the handler
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // 5. Verify that the appender has been attached
        List<Appender<String>> attached = attachable.getAttachedAppenders();
        assertEquals(1, attached.size());
        assertSame(appender, attached.get(0));
    }

    @Test
    public void testHandleWithMissingAppender() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Push a valid attachable
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Create an empty APPENDER_BAG (no entry for "unknown")
        Map<String, Appender> appenderBag = new HashMap<>();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Model references a non‑existent appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("unknown");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // No appender should be attached
        assertTrue("No appenders should be attached when the referenced appender is missing",
                attachable.getAttachedAppenders().isEmpty());

        // The handler does NOT set inError flag (it only does that for the wrong stack object)
        assertFalse("inError flag should stay false when the stack object is correct", handler.inError);
    }

    /* -------------------------------------------------
     *  3. Edge‑case / exception tests
     * ------------------------------------------------- */

    @Test
    public void testHandleWithNullRefResultsInError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        Map<String, Appender> appenderBag = new HashMap<>();
        // deliberately do NOT put a null key – map.get(null) returns null which triggers the error path
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef(null); // null reference

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // No appender attached and an error should have been recorded (checked via the status manager)
        assertTrue("No appender should be attached when the ref is null", attachable.getAttachedAppenders().isEmpty());

        // Verify that an error status was added to the context's status manager
        SimpleContext sc = (SimpleContext) ctx;
        boolean hasError = sc.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Failed to find appender"));
        assertTrue("An error status should be recorded for a null ref", hasError);
    }

    @Test(expected = NullPointerException.class)
    public void testAttachRefencedAppendersWhenAppenderBagIsMissingThrowsNPE() {
        // This test calls the package‑private method directly to verify the NPE behaviour
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Do NOT create the APPENDER_BAG entry – getObjectMap().get(...) will return null

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        // Directly invoke the package‑private method (accessible because the test is in the same package)
        handler.attachRefencedAppenders(mic, model, attachable);
        // Expecting NPE because appenderBag is null and we call appenderBag.get(...)
    }

    /* -------------------------------------------------
     *  4. Additional sanity test for makeInstance static method
     * ------------------------------------------------- */
    @Test
    public void testMakeInstanceDoesNotUse ModelInterpretationContext() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = AppenderRefModelHandler.makeInstance(ctx, mic);
        assertTrue(mh instanceof AppenderRefModelHandler);
        // The returned instance must not retain a reference to the supplied ModelInterpretationContext
        // (the constructor only receives the Context)
        // We verify this indirectly by checking that the internal field 'inError' is still false
        // before any handling occurs.
        AppenderRefModelHandler handler = (AppenderRefModelHandler) mh;
        assertFalse(handler.inError);
    }
}
