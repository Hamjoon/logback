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
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ImplicitModelHandlerTest {

    /** -------------------------------------------------------------
     *  Helper classes used by the tests
     *  ---------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required by
     *  the code under test are given a concrete behaviour. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple bean used as the *parent* object for the tests. */
    public static class TestParent {
        private String name;
        private final List<String> names = new ArrayList<>();
        private TestChild child;

        public void setName(String name) { this.name = name; }
        public String getName() { return name; }

        /** Called by {@link PropertySetter#addBasicProperty(String, String)} for a
         *  collection‑style basic property. */
        public void addName(String n) { names.add(n); }
        public List<String> getNames() { return names; }

        public void setChild(TestChild child) { this.child = child; }
        public TestChild getChild() { return child; }
    }

    /** Simple bean used as the *nested complex* property. Implements both
     *  {@link LifeCycle} and {@link ContextAware} so that the
     *  {@code postHandleComplex} logic can be exercised. */
    public static class TestChild implements LifeCycle, ContextAware {
        private boolean started = false;
        private Context context;

        @Override public void start() { started = true; }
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

    /** Minimal {@link ComponentModel} that just holds a class name. */
    static class SimpleComponentModel extends ComponentModel {
        private String className;

        @Override public String getClassName() { return className; }
        @Override public void setClassName(String className) { this.className = className; }
    }

    /** Minimal {@link ImplicitModel} that lets us set body text and tag. */
    static class SimpleImplicitModel extends ImplicitModel {
        private String tag;
        private String body;

        @Override public String getTag() { return tag; }
        @Override public void setTag(String tag) { this.tag = tag; }
        @Override public String getBodyText() { return body; }
        @Override public void addText(String body) { this.body = body; }
    }

    private SimpleContext context;
    private BeanDescriptionCache beanCache;
    private ModelInterpretationContext mic;
    private ImplicitModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        beanCache = new BeanDescriptionCache(context);
        mic = new ModelInterpretationContext(context);
        handler = new ImplicitModelHandler(context, beanCache);
    }

    /** -------------------------------------------------------------
     *  1.  Basic sanity – empty object stack should set {@code inError}
     *  ---------------------------------------------------------- */
    @Test
    public void handle_withEmptyObjectStack_setsInError() {
        // mic has an empty object stack by default
        SimpleImplicitModel model = new SimpleImplicitModel();
        model.setTag("anyTag");
        handler.handle(mic, model);
        assertTrue("handler should be in error state when object stack is empty", handler.inError);
    }

    /** -------------------------------------------------------------
     *  2.  Unknown property – aggregation type NOT_FOUND leads to model
     *      being marked as skipped and {@code inError} set.
     *  ---------------------------------------------------------- */
    @Test
    public void handle_unknownProperty_marksModelSkippedAndSetsInError() {
        TestParent parent = new TestParent();
        mic.pushObject(parent);                     // now stack is non‑empty
        SimpleImplicitModel model = new SimpleImplicitModel();
        model.setTag("nonExistingProperty");         // no setter in TestParent
        handler.handle(mic, model);
        assertTrue("handler should be in error after unknown property", handler.inError);
        assertTrue("model should be marked as skipped", model.isSkipped());
    }

    /** -------------------------------------------------------------
     *  3.  Basic property – the value from the model body should be set
     *      on the parent bean.
     *  ---------------------------------------------------------- */
    @Test
    public void handle_basicProperty_setsParentProperty() {
        TestParent parent = new TestParent();
        mic.pushObject(parent);
        SimpleImplicitModel model = new SimpleImplicitModel();
        model.setTag("name");            // corresponds to setName(String)
        model.addText("John Doe");       // body text

        handler.handle(mic, model);
        // after handling, the parent bean must have received the value
        assertEquals("John Doe", parent.getName());

        // verify that the action data stored by the handler is of the expected type
        assertTrue(handler.implicitModelData instanceof ImcplicitActionDataForBasicProperty);
    }

    /** -------------------------------------------------------------
     *  4.  Complex property – a nested component should be instantiated,
     *      pushed on the stack, and after post‑handle attached to the
     *      parent bean and started (if it implements LifeCycle).
     *  ---------------------------------------------------------- */
    @Test
    public void handle_complexProperty_createsAndAttachesComponent() {
        TestParent parent = new TestParent();
        mic.pushObject(parent);

        // Register an import so that Loader can resolve the class name
        String importKey = "myChild";
        mic.addImport(importKey, TestChild.class.getName());

        // Component model describing the nested complex element
        SimpleComponentModel compModel = new SimpleComponentModel();
        compModel.setTag("child");                 // tag used later for attachment
        compModel.setClassName(importKey);         // class name that will be looked‑up via import

        // Implicit model that triggers the complex‑property handling
        SimpleImplicitModel implicit = new SimpleImplicitModel();
        implicit.setTag("child");                  // same as the property name in TestParent
        implicit.addText("");                     // body text not used for complex property

        // The handler will treat the implicit model as a complex property because
        // PropertySetter.computeAggregationType will return AS_COMPLEX_PROPERTY for
        // the "child" property (TestParent has setChild(TestChild)).
        handler.handle(mic, implicit);

        // At this point the nested component should have been pushed onto the stack
        Object top = mic.peekObject();
        assertTrue("Top of the stack must be the newly created TestChild", top instanceof TestChild);
        TestChild child = (TestChild) top;

        // Now invoke postHandle – this should pop the child and attach it to the parent
        handler.postHandle(mic, implicit);

        // The stack should be back to containing only the original parent
        assertEquals("Object stack should contain only the parent after postHandle",
                parent, mic.peekObject());

        // Parent must now reference the child
        assertSame("Parent's child reference must be the created instance", child, parent.getChild());

        // Because TestChild implements LifeCycle and is not marked @NoAutoStart,
        // its start() method must have been called.
        assertTrue("Child component should have been started", child.isStarted());
    }

    /** -------------------------------------------------------------
     *  5.  postHandle should do nothing when the stored action data is in error.
     *  ---------------------------------------------------------- */
    @Test
    public void postHandle_whenActionDataInErrorDoesNothing() {
        // Prepare a basic‑property action data and force it into error state
        TestParent parent = new TestParent();
        mic.pushObject(parent);
        SimpleImplicitModel model = new SimpleImplicitModel();
        model.setTag("name");
        model.addText("value");

        // Force the handler to use a basic‑property action data
        handler.handle(mic, model);
        assertTrue(handler.implicitModelData instanceof ImcplicitActionDataForBasicProperty);
        // simulate an error occurring later in the processing chain
        handler.implicitModelData.inError = true;

        // Capture current state of the parent bean
        String before = parent.getName();

        // Invoke postHandle – it must return early and leave the bean unchanged
        handler.postHandle(mic, model);
        assertEquals("Parent bean must remain unchanged when action data is in error", before, parent.getName());
    }

    /** -------------------------------------------------------------
     *  6.  Edge case – when {@code doComplex} cannot load the class,
     *      the action data should be flagged as error.
     *  ---------------------------------------------------------- */
    @Test
    public void doComplex_classNotFound_setsActionDataError() {
        TestParent parent = new TestParent();
        mic.pushObject(parent);

        // No import is added – the loader will try to resolve a non‑existent class
        SimpleComponentModel compModel = new SimpleComponentModel();
        compModel.setTag("missing");
        compModel.setClassName("non.existing.ClassName");

        SimpleImplicitModel implicit = new SimpleImplicitModel();
        implicit.setTag("missing");

        // Directly invoke the private method via reflection to isolate the scenario
        try {
            java.lang.reflect.Method m = ImplicitModelHandler.class.getDeclaredMethod(
                    "doComplex", ModelInterpretationContext.class,
                    ComponentModel.class, ImplicitModelDataForComplexProperty.class);
            m.setAccessible(true);
            // Build the action data manually – aggregation type does not matter for this test
            PropertySetter parentBean = new PropertySetter(beanCache, parent);
            ImplicitModelDataForComplexProperty actionData =
                    new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "missing");
            // invoke
            m.invoke(handler, mic, compModel, actionData);
            assertTrue("Action data should be flagged as error when class cannot be loaded",
                    actionData.inError);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
