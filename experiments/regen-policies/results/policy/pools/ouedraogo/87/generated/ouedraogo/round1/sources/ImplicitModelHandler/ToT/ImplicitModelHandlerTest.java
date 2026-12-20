package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImcplicitActionDataForBasicProperty;
import ch.qos.logback.core.joran.action.ImplicitModelData;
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
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Factory methods and supported model class.</li>
 *   <li>All branches of {@code handle(...)} – empty stack, NOT_FOUND,
 *       basic property, complex property (success & failure).</li>
 *   <li>Basic‑property processing via {@code doBasicProperty(...)}.</li>
 *   <li>Complex‑property processing via {@code doComplex(...)} and
 *       {@code postHandleComplex(...)} including LifeCycle start.</li>
 *   <li>Behaviour of {@code postHandle(...)} when errors are present.</li>
 * </ul>
 *
 * Helper stub implementations for the Logback SPI interfaces are provided
 * as inner static classes so that no external mocking framework is required.
 */
public class ImplicitModelHandlerTest {

    /* ---------------------------------------------------------------------- */
    /*  Stub implementations required for the tests                         */
    /* ---------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} implementation – does nothing. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();
        public void add(Status status) { statuses.add(status); }
        public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        public void addInfo(String msg) { }
        public void addInfo(String msg, Throwable ex) { }
        public void addWarn(String msg) { }
        public void addWarn(String msg, Throwable ex) { }
        public void addError(String msg) { }
        public void addError(String msg, Throwable ex) { }
    }

    /** Minimal {@link Context} implementation – only the methods used by the
     *  code under test are implemented. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simple";

        public StatusManager getStatusManager() { return statusManager; }
        public Object getObject(String key) { return objectMap.get(key); }
        public void putObject(String key, Object value) { objectMap.put(key, value); }
        public String getProperty(String key) { return propertyMap.get(key); }
        public void putProperty(String key, String value) { propertyMap.put(key, value); }
        public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public long getBirthTime() { return System.currentTimeMillis(); }
        public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        public void register(LifeCycle component) { /* no‑op */ }
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Simple bean used as the *parent* object in the tests. */
    public static class TestBean {
        private String simpleProp;
        private MyComponent complexProp;

        public void setSimpleProp(String v) { this.simpleProp = v; }
        public String getSimpleProp() { return simpleProp; }

        public void setComplexProp(MyComponent c) { this.complexProp = c; }
        public MyComponent getComplexProp() { return complexProp; }
    }

    /** Component used for complex‑property tests. Implements {@link LifeCycle}
     *  and {@link ContextAware} (via {@link ContextAwareBase}). */
    public static class MyComponent extends ContextAwareBase implements LifeCycle {
        private boolean started = false;

        public void start() { started = true; }
        public void stop() { started = false; }
        public boolean isStarted() { return started; }
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                     */
    /* ---------------------------------------------------------------------- */

    /** Reflectively reads a private field. */
    private static <T> T getPrivateField(Object target, String name, Class<T> type) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(target));
    }

    /** Sets a private field – used only to simulate error conditions. */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /* ---------------------------------------------------------------------- */
    /*  Test cases                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        assertEquals(ImplicitModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // The MIC holds a BeanDescriptionCache (created lazily in the ctor)
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        // The handler must retain the same Context instance
        assertSame(ctx, handler.getContext());
    }

    @Test
    public void testHandleWhenObjectStackIsEmpty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // mic has an empty object stack
        ImplicitModel model = new ImplicitModel();
        model.setTag("anyTag");
        handler.handle(mic, model);
        assertTrue((Boolean) getPrivateField(handler, "inError", Boolean.class));
    }

    @Test
    public void testHandleNotFoundProperty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestBean parent = new TestBean();
        mic.pushObject(parent);                     // object stack now contains the parent bean

        ImplicitModel model = new ImplicitModel();
        model.setTag("nonExistentProperty");        // a property that TestBean does NOT have

        handler.handle(mic, model);

        // The handler should have marked the model as skipped and set its error flag
        assertTrue(model.isSkipped());
        assertTrue((Boolean) getPrivateField(handler, "inError", Boolean.class));
    }

    @Test
    public void testDoBasicProperty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        TestBean parent = new TestBean();

        PropertySetter setter = new PropertySetter(cache, parent);
        setter.setContext(ctx);

        // Create the action data for a BASIC property
        ImcplicitActionDataForBasicProperty actionData =
                new ImcplicitActionDataForBasicProperty(setter,
                        AggregationType.AS_BASIC_PROPERTY,
                        "simpleProp");

        // Build a model whose body text will become the property value
        ImplicitModel model = new ImplicitModel();
        model.addText("hello‑world");

        // Invoke the method under test
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        handler.doBasicProperty(new ModelInterpretationContext(ctx), model, actionData);

        // Verify that the bean received the value
        assertEquals("hello‑world", parent.getSimpleProp());
    }

    @Test
    public void testDoComplexPropertySuccess() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        // Parent bean on the stack
        TestBean parent = new TestBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        // Component model – tag must match the property name on TestBean
        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");            // matches setter setComplexProp(...)
        compModel.setClassName("MyComp");          // short name; we will add an import

        // Register the import so that Loader.loadClass can resolve it
        mic.addImport("MyComp", MyComponent.class.getName());

        // Invoke the handler – this will go through the complex‑property branch
        handler.handle(mic, compModel);

        // After handling, the complex component should be on top of the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof MyComponent);
        MyComponent component = (MyComponent) top;

        // The component must have received the Context (via ContextAware)
        assertSame(ctx, component.getContext());

        // Post‑handle should attach the component to the parent and start it
        handler.postHandle(mic, compModel);

        // The component should have been popped from the stack
        assertTrue(mic.getObjectStack().isEmpty());

        // Parent bean must now hold a reference to the component
        assertSame(component, parent.getComplexProp());

        // LifeCycle start must have been invoked
        assertTrue(component.isStarted());
    }

    @Test
    public void testDoComplexPropertyClassNotFound() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        // Parent bean on the stack
        TestBean parent = new TestBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        // Component model with a class name that cannot be resolved
        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");   // matches a setter, but class will be missing
        compModel.setClassName("MissingClass"); // no import, no implicit rule

        // Invoke the handler – we expect the internal action data to be flagged in error
        handler.handle(mic, compModel);
        ImplicitModelData data = (ImplicitModelData) getPrivateField(handler, "implicitModelData", ImplicitModelData.class);
        assertTrue(data.inError);

        // Because the action data is in error, postHandle must do nothing
        handler.postHandle(mic, compModel);
        // The stack should still contain only the original parent bean
        assertEquals(1, mic.getObjectStack().size());
        assertSame(parent, mic.peekObject());
    }

    @Test
    public void testPostHandleWhenHandlerInError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        // Simulate an earlier error
        setPrivateField(handler, "inError", true);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImplicitModel model = new ImplicitModel();
        // No exception should be thrown – the method should simply return
        handler.postHandle(mic, model);
        // Nothing to assert – the test passes if no exception is thrown
    }

    @Test
    public void testPostHandleComplexWhenTopOfStackIsUnexpected() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        // Parent bean on the stack
        TestBean parent = new TestBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        // Component model – will be processed as a complex property
        ComponentModel compModel = new ComponentModel();
        compModel.setTag("complexProp");
        compModel.setClassName("MyComp");
        mic.addImport("MyComp", MyComponent.class.getName());

        // First, handle – this pushes the component onto the stack
        handler.handle(mic, compModel);
        // Now deliberately replace the top of the stack with a different object
        mic.popObject();
        mic.pushObject(new Object()); // wrong object

        // Capture the warning produced by the handler (it uses addError internally)
        // We rely on the fact that no exception is thrown and the method completes.
        handler.postHandle(mic, compModel);
        // The parent bean must still have a null complexProp because the pop failed
        assertNull(parent.getComplexProp());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks for internal helper methods (optional)      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAggregationTypeNotFoundLeadsToSkippedModel() throws Exception {
        // This test repeats the NOT_FOUND scenario but checks that the model is
        // marked as skipped directly by the handler (already covered above).
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestBean parent = new TestBean();
        mic.pushObject(parent);
        ImplicitModel model = new ImplicitModel();
        model.setTag("doesNotExist");
        handler.handle(mic, model);
        assertTrue(model.isSkipped());
    }
}
