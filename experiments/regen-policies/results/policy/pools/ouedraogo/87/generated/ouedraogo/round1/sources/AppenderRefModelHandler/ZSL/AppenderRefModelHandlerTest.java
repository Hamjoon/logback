package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /* -------------------------------------------------------------
     * Simple stub implementations required for the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods used by the
     *  test code are provided. All other methods throw {@link UnsupportedOperationException}. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simple-context";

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

        @Override public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        // The following methods are not needed for the tests – they are
        // implemented only to satisfy the interface contract.
        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // default methods from Context are left untouched; they will use the
        // default implementation provided by the interface.
    }

    /** Very small {@link StatusManager} that only records the messages that are
     *  added via {@link #add(Status)}. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        public List<Status> getStatusList() { return Collections.unmodifiableList(statusList); }

        // The remaining methods of StatusManager are not required for the tests.
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public List<Status> getCopyOfStatusList() { return getStatusList(); }
        @Override public void add(Status status, int level) { add(status); }
        @Override public void add(Status status, int level, Throwable t) { add(status); }
        @Override public void add(Status status, int level, long timestamp) { add(status); }
        @Override public void add(Status status, int level, long timestamp, Throwable t) { add(status); }
        @Override public void clear() { statusList.clear(); }
    }

    /** Minimal {@link Appender} implementation – it only stores a name and
     *  implements the LifeCycle and FilterAttachable contracts with no‑op
     *  methods. */
    static class SimpleAppender extends ContextAwareBase implements Appender<Object> {

        private String name;

        SimpleAppender(String name, Context context) {
            this.name = name;
            setContext(context);
        }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(Object event) { /* no‑op */ }

        @Override public void start() { /* no‑op */ }

        @Override public void stop() { /* no‑op */ }

        @Override public boolean isStarted() { return true; }

        // ----- FilterAttachable -------------------------------------------------
        @Override public void addFilter(Filter<Object> newFilter) { /* no‑op */ }

        @Override public void clearAllFilters() { /* no‑op */ }

        @Override public List<Filter<Object>> getCopyOfAttachedFiltersList() {
            return Collections.emptyList();
        }
    }

    /** Simple {@link AppenderAttachable} that records the appenders added to it. */
    static class SimpleAppenderAttachable extends ContextAwareBase implements AppenderAttachable<Object> {

        private final List<Appender<Object>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) {
            attached.add(newAppender);
        }

        @Override public Iterator<Appender<Object>> iteratorForAppenders() {
            return attached.iterator();
        }

        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : attached) {
                if (name.equals(a.getName())) {
                    return a;
                }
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
            return attached.removeIf(a -> name.equals(a.getName()));
        }

        /** Helper for the tests – returns a copy of the internal list. */
        List<Appender<Object>> getAttachedAppenders() {
            return new ArrayList<>(attached);
        }
    }

    /* -------------------------------------------------------------
     *  Actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    @Test
    public void testSupportedModelClassIsAppenderRefModel() {
        Context ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenStackTopIsNotAppenderAttachable_setsErrorFlag() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a plain Object – not an AppenderAttachable
        mic.pushObject(new Object());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("someAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // The handler should have marked itself as being in error
        assertTrue("handler should be in error state", handler.inError);
    }

    @Test
    public void testHandleAttachesExistingAppender() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // 1. prepare the attachable and push it on the object stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        attachable.setContext(ctx);
        mic.pushObject(attachable);

        // 2. create an appender and put it into the APPENDER_BAG
        SimpleAppender appender = new SimpleAppender("myAppender", ctx);
        Map<String, Appender> bag = new HashMap<>();
        bag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        // 3. model referencing the appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        // 4. invoke the handler
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // 5. verify that no error flag was raised and the appender is attached
        assertFalse("handler should not be in error state", handler.inError);
        assertTrue("appender should be attached", attachable.isAttached(appender));
    }

    @Test
    public void testAttachRefencedAppendersWhenAppenderMissing_recordsErrorAndDoesNotAttach() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // attachable on the stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        attachable.setContext(ctx);
        mic.pushObject(attachable);

        // empty APPENDER_BAG – no appender with the given name
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<>());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        // invoke the *package‑private* method directly
        handler.attachRefencedAppenders(mic, model, attachable);

        // No appender should have been attached
        assertTrue("no appenders should be attached", attachable.getAttachedAppenders().isEmpty());

        // The handler does not flip the inError flag for a missing appender,
        // but it does log an error via the StatusManager.  We verify that an
        // error status was added.
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        boolean foundError = sm.getStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Failed to find appender named [missingAppender]"));
        assertTrue("An error status about the missing appender should be recorded", foundError);
    }
}
