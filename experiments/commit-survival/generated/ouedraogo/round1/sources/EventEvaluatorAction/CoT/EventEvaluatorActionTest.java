package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class EventEvaluatorActionTest {

    private EventEvaluatorAction action;
    private SaxEventInterpretationContext interpretationContext;

    @Before
    public void setUp() {
        // a minimal Context implementation – the real Context class is concrete, we can instantiate it directly
        Context dummyContext = new ContextBase();
        // a dummy SaxEventInterpreter (the real class is abstract, but we can use a simple stub)
        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter() {
            // all abstract methods are no‑ops for the purpose of the test
        };
        interpretationContext = new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
        action = new EventEvaluatorAction();
    }

    /**
     * Utility that makes a protected method accessible and invokes it.
     */
    private Object invokeProtected(Method method, Object target, Object... args) throws Exception {
        method.setAccessible(true);
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            // unwrap the underlying exception for clearer test failures
            throw (Exception) e.getCause();
        }
    }

    /** --------------------------------------------------------------------
     *  List of public methods inherited from BaseModelAction (the class under test
     *  does not declare any new public methods)
     * --------------------------------------------------------------------
     *
     *  public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                    String name,
     *                    Attributes attributes) throws ActionException
     *
     *  public void body(SaxEventInterpretationContext ec,
     *                   String body) throws ActionException
     *
     *  public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                  String name) throws ActionException
     *
     * --------------------------------------------------------------------*/

    /* --------------------------------------------------------------------
     *  Tests for protected boolean validPreconditions(...)
     * -------------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_WithNameAttribute_ReturnsTrue() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        boolean result = (Boolean) invokeProtected(m, action, interpretationContext, "eventEvaluator", attrs);
        assertTrue("validPreconditions should return true when a non‑empty name attribute is present", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute_ReturnsFalse() throws Exception {
        AttributesImpl attrs = new AttributesImpl(); // no name attribute

        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        boolean result = (Boolean) invokeProtected(m, action, interpretationContext, "eventEvaluator", attrs);
        assertFalse("validPreconditions should return false when the name attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_EmptyNameAttribute_ReturnsFalse() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "   "); // blank string

        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        boolean result = (Boolean) invokeProtected(m, action, interpretationContext, "eventEvaluator", attrs);
        assertFalse("validPreconditions should return false when the name attribute is empty/blank", result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ThrowsNPE() throws Exception {
        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        // Passing null for Attributes – the implementation dereferences it, so NPE is expected
        invokeProtected(m, action, interpretationContext, "eventEvaluator", null);
    }

    /* --------------------------------------------------------------------
     *  Tests for protected Model buildCurrentModel(...)
     * -------------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_AllAttributesSet() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        Model model = (Model) invokeProtected(m, action, interpretationContext, "eventEvaluator", attrs);

        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Returned model should be an instance of EventEvaluatorModel", model instanceof EventEvaluatorModel);

        // Verify that the values have been stored inside the model using reflection
        // (the concrete getters are not part of the public API supplied in the task)
        String className = (String) getPrivateField(model, "className");
        String name = (String) getPrivateField(model, "name");

        assertEquals("com.example.MyEvaluator", className);
        assertEquals("myEvaluator", name);
    }

    @Test
    public void testBuildCurrentModel_MissingClassAttribute() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        // only name attribute is supplied
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        Model model = (Model) invokeProtected(m, action, interpretationContext, "eventEvaluator", attrs);

        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);

        String className = (String) getPrivateField(model, "className");
        String name = (String) getPrivateField(model, "name");

        assertNull("className should be null when CLASS_ATTRIBUTE is absent", className);
        assertEquals("onlyName", name);
    }

    @Test
    public void testBuildCurrentModel_MissingNameAttribute() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NoName");

        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        Model model = (Model) invokeProtected(m, action, interpretationContext, "eventEvaluator", attrs);

        assertNotNull(model);
        assertTrue(model instanceof EventEvaluatorModel);

        String className = (String) getPrivateField(model, "className");
        String name = (String) getPrivateField(model, "name");

        assertEquals("com.example.NoName", className);
        assertNull("name should be null when NAME_ATTRIBUTE is absent", name);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes_ThrowsNPE() throws Exception {
        Method m = EventEvaluatorAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        // The implementation directly calls attributes.getValue(...), which will NPE
        invokeProtected(m, action, interpretationContext, "eventEvaluator", null);
    }

    /* --------------------------------------------------------------------
     *  Helper – reflectively read a private field (used only for test verification)
     * -------------------------------------------------------------------- */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------------
     *  Minimal stub for Context – the real Context class is concrete and has a
     *  no‑arg constructor, but the source code of Context is not part of the
     *  supplied API.  To keep the test self‑contained we provide a tiny subclass
     *  that satisfies the constructor contract.
     * -------------------------------------------------------------------- */
    private static class ContextBase extends Context {
        // all methods inherit default behaviour; no additional logic required for the tests
    }
}
