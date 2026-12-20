package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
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

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModelHandler}.
 *
 * <p>The test deliberately creates real objects (no Mockito) and supplies
 * minimal stub implementations for the Logback interfaces that are required
 * by the class under test.</p>
 */
public class ImplicitModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  Simple stub implementations required for the tests                  *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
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
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link StatusManager} – records messages for possible future checks. */
    static class SimpleStatusManager implements ch.qos.logback.core.status.StatusManager {
        private final List<String> msgs = new ArrayList<>();

        @Override public void add(ch.qos.logback.core.status.Status status) {
            msgs.add(status.getMessage());
        }
        // The remaining methods are not needed for the current tests.
        @Override public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { msgs.add("[INFO] " + msg); }
        @Override public void addInfo(String msg, Throwable ex) { msgs.add("[INFO] " + msg); }
        @Override public void addWarn(String msg) { msgs.add("[WARN] " + msg); }
        @Override public void addWarn(String msg, Throwable ex) { msgs.add("[WARN] " + msg); }
        @Override public void addError(String msg) { msgs.add("[ERROR] " + msg); }
        @Override public void addError(String msg, Throwable ex) { msgs.add("[ERROR] " + msg); }
    }

    /** Simple bean with a basic property {@code foo} (setter/getter). */
    public static class BasicBean {
        private String foo;

        public void setFoo(String foo) { this.foo = foo; }
        public String getFoo() { return foo; }
    }

    /** Simple bean that can receive a complex property named {@code comp}. */
    public static class ComplexHolderBean {
        private DummyComponent comp;

        public void setComp(DummyComponent comp) { this.comp = comp; }
        public DummyComponent getComp() { return comp; }
    }

    /** Dummy component used for the complex‑property tests. Implements {@link LifeCycle}. */
    public static class DummyComponent implements LifeCycle, ContextAware {
        private boolean started = false;
        private Context context;

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Minimal {@link BeanDescription} – not used by the tests directly. */
    static class SimpleBeanDescription extends BeanDescription {
        public SimpleBeanDescription(Class<?> clazz) { super(clazz); }
    }

    /** {@link BeanDescriptionCache} that always returns a {@link SimpleBeanDescription}. */
    static class SimpleBeanDescriptionCache extends BeanDescriptionCache {
        public SimpleBeanDescriptionCache(Context context) { super(context); }
        @Override public BeanDescription getBeanDescription(Class<?> clazz) {
            return new SimpleBeanDescription(clazz);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods                                                       *
     * --------------------------------------------------------------------- */

    /** Creates a fresh {@link ModelInterpretationContext} with the given object on its stack. */
    private ModelInterpretationContext micWithObject(Object o) {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(o);
        return mic;
    }

    /** Creates an {@link ImplicitModel} with the supplied tag and body text. */
    private ImplicitModel makeImplicitModel(String tag, String body) {
        ImplicitModel im = new ImplicitModel();
        im.setTag(tag);
        if (body != null) {
            im.addText(body);
        }
        return im;
    }

    /** Reflectively obtains the package‑private field {@code implicitModelData}. */
    private ImplicitModelData getImplicitModelData(ImplicitModelHandler handler) throws Exception {
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        f.setAccessible(true);
        return (ImplicitModelData) f.get(handler);
    }

    /** Reflectively obtains the package‑private field {@code inError}. */
    private boolean isInError(ImplicitModelHandler handler) throws Exception {
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /* --------------------------------------------------------------------- *
     *  Test cases                                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClass() {
        ImplicitModelHandler handler = new ImplicitModelHandler(new SimpleContext(),
                new SimpleBeanDescriptionCache(new SimpleContext()));
        assertEquals(ImplicitModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ImplicitModelHandler);
    }

    @Test
    public void testHandleWhenObjectStackEmpty_setsInError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));

        ImplicitModel model = makeImplicitModel("anyTag", "anyBody");
        handler.handle(mic, model);

        assertTrue(isInError(handler));
    }

    @Test
    public void testHandleWithUnknownProperty_marksModelSkipped() throws Exception {
        SimpleContext ctx = new SimpleContext();
        // Bean with no setters – aggregation type will be NOT_FOUND
        Object emptyBean = new Object();
        ModelInterpretationContext mic = micWithObject(emptyBean);

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));

        ImplicitModel model = makeImplicitModel("nonExistingProperty", "ignored");
        handler.handle(mic, model);

        // The handler should have flagged an error and marked the model as skipped
        assertTrue(isInError(handler));
        assertTrue(model.isSkipped());
    }

    @Test
    public void testHandleBasicProperty_setsPropertyOnParentBean() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BasicBean bean = new BasicBean();           // has setFoo(String)
        ModelInterpretationContext mic = micWithObject(bean);

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));

        // Tag "foo" matches the setter of BasicBean
        ImplicitModel model = makeImplicitModel("foo", "barValue");
        handler.handle(mic, model);

        // No error should be set
        assertFalse(isInError(handler));
        // The bean property must now contain the substituted body text
        assertEquals("barValue", bean.getFoo());

        // Verify that the handler stored the correct action data type
        ImplicitModelData data = getImplicitModelData(handler);
        assertTrue(data instanceof ImcplicitActionDataForBasicProperty);
    }

    @Test
    public void testDoComplexLoadsClassAndPushesInstance() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ComplexHolderBean parent = new ComplexHolderBean();   // has setComp(DummyComponent)
        ModelInterpretationContext mic = micWithObject(parent);

        // Prepare a ComponentModel that specifies java.lang.String (has a public no‑arg ctor)
        ComponentModel cm = new ComponentModel();
        cm.setTag("comp");                 // property name on the parent bean
        cm.setClassName("java.lang.String"); // fully qualified class name

        // Build the action data that the handler would normally create
        PropertySetter parentSetter = new PropertySetter(new SimpleBeanDescriptionCache(ctx), parent);
        parentSetter.setContext(ctx);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "comp");

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));

        // Invoke the package‑private method directly
        handler.doComplex(mic, cm, actionData);

        // The nested object should be a String instance and must be on the MIC stack
        Object nested = actionData.getNestedComplexProperty();
        assertNotNull(nested);
        assertTrue(nested instanceof String);
        assertEquals(nested, mic.peekObject());

        // No error flag must be false
        assertFalse(actionData.inError);
    }

    @Test
    public void testDoComplexWithUnloadableClassSetsErrorFlag() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ComplexHolderBean parent = new ComplexHolderBean();
        ModelInterpretationContext mic = micWithObject(parent);

        ComponentModel cm = new ComponentModel();
        cm.setTag("comp");
        cm.setClassName("non.existing.ClassName"); // bogus class name

        PropertySetter parentSetter = new PropertySetter(new SimpleBeanDescriptionCache(ctx), parent);
        parentSetter.setContext(ctx);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "comp");

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));

        handler.doComplex(mic, cm, actionData);

        // The action data must be flagged as error and no object should have been pushed
        assertTrue(actionData.inError);
        assertTrue(mic.getObjectStack().isEmpty());
    }

    @Test
    public void testPostHandleComplexLifecycleAndParentLinking() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ComplexHolderBean parent = new ComplexHolderBean();
        ModelInterpretationContext mic = micWithObject(parent);

        // Create a dummy component that implements LifeCycle (and is not @NoAutoStart)
        DummyComponent dummy = new DummyComponent();

        // Prepare the action data as if it had been created by doComplex()
        PropertySetter parentSetter = new PropertySetter(new SimpleBeanDescriptionCache(ctx), parent);
        parentSetter.setContext(ctx);
        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "comp");
        actionData.setNestedComplexProperty(dummy);

        // Push the nested component onto the MIC stack (what doComplex would have done)
        mic.pushObject(dummy);

        // Manually set the handler's internal state so that postHandle will delegate
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        f.setAccessible(true);
        f.set(handler, actionData);

        // Call postHandle – this should pop the component, start it and link it to the parent bean
        handler.postHandle(mic, new ImplicitModel());

        // The dummy component must have been started
        assertTrue(dummy.isStarted());

        // The parent bean must now hold the dummy component via its setter
        assertSame(dummy, parent.getComp());

        // The MIC stack must be back to containing only the original parent bean
        assertEquals(1, mic.getObjectStack().size());
        assertSame(parent, mic.peekObject());
    }

    @Test
    public void testPostHandleWhenInErrorOrNoActionDataDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = micWithObject(new Object());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx,
                new SimpleBeanDescriptionCache(ctx));

        // Scenario 1 – handler already in error
        java.lang.reflect.Field errFld = ImplicitModelHandler.class.getDeclaredField("inError");
        errFld.setAccessible(true);
        errFld.setBoolean(handler, true);
        handler.postHandle(mic, new ImplicitModel()); // should return immediately

        // Scenario 2 – no implicitModelData set
        errFld.setBoolean(handler, false);
        java.lang.reflect.Field dataFld = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        dataFld.setAccessible(true);
        dataFld.set(handler, null);
        handler.postHandle(mic, new ImplicitModel()); // also a no‑op
        // No exception means the test passes
    }
}
