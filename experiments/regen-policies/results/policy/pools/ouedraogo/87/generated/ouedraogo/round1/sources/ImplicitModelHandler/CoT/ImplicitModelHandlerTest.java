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
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImplicitModelHandler}.
 *
 * The tests build *real* objects (no Mockito or other mocking frameworks) and
 * verify the different execution paths inside the handler:
 *
 * <ul>
 *   <li>Factory method {@code makeInstance}</li>
 *   <li>Handling when the object stack is empty</li>
 *   <li>Basic‑property handling (both single and collection)</li>
 *   <li>Complex‑property handling – successful creation, class‑not‑found and
 *       post‑handle attachment</li>
 *   <li>Behaviour of {@code postHandle} when the handler is already in error</li>
 * </ul>
 *
 * Helper classes that act as minimal {@link Context}, {@link LifeCycle} and
 * beans are defined at the bottom of the file.
 */
public class ImplicitModelHandlerTest {

    private SimpleContext context;
    private BeanDescriptionCache beanCache;
    private ImplicitModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        beanCache = new BeanDescriptionCache(context);
        handler = new ImplicitModelHandler(context, beanCache);
    }

    // -----------------------------------------------------------------------
    // 1.  Public API extraction (for documentation purposes)
    // -----------------------------------------------------------------------
    /**
     * Public methods of {@link ImplicitModelHandler} (including signatures):
     *
     * <pre>
     * public ImplicitModelHandler(Context context, BeanDescriptionCache beanDescriptionCache)
     * public static ImplicitModelHandler makeInstance(Context context, ModelInterpretationContext mic)
     * public void handle(ModelInterpretationContext mic, Model model)
     * public void doComplex(ModelInterpretationContext interpretationContext,
     *                       ComponentModel componentModel,
     *                       ImplicitModelDataForComplexProperty actionData)
     * public void postHandle(ModelInterpretationContext intercon, Model model)
     * </pre>
     *
     * (Package‑private helper {@code doBasicProperty(...)} is also exercised
     * indirectly via {@code handle}.)
     */

    // -----------------------------------------------------------------------
    // 2.  Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void testMakeInstanceCreatesHandler() {
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ImplicitModelHandler h = ImplicitModelHandler.makeInstance(context, mic);
        assertNotNull(h);
        // the handler must have received the same BeanDescriptionCache that the MIC holds
        assertSame(mic.getBeanDescriptionCache(), getPrivateField(h, "beanDescriptionCache"));
    }

    @Test
    public void testHandleWithEmptyObjectStackSetsErrorFlag() {
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // ensure the object stack is empty
        assertTrue(mic.isObjectStackEmpty());

        ImplicitModel model = new ImplicitModel();
        model.setTag("anyTag");

        handler.handle(mic, model);
        assertTrue(getPrivateField(handler, "inError"));
    }

    @Test
    public void testHandleBasicPropertySetsValue() throws Exception {
        // ---- Arrange -------------------------------------------------------
        SimpleBean parent = new SimpleBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(parent); // parent bean on the object stack

        ImplicitModel model = new ImplicitModel();
        model.setTag("myProp");               // property name that matches setMyProp()
        model.addText("helloWorld");          // body text

        // ---- Act -----------------------------------------------------------
        handler.handle(mic, model);

        // ---- Assert --------------------------------------------------------
        assertEquals("helloWorld", parent.getMyProp());

        // the handler must have stored the action data (basic‑property)
        Object actionData = getPrivateField(handler, "implicitModelData");
        assertTrue(actionData instanceof ImcplicitActionDataForBasicProperty);
        assertFalse(((ImcplicitActionDataForBasicProperty) actionData).inError);
    }

    @Test
    public void testHandleBasicPropertyCollectionAddsValue() throws Exception {
        // ---- Arrange -------------------------------------------------------
        CollectionBean parent = new CollectionBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(parent);

        ImplicitModel model = new ImplicitModel();
        model.setTag("items");          // name of a List‑type property with a setter
        model.addText("item1");

        // Force the aggregation type to COLLECTION by naming the property
        // that has a setter accepting List<String>.
        // The PropertySetter logic will recognise it as a collection.
        handler.handle(mic, model);

        // ---- Assert --------------------------------------------------------
        assertEquals(1, parent.getItems().size());
        assertEquals("item1", parent.getItems().get(0));
    }

    @Test
    public void testHandleUnknownPropertyMarksModelSkipped() throws Exception {
        // ---- Arrange -------------------------------------------------------
        SimpleBean parent = new SimpleBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(parent);

        ImplicitModel model = new ImplicitModel();
        model.setTag("nonExistingProperty"); // not present on SimpleBean

        // ---- Act -----------------------------------------------------------
        handler.handle(mic, model);

        // ---- Assert --------------------------------------------------------
        assertTrue(model.isSkipped());
        assertTrue(getPrivateField(handler, "inError"));
    }

    // -----------------------------------------------------------------------
    // 3.  Complex‑property handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testDoComplexCreatesComponentAndPushesIt() throws Exception {
        // ---- Arrange -------------------------------------------------------
        ParentComplexBean parent = new ParentComplexBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(parent);

        ComponentModel componentModel = new ComponentModel();
        componentModel.setTag("child");          // tag = property name on parent
        componentModel.setClassName(TestComponent.class.getName());

        // we need the action data that the handler would have created
        PropertySetter parentSetter = new PropertySetter(beanCache, parent);
        parentSetter.setContext(context);
        AggregationType agg = parentSetter.computeAggregationType("child");
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter, agg, "child");

        // ---- Act -----------------------------------------------------------
        handler.doComplex(mic, componentModel, actionData);

        // ---- Assert --------------------------------------------------------
        assertFalse(actionData.inError);
        Object nested = actionData.getNestedComplexProperty();
        assertNotNull(nested);
        assertTrue(nested instanceof TestComponent);
        // the component must now be on top of the MIC object stack
        assertSame(nested, mic.peekObject());
    }

    @Test
    public void testDoComplexClassNotFoundSetsErrorFlag() throws Exception {
        // ---- Arrange -------------------------------------------------------
        SimpleBean parent = new SimpleBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(parent);

        ComponentModel componentModel = new ComponentModel();
        componentModel.setTag("child");
        componentModel.setClassName("non.existent.FooBar");

        PropertySetter parentSetter = new PropertySetter(beanCache, parent);
        parentSetter.setContext(context);
        AggregationType agg = parentSetter.computeAggregationType("child");
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter, agg, "child");

        // ---- Act -----------------------------------------------------------
        handler.doComplex(mic, componentModel, actionData);

        // ---- Assert --------------------------------------------------------
        assertTrue(actionData.inError);
        assertNull(actionData.getNestedComplexProperty());
    }

    @Test
    public void testPostHandleComplexAttachesComponentAndStartsLifeCycle() throws Exception {
        // ---- Arrange -------------------------------------------------------
        ParentComplexBean parent = new ParentComplexBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.pushObject(parent);

        // Build component model that will be instantiated by doComplex()
        ComponentModel componentModel = new ComponentModel();
        componentModel.setTag("child");
        componentModel.setClassName(TestComponent.class.getName());

        // Simulate the handling phase (handle -> doComplex)
        handler.handle(mic, componentModel); // this will store implicitModelData

        // Verify that the complex property was created and pushed
        Object nested = mic.peekObject();
        assertTrue(nested instanceof TestComponent);
        TestComponent testComp = (TestComponent) nested;
        assertFalse(testComp.isStarted()); // not started yet

        // ---- Act -----------------------------------------------------------
        handler.postHandle(mic, componentModel);

        // ---- Assert --------------------------------------------------------
        // LifeCycle.start() should have been invoked
        assertTrue(testComp.isStarted());

        // The nested component must have been popped from the stack
        assertTrue(mic.isObjectStackEmpty());

        // Parent bean must now hold a reference to the child component
        assertSame(testComp, parent.getChild());
    }

    @Test
    public void testPostHandleWhenHandlerInErrorDoesNothing() throws Exception {
        // ---- Arrange -------------------------------------------------------
        // Force the handler into error state
        setPrivateField(handler, "inError", true);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ImplicitModel model = new ImplicitModel();

        // ---- Act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ---- Assert --------------------------------------------------------
        // No exception – simply returns; we verify that the object stack remained untouched
        assertTrue(mic.isObjectStackEmpty());
    }

    // -----------------------------------------------------------------------
    // 4.  Utility methods for reflection access
    // -----------------------------------------------------------------------

    private static Object getPrivateField(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setPrivateField(Object target, String name, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -----------------------------------------------------------------------
    // 5.  Stub implementations used by the tests
    // -----------------------------------------------------------------------

    /** Minimal {@link Context} implementation – only the methods that are
     *  exercised by the handler are given concrete behaviour. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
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
    }

    /** Simple bean with a basic String property. */
    public static class SimpleBean {
        private String myProp;

        public void setMyProp(String v) { this.myProp = v; }
        public String getMyProp() { return myProp; }
    }

    /** Bean exposing a List‑type property to test collection aggregation. */
    public static class CollectionBean {
        private List<String> items = new ArrayList<>();

        public void setItems(List<String> items) { this.items = items; }
        public List<String> getItems() { return items; }
        // The PropertySetter recognises the *add* method for collection aggregation.
        public void addItem(String item) { this.items.add(item); }
    }

    /** Component that implements {@link LifeCycle} and {@link ContextAware}. */
    public static class TestComponent implements LifeCycle, ContextAware {
        private boolean started = false;
        private Context context;

        @Override public void start() { this.started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Parent bean that holds a complex property named “child”. */
    public static class ParentComplexBean {
        private TestComponent child;

        public void setChild(TestComponent child) { this.child = child; }
        public TestComponent getChild() { return child; }
    }

    /** A bean that mimics a collection property using the “add” naming convention
     *  (used by {@link PropertySetter} for {@code AS_BASIC_PROPERTY_COLLECTION}). */
    public static class CollectionPropertyBean {
        private List<String> items = new ArrayList<>();

        public void addItems(String item) { items.add(item); }
        public List<String> getItems() { return items; }
    }
}
