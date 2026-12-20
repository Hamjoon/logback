package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ReentrantLock;

import static org.junit.Assert.*;

public class ImplicitModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal Context implementation – all methods return harmless defaults.
     *  The StatusManager is supplied via a dynamic proxy that simply swallows
     *  any method call.
     *  ----------------------------------------------------------------- */
    static class SimpleContext implements Context {

        private final ch.qos.logback.core.status.StatusManager statusManager =
                (ch.qos.logback.core.status.StatusManager) Proxy.newProxyInstance(
                        ch.qos.logback.core.status.StatusManager.class.getClassLoader(),
                        new Class[]{ch.qos.logback.core.status.StatusManager.class},
                        (proxy, method, args) -> null);

        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }
        @Override public java.util.concurrent.ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            return Executors.newSingleThreadExecutor();
        }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Simple bean used as the “parent” object on the MIC object stack.
     *  It contains a basic property, a basic‑property collection,
     *  a complex property and a complex‑property collection.
     *  ----------------------------------------------------------------- */
    public static class ParentBean {
        public String basicProp;
        public final List<String> basicPropList = new ArrayList<>();
        public Object complexProp;
        public final List<Object> complexPropList = new ArrayList<>();

        // basic property
        public void setBasicProp(String v) { this.basicProp = v; }

        // basic property collection
        public void addBasicProp(String v) { this.basicPropList.add(v); }

        // complex property
        public void setComplexProp(Object o) { this.complexProp = o; }

        // complex property collection
        public void addComplexProp(Object o) { this.complexPropList.add(o); }
    }

    /** --------------------------------------------------------------------
     *  A dummy component used for the “complex” branch.  It implements
     *  ContextAware (so the handler can inject the Context) and LifeCycle
     *  (so the handler can start it automatically).
     *  ----------------------------------------------------------------- */
    public static class DummyComponent implements ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() { this.started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** --------------------------------------------------------------------
     *  Helper that creates a fresh MIC with a simple context and pushes a
     *  supplied object on its object stack.
     *  ----------------------------------------------------------------- */
    private ModelInterpretationContext newMic(Object topObject) {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(topObject);
        return mic;
    }

    /** --------------------------------------------------------------------
     *  1.  Verify that the handler reports the correct supported model class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));
        assertEquals(ImplicitModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  2.  Verify that the static factory method creates a non‑null instance.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new SimpleContext());
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(new SimpleContext(), mic);
        assertNotNull(handler);
    }

    /** --------------------------------------------------------------------
     *  3.  Basic property handling – the handler should invoke the bean’s
     *      setter and store the value.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleBasicProperty() {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);

        // create an ImplicitModel whose tag matches the bean’s setter
        ImplicitModel model = new ImplicitModel();
        model.setTag("basicProp");
        model.addText("hello‑world");

        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));

        handler.handle(mic, model);
        // after handling the basic property, the bean must contain the value
        assertEquals("hello‑world", parent.basicProp);
        // no error flag must be set
        assertFalse(handler.inError);
        // the handler must have stored the correct type of action data
        assertTrue(handler.implicitModelData instanceof ImcplicitActionDataForBasicProperty);
    }

    /** --------------------------------------------------------------------
     *  4.  Unknown property – the handler should set the error flag and mark
     *      the model as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleUnknownProperty() {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);

        ImplicitModel model = new ImplicitModel();
        model.setTag("nonExistingProperty");
        model.addText("some text");

        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));

        handler.handle(mic, model);
        assertTrue(handler.inError);
        assertTrue(model.isSkipped());
    }

    /** --------------------------------------------------------------------
     *  5.  Complex property handling – happy path.
     *      The handler must create the component, push it on the stack,
     *      start it (because it implements LifeCycle) and finally attach it
     *      to the parent bean.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleComplexPropertySuccess() {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);

        // ComponentModel with a class name that we will import
        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("DummyComp"); // short name – will be mapped to full name
        mic.addImport("DummyComp", DummyComponent.class.getName());

        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));

        // invoke handle (this will push the component onto the MIC stack)
        handler.handle(mic, compModel);

        // at this point the component should be on top of the stack
        Object top = mic.peekObject();
        assertTrue(top instanceof DummyComponent);
        DummyComponent dummy = (DummyComponent) top;
        assertTrue(dummy.isStarted()); // should have been started

        // now invoke postHandle – this should pop the component and attach it
        handler.postHandle(mic, compModel);

        // stack must be back to the original parent bean
        assertSame(parent, mic.peekObject());

        // the parent bean must now hold a reference to the component
        assertSame(dummy, parent.complexProp);
    }

    /** --------------------------------------------------------------------
     *  6.  Complex property handling – class cannot be resolved.
     *      The handler must flag an error on the action data and must not
     *      attach anything to the parent bean.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleComplexPropertyClassNotFound() {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);

        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("NonExistentClass"); // no import, no implicit rule

        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));

        handler.handle(mic, compModel);

        // the action data should be present and marked as error
        assertTrue(handler.implicitModelData instanceof ImplicitModelDataForComplexProperty);
        assertTrue(handler.implicitModelData.inError);

        // because the action data is in error, postHandle must be a no‑op
        handler.postHandle(mic, compModel);
        // parent bean must stay untouched
        assertNull(parent.complexProp);
        // the MIC stack must still contain only the original parent bean
        assertEquals(1, mic.getObjectStack().size());
        assertSame(parent, mic.peekObject());
    }

    /** --------------------------------------------------------------------
     *  7.  postHandle when the handler is already in error – it must return
     *      immediately without throwing.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenHandlerInError() {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);
        ImplicitModel model = new ImplicitModel();
        model.setTag("anyTag");
        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));
        // force error condition
        handler.inError = true;
        // should not throw
        handler.postHandle(mic, model);
        // stack unchanged
        assertEquals(1, mic.getObjectStack().size());
        assertSame(parent, mic.peekObject());
    }

    /** --------------------------------------------------------------------
     *  8.  Direct unit‑test of doBasicProperty for a collection aggregation.
     *  ----------------------------------------------------------------- */
    @Test
    public void testDoBasicPropertyCollection() {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);

        // build a model whose body will become the collection element
        ImplicitModel model = new ImplicitModel();
        model.setTag("basicProp"); // collection name – parent has addBasicProp(...)
        model.addText("elem‑1");

        // manually build the action data for a collection aggregation
        PropertySetter parentSetter = new PropertySetter(
                new BeanDescriptionCache(new SimpleContext()), parent);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentSetter,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "basicProp");

        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));

        // invoke the private helper via reflection
        try {
            java.lang.reflect.Method m = ImplicitModelHandler.class
                    .getDeclaredMethod("doBasicProperty", ModelInterpretationContext.class,
                            Model.class, ImcplicitActionDataForBasicProperty.class);
            m.setAccessible(true);
            m.invoke(handler, mic, model, actionData);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // collection must contain the substituted body text
        assertEquals(1, parent.basicPropList.size());
        assertEquals("elem‑1", parent.basicPropList.get(0));
    }

    /** --------------------------------------------------------------------
     *  9.  Direct unit‑test of doComplex for a component that implements
     *      LifeCycle and ContextAware – start() must be called.
     *  ----------------------------------------------------------------- */
    @Test
    public void testDoComplexDirect() throws Exception {
        ParentBean parent = new ParentBean();
        ModelInterpretationContext mic = newMic(parent);

        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("DummyComp");
        mic.addImport("DummyComp", DummyComponent.class.getName());

        // create the action data manually
        PropertySetter parentSetter = new PropertySetter(
                new BeanDescriptionCache(new SimpleContext()), parent);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "complexProp");

        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new BeanDescriptionCache(new SimpleContext()));

        // invoke private doComplex
        java.lang.reflect.Method m = ImplicitModelHandler.class
                .getDeclaredMethod("doComplex", ModelInterpretationContext.class,
                        ComponentModel.class, ImplicitModelDataForComplexProperty.class);
        m.setAccessible(true);
        m.invoke(handler, mic, compModel, actionData);

        // after doComplex the component must be on the stack
        Object top = mic.peekObject();
        assertTrue(top instanceof DummyComponent);
        DummyComponent dummy = (DummyComponent) top;
        assertTrue(dummy.isStarted());

        // now call postHandleComplex (private) to attach the component
        java.lang.reflect.Method postM = ImplicitModelHandler.class
                .getDeclaredMethod("postHandleComplex", ModelInterpretationContext.class,
                        Model.class, ImplicitModelDataForComplexProperty.class);
        postM.setAccessible(true);
        postM.invoke(handler, mic, compModel, actionData);

        // component should be attached to the parent bean
        assertSame(dummy, parent.complexProp);
        // stack must be back to the original parent bean
        assertSame(parent, mic.peekObject());
    }
}
