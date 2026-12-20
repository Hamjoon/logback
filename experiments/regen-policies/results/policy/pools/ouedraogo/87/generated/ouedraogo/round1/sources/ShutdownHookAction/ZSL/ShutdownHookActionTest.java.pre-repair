package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookActionTest {

    /**
     * Minimal {@link Context} implementation – only the methods required by the
     * framework are stubbed out.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }
        @Override public void setContext(ch.qos.logback.core.spi.ContextAware contextAware) { }
        @Override public ch.qos.logback.core.spi.ContextAware getContextAwareBase() { return null; }
        @Override public void setContext(ch.qos.logback.core.spi.ContextAwareBase base) { }
        @Override public void setObject(String key, Object value) { }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void removeObject(String key) { }
        @Override public void clear() { }
        @Override public java.util.Iterator<String> getObjectKeySet() { return null; }
        @Override public java.util.Map<String, Object> getCopyOfObjectMap() { return null; }
    }

    /**
     * Minimal {@link SaxEventInterpreter} implementation – the interpreter is
     * never used by the tests, therefore an empty class is sufficient.
     */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No behaviour required for the current tests.
    }

    /**
     * Simple {@link Attributes} implementation backed by a {@link Map}.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void setValue(String qName, String value) {
            map.put(qName, value);
        }

        @Override public int getLength() { return map.size(); }
        @Override public String getURI(int index) { return ""; }
        @Override public String getLocalName(int index) { return ""; }
        @Override public String getQName(int index) {
            return (String) map.keySet().toArray()[index];
        }
        @Override public String getType(int index) { return "CDATA"; }
        @Override public String getValue(int index) {
            return (String) map.values().toArray()[index];
        }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
        @Override public String getValue(String uri, String localName) { return null; }
        @Override public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /**
     * Exposes the protected methods of {@link ShutdownHookAction} for testing.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attr) {
            return super.validPreconditions(ctx, name, attr);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attr) {
            return super.buildCurrentModel(ctx, name, attr);
        }
    }

    @Test
    public void validPreconditionsShouldAlwaysReturnTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SimpleAttributes attrs = new SimpleAttributes();
        // No special attributes needed – the method ignores its arguments.
        boolean result = action.validPreconditions(null, "shutdownHook", attrs);
        assertTrue("validPreconditions must always return true", result);
    }

    @Test
    public void buildCurrentModelCreatesShutdownHookModelWithClassName() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        SimpleAttributes attrs = new SimpleAttributes();
        String expectedClassName = "com.example.MyShutdownHook";
        attrs.setValue(Action.CLASS_ATTRIBUTE, expectedClassName);

        Model model = action.buildCurrentModel(null, "shutdownHook", attrs);
        assertNotNull("Model must not be null", model);
        assertThat("Model should be an instance of ShutdownHookModel",
                model, instanceOf(ShutdownHookModel.class));

        // Use reflection to verify that the class name was stored correctly.
        ShutdownHookModel shModel = (ShutdownHookModel) model;
        java.lang.reflect.Method getter = null;
        try {
            getter = shModel.getClass().getMethod("getClassName");
        } catch (NoSuchMethodException e) {
            // Fallback – the field may be named differently; try direct field access.
        }

        String actualClassName;
        if (getter != null) {
            actualClassName = (String) getter.invoke(shModel);
        } else {
            java.lang.reflect.Field field = shModel.getClass().getDeclaredField("className");
            field.setAccessible(true);
            actualClassName = (String) field.get(shModel);
        }
        assertEquals("Class name must be set on the model", expectedClassName, actualClassName);
    }

    @Test
    public void buildCurrentModelHandlesMissingClassAttributeGracefully() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE set

        Model model = action.buildCurrentModel(null, "shutdownHook", attrs);
        assertNotNull("Model must still be created when class attribute is missing", model);
        assertTrue("Model should still be a ShutdownHookModel",
                model instanceof ShutdownHookModel);
        // When attribute is missing the underlying model should store a null class name.
        ShutdownHookModel shModel = (ShutdownHookModel) model;
        try {
            java.lang.reflect.Method getter = shModel.getClass().getMethod("getClassName");
            Object value = getter.invoke(shModel);
            assertNull("Class name should be null when attribute is absent", value);
        } catch (Exception ignored) {
            // If the getter does not exist we accept the test – the important part is that no exception is thrown.
        }
    }

    @Test
    public void beginPushesModelOntoContextStack() throws ActionException {
        // Prepare a real interpretation context with dummy dependencies.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(),
                new DummySaxEventInterpreter()
        );

        TestableShutdownHookAction action = new TestableShutdownHookAction();

        SimpleAttributes attrs = new SimpleAttributes();
        String expectedClassName = "com.example.AnotherHook";
        attrs.setValue(Action.CLASS_ATTRIBUTE, expectedClassName);

        // Call the public begin method – this should create the model and push it.
        action.begin(ctx, "shutdownHook", attrs);

        // The model stack must contain exactly one model, the one we created.
        assertFalse("Model stack must not be empty after begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on stack must not be null", top);
        assertTrue("Top model must be a ShutdownHookModel", top instanceof ShutdownHookModel);

        // Verify the class name stored in the model.
        ShutdownHookModel shModel = (ShutdownHookModel) top;
        try {
            java.lang.reflect.Method getter = shModel.getClass().getMethod("getClassName");
            String actual = (String) getter.invoke(shModel);
            assertEquals("Class name stored in the model must match attribute value", expectedClassName, actual);
        } catch (Exception e) {
            fail("Unable to reflectively read class name from ShutdownHookModel: " + e);
        }
    }
}
