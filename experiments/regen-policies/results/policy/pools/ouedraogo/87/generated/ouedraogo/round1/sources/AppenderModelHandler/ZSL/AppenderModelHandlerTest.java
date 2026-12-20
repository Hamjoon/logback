package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwareBase;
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
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.Stack;
import java.util.Iterator;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Minimal concrete Context implementation used by the tests.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext extends ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** -----------------------------------------------------------------------
     *  A tiny concrete Appender used for the tests.
     *  -------------------------------------------------------------------- */
    public static class TestAppender implements Appender<String>, LifeCycle, FilterAttachable<String> {
        private Context context;
        private String name;
        private boolean started = false;

        // ----- LifeCycle -------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ----- ContextAware -----------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        // ----- Appender ---------------------------------------------------------
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(String event) throws LogbackException { /* no‑op */ }

        // ----- FilterAttachable --------------------------------------------------
        @Override public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) { /* no‑op */ }
        @Override public void clearAllFilters() { /* no‑op */ }
        @Override public void detachAndStopAllAppenders() { /* no‑op */ }
        @Override public boolean isAttached(Appender<String> appender) { return false; }
        @Override public Iterator<Appender<String>> iteratorForAppenders() { return null; }
        @Override public Appender<String> getAppender(String name) { return null; }
        @Override public boolean detachAppender(Appender<String> appender) { return false; }
        @Override public boolean detachAppender(String name) { return false; }
    }

    /** -----------------------------------------------------------------------
     *  Subclass of ModelInterpretationContext that lets us control the
     *  behaviour of `hasDependers(String)`.
     *  -------------------------------------------------------------------- */
    private static class TestMIC extends ModelInterpretationContext {
        private final boolean hasDependersResult;

        public TestMIC(Context context, boolean hasDependersResult) {
            super(context);
            this.hasDependersResult = hasDependersResult;
        }

        @Override public boolean hasDependers(String dependeeName) {
            return hasDependersResult;
        }

        @Override public String subst(String ref) {
            // simple substitution – return the argument unchanged
            return ref;
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper to set private fields on AppenderModel (name & className) via
     *  reflection – the real Logback model exposes setters, but they are not
     *  part of the public API listed in the task.
     *  -------------------------------------------------------------------- */
    private void setModelField(AppenderModel model, String fieldName, String value) throws Exception {
        Field f = AppenderModel.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(model, value);
    }

    /** -----------------------------------------------------------------------
     *  1. Normal flow – dependent exists, class can be instantiated.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleCreatesAppenderAndPushesOnStackWhenDependerExists()
            throws Exception {

        // ----- arrange ---------------------------------------------------------
        SimpleContext ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, true);          // hasDependers == true
        mic.createAppenderBags();                     // initialise APPENDER_BAG

        // map the class name used in the model to our concrete TestAppender
        String importKey = "myTestAppenderClass";
        mic.addImport(importKey, TestAppender.class.getName());

        // build a model with name "myAppender" and className = importKey
        AppenderModel model = new AppenderModel();
        setModelField(model, "name", "myAppender");
        setModelField(model, "className", importKey);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        // ----- act -------------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert -----------------------------------------------------------
        Object top = mic.peekObject();
        assertThat(top, instanceOf(TestAppender.class));

        // the model must NOT be marked as skipped
        assertFalse(model.isSkipped());

        // internal appender reference must be the same instance that is on the stack
        Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");
        appenderField.setAccessible(true);
        Object internalAppender = appenderField.get(handler);
        assertSame(top, internalAppender);
    }

    /** -----------------------------------------------------------------------
     *  2. postHandle should start the appender (LifeCycle) and store it in the
     *     APPENDER_BAG map.
     *  -------------------------------------------------------------------- */
    @Test
    public void testPostHandleStartsLifecycleAndRegistersAppenderBag()
            throws Exception {

        SimpleContext ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, true);
        mic.createAppenderBags(); // creates the map under JoranConstants.APPENDER_BAG

        // configure import
        String importKey = "myTestAppenderClass";
        mic.addImport(importKey, TestAppender.class.getName());

        // model
        AppenderModel model = new AppenderModel();
        setModelField(model, "name", "myAppender");
        setModelField(model, "className", importKey);

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        // first handle – puts the appender on the object stack
        handler.handle(mic, model);
        Object pushed = mic.peekObject();
        assertThat(pushed, instanceOf(TestAppender.class));

        // now invoke postHandle
        handler.postHandle(mic, model);

        // the appender should have been started
        TestAppender app = (TestAppender) pushed;
        assertTrue(app.isStarted());

        // the object stack should have been popped (now empty)
        assertTrue(mic.isObjectStackEmpty());

        // the APPENDER_BAG must contain the appender under its name
        @SuppressWarnings("unchecked")
        Map<String, Appender<String>> bag = (Map<String, Appender<String>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull(bag);
        assertSame(app, bag.get("myAppender"));
    }

    /** -----------------------------------------------------------------------
     *  3. When the model has no dependers, handler should skip processing and
     *     mark the model as skipped.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenNoDependers() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, false); // hasDependers == false
        mic.createAppenderBags();

        // model – values are irrelevant because processing should stop early
        AppenderModel model = new AppenderModel();
        setModelField(model, "name", "unused");
        setModelField(model, "className", "unused");

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        handler.handle(mic, model);

        // model must be marked as skipped
        assertTrue(model.isSkipped());

        // no object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // internal flags – we cannot access them directly, but we can verify that
        // postHandle does nothing (no exception, no appender start)
        handler.postHandle(mic, model); // should be a no‑op
    }

    /** -----------------------------------------------------------------------
     *  4. If the class cannot be instantiated, a ModelHandlerException is thrown.
     *  -------------------------------------------------------------------- */
    @Test(expected = ModelHandlerException.class)
    public void testHandleErrorWhenClassCannotBeInstantiated() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestMIC mic = new TestMIC(ctx, true);
        mic.createAppenderBags();

        // import a non‑existent class name
        String bogusClass = "non.existent.FakeAppender";
        mic.addImport("bogus", bogusClass);

        AppenderModel model = new AppenderModel();
        setModelField(model, "name", "badAppender");
        setModelField(model, "className", "bogus");

        AppenderModelHandler<String> handler = new AppenderModelHandler<>(ctx);

        // this call must throw ModelHandlerException because OptionHelper will
        // fail to load the class
        handler.handle(mic, model);
    }
}
