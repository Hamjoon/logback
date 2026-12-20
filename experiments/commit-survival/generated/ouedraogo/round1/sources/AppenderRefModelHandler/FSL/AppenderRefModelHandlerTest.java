package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Simple concrete implementations of the library interfaces that are
     *  required for the tests.  They do **not** try to emulate the full
     *  behaviour of Logback – only the parts exercised by the handler.
     *  -----------------------------------------------------------------
     */

    /** Minimal {@link Context} that stores objects and a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Very small {@link StatusManager} that just records messages. */
    static class SimpleStatusManager implements StatusManager {
        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        void addInfo(String msg) { infos.add(msg); }
        void addError(String msg) { errors.add(msg); }

        List<String> getInfos() { return infos; }
        List<String> getErrors() { return errors; }

        // The real StatusManager has many more methods – they are not needed for the tests.
        @Override public void add(Status status) { }
        @Override public void add(Status status, int i) { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) { }
    }

    /** A tiny {@link Appender} implementation that only stores a name. */
    static class SimpleAppender extends ContextAwareBase implements Appender<Object> {
        private String name;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(Object event) { /* no‑op */ }

        // LifeCycle methods – no‑op because they are never used in the tests
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }

        // FilterAttachable – the interface has default (no‑op) methods in recent Logback,
        // but we provide empty implementations to be safe.
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
    }

    /** A very small {@link AppenderAttachable} that keeps attached appenders in a list. */
    static class SimpleAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<Object>> list = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) { list.add(newAppender); }
        @Override public Iterator<Appender<Object>> iteratorForAppenders() { return list.iterator(); }
        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : list) {
                if (Objects.equals(a.getName(), name)) return a;
            }
            return null;
        }
        @Override public boolean isAttached(Appender<Object> appender) { return list.contains(appender); }
        @Override public void detachAndStopAllAppenders() { list.clear(); }
        @Override public boolean detachAppender(Appender<Object> appender) { return list.remove(appender); }
        @Override public boolean detachAppender(String name) {
            Iterator<Appender<Object>> it = list.iterator();
            while (it.hasNext()) {
                if (Objects.equals(it.next().getName(), name)) {
                    it.remove();
                    return true;
                }
            }
            return false;
        }

        /** Helper for assertions. */
        boolean containsAppenderNamed(String name) {
            return getAppender(name) != null;
        }
    }

    /** Sub‑class of the handler that records the messages passed to addInfo / addError. */
    static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        final List<String> infoMessages = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        TestableAppenderRefModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }
    }

    /** -----------------------------------------------------------------
     *  Helper to build a ready‑to‑use {@link ModelInterpretationContext}
     *  with an empty appender‑bag.
     *  -----------------------------------------------------------------
     */
    private ModelInterpretationContext createMicWithAppenders(Map<String, Appender<Object>> appenderBag) {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // ensure the internal object map contains the appender bag under the proper key
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);
        return mic;
    }

    /** -----------------------------------------------------------------
     *  1.  Factory method test
     *  -----------------------------------------------------------------
     */
    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    /** -----------------------------------------------------------------
     *  2.  Supported model class test
     *  -----------------------------------------------------------------
     */
    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertEquals(AppenderRefModel.class, handler.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------
     *  3.  handle() – error when top of the stack is NOT an AppenderAttachable.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandleWhenTopObjectIsNotAppenderAttachable() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a plain Object – not an AppenderAttachable
        mic.pushObject(new Object());

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(ctx);

        // a minimal model – its content is irrelevant for this path
        AppenderRefModel model = new AppenderRefModel();

        handler.handle(mic, model);

        assertTrue("handler should be in error state", handler.inError);
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("Could not find an AppenderAttachable"));
    }

    /** -----------------------------------------------------------------
     *  4.  handle() – successful attachment of a known appender.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandleAttachesAppenderSuccessfully() throws Exception {
        // prepare an appender and the bag that contains it
        SimpleAppender appender = new SimpleAppender("myAppender");
        Map<String, Appender<Object>> bag = new HashMap<>();
        bag.put("myAppender", appender);

        ModelInterpretationContext mic = createMicWithAppenders(bag);

        // push an AppenderAttachable so the handler finds it
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        // model that refers to the appender by name
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // verify that the appender was attached
        assertTrue("Appender should be attached to the attachable",
                attachable.containsAppenderNamed("myAppender"));

        // verify that an INFO message was recorded
        assertEquals(1, handler.infoMessages.size());
        assertTrue(handler.infoMessages.get(0).contains("Attaching appender named [myAppender]"));

        // no error messages should have been produced
        assertTrue(handler.errorMessages.isEmpty());
    }

    /** -----------------------------------------------------------------
     *  5.  handle() – appender name not present in the bag → error message.
     *  -----------------------------------------------------------------
     */
    @Test
    public void testHandleWhenAppenderNotFound() throws Exception {
        // empty bag – no appender registered under the requested name
        Map<String, Appender<Object>> emptyBag = new HashMap<>();

        ModelInterpretationContext mic = createMicWithAppenders(emptyBag);
        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // the attachable must still be empty
        assertFalse("No appender should have been attached", attachable.isAttached(null));

        // an error message should have been recorded
        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("Failed to find appender named [missingAppender]"));
    }

    /** -----------------------------------------------------------------
     *  6.  attachRefencedAppenders() – substitution works (e.g. ${app}=realName)
     *  -----------------------------------------------------------------
     */
    @Test
    public void testAttachWithPropertySubstitution() throws Exception {
        // Appender registered under the *real* name
        SimpleAppender appender = new SimpleAppender("realAppender");
        Map<String, Appender<Object>> bag = new HashMap<>();
        bag.put("realAppender", appender);

        ModelInterpretationContext mic = createMicWithAppenders(bag);
        mic.addSubstitutionProperty("app", "realAppender");   // ${app} -> realAppender

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();
        mic.pushObject(attachable);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("${app}");

        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler(mic.getContext());

        handler.handle(mic, model);

        // after substitution the handler should have attached the real appender
        assertTrue(attachable.containsAppenderNamed("realAppender"));
        assertEquals(1, handler.infoMessages.size());
        assertTrue(handler.infoMessages.get(0).contains("Attaching appender named [realAppender]"));
        assertTrue(handler.errorMessages.isEmpty());
    }
}
