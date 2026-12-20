package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ParamActionTest {

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(ParamAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method m = ParamAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Helper to invoke the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(ParamAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method m = ParamAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (boolean) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} required for the tests.
     * The constructor of {@code SaxEventInterpretationContext} accepts a {@link Context}
     * and a {@link SaxEventInterpreter}. Both can be instantiated with their default
     * (no‑arg) constructors for the purpose of these unit tests.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context context = new Context();                     // default context
        SaxEventInterpreter interpreter = new SaxEventInterpreter(); // default interpreter
        return new SaxEventInterpretContext(context, interpreter);
    }

    // -------------------------------------------------------------------------
    // 1.  Public method extraction (for documentation / sanity check)
    // -------------------------------------------------------------------------
    /**
     * The class under test declares the following public methods
     * (inherited from {@link BaseModelAction} and {@link Action}):
     *
     * <ul>
     *   <li>void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException</li>
     *   <li>void body(SaxEventInterpretationContext, String) throws ActionException</li>
     *   <li>void end(SaxEventInterpretationContext, String) throws ActionException</li>
     * </ul>
     *
     * <p>The two protected methods overridden by {@code ParamAction} are:</p>
     *
     * <ul>
     *   <li>protected Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)</li>
     *   <li>protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)</li>
     * </ul>
     */
    // No executable test code needed for the above documentation.

    // -------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testBuildCurrentModelCreatesParamModelWithCorrectValues() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        Model model = invokeBuildCurrentModel(action, ctx, "param", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        // The ParamModel inherits the name handling from NamedModel; we verify the value
        // because the {@code getValue} method is part of ParamModel's public API.
        assertEquals("myValue", paramModel.getValue());

        // Verify that the name attribute was stored (via reflection, because the
        // NamedModel API is not part of the supplied signatures).
        // The field name is expected to be stored in a private field called "name".
        // If the field layout changes, the test will fail, which is acceptable for
        // a strict unit test.
        java.lang.reflect.Field nameField = paramModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("myName", nameField.get(paramModel));
    }

    @Test
    public void testBuildCurrentModelHandlesMissingAttributesGracefully() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No attributes at all
        AttributesImpl emptyAttrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ctx, "param", emptyAttrs);
        assertNotNull(model);
        assertTrue(model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertNull("Value should be null when VALUE attribute is missing", paramModel.getValue());

        // Name field should also be null
        java.lang.reflect.Field nameField = paramModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull("Name should be null when NAME attribute is missing", nameField.get(paramModel));
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests for validPreconditions
    // -------------------------------------------------------------------------

    @Test
    public void testValidPreconditionsReturnsTrueWhenBothAttributesPresent() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "someValue");

        boolean result = invokeValidPreconditions(action, ctx, "param", attrs);
        assertTrue("validPreconditions should return true when both name and value are present", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenNameMissing() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only value attribute
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "someValue");

        boolean result = invokeValidPreconditions(action, ctx, "param", attrs);
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenValueMissing() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // only name attribute
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");

        boolean result = invokeValidPreconditions(action, ctx, "param", attrs);
        assertFalse("validPreconditions should return false when value attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenBothAttributesMissing() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty

        boolean result = invokeValidPreconditions(action, ctx, "param", attrs);
        assertFalse("validPreconditions should return false when both name and value are missing", result);
    }

    // -------------------------------------------------------------------------
    // 4.  Integration style test using the public begin() method
    // -------------------------------------------------------------------------

    @Test
    public void testBeginPushesParamModelWhenPreconditionsPass() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        // The begin method may throw ActionException; we let JUnit handle it.
        action.begin(ctx, "param", attrs);

        // After a successful begin, the model stack should contain a ParamModel.
        assertFalse("Model stack should not be empty after begin", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue("Top of stack should be a ParamModel", top instanceof ParamModel);
        ParamModel paramModel = (ParamModel) top;
        assertEquals("myValue", paramModel.getValue());

        java.lang.reflect.Field nameField = paramModel.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("myName", nameField.get(paramModel));
    }

    @Test
    public void testBeginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        ParamAction action = new ParamAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Missing both required attributes
        AttributesImpl attrs = new AttributesImpl();

        // The begin method should still execute without throwing, but it must not
        // push a model onto the stack because preconditions are not satisfied.
        action.begin(ctx, "param", attrs);

        assertTrue("Model stack should be empty when preconditions fail", ctx.isModelStackEmpty());
    }
}
