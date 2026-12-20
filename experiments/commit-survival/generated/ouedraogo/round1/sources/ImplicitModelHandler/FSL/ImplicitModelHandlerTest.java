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
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link ImplicitModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>handle() when the object stack is empty</li>
 *   <li>handle() when the property is not found (NOT_FOUND)</li>
 *   <li>doBasicProperty() for simple and collection basic properties</li>
 *   <li>doComplex() success path (class found via import)</li>
 *   <li>doComplex() error path (class cannot be loaded)</li>
 *   <li>postHandle() for complex properties (including LifeCycle start)</li>
 * </ul>
 *
 * No external mocking frameworks are used; all collaborators are real
 * concrete instances created from the public APIs supplied in the prompt.
 */
public class ImplicitModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation needed for the tests.
     *  --------------------------------------------------------------------
     */
    private static class SimpleContext implements Context {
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
        @Override public Object getConfigurationLock() { return new Object(); }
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

    /** --------------------------------------------------------------------
     *  Simple bean used by {@link PropertySetter}.  The bean contains
     *  fields and Java‑bean setters that allow {@link PropertySetter}
     *  to recognise the four aggregation types required by the tests.
     *  --------------------------------------------------------------------
     */
    public static class TestBean implements LifeCycle {
        private String basicProp;
        private final List<String> basicPropColl = new ArrayList<>();
        private SimpleComponent complexProp;
        private final List<SimpleComponent> complexPropColl = new ArrayList<>();
        private boolean started = false;

        // basic property
        public void setBasicProp(String v) { this.basicProp = v; }
        public String getBasicProp() { return basicProp; }

        // basic collection – convention is an "add" method
        public void addBasicProp(String v) { this.basicPropColl.add(v); }
        public List<String> getBasicPropColl() { return basicPropColl; }

        // complex property
        public void setComplexProp(SimpleComponent c) { this.complexProp = c; }
        public SimpleComponent getComplexProp() { return complexProp; }

        // complex collection – convention is an "add" method
        public void addComplexProp(SimpleComponent c) { this.complexPropColl.add(c); }
        public List<SimpleComponent> getComplexPropColl() { return complexPropColl; }

        // LifeCycle implementation
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** --------------------------------------------------------------------
     *  Simple component class used as the target of a complex property.
     *  --------------------------------------------------------------------
     */
    public static class SimpleComponent implements ContextAware {
        private Context context;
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

    /** --------------------------------------------------------------------
     *  Helper that creates a fresh {@link ModelInterpretationContext}
     *  with a populated object stack (required by {@link ImplicitModelHandler#handle}).
     *  --------------------------------------------------------------------
     */
    private ModelInterpretationContext newMicWithRoot(Object root) {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(root);
        return mic;
    }

    /** --------------------------------------------------------------------
     *  Test that {@code handle} detects an empty object stack and sets the
     *  internal error flag.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandleEmptyObjectStackSetsError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // deliberately leave the object stack empty
        ImplicitModel model = new ImplicitModel();
        model.setTag("anyTag");

        handler.handle(mic, model);

        // Use reflection to read the private 'inError' flag
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        boolean inError = (boolean) f.get(handler);
        assertTrue("inError should be true when object stack is empty", inError);
    }

    /** --------------------------------------------------------------------
     *  Test that when the property name cannot be resolved
     *  (AggregationType.NOT_FOUND) the model is marked as skipped,
     *  a warning is logged and the handler records an error.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandlePropertyNotFound() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        // root bean does NOT have a property named "unknown"
        TestBean root = new TestBean();

        ModelInterpretationContext mic = newMicWithRoot(root);
        ImplicitModel model = new ImplicitModel();
        model.setTag("unknown");   // property name that does not exist

        handler.handle(mic, model);

        // Verify that the model was marked as skipped
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // Verify internal error flag
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((boolean) f.get(handler));
    }

    /** --------------------------------------------------------------------
     *  Directly test {@code doBasicProperty} for a simple basic property.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testDoBasicPropertySimple() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        // Use a real PropertySetter (it will work with TestBean)
        PropertySetter setter = new PropertySetter(cache, new TestBean());

        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(setter,
                        AggregationType.AS_BASIC_PROPERTY,
                        "basicProp");

        // Build a minimal model with body text
        ImplicitModel model = new ImplicitModel();
        model.addText("hello");

        ModelInterpretationContext mic = newMicWithRoot(new Object()); // root not used here
        // Substitute variables – none in this test
        mic.addSubstitutionProperty("unused", "value");

        // Invoke the method under test
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.doBasicProperty(mic, model, actionData);

        // Verify that the property was set on the bean
        TestBean bean = (TestBean) setter.getObj();
        assertEquals("hello", bean.getBasicProp());
    }

    /** --------------------------------------------------------------------
     *  Directly test {@code doBasicProperty} for a collection basic property.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testDoBasicPropertyCollection() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        PropertySetter setter = new PropertySetter(cache, new TestBean());

        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(setter,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "basicProp");

        ImplicitModel model = new ImplicitModel();
        model.addText("item1");

        ModelInterpretationContext mic = newMicWithRoot(new Object());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.doBasicProperty(mic, model, actionData);

        TestBean bean = (TestBean) setter.getObj();
        assertThat(bean.getBasicPropColl(), contains("item1"));
    }

    /** --------------------------------------------------------------------
     *  Test {@code doComplex} when the class name is supplied via an import.
     *  The method should instantiate the class, push it onto the MIC stack,
     *  and set the context if the instance implements {@link ContextAware}.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testDoComplexWithImport() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        PropertySetter parentSetter = new PropertySetter(cache, new TestBean());

        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "complexProp");

        // ComponentModel that refers to SimpleComponent via import
        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("SimpleComponent"); // short name, resolved by import

        ModelInterpretationContext mic = newMicWithRoot(new TestBean());
        // register import: short name -> fully qualified name
        mic.addImport("SimpleComponent", SimpleComponent.class.getName());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.doComplex(mic, compModel, actionData);

        // After successful execution, the nested component should be on top of the stack
        Object top = mic.peekObject();
        assertTrue("Top of stack must be SimpleComponent", top instanceof SimpleComponent);
        assertSame("Context must have been set on nested component",
                ctx, ((SimpleComponent) top).getContext());

        // Verify that the nested component was stored inside the action data
        assertSame(top, actionData.getNestedComplexProperty());
    }

    /** --------------------------------------------------------------------
     *  Test {@code doComplex} error handling when the class cannot be loaded.
     *  The action data should be marked as inError and no object should be pushed.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testDoComplexClassNotFound() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        PropertySetter parentSetter = new PropertySetter(cache, new TestBean());

        ImplicitModelDataForComplexProperty actionData =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "complexProp");

        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("non.existent.ClassName"); // will not be found

        ModelInterpretationContext mic = newMicWithRoot(new TestBean());

        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.doComplex(mic, compModel, actionData);

        // Action data must be flagged as error
        assertTrue("Action data should be marked as inError", actionData.inError);

        // No object should have been pushed onto the stack (stack still contains only root)
        assertEquals("Object stack size should remain 1", 1, mic.getObjectStack().size());
    }

    /** --------------------------------------------------------------------
     *  Test the full life‑cycle of a complex property:
     *    1. handle() creates the action data and pushes the component,
     *    2. postHandle() attaches the component to the parent bean,
     *    3. if the component implements {@link LifeCycle} and is not marked
     *       with @NoAutoStart, its start() method is invoked.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testPostHandleComplexPropertyStartsLifeCycle() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        TestBean rootBean = new TestBean();

        // 1) Prepare MIC with root bean on stack
        ModelInterpretationContext mic = newMicWithRoot(rootBean);
        // Register import for SimpleComponent (used by the component model)
        mic.addImport("SimpleComponent", SimpleComponent.class.getName());

        // 2) Build a ComponentModel that will be treated as a complex property
        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("SimpleComponent"); // resolved via import

        // 3) Build the ImplicitModel that wraps the component model
        ImplicitModel implicitModel = new ImplicitModel();
        implicitModel.setTag("complexProp");
        // The body is irrelevant for complex properties
        implicitModel.addText("");

        // 4) Create the handler and invoke handle()
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.handle(mic, implicitModel);
        // At this point the component should be on top of the stack
        Object nested = mic.peekObject();
        assertTrue(nested instanceof SimpleComponent);

        // 5) Invoke postHandle() – this should pop the component and attach it
        handler.postHandle(mic, implicitModel);

        // Verify that the component was removed from the stack
        assertEquals("Object stack should be back to size 1 after postHandle",
                1, mic.getObjectStack().size());

        // Verify that the parent bean now holds the complex property
        assertNotNull("Parent bean must have the complex property set",
                rootBean.getComplexProp());

        // SimpleComponent does NOT implement LifeCycle, so we cannot test start().
        // To test start(), we use a different component that implements LifeCycle.
        // --------------------------------------------------------------------
        // Re‑run the scenario with a LifeCycle‑aware component.
        // --------------------------------------------------------------------
        class LifecycleComponent extends SimpleComponent implements LifeCycle {
            private boolean started = false;
            @Override public void start() { started = true; }
            @Override public void stop() {}
            @Override public boolean isStarted() { return started; }
        }

        // Register the new class
        mic.addImport("LifecycleComponent", LifecycleComponent.class.getName());

        // New component model
        ComponentModel lcCompModel = new ComponentModel();
        lcCompModel.setTag("complexPropColl"); // use collection aggregation
        lcCompModel.setClassName("LifecycleComponent");

        // New implicit model
        ImplicitModel lcImplicit = new ImplicitModel();
        lcImplicit.setTag("complexPropColl");
        lcImplicit.addText("");

        // Reset MIC stack (keep same root bean)
        mic.getObjectStack().clear();
        mic.pushObject(rootBean);

        // Fresh handler
        ImplicitModelHandler lcHandler = new ImplicitModelHandler(ctx, cache);
        lcHandler.handle(mic, lcImplicit);

        // Ensure the component was pushed
        Object lcNested = mic.peekObject();
        assertTrue(lcNested instanceof LifecycleComponent);

        // Post‑handle
        lcHandler.postHandle(mic, lcImplicit);

        // Verify that start() was called
        LifecycleComponent lcComp = (LifecycleComponent) lcNested;
        assertTrue("LifeCycle component should have been started", lcComp.isStarted());

        // Verify collection attachment
        assertThat(rootBean.getComplexPropColl(),
                hasItem(lcComp));
    }

    /** --------------------------------------------------------------------
     *  Test that postHandle() does nothing when the handler is already in error
     *  or when no implicit data was created.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testPostHandleNoOpWhenInErrorOrNoData() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        // Force internal error flag via reflection
        java.lang.reflect.Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.set(handler, true);

        ModelInterpretationContext mic = newMicWithRoot(new Object());
        ImplicitModel model = new ImplicitModel();
        model.setTag("any");

        // Should return without exception and without changing the stack
        handler.postHandle(mic, model);
        assertEquals("Object stack size must stay unchanged", 1, mic.getObjectStack().size());

        // Reset error flag and ensure no implicitModelData was set
        f.set(handler, false);
        java.lang.reflect.Field dataField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        dataField.setAccessible(true);
        dataField.set(handler, null);

        // Again, postHandle should be a no‑op
        handler.postHandle(mic, model);
        assertEquals("Object stack size must stay unchanged after second call", 1, mic.getObjectStack().size());
    }
}
