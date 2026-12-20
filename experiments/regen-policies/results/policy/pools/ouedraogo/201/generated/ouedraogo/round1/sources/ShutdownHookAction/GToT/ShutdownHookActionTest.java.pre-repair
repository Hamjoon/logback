package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ShutdownHookAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link BaseModelAction} (begin, body, end)</li>
 *   <li>Protected overridden methods {@code validPreconditions} and {@code buildCurrentModel}</li>
 *   <li>Edge‑cases such as missing/empty attributes and {@code null} arguments</li>
 * </ul>
 * </p>
 */
public class ShutdownHookActionTest {

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * The real implementation requires a {@link Context} and a {@link SaxEventInterpreter};
     * for the purpose of these unit tests both can safely be {@code null} because the
     * {@code ShutdownHookAction} does not use them directly.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for the protected method {@code validPreconditions}
     * ----------------------------------------------------------------------
     */

    @Test
    public void testValidPreconditionsAlwaysTrue() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // Use reflection because the method is protected
        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(action, ctx, "shutdownHook", attrs);
        assertTrue("validPreconditions should always return true", result);
    }

    @Test
    public void testValidPreconditionsWithNullArguments() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        // Null context – should still return true (no NPE)
        Boolean r1 = (Boolean) m.invoke(action, null, "shutdownHook", new AttributesImpl());
        assertTrue(r1);

        // Null attributes – should still return true
        Boolean r2 = (Boolean) m.invoke(action, createInterpretationContext(), "shutdownHook", null);
        assertTrue(r2);
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for the protected method {@code buildCurrentModel}
     * ----------------------------------------------------------------------
     */

    @Test
    public void testBuildCurrentModelCreatesShutdownHookModel() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        Model model = (Model) m.invoke(action, ctx, "shutdownHook", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of ShutdownHookModel",
                model instanceof ShutdownHookModel);
    }

    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedClass = "com.example.MyHook";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        ShutdownHookModel model = (ShutdownHookModel) m.invoke(action, ctx, "shutdownHook", attrs);
        // ComponentModel (the superclass of ShutdownHookModel) defines a
        // protected field “className” with a public getter “getClassName”.
        // Because the API of ComponentModel is not part of the supplied
        // signatures we use reflection to read the value.
        java.lang.reflect.Method getter = ShutdownHookModel.class.getMethod("getClassName");
        String actualClass = (String) getter.invoke(model);
        assertEquals("Class name must be copied from the attribute", expectedClass, actualClass);
    }

    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No CLASS_ATTRIBUTE present – getValue will return null
        AttributesImpl attrs = new AttributesImpl();

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        ShutdownHookModel model = (ShutdownHookModel) m.invoke(action, ctx, "shutdownHook", attrs);
        assertNotNull("Model must still be created when class attribute is absent", model);

        // Verify that the className property is null
        java.lang.reflect.Method getter = ShutdownHookModel.class.getMethod("getClassName");
        Object className = getter.invoke(model);
        assertNull("Class name should be null when attribute is missing", className);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullAttributesThrowsNPE() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method m = ShutdownHookAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);

        // This call must throw NPE because the implementation directly
        // invokes attributes.getValue(...)
        m.invoke(action, ctx, "shutdownHook", null);
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for the public API inherited from {@link BaseModelAction}
     * ----------------------------------------------------------------------
     */

    @Test
    public void testBeginPushesShutdownHookModelOntoStack() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");

        // invoke begin – it should call validPreconditions (always true) and
        // push the model built by buildCurrentModel onto the context stack.
        action.begin(ctx, "shutdownHook", attrs);

        // The top of the stack must be the model we built.
        Model top = ctx.peekModel();
        assertNotNull("Stack must contain a model after begin()", top);
        assertTrue("Top model must be a ShutdownHookModel", top instanceof ShutdownHookModel);
    }

    @Test
    public void testBeginWithNullAttributesStillPushesModel() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Pass null attributes – the overridden buildCurrentModel will receive
        // a null reference and therefore throw NPE.  The contract of BaseModelAction
        // is to wrap such problems in ActionException, so we assert that an
        // ActionException is thrown.
        try {
            action.begin(ctx, "shutdownHook", null);
            fail("Expected ActionException because attributes are null");
        } catch (ActionException e) {
            // Expected path – the cause should be a NullPointerException
            assertTrue(e.getCause() instanceof NullPointerException);
        }
        // Stack must remain empty
        assertTrue("Model stack must stay empty after failure", ctx.isModelStackEmpty());
    }

    @Test
    public void testBodyDoesNothingByDefault() throws ActionException {
        // The default implementation in BaseModelAction simply discards the body.
        // We verify that calling it does not throw and does not alter the model stack.
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No model on the stack yet
        assertTrue(ctx.isModelStackEmpty());

        // Call body with arbitrary text
        action.body(ctx, "some text that should be ignored");

        // Stack must still be empty
        assertTrue(ctx.isModelStackEmpty());
    }

    @Test
    public void testEndPopsModelFromStack() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Prepare a model on the stack by calling begin first
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");
        action.begin(ctx, "shutdownHook", attrs);
        assertFalse("Stack must contain a model before end()", ctx.isModelStackEmpty());

        // Now call end – BaseModelAction should pop the model.
        action.end(ctx, "shutdownHook");
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for {@link Object#toString()} delegation
     * ----------------------------------------------------------------------
     */

    @Test
    public void testToStringContainsClassName() {
        ShutdownHookAction action = new ShutdownHookAction();
        String s = action.toString();
        assertNotNull(s);
        // The default implementation in ContextAwareBase returns the class name.
        assertThat(s, Matchers.containsString(ShutdownHookAction.class.getSimpleName()));
    }
}
