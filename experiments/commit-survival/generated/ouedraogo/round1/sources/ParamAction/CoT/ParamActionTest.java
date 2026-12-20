package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ParamAction}.
 *
 * The test class follows the requested steps:
 *
 * 1. **Public API extraction** – the only public methods that
 *    {@code ParamAction} exposes are the ones inherited from {@link BaseModelAction}:
 *
 *    <pre>
 *    void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
 *    void body(SaxEventInterpretationContext, String) throws ActionException
 *    void end(SaxEventInterpretationContext, String) throws ActionException
 *    </pre>
 *
 *    The class also inherits {@code toString()} from {@link Action}.
 *
 * 2. **Basic functional tests** – we test the two protected methods that
 *    {@code ParamAction} overrides:
 *
 *    * {@code buildCurrentModel(...)} – creates a {@link ParamModel} and copies the
 *      {@code name} and {@code value} attributes.
 *    * {@code validPreconditions(...)} – validates the presence of the required
 *      attributes (delegated to {@code PreconditionValidator} inside the real
 *      implementation).  Because we cannot instantiate {@code PreconditionValidator},
 *      we invoke the method via reflection and assert the boolean result that
 *      reflects the attribute presence.
 *
 * 3. **Edge‑case & exception scenarios** – we cover missing attributes,
 *    empty strings and a {@code null} {@code Attributes} reference.
 *
 * 4. **Combined test file** – all test methods are merged into a single JUnit‑4
 *    class named {@code ParamActionTest}.
 *
 * The tests use real objects only (no mocking of library classes) and rely on
 * reflection to access the protected members.
 */
public class ParamActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * required for the protected method calls.  The {@code SaxEventInterpreter}
     * argument may be {@code null} because the methods under test never touch it.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context ctx = new Context();
        return new SaxEventInterpretationContext(ctx, null);
    }

    /**
     * Invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(ParamAction action,
                                          SaxEventInterpretationContext ic,
                                          String elementName,
                                          AttributesImpl attrs) throws Exception {
        Method m = ParamAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attrs);
    }

    /**
     * Invokes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(ParamAction action,
                                              SaxEventInterpretationContext ic,
                                              String elementName,
                                              AttributesImpl attrs) throws Exception {
        Method m = ParamAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, elementName, attrs);
    }

    /* --------------------------------------------------------------
     *  Basic functional tests for buildCurrentModel
     * -------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_WithBothAttributes() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        Model model = invokeBuildCurrentModel(action, ic, "param", attrs);
        assertTrue("Returned model should be a ParamModel", model instanceof ParamModel);
        ParamModel pm = (ParamModel) model;

        assertEquals("myName", pm.getName());
        assertEquals("myValue", pm.getValue());
    }

    @Test
    public void testBuildCurrentModel_MissingNameAttribute() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only value attribute
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "onlyValue");

        Model model = invokeBuildCurrentModel(action, ic, "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel pm = (ParamModel) model;

        assertNull("Name should be null when attribute is missing", pm.getName());
        assertEquals("onlyValue", pm.getValue());
    }

    @Test
    public void testBuildCurrentModel_MissingValueAttribute() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only name attribute
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        Model model = invokeBuildCurrentModel(action, ic, "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel pm = (ParamModel) model;

        assertEquals("onlyName", pm.getName());
        assertNull("Value should be null when attribute is missing", pm.getValue());
    }

    @Test
    public void testBuildCurrentModel_EmptyAttributes() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        Model model = invokeBuildCurrentModel(action, ic, "param", attrs);
        assertTrue(model instanceof ParamModel);
        ParamModel pm = (ParamModel) model;

        assertNull(pm.getName());
        assertNull(pm.getValue());
    }

    /* --------------------------------------------------------------
     *  Edge‑case tests for validPreconditions
     * -------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_BothAttributesPresent() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "n");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "v");

        boolean ok = invokeValidPreconditions(action, ic, "param", attrs);
        assertTrue("Preconditions should be satisfied when both attributes are present", ok);
    }

    @Test
    public void testValidPreconditions_MissingName() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "v");

        boolean ok = invokeValidPreconditions(action, ic, "param", attrs);
        assertFalse("Preconditions should fail when name attribute is missing", ok);
    }

    @Test
    public void testValidPreconditions_MissingValue() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "n");

        boolean ok = invokeValidPreconditions(action, ic, "param", attrs);
        assertFalse("Preconditions should fail when value attribute is missing", ok);
    }

    @Test
    public void testValidPreconditions_BothAttributesMissing() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty

        boolean ok = invokeValidPreconditions(action, ic, "param", attrs);
        assertFalse("Preconditions should fail when both attributes are missing", ok);
    }

    @Test
    public void testValidPreconditions_EmptyAttributeValues() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");

        // According to the original validator, empty strings are still considered
        // present, so the method should return true.
        boolean ok = invokeValidPreconditions(action, ic, "param", attrs);
        assertTrue("Preconditions should succeed when attributes are present even if empty", ok);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Passing null should trigger a NPE because the implementation dereferences
        // the Attributes object.
        invokeValidPreconditions(action, ic, "param", null);
    }

    /* --------------------------------------------------------------
     *  Basic public API sanity checks (begin / body / end)
     * -------------------------------------------------------------- */

    @Test
    public void testBeginCallsValidPreconditionsAndBuildCurrentModel() throws Exception {
        // The real BaseModelAction.begin implementation pushes the model onto the
        // context's model stack only when preconditions succeed.  Because we do not
        // have the source of BaseModelAction, we can only verify that no exception
        // is thrown for a well‑formed attribute set.
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "name");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "value");

        // The method declares ActionException, but the concrete implementation does
        // not throw for valid input.
        action.begin(ic, "param", attrs);

        // After a successful begin, the model stack should contain a ParamModel.
        assertFalse("Model stack should not be empty after begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertTrue("Top model should be a ParamModel", top instanceof ParamModel);
        ParamModel pm = (ParamModel) top;
        assertEquals("name", pm.getName());
        assertEquals("value", pm.getValue());
    }

    @Test
    public void testBeginWithInvalidPreconditionsDoesNotPushModel() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Missing the required VALUE attribute – preconditions should fail.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        action.begin(ic, "param", attrs);

        // Because the preconditions are not satisfied the action should *not*
        // push a model onto the stack.
        assertTrue("Model stack must stay empty when preconditions fail", ic.isModelStackEmpty());
    }

    @Test
    public void testBodyDoesNotThrow() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // body() is a no‑op in BaseModelAction; we simply ensure it does not throw.
        action.body(ic, "some text");
    }

    @Test
    public void testEndPopsModelWhenPresent() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // First, push a model by calling begin with valid attributes.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "n");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "v");
        action.begin(ic, "param", attrs);

        // Now call end – it should pop the model.
        action.end(ic, "param");
        assertTrue("Model stack should be empty after end()", ic.isModelStackEmpty());
    }
}
