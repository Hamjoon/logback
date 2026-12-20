package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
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
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ImplicitModelHandlerTest {

    /* --------------------------------------------------------------
     *  Minimal implementations of the Logback infrastructure required
     *  for the tests.  They purposefully implement only the methods
     *  that are exercised by ImplicitModelHandler.
     * -------------------------------------------------------------- */
    static class SimpleStatusManager implements ch.qos.logback.core.status.StatusManager {
        private final List<ch.qos.logback.core.status.Status> statusList = new ArrayList<>();

        @Override public void add(ch.qos.logback.core.status.Status status) { statusList.add(status); }
        @Override public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addInfo(ch.qos.logback.core.status.Status status) { statusList.add(status); }
        @Override public void addWarn(ch.qos.logback.core.status.Status status) { statusList.add(status); }
        @Override public void addError(ch.qos.logback.core.status.Status status) { statusList.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(ch.qos.logback.core.status.Status status) {}
        @Override public void addWarn(ch.qos.logback.core.status.Status status) {}
        @Override public void addError(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(ch.qos.logback.core.status.Status status) {}
        @Override public void addWarn(ch.qos.logback.core.status.Status status) {}
        @Override public void addError(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(ch.qos.logback.core.status.Status status) {}
        @Override public void addWarn(ch.qos.logback.core.status.Status status) {}
        @Override public void addError(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    static class SimpleContext extends ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simpleContext"; }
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

    /** Simple bean with a basic String property `foo`. */
    public static class BasicBean {
        private String foo;

        public void setFoo(String foo) { this.foo = foo; }
        public String getFoo() { return foo; }
    }

    /** Simple bean with a collection property `foo`.  The collection is built by an `addFoo` method. */
    public static class CollectionBean {
        private final List<String> foo = new ArrayList<>();

        public void addFoo(String value) { foo.add(value); }
        public List<String> getFoo() { return foo; }
    }

    /** Parent bean that can hold a complex child component. */
    public static class ParentComplexBean {
        private ChildComponent child;
        private final List<ChildComponent> children = new ArrayList<>();

        public void setChild(ChildComponent child) { this.child = child; }
        public ChildComponent getChild() { return child; }

        public void addChild(ChildComponent child) { children.add(child); }
        public List<ChildComponent> getChildren() { return children; }
    }

    /** Simple complex component that implements LifeCycle and ContextAware. */
    public static class ChildComponent extends ContextAwareBase implements LifeCycle {
        private boolean started = false;

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Helper to create a fresh ImplicitModel with a given tag and optional body text. */
    private ImplicitModel makeImplicitModel(String tag, String body) {
        ImplicitModel im = new ImplicitModel();
        im.setTag(tag);
        if (body != null) {
            im.addText(body);
        }
        return im;
    }

    /** Helper to create a ComponentModel that represents a nested complex component. */
    private ComponentModel makeComponentModel(String tag, String className) {
        ComponentModel cm = new ComponentModel();
        cm.setTag(tag);
        cm.setClassName(className);
        return cm;
    }

    /* --------------------------------------------------------------
     *  Test cases
     * -------------------------------------------------------------- */

    @Test
    public void testHandle_unknownProperty_isMarkedSkippedAndErrorFlagSet() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object()); // parent object without any matching property

        ImplicitModel model = makeImplicitModel("nonExistingProp", "value");
        handler.handle(mic, model);

        assertTrue("handler should be in error state", handler.inError);
        assertTrue("model should be marked as skipped", model.isSkipped());
    }

    @Test
    public void testHandle_basicProperty_setsValueOnParentBean() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        BasicBean parent = new BasicBean();
        mic.pushObject(parent);

        ImplicitModel model = makeImplicitModel("foo", "bar");
        handler.handle(mic, model);

        // after handling, the basic property should be set
        assertEquals("bar", parent.getFoo());
        assertFalse("handler should not be in error state", handler.inError);
        // basic property does not create a nested object, so postHandle does nothing
        handler.postHandle(mic, model);
        // ensure the object stack still contains the parent bean
        assertSame(parent, mic.peekObject());
    }

    @Test
    public void testHandle_basicPropertyCollection_addsValueToList() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        CollectionBean parent = new CollectionBean();
        mic.pushObject(parent);

        ImplicitModel model = makeImplicitModel("foo", "elem1");
        handler.handle(mic, model);
        handler.handle(mic, makeImplicitModel("foo", "elem2")); // second occurrence

        List<String> values = parent.getFoo();
        assertEquals(2, values.size());
        assertTrue(values.contains("elem1"));
        assertTrue(values.contains("elem2"));
    }

    @Test
    public void testHandle_complexProperty_createsAndAttachesComponent() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // parent bean that can receive a complex child
        ParentComplexBean parent = new ParentComplexBean();
        mic.pushObject(parent);

        // set up import so that Loader.loadClass can find the class
        String simpleName = "Child";
        mic.addImport(simpleName, ChildComponent.class.getName());

        // ComponentModel describing the nested component
        ComponentModel componentModel = makeComponentModel("child", simpleName);
        // The ImplicitModel wraps the component model – we reuse the same instance
        ImplicitModel implicitModel = (ImplicitModel) componentModel; // ComponentModel extends Model, but we need an ImplicitModel
        // Unfortunately ComponentModel is not a subclass of ImplicitModel, so we create a real ImplicitModel
        // and copy the needed fields.
        implicitModel = makeImplicitModel("child", null);
        implicitModel.setClassName(simpleName); // class name used for loading
        // now handle the model (which will create the child component)
        handler.handle(mic, implicitModel);

        // after handle, the child component should be on top of the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof ChildComponent);
        ChildComponent child = (ChildComponent) top;
        assertFalse("child should not be started yet (started in postHandle)", child.isStarted());

        // invoke postHandle which should pop the child and attach it to the parent
        handler.postHandle(mic, implicitModel);

        // after postHandle, the child must be popped
        assertSame(parent, mic.peekObject());

        // verify that the child was attached via the setter
        assertSame(child, parent.getChild());

        // verify that the child was started (NoAutoStartUtil.shouldBeStarted returns true for a plain component)
        assertTrue("child component should have been started", child.isStarted());
    }

    @Test
    public void testDoBasicProperty_directInvocation() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        // a bean with a basic property to be set via the action data
        BasicBean bean = new BasicBean();

        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setContext(ctx);
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(setter, AggregationType.AS_BASIC_PROPERTY, "foo");

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        ImplicitModel dummyModel = makeImplicitModel("foo", "directValue");

        // invoke the private helper via reflection (the method is package‑private, so we can call it directly)
        handler.doBasicProperty(new ModelInterpretationContext(ctx), dummyModel, actionData);

        assertEquals("directValue", bean.getFoo());
    }

    @Test
    public void testDoComplex_directInvocation_successful() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParentComplexBean parent = new ParentComplexBean();

        PropertySetter setter = new PropertySetter(cache, parent);
        setter.setContext(ctx);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(setter, AggregationType.AS_COMPLEX_PROPERTY, "child");

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        // prepare a component model that points to ChildComponent via import
        ComponentModel componentModel = makeComponentModel("child", "Child");
        mic.addImport("Child", ChildComponent.class.getName());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.doComplex(mic, componentModel, actionData);

        // after doComplex the new child should be on the stack
        Object top = mic.peekObject();
        assertTrue(top instanceof ChildComponent);
        ChildComponent child = (ChildComponent) top;

        // now call postHandle to attach and start it
        handler.postHandle(mic, componentModel);
        assertSame(parent, mic.peekObject()); // parent is back on top
        assertSame(child, parent.getChild());
        assertTrue(child.isStarted());
    }

    @Test
    public void testPostHandleDoesNothingWhenInErrorOrNoActionData() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(new Object());

        // simulate an error condition
        handler.inError = true;
        handler.postHandle(mic, makeImplicitModel("any", null)); // should return immediately

        // reset and test with no action data
        handler.inError = false;
        handler.implicitModelData = null;
        handler.postHandle(mic, makeImplicitModel("any", null)); // also returns immediately
        // no exception means success
    }
}
