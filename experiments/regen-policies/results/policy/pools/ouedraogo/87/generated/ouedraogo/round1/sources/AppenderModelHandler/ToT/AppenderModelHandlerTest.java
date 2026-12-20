package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class AppenderModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Helper classes – very small concrete implementations of the
     *  library interfaces so that we can build real objects without
     *  using any mocking framework.
     *  ----------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records status messages. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public Map<String, Object> getObjectMap() { return objectMap; }
    }

    /** Very small {@link StatusManager} that just stores the messages. */
    static class SimpleStatusManager implements StatusManager {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
        @Override public void add(Status status) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public void reset() {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfListenersList() { return Collections.emptyList(); }
    }

    /** Test‑specific {@link ModelInterpretationContext} that lets us control
     *  the outcome of {@link #hasDependers(String)}. */
    static class TestMic extends ModelInterpretationContext {
        private final boolean hasDependers;

        TestMic(Context context, boolean hasDependers) {
            super(context);
            this.hasDependers = hasDependers;
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return hasDependers;
        }
    }

    /** Simple {@link AppenderModel} that allows us to set name & class name. */
    static class SimpleAppenderModel extends AppenderModel {
        private final String name;
        private final String className;

        SimpleAppenderModel(String name, String className) {
            this.name = name;
            this.className = className;
        }

        @Override public String getName() { return name; }
        @Override public String getClassName() { return className; }
    }

    /** A concrete {@link Appender} implementation used by the tests.
     *  It records whether {@link #start()} was invoked. */
    public static class DummyAppender implements Appender<Object>, LifeCycle,
            FilterAttachable<Object>, ContextAware {

        private String name;
        private Context context;
        private boolean started = false;

        // ----- LifeCycle -------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        // ----- Appender --------------------------------------------------
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(Object event) throws LogbackException {}

        // ----- ContextAware -----------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // ----- FilterAttachable (methods are irrelevant for the test) -----
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public boolean hasAppenderAttachableImpl() { return false; }
    }

    /** A class that does NOT implement {@link Appender}. Used to force an
     *  incompatibility error in {@link OptionHelper#instantiateByClassName}. */
    public static class NotAnAppender {
        public NotAnAppender() {}
    }

    /** -----------------------------------------------------------------
     *  Test cases
     *  ----------------------------------------------------------------- */

    @Test
    public void handleCreatesAppenderAndPushesItWhenDependersExist() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);
        mic.createAppenderBags();                     // prepares the APPENDER_BAG map

        // model: name = "myAppender", className = "myClass"
        SimpleAppenderModel model = new SimpleAppenderModel("myAppender", "myClass");

        // map the short name to the real class
        mic.addImport("myClass", DummyAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, model);

        // after handle the appender must be on top of the object stack
        Object top = mic.peekObject();
        assertTrue("Top of the stack should be a DummyAppender", top instanceof DummyAppender);
        DummyAppender app = (DummyAppender) top;
        assertEquals("Appender name must be substituted", "myAppender", app.getName());
        assertSame("Context must be injected", context, app.getContext());
    }

    @Test
    public void handleSkipsWhenNoDependers() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, false);   // no dependers
        mic.createAppenderBags();

        SimpleAppenderModel model = new SimpleAppenderModel("orphan", "anyClass");
        mic.addImport("anyClass", DummyAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, model);

        assertTrue("Model should be marked as skipped", model.isSkipped());
        assertTrue("Object stack must stay empty", mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void handleThrowsWhenInstantiationFails() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);
        mic.createAppenderBags();

        // class name maps to a class that does NOT implement Appender
        SimpleAppenderModel model = new SimpleAppenderModel("bad", "badClass");
        mic.addImport("badClass", NotAnAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        try {
            handler.handle(mic, model);
        } finally {
            // after the exception the handler must have set its internal error flag,
            // therefore postHandle must be a no‑op.
            handler.postHandle(mic, model);
            // the APPENDER_BAG must stay empty
            @SuppressWarnings("unchecked")
            Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                    mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
            assertTrue("Appender bag must be empty after a failure", bag.isEmpty());
        }
    }

    @Test
    public void postHandleStartsAppenderAndRegistersIt() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);
        mic.createAppenderBags();

        SimpleAppenderModel model = new SimpleAppenderModel("ready", "readyClass");
        mic.addImport("readyClass", DummyAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, model);          // pushes the appender onto the stack
        handler.postHandle(mic, model);       // now processes it

        // verify start() was called
        DummyAppender app = (DummyAppender) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG)
                .get("ready");
        assertTrue("Appender must have been started", app.isStarted());

        // verify the appender was removed from the object stack
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // verify the bag contains the appender
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertEquals("Bag must contain exactly one entry", 1, bag.size());
        assertSame("Bag entry must be the same instance", app, bag.get("ready"));
    }

    @Test
    public void postHandleEmitsWarnWhenStackTopIsNotAppender() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);
        mic.createAppenderBags();

        SimpleAppenderModel model = new SimpleAppenderModel("warnTest", "warnClass");
        mic.addImport("warnClass", DummyAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, model);   // appender is now on the stack

        // push a different object to cause a mismatch
        mic.pushObject("some unrelated object");

        handler.postHandle(mic, model);

        // the warning must have been recorded
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertFalse("There must be at least one warning", sm.warns.isEmpty());
        assertTrue("Warning should mention the appender name",
                sm.warns.get(0).contains("warnTest"));
    }

    @Test
    public void postHandleDoesNothingWhenHandlerIsInErrorOrSkipped() throws Exception {
        SimpleContext context = new SimpleContext();
        TestMic mic = new TestMic(context, true);
        mic.createAppenderBags();

        // --- 1. scenario: inError flag (forced by previous failure) ---
        SimpleAppenderModel modelFail = new SimpleAppenderModel("fail", "failClass");
        mic.addImport("failClass", NotAnAppender.class.getName());

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        try {
            handler.handle(mic, modelFail);
        } catch (ModelHandlerException ignored) {}

        // at this point handler.inError == true (private, but effect observable)
        handler.postHandle(mic, modelFail);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bagAfterError = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must still be empty after error path", bagAfterError.isEmpty());

        // --- 2. scenario: skipped flag ---
        SimpleAppenderModel modelSkip = new SimpleAppenderModel("skip", "skipClass");
        // create a mic that reports no dependers -> skip path
        TestMic micSkip = new TestMic(context, false);
        micSkip.createAppenderBags();
        AppenderModelHandler<Object> handlerSkip = new AppenderModelHandler<>(context);
        handlerSkip.handle(micSkip, modelSkip);
        handlerSkip.postHandle(micSkip, modelSkip);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> bagAfterSkip = (Map<String, Appender<Object>>)
                micSkip.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertTrue("Appender bag must stay empty when handler is skipped", bagAfterSkip.isEmpty());
    }
}
