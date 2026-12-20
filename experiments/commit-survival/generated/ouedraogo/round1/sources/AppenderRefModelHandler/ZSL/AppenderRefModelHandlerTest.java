package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  -------------------------------------------------------------------- */

    /** Simple {@link Context} that stores objects and a very small {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // The rest of the methods are not needed for the tests and therefore return defaults.
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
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

    /** Very small {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        public List<Status> getStatuses() { return statuses; }

        @Override public void add(Status status) { statuses.add(status); }

        // The other methods of the interface are not required for the tests.
        @Override public int getCount() { return statuses.size(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int level) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
    }

    /** Simple {@link Status} implementation that only stores a message. */
    static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }
        @Override public String getMessage() { return message; }

        // Unused methods return defaults.
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public Object getOrigin() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public void add(Status status) {}
        @Override public void setOrigin(Object origin) {}
        @Override public void setLevel(int level) {}
        @Override public void setMessage(String message) {}
        @Override public void setThrowable(Throwable t) {}
        @Override public void setTimestamp(long timestamp) {}
    }

    /** Minimal {@link Appender} implementation that records its name. */
    static class SimpleAppender implements Appender<Object>, ContextAware {
        private String name;
        private Context context;

        SimpleAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(Object event) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware methods
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Minimal {@link AppenderAttachable} that keeps a list of attached appenders. */
    static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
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
            return attached.removeIf(a -> a.getName().equals(name));
        }

        /** Helper for tests. */
        List<Appender<Object>> getAttachedAppenders() { return attached; }
    }

    /** Helper method to create a fresh {@link ModelInterpretationContext} with a simple context. */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** Helper to create an {@link AppenderRefModel} with the given ref attribute. */
    private AppenderRefModel createRefModel(String ref) {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef(ref);
        return model;
    }

    /** --------------------------------------------------------------------
     *  Test cases.
     *  -------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    @Test
    public void testSupportedModelClass() {
        AppenderRefModelHandler handler = new AppenderRefModelHandler(new SimpleContext());
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void handleWhenTopOfStackIsNotAppenderAttachable_setsErrorFlag() throws Exception {
        ModelInterpretationContext mic = createMic();
        // push a plain Object (not AppenderAttachable)
        mic.pushObject(new Object());

        AppenderRefModel model = createRefModel("anyAppender");
        AppenderRefModelHandler handler = new AppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // The handler should have recorded an error condition.
        assertTrue("handler should be in error state", handler.inError);
        // No appender should have been attached because there was no attachable.
    }

    @Test
    public void handleWhenAppenderExists_attachesAppender() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Prepare the appender bag
        Map<String, Appender> appenderBag = new HashMap<>();
        SimpleAppender appender = new SimpleAppender("myAppender");
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Prepare an attachable and push it onto the object stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Model that refers to the existing appender
        AppenderRefModel model = createRefModel("myAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // No error flag should be set
        assertFalse("handler should not be in error state", handler.inError);
        // The appender should have been attached
        assertEquals(1, attachable.getAttachedAppenders().size());
        assertSame(appender, attachable.getAttachedAppenders().get(0));
    }

    @Test
    public void handleWhenAppenderMissing_addsErrorButDoesNotThrow() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Empty appender bag (no appender inside)
        Map<String, Appender> emptyBag = new HashMap<>();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, emptyBag);

        // Attach a simple attachable
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Model that refers to a non‑existent appender
        AppenderRefModel model = createRefModel("missingAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // No error flag (the flag is only for stack‑type errors)
        assertFalse("handler should not be in error state for missing appender", handler.inError);
        // No appender should have been attached
        assertTrue("no appender should be attached when missing", attachable.getAttachedAppenders().isEmpty());

        // Verify that an error status was recorded in the context's status manager
        SimpleContext ctx = (SimpleContext) mic.getContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        boolean foundError = sm.getStatuses().stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Failed to find appender named"));
        assertTrue("expected error status about missing appender", foundError);
    }
}
