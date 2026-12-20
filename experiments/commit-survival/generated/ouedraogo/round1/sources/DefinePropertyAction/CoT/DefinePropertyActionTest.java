package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link DefinePropertyAction}.
 *
 * <p>
 * The test suite is built in three logical parts:
 * </p>
 * <ol>
 *   <li>Listing of the public API of {@code DefinePropertyAction} (inherited from {@code BaseModelAction}).</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case / exception tests that target the protected methods {@code buildCurrentModel}
 *       and {@code validPreconditions} (the latter is exercised indirectly via {@code begin}).</li>
 * </ol>
 *
 * <p>
 * All tests use only the classes, constructors and methods that appear in the supplied source
 * snippets or in the public API tables that accompany the exercise.  No external mocking
 * frameworks are used – the only objects that are created are concrete instances made
 * through the documented constructors.
 * </p>
 */
public class DefinePropertyActionTest {

    /* --------------------------------------------------------------
     * 1. PUBLIC METHOD SIGNATURES (inherited from BaseModelAction)
     * --------------------------------------------------------------
     *
     * public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                   String name,
     *                   Attributes attributes) throws ActionException
     *
     * public void body(SaxEventInterpretationContext ec,
     *                  String body) throws ActionException
     *
     * public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                 String name) throws ActionException
     *
     * (The class also inherits {@code toString()} from {@code Action}.)
     */

    /* --------------------------------------------------------------
     * 2. BASIC FUNCTIONAL TESTS FOR PUBLIC METHODS
     * -------------------------------------------------------------- */

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor of {@code SaxEventInterpretationContext} accepts a {@code Context}
     * and a {@code SaxEventInterpreter}; both may be {@code null} for the purpose of
     * these tests because the implementation under test does not dereference them
     * before the validation step.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@code begin(...)} does not throw an exception when all required
     * attributes are present.  The method internally calls {@code validPreconditions}
     * and {@code buildCurrentModel}; we are only interested in the fact that it
     * completes successfully.
     */
    @Test
    public void begin_WithAllAttributes_ShouldSucceed() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert – no exception means success
        action.begin(ic, "define", attrs);
    }

    /**
     * Verify that {@code begin(...)} propagates an {@link ActionException}
     * when pre‑conditions are not met (e.g. missing required attributes).  The
     * underlying {@code PreconditionValidator} will flag the situation and
     * {@code BaseModelAction.begin} is specified to throw {@code ActionException}
     * on validation failure.
     */
    @Test(expected = ActionException.class)
    public void begin_WithMissingAttributes_ShouldThrowActionException() throws Exception {
        // Arrange – omit the mandatory CLASS_ATTRIBUTE
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        // only name is supplied
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProperty");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act – expect ActionException
        action.begin(ic, "define", attrs);
    }

    /**
     * The {@code body(...)} method in {@code BaseModelAction} is a no‑op for
     * {@code DefinePropertyAction}.  The test simply ensures that invoking the
     * method does not raise an exception.
     */
    @Test
    public void body_WithArbitraryContent_ShouldNotThrow() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert – should complete without exception
        action.body(ic, "any body text");
    }

    /**
     * The {@code end(...)} method finalises the model handling.  For the purpose
     * of this unit test we only verify that the call completes without throwing.
     */
    @Test
    public void end_WithValidName_ShouldNotThrow() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act & Assert – should complete without exception
        action.end(ic, "define");
    }

    /* --------------------------------------------------------------
     * 3. EDGE‑CASE / EXCEPTION TESTS FOR PROTECTED METHODS
     * -------------------------------------------------------------- */

    /**
     * Utility that invokes the protected {@code buildCurrentModel(...)} method
     * via reflection, returning the resulting {@link Model}.
     */
    private Model invokeBuildCurrentModel(DefinePropertyAction action,
                                          SaxEventInterpretationContext ic,
                                          String elementName,
                                          AttributesImpl attrs) throws Exception {
        java.lang.reflect.Method m = DefinePropertyAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attrs);
    }

    /**
     * Verify that a fully populated {@code Attributes} instance results in a
     * {@link DefineModel} whose fields match the supplied values.
     */
    @Test
    public void buildCurrentModel_AllAttributesPresent_ShouldPopulateDefineModel() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        AttributesImpl attrs = new AttributesImpl();
        final String className = "com.example.Foo";
        final String name = "myProp";
        final String scope = "context";

        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", scope);

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = invokeBuildCurrentModel(action, ic, "define", attrs);

        // Assert
        assertTrue("Returned model must be an instance of DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertEquals(className, defineModel.getClassName());
        assertEquals(name, defineModel.getName());
        assertEquals(scope, defineModel.getScopeStr());
    }

    /**
     * When optional attributes are missing, the corresponding properties on
     * {@link DefineModel} should be {@code null}.  This test omits the
     * {@code SCOPE_ATTRIBUTE}.
     */
    @Test
    public void buildCurrentModel_MissingScope_ShouldSetScopeToNull() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        AttributesImpl attrs = new AttributesImpl();
        final String className = "com.example.Bar";
        final String name = "anotherProp";

        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        // scope attribute deliberately omitted

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        Model model = invokeBuildCurrentModel(action, ic, "define", attrs);

        // Assert
        assertTrue(model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;
        assertEquals(className, defineModel.getClassName());
        assertEquals(name, defineModel.getName());
        assertNull("Scope should be null when the attribute is missing", defineModel.getScopeStr());
    }

    /**
     * Passing a {@code null} {@link Attributes} reference should result in a
     * {@link NullPointerException}.  The method does not perform a defensive
     * null‑check, so the NPE is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_NullAttributes_ShouldThrowNPE() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act – NPE expected
        invokeBuildCurrentModel(action, ic, "define", null);
    }

    /**
     * Directly exercise the protected {@code validPreconditions(...)} method
     * via reflection to confirm that it returns {@code true} when both the
     * {@code class} and {@code name} attributes are present, and {@code false}
     * otherwise.  The internal {@code PreconditionValidator} is not part of the
     * supplied API, but its observable effect (the boolean result) can be
     * verified.
     */
    private boolean invokeValidPreconditions(DefinePropertyAction action,
                                              SaxEventInterpretationContext ic,
                                              String elementName,
                                              AttributesImpl attrs) throws Exception {
        java.lang.reflect.Method m = DefinePropertyAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class,
                        org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, elementName, attrs);
    }

    @Test
    public void validPreconditions_AllRequiredAttributesPresent_ShouldReturnTrue() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = invokeValidPreconditions(action, ic, "define", attrs);

        // Assert
        assertTrue("Preconditions should be satisfied when class and name are present", result);
    }

    @Test
    public void validPreconditions_MissingClassAttribute_ShouldReturnFalse() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        AttributesImpl attrs = new AttributesImpl();
        // name present, class missing
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "someName");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = invokeValidPreconditions(action, ic, "define", attrs);

        // Assert
        assertFalse("Preconditions should fail when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_MissingNameAttribute_ShouldReturnFalse() throws Exception {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        AttributesImpl attrs = new AttributesImpl();
        // class present, name missing
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");

        SaxEventInterpretationContext ic = createInterpretationContext();

        // Act
        boolean result = invokeValidPreconditions(action, ic, "define", attrs);

        // Assert
        assertFalse("Preconditions should fail when name attribute is missing", result);
    }
}
