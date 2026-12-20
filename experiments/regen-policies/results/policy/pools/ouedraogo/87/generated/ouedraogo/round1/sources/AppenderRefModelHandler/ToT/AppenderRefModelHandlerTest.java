package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModelHandler}.
 *
 * The tests cover:
 *   • Normal successful attachment of an appender.
 *   • Error handling when the object on the stack is not an {@link AppenderAttachable}.
 *   • Error handling when the referenced appender cannot be found.
 *   • The static factory method {@code makeInstance}.
 *   • The {@code getSupportedModelClass} contract.
 *
 * No external mocking frameworks are used; all required collaborators are
 * provided as tiny concrete implementations that live only inside this test
 * class.
 */
public class AppenderRefModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  Simple test‑doubles for the Logback interfaces used by the handler. *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation that only stores the message. */
    static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public long getTimestamp() { return 0L; }
        @Override public int getLevel() { return 0; }
        @Override public String getOrigin() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
    }

    /** Very small {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        List<Status> getCollectedStatuses() {
            return new ArrayList<>(statuses);
        }

        // The remaining methods are not needed for the tests; they are no‑ops.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public List<Status> getCopyOfStatusList() { return getCollectedStatuses(); }
    }

    /** Minimal {@link Context} implementation that stores objects and properties
     *  and delegates status handling to {@link SimpleStatusManager}. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator generator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent event) { /* no‑op */ }
    }

    /** Simple {@link Appender} that only holds a name. */
    static class SimpleAppender implements Appender<Object> {
        private String name;

        SimpleAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(Object event) { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }

        // ContextAware methods – not needed for the tests
        @Override public void setContext(Context context) { }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }

        // FilterAttachable – empty implementation
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfFilterList() { return Collections.emptyList(); }
        @Override public boolean isAttached(ch.qos.logback.core.filter.Filter<Object> filter) { return false; }
    }

    /** Minimal {@link AppenderAttachable} that stores attached appenders in a list. */
    static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<Object>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) { attached.add(newAppender); }
        @Override public Iterator<Appender<Object>> iteratorForAppenders() { return attached.iterator(); }
        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : attached) {
                if (name.equals(a.getName())) return a;
            }
            return null;
        }
        @Override public boolean isAttached(Appender<Object> appender) { return attached.contains(appender); }
        @Override public void detachAndStopAllAppenders() { attached.clear(); }
        @Override public boolean detachAppender(Appender<Object> appender) { return attached.remove(appender); }
        @Override public boolean detachAppender(String name) {
            return attached.removeIf(a -> name.equals(a.getName()));
        }
    }

    /* --------------------------------------------------------------------- *
     *                         Test Cases                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testSupportedModelClass() {
        Context ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(ctx, mic);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    @Test
    public void testHandleWhenTopObjectIsNotAppenderAttachable() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object());               // not an AppenderAttachable
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("anyName");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);

        // Act
        handler.handle(mic, model);

        // Assert
        assertTrue("handler should be in error state", handler.inError);
        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCollectedStatuses();
        assertThat(statuses, hasItem(hasProperty("message", containsString("Could not find an AppenderAttachable"))));
    }

    @Test
    public void testHandleSuccessfullyAttachesAppender() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);                 // correct top object

        // create the appender bag and put it into the MIC's object map
        Map<String, Appender> appenderBag = new HashMap<>();
        SimpleAppender appender = new SimpleAppender("myAppender");
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);

        // Act
        handler.handle(mic, model);

        // Assert
        assertFalse("handler should not be in error state", handler.inError);
        assertTrue("Appender must be attached", attachable.isAttached(appender));

        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCollectedStatuses();
        assertThat(statuses, hasItem(hasProperty("message", containsString("Attaching appender named [myAppender]"))));
    }

    @Test
    public void testHandleWhenReferencedAppenderIsMissing() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);                 // correct top object

        // Empty appender bag – the referenced name will not be present
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender>());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("nonExistingAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);

        // Act
        handler.handle(mic, model);

        // Assert
        assertFalse("handler should not be in error state (error is reported via status)", handler.inError);
        assertFalse("No appender must be attached", attachable.iteratorForAppenders().hasNext());

        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCollectedStatuses();
        assertThat(statuses, hasItem(hasProperty("message",
                containsString("Failed to find appender named [nonExistingAppender]"))));
    }
}
