package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper classes – lightweight concrete implementations of Logback
     *  interfaces so that we do not need to rely on mocks or the real
     *  Logback runtime.
     *  ----------------------------------------------------------------- */
    /** Minimal {@link Context} implementation – only the parts used by the
     *  handler (i.e. {@link #getStatusManager()} and object storage). */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** No‑op {@link StatusManager}. All methods are empty because the test
     *  only needs the object to exist – we never query the stored statuses. */
    static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
    }

    /** Simple {@link Appender} – only the name handling is required for the
     *  tests. */
    static class SimpleAppender<E> extends ContextAwareBase implements Appender<E>, LifeCycle, FilterAttachable<E> {
        private String name;

        SimpleAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(E event) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ----- FilterAttachable (no‑op) -----
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public java.util.List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
    }

    /** Simple {@link AppenderAttachable} that records the appenders added to it. */
    static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<?>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) { attached.add(newAppender); }
        @Override public Iterator<Appender<Object>> iteratorForAppenders() { return (Iterator) attached.iterator(); }
        @Override public Appender<Object> getAppender(String name) {
            for (Appender<?> a : attached) {
                if (a.getName().equals(name)) {
                    return (Appender<Object>) a;
                }
            }
            return null;
        }
        @Override public boolean isAttached(Appender<Object> appender) { return attached.contains(appender); }
        @Override public void detachAndStopAllAppenders() { attached.clear(); }
        @Override public boolean detachAppender(Appender<Object> appender) { return attached.remove(appender); }
        @Override public boolean detachAppender(String name) {
            return attached.removeIf(a -> a.getName().equals(name));
        }

        List<Appender<?>> getAttachedAppenders() { return attached; }
    }

    /** Subclass of the handler that captures messages passed to {@code addInfo}
     *  and {@code addError} so that we can assert on them without needing a real
     *  {@link StatusManager}. */
    static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        final List<String> infoMessages = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        TestableAppenderRefModelHandler(Context context) {
            super(context);
        }

        @Override public void addInfo(String msg) { infoMessages.add(msg); }
        @Override public void addError(String msg) { errorMessages.add(msg); }
    }

    /** --------------------------------------------------------------------
     *  1. Factory method – simple sanity check.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    /** --------------------------------------------------------------------
     *  2. {@code handle} when the object on top of the MIC stack is not an
     *     {@link AppenderAttachable}. The handler must set {@code inError}
     *     to {@code true} and record an error message.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWhenNoAppenderAttachableOnStack() throws Exception {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(new SimpleContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // push a plain Object – not an AppenderAttachable
        mic.pushObject(new Object());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("irrelevant");

        handler.handle(mic, model);

        assertTrue("handler should be in error state", handler.inError);
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("Could not find an AppenderAttachable"));
    }

    /** --------------------------------------------------------------------
     *  3. Successful attachment – the referenced appender exists in the
     *     {@code APPENDER_BAG} and the top object is an {@link AppenderAttachable}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleSuccessfulAttachment() throws Exception {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(new SimpleContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // 1) create and register an appender in the APPENDER_BAG
        SimpleAppender<Object> appender = new SimpleAppender<>("myAppender");
        Map<String, Appender> bag = new HashMap<>();
        bag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        // 2) push a concrete AppenderAttachable onto the stack
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // 3) define a model that refers to the appender via a substitution variable
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("${appName}");
        mic.addSubstitutionProperty("appName", "myAppender");

        // invoke handler
        handler.handle(mic, model);

        // assertions
        assertFalse("handler should not be in error state", handler.inError);
        assertEquals(1, attachable.getAttachedAppenders().size());
        assertSame(appender, attachable.getAttachedAppenders().get(0));

        // an info message should have been recorded
        assertEquals(1, handler.infoMessages.size());
        assertTrue(handler.infoMessages.get(0).contains("Attaching appender named [myAppender]"));
    }

    /** --------------------------------------------------------------------
     *  4. Missing appender – the name resolves correctly but the APPENDER_BAG
     *     does not contain an entry. An error must be recorded and no appender
     *     should be attached.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWhenAppenderNotFound() throws Exception {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(new SimpleContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // Empty APPENDER_BAG
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<>());

        // Push a valid attachable
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // Model referring to a non‑existent appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        handler.handle(mic, model);

        // No appender attached
        assertTrue(attachable.getAttachedAppenders().isEmpty());

        // An error message must have been recorded
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("Failed to find appender named [missingAppender]"));
    }

    /** --------------------------------------------------------------------
     *  5. Direct unit test of the private helper {@code attachRefencedAppenders}
     *     (exercised via reflection). This confirms that the substitution logic
     *     works as expected.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAttachRefencedAppendersDirectly() throws Exception {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(new SimpleContext());
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());

        // Prepare the bag with an appender named 'appX'
        SimpleAppender<Object> appender = new SimpleAppender<>("appX");
        Map<String, Appender> bag = new HashMap<>();
        bag.put("appX", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, bag);

        // Substitution property so that ${ref} -> appX
        mic.addSubstitutionProperty("ref", "appX");

        // Model that uses the variable
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("${ref}");

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();

        // Use reflection to call the package‑private method
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("attachRefencedAppenders", ModelInterpretationContext.class,
                        AppenderRefModel.class, AppenderAttachable.class);
        m.setAccessible(true);
        m.invoke(handler, mic, model, attachable);

        // Verify attachment
        assertEquals(1, attachable.getAttachedAppenders().size());
        assertSame(appender, attachable.getAttachedAppenders().get(0));
        assertEquals(1, handler.infoMessages.size());
        assertTrue(handler.infoMessages.get(0).contains("Attaching appender named [appX]"));
    }
}
