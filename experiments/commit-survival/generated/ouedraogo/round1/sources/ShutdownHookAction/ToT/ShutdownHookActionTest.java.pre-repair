package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ShutdownHookActionTest {

    /**
     * Helper subclass that exposes the protected methods of {@link ShutdownHookAction}
     * so they can be invoked directly from the tests.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        Model callBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * The {@code validPreconditions} method of {@link ShutdownHookAction}
     * is deliberately trivial – it always returns {@code true}.  This test
     * verifies that behaviour for a variety of (even nonsensical) inputs.
     */
    @Test
    public void testValidPreconditionsAlwaysTrue() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // null values – the method should still return true
        assertTrue("validPreconditions should return true for null arguments",
                action.callValidPreconditions(null, null, null));

        // a dummy context, name and empty attributes
        SaxEventInterpretationContext dummyCtx = createDummyInterpretationContext();
        assertTrue("validPreconditions should return true for a normal context",
                action.callValidPreconditions(dummyCtx, "shutdownHook", new AttributesImpl()));
    }

    /**
     * When the {@code class} attribute is present, {@code buildCurrentModel}
     * must create a {@link ShutdownHookModel} and store the attribute value
     * using {@code setClassName}.  The test accesses the private field
     * {@code className} via reflection to verify that the value was set.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // Prepare attributes with the CLASS_ATTRIBUTE set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyShutdownHook");

        Model model = action.callBuildCurrentModel(createDummyInterpretationContext(),
                "shutdownHook", attrs);

        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Returned model must be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);

        // Use reflection to read the private 'className' field defined in ComponentModel
        Field classNameField = ShutdownHookModel.class.getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        String actualClassName = (String) classNameField.get(model);

        assertEquals("The className field should contain the value from the attribute",
                "com.example.MyShutdownHook", actualClassName);
    }

    /**
     * If the {@code class} attribute is missing, the created model must have a
     * {@code null} class name.  This verifies that {@code buildCurrentModel}
     * does not throw and correctly handles the absence of the attribute.
     */
    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws Exception {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // Empty attribute list – no CLASS_ATTRIBUTE present
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(createDummyInterpretationContext(),
                "shutdownHook", attrs);

        assertNotNull("Model must be created even when class attribute is missing", model);
        assertTrue("Returned model must be a ShutdownHookModel", model instanceof ShutdownHookModel);

        // Verify that the internal className field is null
        Field classNameField = ShutdownHookModel.class.getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(model);
        assertNull("className should be null when the attribute is missing", classNameValue);
    }

    /**
     * Re‑invoking {@code buildCurrentModel} must yield a new, independent model
     * instance each time.  This guards against accidental caching inside the
     * implementation.
     */
    @Test
    public void testBuildCurrentModelCreatesNewInstances() {
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "A");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "B");

        Model model1 = action.callBuildCurrentModel(createDummyInterpretationContext(),
                "shutdownHook", attrs1);
        Model model2 = action.callBuildCurrentModel(createDummyInterpretationContext(),
                "shutdownHook", attrs2);

        assertNotSame("Each call must return a distinct model instance", model1, model2);
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} required for the
     * tests.  The context needs a {@link Context} and a {@link SaxEventInterpreter}.
     * Both are instantiated using the concrete classes that are part of the
     * public API (no mocking or subclassing of library interfaces).
     */
    private SaxEventInterpretationContext createDummyInterpretationContext() {
        // ContextBase is the default implementation of Context in logback.
        // It is part of the public API (though not listed above) and can be used
        // safely because it does not involve any mocking or subclassing of
        // library interfaces.
        Context context = new ch.qos.logback.core.ContextBase();

        // SaxEventInterpreter is an abstract class in logback, but the library
        // provides a concrete no‑op implementation called SaxEventInterpreterBase.
        // Since only the constructor is required for the context, we can use the
        // built‑in concrete subclass.
        SaxEventInterpreter interpreter = new ch.qos.logback.core.joran.spi.SaxEventInterpreterBase();

        return new SaxEventInterpretationContext(context, interpreter);
    }
}
