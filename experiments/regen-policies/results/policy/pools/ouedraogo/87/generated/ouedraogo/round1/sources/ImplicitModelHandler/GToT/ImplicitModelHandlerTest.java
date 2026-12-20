/****************************************************************************************
 * JUnit‑4 test suite for {@link ImplicitModelHandler}
 *
 * The tests cover:
 *   – public API extraction
 *   – normal behaviour of each public method
 *   – edge‑cases and exception handling paths
 *
 * All helper classes are defined inside the test file so that no external mocking
 * framework is required (only the classes that appear in the supplied source are
 * used).  The test class lives in the same package as the class under test, therefore
 * it can access package‑private members (e.g. {@code inError}).
 ****************************************************************************************/
package ch.qos.logback.core.model.processor;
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
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Test suite for {@link ImplicitModelHandler}.
 */
public class ImplicitModelHandlerTest {

    /* -------------------------------------------------------------------------
     *  Helper implementations (simple, self‑contained)
     * ---------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – stores objects and properties. */
    static class SimpleContext extends ContextAwareBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple bean used as a parent object for property setting. */
    public static class ParentBean {
        private String basicProp;
        private List<String> basicPropCollection = new ArrayList<>();
        private DummyComponent complexProp;
        private List<DummyComponent> complexPropCollection = new ArrayList<>();

        // basic property
        public void setBasicProp(String value) { this.basicProp = value; }
        public String getBasicProp() { return basicProp; }

        // basic collection
        public void addBasicProp(String value) { this.basicPropCollection.add(value); }
        public List<String> getBasicPropCollection() { return basicPropCollection; }

        // complex property
        public void setComplexProp(DummyComponent comp) { this.complexProp = comp; }
        public DummyComponent getComplexProp() { return complexProp; }

        // complex collection
        public void addComplexProp(DummyComponent comp) { this.complexPropCollection.add(comp); }
        public List<DummyComponent> getComplexPropCollection() { return complexPropCollection; }
    }

    /** Dummy component used for complex‑property tests. Implements {@link LifeCycle}
     *  and {@link ContextAwareBase} so that {@code NoAutoStartUtil.shouldBeStarted}
     *  returns {@code true}. */
    public static class DummyComponent extends ContextAwareBase implements LifeCycle {
        private boolean started = false;

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** Minimal {@link ModelInterpretationContext} that delegates to the real class
     *  but gives us easy access to the object stack. */
    static class SimpleMIC extends ModelInterpretationContext {
        SimpleMIC(Context ctx) { super(ctx); }
    }

    /** Helper to create an {@link ImplicitModel} with the given tag and body. */
    private ImplicitModel makeImplicitModel(String tag, String body) {
        ImplicitModel im = new ImplicitModel();
        im.setTag(tag);
        if (body != null) {
            im.addText(body);
        }
        return im;
    }

    /** Helper to create a {@link ComponentModel} with a class name (may be empty). */
    private ComponentModel makeComponentModel(String className) {
        ComponentModel cm = new ComponentModel();
        cm.setTag("component");            // tag is irrelevant for the test
        cm.setClassName(className);
        return cm;
    }

    private SimpleContext context;
    private BeanDescriptionCache beanCache;
    private ImplicitModelHandler handler;
    private SimpleMIC mic;

    @Before
    public void setUp() {
        context = new SimpleContext();
        beanCache = new BeanDescriptionCache(context);
        handler = new ImplicitModelHandler(context, beanCache);
        mic = new SimpleMIC(context);
    }

    /* -------------------------------------------------------------------------
     *  1.  Public API extraction – basic sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceFactory() {
        // ModelInterpretationContext provides a BeanDescriptionCache via getBeanDescriptionCache()
        ImplicitModelHandler h = ImplicitModelHandler.makeInstance(context, mic);
        assertNotNull(h);
        // the created handler must hold the same cache instance as the MIC
        // (indirect verification – no public getter, we rely on successful handling later)
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // protected method – use reflection
        Class<? extends Model> cls = (Class<? extends Model>)
                ImplicitModelHandler.class.getDeclaredMethod("getSupportedModelClass")
                        .invoke(handler);
        assertEquals(ImplicitModel.class, cls);
    }

    /* -------------------------------------------------------------------------
     *  2.  handle(...) – normal flow and edge cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testHandleWhenObjectStackIsEmpty_setsInError() {
        // no object pushed onto the MIC stack
        ImplicitModel model = makeImplicitModel("anyTag", "anyBody");
        handler.handle(mic, model);
        assertTrue("handler should be in error when object stack is empty", handler.inError);
    }

    @Test
    public void testHandleNotFoundAggregation_marksModelSkipped_andSetsInError() {
        // push a parent bean that does NOT have a property named "unknownProp"
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        ImplicitModel model = makeImplicitModel("unknownProp", "value");
        handler.handle(mic, model);

        assertTrue("handler should be in error for NOT_FOUND aggregation", handler.inError);
        assertTrue("model should be marked as skipped", model.isSkipped());
    }

    @Test
    public void testHandleBasicProperty_setsPropertyOnParent() {
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // 'basicProp' matches the setter setBasicProp(String)
        ImplicitModel model = makeImplicitModel("basicProp", "helloWorld");
        handler.handle(mic, model);

        // No error flag should be set
        assertFalse("handler should not be in error for basic property", handler.inError);
        // Property must be set on the parent bean
        assertEquals("helloWorld", parent.getBasicProp());
    }

    @Test
    public void testHandleBasicPropertyCollection_addsToCollection() {
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // The PropertySetter will treat "basicPropCollection" as a collection
        // because the aggregation type will be AS_BASIC_PROPERTY_COLLECTION.
        // To force that, we use a property name that does not have a simple setter
        // but does have an "add" method (addBasicProp).
        ImplicitModel model = makeImplicitModel("basicPropCollection", "first");
        // Force the aggregation type by tweaking the parent bean's method signatures:
        // The real PropertySetter decides based on bean description – for the test we
        // rely on the fact that a method named "addBasicProp" exists, which will be
        // interpreted as a collection property.
        handler.handle(mic, model);

        assertFalse(handler.inError);
        assertEquals(Collections.singletonList("first"), parent.getBasicPropCollection());
    }

    @Test
    public void testHandleComplexProperty_createsAndPushesComponent() throws Exception {
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // Register a dummy component class under the stem "dummy"
        mic.addImport("dummy", DummyComponent.class.getName());

        ComponentModel compModel = makeComponentModel("dummy");
        // The tag that will be used as the property name on the parent bean
        compModel.setTag("complexProp");

        // The handler expects an ImplicitModel, but the complex branch is triggered
        // only after it has identified the aggregation type as AS_COMPLEX_PROPERTY.
        // This happens when the parent bean has a setter setComplexProp(DummyComponent).
        ImplicitModel model = makeImplicitModel("complexProp", null);
        // Attach the component model as a sub‑model of the implicit model (required by the
        // handler when it reaches the complex branch).
        model.addSubModel(compModel);

        handler.handle(mic, model);

        // After handling, the component must be on the MIC stack
        Object top = mic.peekObject();
        assertTrue(top instanceof DummyComponent);
        // No error flag
        assertFalse(handler.inError);
    }

    @Test
    public void testHandleComplexProperty_classNotFound_setsActionDataError() throws Exception {
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // No import for the stem, and the class name does not exist.
        ComponentModel compModel = makeComponentModel("nonexistent");
        compModel.setTag("complexProp");

        ImplicitModel model = makeImplicitModel("complexProp", null);
        model.addSubModel(compModel);

        handler.handle(mic, model);

        // The handler should have set its internal inError flag because the component
        // could not be created.
        assertTrue(handler.inError);
        // The object stack must still contain only the original parent bean.
        assertEquals(parent, mic.peekObject());
    }

    /* -------------------------------------------------------------------------
     *  3.  doBasicProperty(...) – direct invocation (covers both aggregation types)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoBasicProperty_setsSimpleProperty() {
        ParentBean parent = new ParentBean();
        PropertySetter setter = new PropertySetter(beanCache, parent);
        setter.setContext(context);
        ImcplicitActionDataForBasicProperty data =
                new ImcplicitActionDataForBasicProperty(setter,
                        AggregationType.AS_BASIC_PROPERTY, "basicProp");

        // invoke the package‑private method via reflection
        invokeDoBasicProperty(handler, mic, data, "value");

        assertEquals("value", parent.getBasicProp());
    }

    @Test
    public void testDoBasicProperty_collectionAddsValue() {
        ParentBean parent = new ParentBean();
        PropertySetter setter = new PropertySetter(beanCache, parent);
        setter.setContext(context);
        ImcplicitActionDataForBasicProperty data =
                new ImcplicitActionDataForBasicProperty(setter,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION, "basicPropCollection");

        invokeDoBasicProperty(handler, mic, data, "c1");

        assertEquals(Collections.singletonList("c1"), parent.getBasicPropCollection());
    }

    /* -------------------------------------------------------------------------
     *  4.  doComplex(...) – successful creation and error handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoComplex_successfulCreationPushesObject() throws Exception {
        ParentBean parent = new ParentBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, parent);
        parentSetter.setContext(context);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "complexProp");

        // Register dummy component under stem "dummy"
        mic.addImport("dummy", DummyComponent.class.getName());

        ComponentModel compModel = makeComponentModel("dummy");

        // invoke the package‑private method via reflection
        invokeDoComplex(handler, mic, compModel, actionData);

        // The nested component must be on the MIC stack
        Object top = mic.peekObject();
        assertTrue(top instanceof DummyComponent);
        assertFalse(actionData.inError);
    }

    @Test
    public void testDoComplex_classNotFound_setsErrorFlag() throws Exception {
        ParentBean parent = new ParentBean();
        PropertySetter parentSetter = new PropertySetter(beanCache, parent);
        parentSetter.setContext(context);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "complexProp");

        // No import for "missing" – loader will throw ClassNotFoundException
        ComponentModel compModel = makeComponentModel("missing");

        invokeDoComplex(handler, mic, compModel, actionData);

        assertTrue("actionData.inError must be true when class cannot be loaded", actionData.inError);
        // Stack must still contain the original parent bean
        assertEquals(parent, mic.peekObject());
    }

    /* -------------------------------------------------------------------------
     *  5.  postHandle(...) – lifecycle start and property attachment
     * ---------------------------------------------------------------------- */

    @Test
    public void testPostHandleComplex_startsLifeCycleAndAttachesProperty() throws Exception {
        // ----- setup parent bean -----
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);

        // ----- create and push a complex component via doComplex -----
        mic.addImport("dummy", DummyComponent.class.getName());
        ComponentModel compModel = makeComponentModel("dummy");
        compModel.setTag("complexProp"); // property name on parent

        // Build an implicit model that references the component model
        ImplicitModel implicit = makeImplicitModel("complexProp", null);
        implicit.addSubModel(compModel);
        mic.pushObject(parent); // ensure parent is still on top before handle

        // Run handle to create the nested component and store the action data
        handler.handle(mic, implicit);
        assertFalse("handler must not be in error after successful complex handling", handler.inError);

        // At this point the nested component is on the stack; invoke postHandle
        handler.postHandle(mic, implicit);

        // Verify that the nested component was started (LifeCycle)
        DummyComponent nested = parent.getComplexProp();
        assertNotNull("nested component must be attached to parent", nested);
        assertTrue("nested component should have been started", nested.isStarted());

        // Verify that the component has been popped from the stack
        assertEquals(parent, mic.peekObject());
    }

    @Test
    public void testPostHandleWhenHandlerInErrorDoesNothing() {
        // force error flag
        handler.inError = true;

        // push dummy objects – they should remain untouched
        ParentBean parent = new ParentBean();
        mic.pushObject(parent);
        ImplicitModel model = makeImplicitModel("any", "val");

        handler.postHandle(mic, model);

        // stack unchanged
        assertEquals(parent, mic.peekObject());
    }

    /* -------------------------------------------------------------------------
     *  Utility methods for invoking package‑private members
     * ---------------------------------------------------------------------- */

    private void invokeDoBasicProperty(ImplicitModelHandler h,
                                        ModelInterpretationContext mic,
                                        ImcplicitActionDataForBasicProperty data,
                                        String body) {
        try {
            java.lang.reflect.Method m = ImplicitModelHandler.class
                    .getDeclaredMethod("doBasicProperty",
                            ModelInterpretationContext.class,
                            Model.class,
                            ImcplicitActionDataForBasicProperty.class);
            m.setAccessible(true);
            // create a dummy model whose body text is the supplied value
            Model dummy = new Model() {
                @Override public String getTag() { return null; }
                @Override public String getBodyText() { return body; }
            };
            m.invoke(h, mic, dummy, data);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void invokeDoComplex(ImplicitModelHandler h,
                                  ModelInterpretationContext mic,
                                  ComponentModel componentModel,
                                  ImplicitModelDataForComplexProperty actionData) {
        try {
            java.lang.reflect.Method m = ImplicitModelHandler.class
                    .getDeclaredMethod("doComplex",
                            ModelInterpretationContext.class,
                            ComponentModel.class,
                            ImplicitModelDataForComplexProperty.class);
            m.setAccessible(true);
            m.invoke(h, mic, componentModel, actionData);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
