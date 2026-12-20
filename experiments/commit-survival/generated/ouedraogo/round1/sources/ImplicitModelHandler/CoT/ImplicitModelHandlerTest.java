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
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ImplicitModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /* Helper / Stub implementations                                          */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required by the
     *  tests are actually implemented. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** A very small {@link ModelInterpretationContext} that lets us control the
     *  object‑stack and substitution behaviour. */
    static class TestMic extends ModelInterpretationContext {
        private final Deque<Object> objectStack = new ArrayDeque<>();
        private final Map<String, String> imports = new HashMap<>();
        private final SimpleContext context;

        TestMic(SimpleContext ctx) {
            super(ctx);
            this.context = ctx;
        }

        @Override public boolean isObjectStackEmpty() { return objectStack.isEmpty(); }
        @Override public Object peekObject() { return objectStack.peek(); }
        @Override public void pushObject(Object o) { objectStack.push(o); }
        @Override public Object popObject() { return objectStack.pop(); }
        @Override public String getImport(String stem) { return imports.get(stem); }
        @Override public void addImport(String stem, String fqcn) { imports.put(stem, fqcn); }
        @Override public String subst(String ref) { return ref; }   // no variable substitution needed for tests
    }

    /** Simple bean used as a parent for basic‑property tests. */
    public static class SimpleBean {
        private String foo;
        private final List<String> fooList = new ArrayList<>();

        public void setFoo(String v) { this.foo = v; }
        public String getFoo() { return foo; }

        public void addFoo(String v) { this.fooList.add(v); }
        public List<String> getFooList() { return fooList; }
    }

    /** Parent bean that can receive a complex property. */
    public static class ComplexParentBean {
        private DummyComponent dummyComponent;

        public void setDummyComponent(DummyComponent c) { this.dummyComponent = c; }
        public DummyComponent getDummyComponent() { return dummyComponent; }
    }

    /** Dummy component used for complex‑property handling. */
    public static class DummyComponent implements ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Minimal {@link ComponentModel} that allows us to set a class name. */
    static class TestComponentModel extends ComponentModel {
        private String className;
        private final String tag;

        TestComponentModel(String tag, String className) {
            this.tag = tag;
            this.className = className;
        }

        @Override public String getTag() { return tag; }
        @Override public String getClassName() { return className; }
        @Override public void setClassName(String className) { this.className = className; }
        @Override public String getBodyText() { return ""; }
    }

    /** Minimal {@link ImplicitModel} used for handle‑method tests. */
    static class TestImplicitModel extends ImplicitModel {
        private final String tag;
        private String body = "";

        TestImplicitModel(String tag) { this.tag = tag; }

        @Override public String getTag() { return tag; }
        @Override public String getBodyText() { return body; }
        public void setBody(String body) { this.body = body; }
    }

    private SimpleContext context;
    private BeanDescriptionCache beanCache;
    private ImplicitModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        beanCache = new BeanDescriptionCache(context);
        handler = new ImplicitModelHandler(context, beanCache);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public API extraction (documented in comments)                     */
    /* --------------------------------------------------------------------- */

    // Public methods of ImplicitModelHandler (including signatures):
    // 1) ImplicitModelHandler(Context context, BeanDescriptionCache beanDescriptionCache)
    // 2) static ImplicitModelHandler makeInstance(Context context, ModelInterpretationContext mic)
    // 3) void handle(ModelInterpretationContext mic, Model model)
    // 4) void doComplex(ModelInterpretationContext interpretationContext,
    //                  ComponentModel componentModel,
    //                  ImplicitModelDataForComplexProperty actionData)
    // 5) void postHandle(ModelInterpretationContext intercon, Model model)

    /* --------------------------------------------------------------------- */
    /* 2. Basic test cases                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceCreatesHandler() {
        TestMic mic = new TestMic(context);
        ImplicitModelHandler created = ImplicitModelHandler.makeInstance(context, mic);
        assertNotNull(created);
        assertTrue(created instanceof ImplicitModelHandler);
    }

    @Test
    public void testHandleWithEmptyObjectStackSetsInError() throws Exception {
        TestMic mic = new TestMic(context);
        // object stack is deliberately left empty
        TestImplicitModel model = new TestImplicitModel("anyTag");

        handler.handle(mic, model);

        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertTrue("inError should be true when object stack is empty", inError);
    }

    @Test
    public void testDoBasicPropertySetsSimpleProperty() throws Exception {
        // Prepare parent bean and its PropertySetter
        SimpleBean bean = new SimpleBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, bean);
        parentSetter.setContext(context);

        // Build action data for a basic property
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentSetter,
                        AggregationType.AS_BASIC_PROPERTY,
                        "foo");

        // Model with body text "testValue"
        TestImplicitModel model = new TestImplicitModel("foo");
        model.setBody("testValue");

        // Use a mic that performs no substitution
        TestMic mic = new TestMic(context);
        mic.pushObject(bean); // push parent onto the stack (not used inside doBasicProperty)

        // invoke the method under test
        handler.doBasicProperty(mic, model, actionData);

        assertEquals("testValue", bean.getFoo());
    }

    @Test
    public void testDoBasicPropertyCollectionAddsToList() throws Exception {
        SimpleBean bean = new SimpleBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, bean);
        parentSetter.setContext(context);

        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(parentSetter,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "foo");

        TestImplicitModel model = new TestImplicitModel("foo");
        model.setBody("item1");

        TestMic mic = new TestMic(context);
        mic.pushObject(bean);

        handler.doBasicProperty(mic, model, actionData);

        assertTrue(bean.getFooList().contains("item1"));
    }

    @Test
    public void testDoComplexCreatesAndPushesComponent() throws Exception {
        // Parent bean that will receive the complex property
        ComplexParentBean parentBean = new ComplexParentBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, parentBean);
        parentSetter.setContext(context);

        // Action data signalling a complex property
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "dummyComponent");

        // ComponentModel that refers to DummyComponent via import
        TestComponentModel compModel = new TestComponentModel("dummy", "DummyComponent");

        // Mic with import mapping and the parent on the stack
        TestMic mic = new TestMic(context);
        mic.addImport("DummyComponent", DummyComponent.class.getName());
        mic.pushObject(parentBean);

        // Execute the method
        handler.doComplex(mic, compModel, actionData);

        // Verify that the component was pushed onto the stack
        Object top = mic.peekObject();
        assertTrue("Top of stack should be DummyComponent instance", top instanceof DummyComponent);
        DummyComponent pushed = (DummyComponent) top;
        assertEquals("Component should have received the context", context, pushed.getContext());

        // Verify that actionData now holds the created instance
        assertSame(pushed, actionData.getNestedComplexProperty());
    }

    @Test
    public void testDoComplexHandlesClassNotFound() throws Exception {
        ComplexParentBean parentBean = new ComplexParentBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, parentBean);
        parentSetter.setContext(context);

        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "nonExisting");

        TestComponentModel compModel = new TestComponentModel("nonExisting", "NonExistingClass");

        TestMic mic = new TestMic(context);
        // No import for NonExistingClass – loader will fail
        mic.pushObject(parentBean);

        handler.doComplex(mic, compModel, actionData);

        // The action data should be marked as error
        assertTrue("actionData.inError must be true when class cannot be loaded", actionData.inError);
    }

    @Test
    public void testPostHandleComplexAttachesComponentToParent() throws Exception {
        // Prepare parent bean with a setter for DummyComponent
        ComplexParentBean parentBean = new ComplexParentBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, parentBean);
        parentSetter.setContext(context);

        // Create action data and manually set the nested component (as if doComplex succeeded)
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "dummyComponent");

        DummyComponent dummy = new DummyComponent();
        actionData.setNestedComplexProperty(dummy);

        // Push dummy onto the mic stack (simulating the state after doComplex)
        TestMic mic = new TestMic(context);
        mic.pushObject(parentBean); // parent at bottom
        mic.pushObject(dummy);      // dummy on top

        // Force the handler to use this action data
        Field imdField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        imdField.setAccessible(true);
        imdField.set(handler, actionData);

        // Create a dummy model whose tag matches the property name
        TestImplicitModel model = new TestImplicitModel("dummyComponent");

        // Call postHandle – it should invoke postHandleComplex internally
        handler.postHandle(mic, model);

        // After postHandle, the dummy component should have been attached to the parent
        assertSame("Parent should now hold reference to dummy component", dummy, parentBean.getDummyComponent());

        // The dummy component should have been removed from the stack
        assertEquals("Stack size should be 1 after pop", 1, mic.getObjectStack().size());
        assertSame("Remaining object on stack should be the parent", parentBean, mic.peekObject());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case & exception handling tests                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPostHandleDoesNothingWhenInError() throws Exception {
        // Set the private inError flag to true
        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.set(handler, true);

        TestMic mic = new TestMic(context);
        TestImplicitModel model = new TestImplicitModel("anyTag");

        // No exception should be thrown and nothing should happen
        handler.postHandle(mic, model);
        // (nothing to assert – the test passes if no exception is thrown)
    }

    @Test
    public void testPostHandleSkipsWhenImplicitModelDataIsNull() throws Exception {
        // Ensure implicitModelData is null
        Field imdField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        imdField.setAccessible(true);
        imdField.set(handler, null);

        TestMic mic = new TestMic(context);
        TestImplicitModel model = new TestImplicitModel("anyTag");

        handler.postHandle(mic, model);
        // No exception – successful pass
    }

    @Test
    public void testPostHandleSkipsWhenImplicitModelDataInError() throws Exception {
        // Create a dummy action data and mark it as error
        SimpleBean bean = new SimpleBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, bean);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "foo");
        actionData.inError = true;

        // Inject into handler
        Field imdField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        imdField.setAccessible(true);
        imdField.set(handler, actionData);

        TestMic mic = new TestMic(context);
        TestImplicitModel model = new TestImplicitModel("foo");

        handler.postHandle(mic, model);
        // No exception – successful pass
    }

    @Test
    public void testDoComplexHandlesExceptionDuringInstantiation() throws Exception {
        // Use a class that throws from its default constructor
        class BadComponent implements ContextAware, LifeCycle {
            BadComponent() { throw new RuntimeException("boom"); }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        }

        ComplexParentBean parentBean = new ComplexParentBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, parentBean);

        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "bad");

        TestComponentModel compModel = new TestComponentModel("bad", "BadComponent");
        TestMic mic = new TestMic(context);
        mic.addImport("BadComponent", BadComponent.class.getName());
        mic.pushObject(parentBean);

        handler.doComplex(mic, compModel, actionData);

        assertTrue("actionData.inError must be true when constructor throws", actionData.inError);
    }
}
