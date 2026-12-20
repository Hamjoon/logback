package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link DefinePropertyAction}.
 *
 * The tests cover the two protected hooks that {@code DefinePropertyAction}
 * overrides from {@link BaseModelAction}:
 *
 * <ul>
 *   <li>{@link #validPreconditions(SaxEventInterpretationContext,String,org.xml.sax.Attributes)}</li>
 *   <li>{@link #buildCurrentModel(SaxEventInterpretationContext,String,org.xml.sax.Attributes)}</li>
 * </ul>
 *
 * The tests use real library objects only – no mocks or subclassing of
 * library abstract types.  An {@code AttributesImpl} instance (from SAX) is
 * used to build the attribute set required by the action.
 */
public class DefinePropertyActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * required for the action.  The constructor permits {@code null}
     * arguments for {@code Context} and {@code SaxEventInterpreter}
     * because the tests do not exercise any functionality that depends on
     * them.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper that builds an {@link AttributesImpl} containing the three
     * attributes used by {@code DefinePropertyAction}:
     *
     * <ul>
     *   <li>{@link Action#CLASS_ATTRIBUTE}</li>
     *   <li>{@link Action#NAME_ATTRIBUTE}</li>
     *   <li>{@link Action#SCOPE_ATTRIBUTE}</li>
     * </ul>
     *
     * Any of the parameters may be {@code null} – in that case the attribute
     * is omitted from the set.
     */
    private AttributesImpl makeAttributes(String className, String name, String scope) {
        AttributesImpl attrs = new AttributesImpl();

        if (className != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        }
        if (name != null) {
            attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", name);
        }
        if (scope != null) {
            attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", scope);
        }
        return attrs;
    }

    /** -------------------------------------------------------------
     *  validPreconditions()
     *  -------------------------------------------------------------
     */

    @Test
    public void validPreconditions_returnsTrueWhenClassAndNamePresent() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        AttributesImpl attrs = makeAttributes("com.example.Foo", "myProp", null);

        // The method is protected – we access it via reflection.
        boolean result = (Boolean) DefinePropertyAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class)
                .invoke(action, ic, "define", attrs);

        assertTrue("Preconditions should be satisfied when both class and name are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassMissing() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // name present, class absent
        AttributesImpl attrs = makeAttributes(null, "myProp", null);

        boolean result = (Boolean) DefinePropertyAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class)
                .invoke(action, ic, "define", attrs);

        assertFalse("Preconditions must fail when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameMissing() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // class present, name absent
        AttributesImpl attrs = makeAttributes("com.example.Foo", null, null);

        boolean result = (Boolean) DefinePropertyAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class)
                .invoke(action, ic, "define", attrs);

        assertFalse("Preconditions must fail when the name attribute is missing", result);
    }

    /** -------------------------------------------------------------
     *  buildCurrentModel()
     *  -------------------------------------------------------------
     */

    @Test
    public void buildCurrentModel_populatesAllFields() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        String expectedClass = "com.example.Foo";
        String expectedName = "myProp";
        String expectedScope = "context";

        AttributesImpl attrs = makeAttributes(expectedClass, expectedName, expectedScope);

        Model model = (Model) DefinePropertyAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class)
                .invoke(action, ic, "define", attrs);

        assertTrue("The returned model must be a DefineModel", model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        // The following getters are defined in the superclass hierarchy
        // (NamedComponentModel). They are part of the public API of the
        // Logback model package, therefore we are allowed to call them.
        assertEquals("Class name should be taken from the CLASS attribute",
                expectedClass, defineModel.getClassName());
        assertEquals("Name should be taken from the NAME attribute",
                expectedName, defineModel.getName());
        assertEquals("Scope string should be taken from the SCOPE attribute",
                expectedScope, defineModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_allowsMissingScope() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        String expectedClass = "com.example.Bar";
        String expectedName = "anotherProp";

        // No scope attribute supplied
        AttributesImpl attrs = makeAttributes(expectedClass, expectedName, null);

        Model model = (Model) DefinePropertyAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class)
                .invoke(action, ic, "define", attrs);

        assertTrue(model instanceof DefineModel);
        DefineModel defineModel = (DefineModel) model;

        assertEquals(expectedClass, defineModel.getClassName());
        assertEquals(expectedName, defineModel.getName());
        assertNull("Scope string should be null when the SCOPE attribute is absent",
                defineModel.getScopeStr());
    }

    /** -------------------------------------------------------------
     *  Integration sanity check – begin() uses the two hooks above.
     *  -------------------------------------------------------------
     *
     *  The {@code begin} method of {@link BaseModelAction} (the superclass)
     *  first calls {@code validPreconditions} and, if they succeed, pushes the
     *  model created by {@code buildCurrentModel} onto the interpretation
     *  context's model stack.  This test verifies that contract without
     *  relying on any internal details of {@code BaseModelAction}.
     */
    @Test
    public void begin_pushesDefineModelWhenPreconditionsAreMet() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        AttributesImpl attrs = makeAttributes("com.example.Baz", "bazProp", "system");

        // Call the public begin() method – it will internally use the two
        // protected hooks we have already tested.
        action.begin(ic, "define", attrs);

        // After a successful begin() the model stack must contain exactly
        // one element: the DefineModel we built.
        assertFalse("Model stack must not be empty after begin()", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertTrue("Top of the stack must be a DefineModel", top instanceof DefineModel);
        DefineModel dm = (DefineModel) top;

        assertEquals("com.example.Baz", dm.getClassName());
        assertEquals("bazProp", dm.getName());
        assertEquals("system", dm.getScopeStr());

        // Clean up for good measure
        ic.popModel();
        assertTrue("Model stack must be empty after pop", ic.isModelStackEmpty());
    }

    /** -------------------------------------------------------------
     *  Negative integration – begin() should not push a model when
     *  preconditions fail.
     *  -------------------------------------------------------------
     */
    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // Missing the mandatory CLASS attribute
        AttributesImpl attrs = makeAttributes(null, "missingClass", null);

        action.begin(ic, "define", attrs);

        assertTrue("Model stack must stay empty when preconditions are not satisfied",
                ic.isModelStackEmpty());
    }
}
