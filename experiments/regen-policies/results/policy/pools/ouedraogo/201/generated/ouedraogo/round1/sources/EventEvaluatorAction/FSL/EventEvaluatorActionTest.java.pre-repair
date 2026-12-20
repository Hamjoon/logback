package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EventEvaluatorActionTest {

    /**
     * A tiny {@link ch.qos.logback.core.Context} implementation that does nothing.
     * It is sufficient for constructing a {@link SaxEventInterpretationContext}
     * because the tests never query the context.
     */
    private static class DummyContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public ch.qos.logback.core.spi.ContextAware getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void deregister(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public java.util.List<ch.qos.logback.core.spi.LifeCycle> getCopyOfLifeCycleList() { return null; }
    }

    /**
     * A tiny {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter} implementation.
     * The real interpreter is not needed for the unit‑tests that exercise only
     * {@code EventEvaluatorAction}.
     */
    private static class DummyInterpreter extends ch.qos.logback.core.joran.spi.SaxEventInterpreter {
        // No additional behaviour required.
    }

    /**
     * Sub‑class that makes the protected methods of {@link EventEvaluatorAction}
     * visible for testing.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                              String name,
                                              AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                          String name,
                                          AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(new DummyContext(), new DummyInterpreter());
    }

    @Test
    public void testValidPreconditions_WithNameAttribute_ShouldReturnTrue() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl();
        // The constant NAME_ATTRIBUTE is defined in Action; we use its value via reflection.
        String nameAttrKey = getStaticStringField(Action.class, "NAME_ATTRIBUTE");
        attrs.addAttribute("", "", nameAttrKey, "CDATA", "myEvaluator");

        boolean result = action.callValidPreconditions(ctx, "eventEvaluator", attrs);
        assertTrue("validPreconditions should be true when NAME attribute is present", result);
    }

    @Test
    public void testValidPreconditions_WithoutNameAttribute_ShouldReturnFalse() {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        boolean result = action.callValidPreconditions(ctx, "eventEvaluator", attrs);
        assertFalse("validPreconditions should be false when NAME attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_PopulatesClassNameAndName() throws Exception {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl();
        String classAttrKey = getStaticStringField(Action.class, "CLASS_ATTRIBUTE");
        String nameAttrKey  = getStaticStringField(Action.class, "NAME_ATTRIBUTE");
        attrs.addAttribute("", "", classAttrKey, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", nameAttrKey,  "CDATA", "myEvaluator");

        Model model = action.callBuildCurrentModel(ctx, "eventEvaluator", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        // Use reflection to verify that the underlying fields have been set.
        // EventEvaluatorModel extends NamedComponentModel which (in the real library)
        // stores the values in private fields named "className" and "name".
        // The test is defensive – if the fields are not present the test will fail,
        // signalling that the library version has changed.
        Class<?> namedComponentClass = model.getClass().getSuperclass(); // NamedComponentModel
        Field classNameField = namedComponentClass.getDeclaredField("className");
        Field nameField     = namedComponentClass.getDeclaredField("name");
        classNameField.setAccessible(true);
        nameField.setAccessible(true);

        String actualClassName = (String) classNameField.get(model);
        String actualName      = (String) nameField.get(model);

        assertEquals("com.example.MyEvaluator", actualClassName);
        assertEquals("myEvaluator", actualName);
    }

    /**
     * Helper that obtains the value of a public static final String field
     * (e.g. {@code Action.NAME_ATTRIBUTE}) via reflection.
     */
    private static String getStaticStringField(Class<?> clazz, String fieldName) {
        try {
            java.lang.reflect.Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read static field " + fieldName + " from " + clazz, e);
        }
    }
}
