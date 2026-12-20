package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /* -------------------------------------------------------------
     * Helper / stub implementations
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added statuses. */
    static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods of StatusManager are not used by the tests.
        @Override public void addInfo(String msg) { add(new InfoStatus(msg, this)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new InfoStatus(msg, this, ex)); }
        @Override public void addWarn(String msg) { add(new ch.qos.logback.core.status.WarnStatus(msg, this)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new ch.qos.logback.core.status.WarnStatus(msg, this, ex)); }
        @Override public void addError(String msg) { add(new ErrorStatus(msg, this)); }
        @Override public void addError(String msg, Throwable ex) { add(new ErrorStatus(msg, this, ex)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void reset() { statuses.clear(); }

        /** Returns the messages of all recorded statuses. */
        List<String> getMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }
    }

    /** Minimal {@link Context} implementation that only supports the
     *  operations exercised by {@link AppenderRefModelHandler}. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private String name = "test";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link Appender} implementation used only to be stored
     *  in the appender bag and later attached. */
    static class SimpleAppender implements Appender<Object>, LifeCycle {
        private String name;

        SimpleAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(Object event) { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) { /* no‑op */ }
        @Override public void clearAllFilters() { /* no‑op */ }
        @Override public List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
    }

    /** Simple {@link AppenderAttachable} that records which appenders
     *  have been attached. */
    static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<Object>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) {
            attached.add(newAppender);
        }

        @Override public Iterator<Appender<Object>> iteratorForAppenders() {
            return attached.iterator();
        }

        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : attached) {
                if (a.getName().equals(name)) return a;
            }
            return null;
        }

        @Override public boolean isAttached(Appender<Object> appender) {
            return attached.contains(appender);
        }

        @Override public void detachAndStopAllAppenders() {
            attached.clear();
        }

        @Override public boolean detachAppender(Appender<Object> appender) {
            return attached.remove(appender);
        }

        @Override public boolean detachAppender(String name) {
            return attached.removeIf(a -> a.getName().equals(name));
        }

        /** Returns the list of attached appenders (for assertions). */
        List<Appender<Object>> getAttachedAppenders() {
            return new ArrayList<>(attached);
        }
    }

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testHandleWhenTopObjectIsNotAppenderAttachable_setsInErrorAndRecordsError() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // push a plain String – not an AppenderAttachable
        mic.pushObject("I am not attachable");

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act
        handler.handle(mic, model);

        // Assert
        assertTrue("handler should be in error state", handler.inError);
        List<String> msgs = ((RecordingStatusManager) context.getStatusManager()).getMessages();
        assertTrue("error message should mention AppenderAttachable", msgs.stream()
                .anyMatch(m -> m.contains("Could not find an AppenderAttachable")));
    }

    @Test
    public void testHandleWhenAppenderIsFound_attachesAppenderAndLogsInfo() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // create and push a proper AppenderAttachable
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // prepare the appender bag with a known appender
        SimpleAppender appender = new SimpleAppender("myAppender");
        Map<String, Appender> bag = new HashMap<>();
        bag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act
        handler.handle(mic, model);

        // Assert – the appender should be attached
        assertTrue("Appender should be attached to the attachable",
                attachable.isAttached(appender));

        // And an info status should have been recorded
        List<String> msgs = ((RecordingStatusManager) context.getStatusManager()).getMessages();
        assertTrue("info message should mention attaching appender", msgs.stream()
                .anyMatch(m -> m.contains("Attaching appender named [myAppender]")));
    }

    @Test
    public void testAttachRefencedAppenders_missingAppender_recordsError() {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // empty appender bag
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<>());

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("nonexistent");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act – call the package‑private method via reflection
        try {
            java.lang.reflect.Method m = AppenderRefModelHandler.class
                    .getDeclaredMethod("attachRefencedAppenders",
                            ModelInterpretationContext.class,
                            AppenderRefModel.class,
                            AppenderAttachable.class);
            m.setAccessible(true);
            m.invoke(handler, mic, model, attachable);
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
        }

        // Assert – no appender attached
        assertTrue("No appender should be attached", attachable.getAttachedAppenders().isEmpty());

        // And an error status should have been recorded
        List<String> msgs = ((RecordingStatusManager) context.getStatusManager()).getMessages();
        assertTrue("error message should mention missing appender", msgs.stream()
                .anyMatch(m -> m.contains("Failed to find appender named [nonexistent]")));
    }

    @Test
    public void testAttachRefencedAppenders_successfulAttachment_recordsInfo() {
        // Arrange
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        SimpleAppender appender = new SimpleAppender("goodAppender");
        Map<String, Appender> bag = new HashMap<>();
        bag.put("goodAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("goodAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act – invoke the private helper via reflection
        try {
            java.lang.reflect.Method m = AppenderRefModelHandler.class
                    .getDeclaredMethod("attachRefencedAppenders",
                            ModelInterpretationContext.class,
                            AppenderRefModel.class,
                            AppenderAttachable.class);
            m.setAccessible(true);
            m.invoke(handler, mic, model, attachable);
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
        }

        // Assert – the appender is attached
        assertTrue("Appender should be attached", attachable.isAttached(appender));

        // And an info status should have been recorded
        List<String> msgs = ((RecordingStatusManager) context.getStatusManager()).getMessages();
        assertTrue("info message should mention attaching appender", msgs.stream()
                .anyMatch(m -> m.contains("Attaching appender named [goodAppender]")));
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandlerType() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(context, mic);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    @Test
    public void testGetSupportedModelClassReturnsAppenderRefModelClass() {
        SimpleContext context = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }
}
