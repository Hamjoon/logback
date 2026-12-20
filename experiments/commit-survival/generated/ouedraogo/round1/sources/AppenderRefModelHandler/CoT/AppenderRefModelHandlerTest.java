package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API – constructor, factory method and supported model class.</li>
 *   <li>Normal handling when a proper {@link AppenderAttachable} is on the stack and the referenced appender exists.</li>
 *   <li>Error handling when the stack top is not an {@code AppenderAttachable}.</li>
 *   <li>Behaviour when the referenced appender cannot be found.</li>
 *   <li>Variable substitution in the {@code ref} attribute.</li>
 * </ul>
 *
 * Helper classes (minimal concrete implementations of Logback interfaces) are defined
 * inside this test file so that no external mocking framework is required.
 */
public class AppenderRefModelHandlerTest {

    /* --------------------------------------------------------------
     *  Helper / stub implementations
     * -------------------------------------------------------------- */

    /** Very small {@link StatusManager} implementation – stores statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override
        public void add(Status status) {
            list.add(status);
        }

        // The remaining methods of the Logback {@code StatusManager} interface have
        // default (no‑op) implementations in the library.  Providing empty bodies
        // satisfies the compiler without altering behaviour needed for the tests.
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, long timestamp) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(list); }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void clear() {}
    }

    /** Minimal {@link Context} implementation – enough for the handler to work. */
    private static class MinimalContext implements Context, PropertyContainer {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "minimal-context";
        private final long birthTime = System.currentTimeMillis();

        // ---------- Context ----------
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return birthTime; }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // ---------- PropertyContainer ----------
        @Override public void addSubstitutionProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                propertyMap.put(name, props.getProperty(name));
            }
        }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
    }

    /** Minimal {@link Appender} – only stores a name and implements the required methods. */
    private static class MinimalAppender implements Appender<Object> {
        private String name;
        private Context context;

        MinimalAppender(String name) { this.name = name; }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // LifeCycle -------------------------------------------------
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ContextAware ---------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // FilterAttachable -----------------------------------------
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public boolean isAttached(ch.qos.logback.core.filter.Filter<Object> filter) { return false; }

        // Appender -------------------------------------------------
        @Override public void doAppend(Object event) {}
    }

    /** Minimal {@link AppenderAttachable} – keeps a list of attached appenders. */
    private static class MinimalAppenderAttachable implements AppenderAttachable<Object> {
        private final List<Appender<Object>> list = new ArrayList<>();

        @Override public void addAppender(Appender<Object> newAppender) { list.add(newAppender); }
        @Override public Iterator<Appender<Object>> iteratorForAppenders() { return list.iterator(); }
        @Override public Appender<Object> getAppender(String name) {
            for (Appender<Object> a : list) {
                if (name.equals(a.getName())) return a;
            }
            return null;
        }
        @Override public boolean isAttached(Appender<Object> appender) { return list.contains(appender); }
        @Override public void detachAndStopAllAppenders() {
            for (Appender<Object> a : list) {
                if (a instanceof LifeCycle) ((LifeCycle) a).stop();
            }
            list.clear();
        }
        @Override public boolean detachAppender(Appender<Object> appender) { return list.remove(appender); }
        @Override public boolean detachAppender(String name) {
            Iterator<Appender<Object>> it = list.iterator();
            while (it.hasNext()) {
                Appender<Object> a = it.next();
                if (name.equals(a.getName())) { it.remove(); return true; }
            }
            return false;
        }
    }

    /* --------------------------------------------------------------
     *  1. Public API tests
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorAndSupportedModelClass() {
        MinimalContext ctx = new MinimalContext();
        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        assertNotNull("Handler should be instantiated", handler);
        assertEquals("Supported model class must be AppenderRefModel",
                AppenderRefModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = AppenderRefModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return an AppenderRefModelHandler",
                instance instanceof AppenderRefModelHandler);
    }

    /* --------------------------------------------------------------
     *  2. Normal handling – appender found and attached
     * -------------------------------------------------------------- */

    @Test
    public void testHandle_AppenderFound_AttachesAppender() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a proper AppenderAttachable on the object stack
        MinimalAppenderAttachable attachable = new MinimalAppenderAttachable();
        mic.pushObject(attachable);

        // create the appender bag and put a known appender inside
        Map<String, Appender> appenderBag = new HashMap<>();
        MinimalAppender appender = new MinimalAppender("myAppender");
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // build the model that references the appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // verification
        assertFalse("Handler should not be in error state", handler.inError);
        assertTrue("Appender must be attached to the attachable", attachable.isAttached(appender));
    }

    /* --------------------------------------------------------------
     *  3. Error handling – stack top not AppenderAttachable
     * -------------------------------------------------------------- */

    @Test
    public void testHandle_NoAppenderAttachable_SetsErrorFlag() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a plain Object (not an AppenderAttachable)
        mic.pushObject(new Object());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue("Handler must flag an error when top of stack is not AppenderAttachable",
                handler.inError);
    }

    /* --------------------------------------------------------------
     *  4. Error handling – referenced appender missing
     * -------------------------------------------------------------- */

    @Test
    public void testHandle_ReferencedAppenderMissing_LeavesAttachableEmpty() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        MinimalAppenderAttachable attachable = new MinimalAppenderAttachable();
        mic.pushObject(attachable);

        // create an empty appender bag
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender>());

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("nonExisting");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        // No exception should be thrown; the attachable stays empty.
        assertFalse("Handler should not set inError flag for missing appender", handler.inError);
        assertFalse("No appender should have been attached", attachable.iteratorForAppenders().hasNext());
    }

    /* --------------------------------------------------------------
     *  5. Variable substitution in the ref attribute
     * -------------------------------------------------------------- */

    @Test
    public void testHandle_SubstitutionInRef_AttachesCorrectAppender() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        MinimalAppenderAttachable attachable = new MinimalAppenderAttachable();
        mic.pushObject(attachable);

        // substitution property
        mic.addSubstitutionProperty("appName", "dynamicAppender");

        // appender bag with the dynamically named appender
        Map<String, Appender> appenderBag = new HashMap<>();
        MinimalAppender dynamicAppender = new MinimalAppender("dynamicAppender");
        appenderBag.put("dynamicAppender", dynamicAppender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // model uses ${appName} syntax
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("${appName}");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue("Appender referenced via substitution must be attached",
                attachable.isAttached(dynamicAppender));
    }

    /* --------------------------------------------------------------
     *  6. Edge case – empty object stack (peekObject returns null)
     * -------------------------------------------------------------- */

    @Test
    public void testHandle_EmptyObjectStack_SetsErrorFlag() throws Exception {
        MinimalContext ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // do NOT push anything – object stack is empty

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("whatever");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue("Handler must flag error when object stack is empty", handler.inError);
    }
}
