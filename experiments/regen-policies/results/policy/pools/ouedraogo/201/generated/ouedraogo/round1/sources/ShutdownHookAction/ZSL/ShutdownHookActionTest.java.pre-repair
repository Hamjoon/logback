package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ShutdownHookActionTest {

    private ShutdownHookAction action;
    private SaxEventInterpretationContext interpretationContext;
    private SimpleAttributes attributesWithClass;
    private SimpleAttributes attributesWithoutClass;

    @Before
    public void setUp() {
        // real Context implementation from Logback
        ContextBase context = new ContextBase();
        // SaxEventInterpreter is not needed for the tests we write; passing null is acceptable
        interpretationContext = new SaxEventInterpretationContext(context, null);

        action = new ShutdownHookAction();

        // Attributes containing a class name
        Map<String, String> mapWithClass = new HashMap<>();
        mapWithClass.put(Action.CLASS_ATTRIBUTE, "com.example.MyShutdownHook");
        attributesWithClass = new SimpleAttributes(mapWithClass);

        // Attributes without the class attribute (null case)
        attributesWithoutClass = new SimpleAttributes(new HashMap<>());
    }

    /**
     * Verify that {@link ShutdownHookAction#validPreconditions(...)} always returns true,
     * regardless of the supplied attributes.
     */
    @Test
    public void testValidPreconditionsAlwaysTrue() {
        assertTrue(action.validPreconditions(interpretationContext, "shutdownHook", attributesWithClass));
        assertTrue(action.validPreconditions(interpretationContext, "shutdownHook", attributesWithoutClass));
        assertTrue(action.validPreconditions(interpretationContext, "shutdownHook", null));
    }

    /**
     * The {@code buildCurrentModel} method must create a {@link ShutdownHookModel},
     * set its class name according to the {@code CLASS_ATTRIBUTE} and return it.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() {
        Model model = action.buildCurrentModel(interpretationContext, "shutdownHook", attributesWithClass);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel", model instanceof ShutdownHookModel);

        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;

        // The class name is stored in a private field of the superclass ComponentModel.
        // Use reflection to verify the value.
        try {
            java.lang.reflect.Field classNameField = shutdownHookModel.getClass()
                    .getSuperclass() // ComponentModel
                    .getDeclaredField("className");
            classNameField.setAccessible(true);
            Object value = classNameField.get(shutdownHookModel);
            assertEquals("com.example.MyShutdownHook", value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access className field via reflection: " + e.getMessage());
        }
    }

    /**
     * When the {@code CLASS_ATTRIBUTE} is missing, the resulting model should still be created
     * and its class name should be {@code null}.
     */
    @Test
    public void testBuildCurrentModelWithoutClassAttribute() {
        Model model = action.buildCurrentModel(interpretationContext, "shutdownHook", attributesWithoutClass);
        assertNotNull(model);
        assertTrue(model instanceof ShutdownHookModel);

        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;

        try {
            java.lang.reflect.Field classNameField = shutdownHookModel.getClass()
                    .getSuperclass()
                    .getDeclaredField("className");
            classNameField.setAccessible(true);
            Object value = classNameField.get(shutdownHookModel);
            assertNull("Class name should be null when attribute is absent", value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failure: " + e.getMessage());
        }
    }

    /**
     * The {@code begin} method (inherited from {@link BaseModelAction}) should push a
     * {@link ShutdownHookModel} onto the {@link SaxEventInterpretationContext} model stack.
     */
    @Test
    public void testBeginPushesModelOntoStack() throws ActionException {
        // Ensure the stack is initially empty
        assertTrue("Model stack should be empty before begin()", interpretationContext.isModelStackEmpty());

        // Invoke begin – this uses the real implementation in BaseModelAction
        action.begin(interpretationContext, "shutdownHook", attributesWithClass);

        // After begin, the stack must contain exactly one model and it must be a ShutdownHookModel
        assertFalse("Model stack should not be empty after begin()", interpretationContext.isModelStackEmpty());
        Model top = interpretationContext.peekModel();
        assertNotNull("Top model on stack should not be null", top);
        assertTrue("Top model should be a ShutdownHookModel", top instanceof ShutdownHookModel);

        // Verify that the class name stored in the model matches the attribute value
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) top;
        try {
            java.lang.reflect.Field classNameField = shutdownHookModel.getClass()
                    .getSuperclass()
                    .getDeclaredField("className");
            classNameField.setAccessible(true);
            Object value = classNameField.get(shutdownHookModel);
            assertEquals("com.example.MyShutdownHook", value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify class name via reflection: " + e.getMessage());
        }
    }

    /**
     * After a matching {@code end} call, the model that was pushed by {@code begin}
     * should be popped off the stack, leaving the stack empty again.
     */
    @Test
    public void testEndPopsModelFromStack() throws ActionException {
        // Push a model via begin()
        action.begin(interpretationContext, "shutdownHook", attributesWithClass);
        assertFalse("Stack should contain a model after begin()", interpretationContext.isModelStackEmpty());

        // Call end()
        action.end(interpretationContext, "shutdownHook");

        // The stack must be empty again
        assertTrue("Stack should be empty after end()", interpretationContext.isModelStackEmpty());
    }

    /**
     * The {@code body} method of {@link BaseModelAction} does nothing for shutdownHook
     * elements. Ensure that calling it does not throw an exception.
     */
    @Test
    public void testBodyDoesNotThrow() throws ActionException {
        // Body is optional – simply invoke it with a dummy string
        action.body(interpretationContext, "some text");
        // No assertions needed; test passes if no exception is thrown
    }

    /**
     * Simple stub implementation of the {@link Attributes} interface that allows us to
     * control the values returned for attribute names.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map;

        SimpleAttributes(Map<String, String> map) {
            this.map = map;
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            // Return the key at the given index
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return (String) map.values().toArray()[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }
}
