package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;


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
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelHandlerTest {

    /**
     * Simple parent bean used in the tests.  It contains a basic
     * property (String), a collection property (List<String>) and a
     * complex property (TestComponent).  The setters follow the JavaBeans
     * naming convention so that {@link PropertySetter} can discover them.
     */
    public static class Parent {
        private String basic;
        private final List<String> basicList = new ArrayList<>();
        private TestComponent complex;

        public void setBasic(String basic) {
            this.basic = basic;
        }

        public String getBasic() {
            return basic;
        }

        public void addBasicList(String value) {
            this.basicList.add(value);
        }

        public List<String> getBasicList() {
            return basicList;
        }

        public void setComplex(TestComponent complex) {
            this.complex = complex;
        }

        public TestComponent getComplex() {
            return complex;
        }
    }

    /**
     * Simple component used as a complex property.  It implements
     * {@link LifeCycle} so that the handler can start it and
     * {@link ContextAware} so that the handler can inject the context.
     */
    public static class TestComponent extends ContextAwareBase implements LifeCycle {
        private boolean started = false;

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
    }

    /**
     * Helper method to obtain the private {@code inError} flag from
     * {@link ImplicitModelHandler}.  The field is package‑private, but we
     * access it via reflection so that the test can verify error handling.
     */
    private static boolean getInErrorFlag(ImplicitModelHandler handler) throws Exception {
        Field f = ImplicitModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    @Test
    public void testHandleBasicPropertySetsValue() throws Exception {
        // ----- arrange -------------------------------------------------------
        Context ctx = null; // context is not needed for this simple test
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        Parent parent = new Parent();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent); // make the parent the top of the object stack

        ImplicitModel model = new ImplicitModel();
        model.setTag("basic");          // property name
        model.addText("hello world");   // body text

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        assertEquals("hello world", parent.getBasic());
        assertFalse(getInErrorFlag(handler));
        // the model should **not** be marked as skipped
        assertFalse(model.isSkipped());
    }

    @Test
    public void testHandleBasicPropertyCollectionAddsValue() throws Exception {
        // ----- arrange -------------------------------------------------------
        Context ctx = null;
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        Parent parent = new Parent();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        // The property name "basicList" matches the method addBasicList(String)
        // which makes PropertySetter return AS_BASIC_PROPERTY_COLLECTION.
        ImplicitModel model = new ImplicitModel();
        model.setTag("basicList");
        model.addText("item1");

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        assertEquals(1, parent.getBasicList().size());
        assertEquals("item1", parent.getBasicList().get(0));
        assertFalse(getInErrorFlag(handler));
    }

    @Test
    public void testHandleComplexPropertyCreatesAndAttachesComponent() throws Exception {
        // ----- arrange -------------------------------------------------------
        Context ctx = null;
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        Parent parent = new Parent();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        // Register an import so that the handler can resolve the class name
        String importKey = "testComp";
        mic.addImport(importKey, TestComponent.class.getName());

        ImplicitModel model = new ImplicitModel();
        model.setTag(importKey);          // the tag used for the property
        model.setClassName(importKey);    // class name to be looked‑up via import map
        // No body text is required for a complex property

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // At this point the component instance should be on top of the stack
        Object top = mic.peekObject();
        assertTrue("Component should be pushed on the stack", top instanceof TestComponent);
        TestComponent component = (TestComponent) top;

        // The component should have received the context (null is fine) and,
        // because it implements LifeCycle, it should have been started.
        assertTrue("Component should be started", component.isStarted());

        // ----- post‑handle ----------------------------------------------------
        handler.postHandle(mic, model);

        // After postHandle the component must have been popped
        assertEquals("Stack should be back to the parent", parent, mic.peekObject());

        // The parent bean must now hold a reference to the component
        assertSame("Parent must contain the complex property", component, parent.getComplex());
    }

    @Test
    public void testHandleWhenObjectStackIsEmptySetsInError() throws Exception {
        // ----- arrange -------------------------------------------------------
        Context ctx = null;
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // deliberately do **not** push any object – the stack is empty

        ImplicitModel model = new ImplicitModel();
        model.setTag("any");

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        assertTrue("Handler must be in error state when stack is empty", getInErrorFlag(handler));
    }

    @Test
    public void testHandleUnknownPropertyMarksModelSkipped() throws Exception {
        // ----- arrange -------------------------------------------------------
        Context ctx = null;
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ImplicitModelHandler handler = new ImplicitModelHandler(ctx, cache);

        Parent parent = new Parent(); // does NOT have a property called "unknownProp"
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(parent);

        ImplicitModel model = new ImplicitModel();
        model.setTag("unknownProp"); // no matching setter on Parent

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        // The handler should have logged a warning and set the model as skipped
        assertTrue("Model must be marked as skipped", model.isSkipped());
        // The handler's error flag should be true because NOT_FOUND leads to inError = true
        assertTrue("Handler must be in error state after unknown property", getInErrorFlag(handler));
    }
}
