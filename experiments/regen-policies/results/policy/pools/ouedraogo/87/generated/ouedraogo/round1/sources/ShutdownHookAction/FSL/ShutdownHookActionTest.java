package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ShutdownHookAction}
     * visible for testing.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }

        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor only
     * requires a {@link ch.qos.logback.core.Context} and a {@link SaxEventInterpreter};
     * both can be {@code null} for the purpose of these unit tests because the
     * {@code ShutdownHookAction} does not interact with them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void testValidPreconditionsAlwaysTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Using a completely empty Attributes implementation
        Attributes emptyAttrs = new AttributesImpl();

        assertTrue("validPreconditions should always return true (null arguments)",
                action.callValidPreconditions(null, null, null));

        assertTrue("validPreconditions should always return true (real context, empty attrs)",
                action.callValidPreconditions(ctx, "shutdownHook", emptyAttrs));

        // Even with a non‑null attribute map containing unrelated data
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");
        assertTrue("validPreconditions should always return true (attributes with data)",
                action.callValidPreconditions(ctx, "shutdownHook", attrs));
    }

    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Prepare Attributes with the CLASS_ATTRIBUTE set to a known value
        AttributesImpl attrs = new AttributesImpl();
        final String expectedClassName = "com.example.MyShutdownHook";
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model must be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // Use reflection to read the (protected) className field that ComponentModel
        // (the superclass of ShutdownHookModel) stores.
        Field classNameField = null;
        Class<?> clazz = model.getClass();
        while (clazz != null && classNameField == null) {
            try {
                classNameField = clazz.getDeclaredField("className");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'className' field via reflection", classNameField);
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertEquals("The className stored in the model must match the attribute value",
                expectedClassName, actualClassName);
    }

    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes instance without the CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull("Model must not be null even when class attribute is missing", model);
        assertTrue("Model must be a ShutdownHookModel instance", model instanceof ShutdownHookModel);

        // Verify that the className field is null when the attribute is absent
        Field classNameField = null;
        Class<?> clazz = model.getClass();
        while (clazz != null && classNameField == null) {
            try {
                classNameField = clazz.getDeclaredField("className");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'className' field via reflection", classNameField);
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertNull("className should be null when the CLASS_ATTRIBUTE is not provided", actualClassName);
    }
}
