package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qqs.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /* ----------------------------------------------------------------------
     * Helper classes – simple concrete implementations required for the tests
     * ---------------------------------------------------------------------- */

    /** Minimal Context implementation that records statuses */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final List<Status> statuses = new ArrayList<>();

        @Override public StatusManager getStatusManager() {
            return new StatusManager() {
                @Override public void add(Status status) { statuses.add(status); }
                @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
                @Override public void addInfo(String msg) { statuses.add(new InfoStatus(msg, SimpleContext.this)); }
                @Override public void addInfo(String msg, Throwable ex) { statuses.add(new InfoStatus(msg, SimpleContext.this, ex)); }
                @Override public void addWarn(String msg) { statuses.add(new ErrorStatus(msg, SimpleContext.this)); }
                @Override public void addWarn(String msg, Throwable ex) { statuses.add(new ErrorStatus(msg, SimpleContext.this, ex)); }
                @Override public void addError(String msg) { statuses.add(new ErrorStatus(msg, SimpleContext.this)); }
                @Override public void addError(String msg, Throwable ex) { statuses.add(new ErrorStatus(msg, SimpleContext.this, ex)); }
                // other methods are not needed for the tests
            };
        }

        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Minimal Appender implementation – stores its name and records appended events */
    private static class SimpleAppender implements Appender<Object> {
        private final String name;
        private final List<Object> events = new ArrayList<>();
        private Context context;

        SimpleAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public void doAppend(Object event) { events.add(event); }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
    }

    /** Minimal AppenderAttachable that records attached appenders */
    private static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<Object>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) { attached.add(newAppender); }
        @Override public Iterator<Appender<Object>> iteratorForAppenders() { return attached.iterator(); }
        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : attached) {
                if (a.getName().equals(name)) return a;
            }
            return null;
        }
        @Override public boolean isAttached(Appender<Object> appender) { return attached.contains(appender); }
        @Override public void detachAndStopAllAppenders() { attached.clear(); }
        @Override public boolean detachAppender(Appender<Object> appender) { return attached.remove(appender); }
        @Override public boolean detachAppender(String name) {
            Iterator<Appender<Object>> it = attached.iterator();
            while (it.hasNext()) {
                if (it.next().getName().equals(name)) { it.remove(); return true; }
            }
            return false;
        }
    }

    /** Subclass of the handler that captures info/error messages in lists */
    private static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableAppenderRefModelHandler(Context context) {
            super(context);
        }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addError(String msg) { errors.add(msg); }
    }

    /* ----------------------------------------------------------------------
     * 1. Extraction of public methods (for documentation – not part of the test)
     * ---------------------------------------------------------------------- */
    // public methods of AppenderRefModelHandler:
    //   AppenderRefModelHandler(Context context)
    //   static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    //   void handle(ModelInterpretationContext interpContext, Model model) throws ModelHandlerException
    //   (protected) Class<? extends AppenderRefModel> getSupportedModelClass()
    //   (package‑private) void attachRefencedAppenders(ModelInterpretationContext mic,
    //                                                AppenderRefModel appenderRefModel,
    //                                                AppenderAttachable<?> appenderAttachable)

    /* ----------------------------------------------------------------------
     * 2. Basic tests for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertNotNull(handler);
    }

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = AppenderRefModelHandler.makeInstance(ctx, mic);
        assertTrue(instance instanceof AppenderRefModelHandler);
    }

    @Test
    public void testHandleWhenTopOfStackIsNotAppenderAttachable_setsErrorFlagAndLogsError()
            throws Exception {
        Context ctx = new SimpleContext();
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // push a plain Object – not an AppenderAttachable
        mic.pushObject(new Object());

        // dummy AppenderRefModel
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        handler.handle(mic, model);

        assertTrue("handler should be in error state", handler.inError);
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("Could not find an AppenderAttachable"));
    }

    @Test
    public void testHandleWhenAppenderIsFound_attachesAppenderAndLogsInfo()
            throws Exception {
        Context ctx = new SimpleContext();
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // set up attachable on the stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // create and register an appender in the APPENDER_BAG
        SimpleAppender appender = new SimpleAppender("myAppender");
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // model referencing the appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        handler.handle(mic, model);

        // verify that the appender was attached
        assertTrue("Appender should be attached", attachable.isAttached(appender));

        // verify info message
        assertEquals(1, handler.infos.size());
        assertTrue(handler.infos.get(0).contains("Attaching appender named [myAppender]"));
    }

    @Test
    public void testHandleWhenAppenderIsMissing_logsError() throws Exception {
        Context ctx = new SimpleContext();
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // attachable on stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // empty APPENDER_BAG
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender>());

        // model referencing a non‑existent appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("unknown");

        handler.handle(mic, model);

        // no appender should be attached
        assertFalse("No appender should be attached", attachable.iteratorForAppenders().hasNext());

        // error should be logged
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("Failed to find appender named [unknown]"));
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAttachRefencedAppendersWithNullRef_logsError() throws Exception {
        Context ctx = new SimpleContext();
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // APPENDER_BAG contains a normal appender but the model's ref is null
        SimpleAppender appender = new SimpleAppender("someAppender");
        Map<String, Appender> bag = new HashMap<>();
        bag.put("someAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef(null); // null reference

        // invoke the package‑private method via reflection
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("attachRefencedAppenders", ModelInterpretationContext.class,
                        AppenderRefModel.class, AppenderAttachable.class);
        m.setAccessible(true);
        m.invoke(handler, mic, model, attachable);

        // Expect an error because subst(null) returns null and map lookup fails
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("Failed to find appender named [null]"));
    }

    @Test
    public void testGetSupportedModelClassReturnsAppenderRefModelClass() throws Exception {
        Context ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> clazz = (Class<?>) m.invoke(handler);
        assertEquals(AppenderRefModel.class, clazz);
    }

    /* ----------------------------------------------------------------------
     * 4. Integration style test covering the whole flow
     * ---------------------------------------------------------------------- */

    @Test
    public void integrationFullFlow_successfulAttachment() throws Exception {
        Context ctx = new SimpleContext();
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // prepare attachable and push it
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // create two appenders, only one will be referenced
        SimpleAppender a1 = new SimpleAppender("first");
        SimpleAppender a2 = new SimpleAppender("second");
        Map<String, Appender> bag = new HashMap<>();
        bag.put(a1.getName(), a1);
        bag.put(a2.getName(), a2);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        // model references "second"
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("second");

        // invoke public handle()
        handler.handle(mic, model);

        // assertions
        assertTrue("Second appender must be attached", attachable.isAttached(a2));
        assertFalse("First appender must NOT be attached", attachable.isAttached(a1));

        assertEquals(1, handler.infos.size());
        assertTrue(handler.infos.get(0).contains("Attaching appender named [second]"));
        assertTrue(handler.errors.isEmpty());
    }
}
