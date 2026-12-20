package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ImplicitModelHandlerTest {

    // -----------------------------------------------------------------------
    // Helper / stub implementations
    // -----------------------------------------------------------------------

    /**
     * Very small {@link Context} implementation – only the methods that are
     * exercised by the code under test are given a concrete behaviour.
     */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new java.util.HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "simple";
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
        }
    }

    /**
     * Simple bean used for basic‑property tests.
     */
    public static class BasicParent {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    /**
     * Simple bean used for complex‑property tests.
     */
    public static class ComplexParent {
        private DummyComponent child;

        public void setChild(DummyComponent child) {
            this.child = child;
        }

        public DummyComponent getChild() {
            return child;
        }
    }

    /**
     * Dummy component that implements {@link LifeCycle} and {@link ContextAware}
     * so that the post‑handle logic can start it and inject the context.
     */
    public static class DummyComponent implements LifeCycle, ContextAware {

        private boolean started = false;
        private Context context;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }
    }

    // -----------------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------------

    private SimpleContext context;
    private BeanDescriptionCache beanDescriptionCache;
    private ImplicitModelHandler handler;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        beanDescriptionCache = new BeanDescriptionCache(context);
        handler = new ImplicitModelHandler(context, beanDescriptionCache);
        mic = new ModelInterpretationContext(context);
    }

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /**
     * Returns the value of the private {@code inError} field inside the handler.
     */
    private boolean getHandlerInError() throws Exception {
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(handler);
    }

    /**
     * Returns the value of the private {@code implicitModelData} field inside the handler.
     */
    private ImplicitModelData getImplicitModelData() throws Exception {
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        f.setAccessible(true);
        return (ImplicitModelData) f.get(handler);
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------

    @Test
    public void makeInstanceCreatesHandler() {
        // The static factory should simply forward the bean cache from the MIC.
        ModelInterpretationContext micWithCache = new ModelInterpretationContext(context);
        ImplicitModelHandler h = ImplicitModelHandler.makeInstance(context, micWithCache);
        assertNotNull(h);
    }

    @Test
    public void handle_whenObjectStackEmpty_setsInError() throws Exception {
        ImplicitModel model = new ImplicitModel();
        model.setTag("anyTag");
        // No object pushed onto the MIC – stack is empty.
        handler.handle(mic, model);
        assertTrue(getHandlerInError());
    }

    @Test
    public void handle_unknownProperty_logsWarnAndMarksSkipped() throws Exception {
        // Parent bean has no property called "unknown".
        Object parent = new Object();
        mic.pushObject(parent);

        ImplicitModel model = new ImplicitModel();
        model.setTag("unknown");

        handler.handle(mic, model);

        assertTrue(getHandlerInError());
        assertTrue(model.isSkipped());
    }

    @Test
    public void handle_basicProperty_setsPropertyOnParent() throws Exception {
        BasicParent parent = new BasicParent();
        mic.pushObject(parent);

        ImplicitModel model = new ImplicitModel();
        model.setTag("foo");               // matches setter setFoo(String)
        model.addText("bar");              // body text

        handler.handle(mic, model);

        // No error should have been recorded.
        assertFalse(getHandlerInError());

        // The property must have been set.
        assertEquals("bar", parent.getFoo());

        // Verify that the internal action data is of the expected type.
        ImplicitModelData data = getImplicitModelData();
        assertNotNull(data);
        assertTrue(data instanceof ImcplicitActionDataForBasicProperty);
    }

    @Test
    public void handle_complexProperty_createsComponentAndPushesIt() throws Exception {
        ComplexParent parent = new ComplexParent();
        mic.pushObject(parent);

        // Register a short name for the component class.
        mic.addImport("myComp", DummyComponent.class.getName());

        ComponentModel compModel = new ComponentModel();
        compModel.setTag("child");
        compModel.setClassName("myComp"); // short name that will be resolved via import

        // The component model is also an ImplicitModel (sub‑class of ComponentModel)
        ImplicitModel implicit = new ImplicitModel();
        implicit.setTag("child");
        implicit.setClassName("myComp");

        // The handler works with ImplicitModel, so we use that.
        handler.handle(mic, implicit);

        // After handling, the component should be on top of the object stack.
        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof DummyComponent);

        // The internal data should be a complex‑property data holder.
        ImplicitModelData data = getImplicitModelData();
        assertNotNull(data);
        assertTrue(data instanceof ImplicitModelDataForComplexProperty);
    }

    @Test
    public void postHandle_complexProperty_attachesToParentAndStartsLifecycle() throws Exception {
        // Set‑up identical to the previous test.
        ComplexParent parent = new ComplexParent();
        mic.pushObject(parent);
        mic.addImport("myComp", DummyComponent.class.getName());

        ImplicitModel model = new ImplicitModel();
        model.setTag("child");
        model.setClassName("myComp");

        // First handle – this pushes the component onto the stack.
        handler.handle(mic, model);
        Object pushed = mic.peekObject();
        assertTrue(pushed instanceof DummyComponent);
        DummyComponent component = (DummyComponent) pushed;
        assertFalse(component.isStarted());

        // Now invoke postHandle – this should pop the component, attach it,
        // and start it.
        handler.postHandle(mic, model);

        // The component must have been removed from the stack.
        assertEquals(parent, mic.peekObject());

        // The parent must now hold a reference to the component.
        assertSame(component, parent.getChild());

        // Lifecycle start should have been invoked.
        assertTrue(component.isStarted());
    }

    @Test
    public void doComplex_classNotFound_setsErrorFlag() throws Exception {
        // Parent bean with a complex setter (any name – we will not reach it).
        ComplexParent parent = new ComplexParent();
        mic.pushObject(parent);

        // Component model with a class name that cannot be resolved.
        ImplicitModel model = new ImplicitModel();
        model.setTag("missing");
        model.setClassName("non.existent.ClassName");

        // Force the aggregation type to be COMPLEX by using a property name that
        // matches the setter on ComplexParent (setChild).
        // The handler will compute the aggregation type internally; we rely on
        // the fact that "child" exists.
        model.setTag("child"); // property name

        // Invoke handle – the class cannot be loaded, so the internal data's
        // error flag must become true.
        handler.handle(mic, model);

        ImplicitModelData data = getImplicitModelData();
        assertNotNull(data);
        assertTrue(data.inError);
    }

    @Test
    public void postHandle_whenHandlerInErrorDoesNothing() throws Exception {
        // Manually set the handler into error state.
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.set(handler, true);

        // Prepare a dummy model – it should never be processed.
        ImplicitModel model = new ImplicitModel();
        model.setTag("any");

        // No exception should be thrown.
        handler.postHandle(mic, model);
    }

    @Test
    public void postHandleComplex_topOfStackMismatch_logsError() throws Exception {
        // This test forces the mismatch condition inside postHandleComplex.
        ComplexParent parent = new ComplexParent();
        mic.pushObject(parent);
        mic.addImport("myComp", DummyComponent.class.getName());

        ImplicitModel model = new ImplicitModel();
        model.setTag("child");
        model.setClassName("myComp");

        // Normal handling pushes the component.
        handler.handle(mic, model);
        Object component = mic.peekObject();
        assertTrue(component instanceof DummyComponent);

        // Tamper with the stack: replace the top element with a different object.
        mic.popObject();                // remove the component
        mic.pushObject(new Object());   // push a foreign object

        // Now call postHandle – it should detect the mismatch and log an error.
        // The error is recorded via the handler's addError method; we verify
        // that the internal error flag of the action data stays false.
        handler.postHandle(mic, model);
        ImplicitModelData data = getImplicitModelData();
        assertNotNull(data);
        // The error flag inside the action data must still be false because the
        // problem is about stack state, not about the action data itself.
        assertFalse(data.inError);
    }
}
