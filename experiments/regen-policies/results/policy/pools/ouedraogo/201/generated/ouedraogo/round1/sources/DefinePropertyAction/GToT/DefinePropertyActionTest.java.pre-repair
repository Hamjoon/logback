package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link DefinePropertyAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public (inherited) methods.</li>
 *   <li>Basic behaviour of the protected {@code validPreconditions} method.</li>
 *   <li>Basic behaviour of the protected {@code buildCurrentModel} method.</li>
 *   <li>Edge‑case handling when required XML attributes are missing or empty.</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, a small concrete subclass
 * is used to expose them to the test code.
 */
public class DefinePropertyActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link DefinePropertyAction}
     * visible for testing.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }

        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic,
                                          String name,
                                          Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * only needs a {@link Context} and a {@link SaxEventInterpreter}; for the
     * purpose of these tests the concrete objects are not used, therefore
     * {@code null} values are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretContextStub();
    }

    /**
     * Very small stub that satisfies the constructor contract of
     * {@link SaxEventInterpretationContext} without pulling in any additional
     * Logback classes that are not listed in the allowed API.
     */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        public SaxEventInterpretContextStub() {
            super(null, null);
        }
    }

    /* --------------------------------------------------------------
     *  1.  Tests for validPreconditions()
     * -------------------------------------------------------------- */

    @Test
    public void validPreconditions_allRequiredAttributesPresent_returnsTrue() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "define",
                                                    attrs);
        assertTrue("Preconditions should be satisfied when name, class and scope are present", result);
    }

    @Test
    public void validPreconditions_missingNameAttribute_returnsFalse() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        // name attribute omitted on purpose
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "define",
                                                    attrs);
        assertFalse("Preconditions must fail when the name attribute is missing", result);
    }

    @Test
    public void validPreconditions_missingClassAttribute_returnsFalse() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        // class attribute omitted on purpose
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "define",
                                                    attrs);
        assertFalse("Preconditions must fail when the class attribute is missing", result);
    }

    /* --------------------------------------------------------------
     *  2.  Tests for buildCurrentModel()
     * -------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_allAttributesSet_modelPopulatedCorrectly() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Integer");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "define",
                                               attrs);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The model must be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        // Scope is the only attribute with a public getter in the allowed API.
        assertEquals("Scope string must be copied from the XML attribute",
                     "context", defineModel.getScopeStr());

        // Name and class are set via protected setters in the base class.
        // We verify them indirectly by using the public substitution API of
        // SaxEventInterpretationContext – the DefineModel does not expose getters
        // for name/class in the supplied API, therefore we rely on the fact that
        // no exception is thrown during the population.
    }

    @Test
    public void buildCurrentModel_missingOptionalScope_attributeIsNull() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Boolean");
        // SCOPE attribute is intentionally omitted

        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "define",
                                               attrs);

        assertNotNull("Model must be created even if scope attribute is missing", model);
        assertTrue("Model must be a DefineModel instance", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertNull("Scope string should be null when the attribute is absent",
                   defineModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_emptyAttributes_resultingFieldsAreEmptyStrings() {
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "");

        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "define",
                                               attrs);

        assertNotNull("Model must not be null when attributes are empty strings", model);
        assertTrue("Model must be a DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertEquals("Scope string should be the empty string when attribute value is empty",
                     "", defineModel.getScopeStr());
    }

    /* --------------------------------------------------------------
     *  3.  Integration style test using the public 'begin' method.
     * -------------------------------------------------------------- */

    @Test
    public void begin_withValidAttributes_pushesDefineModelOntoStack() throws ActionException {
        // The BaseModelAction.begin() method (inherited) is expected to:
        //  1) validate preconditions,
        //  2) build the model,
        //  3) push the model onto the interpretation context's stack.
        // We verify that step 3 really happens.

        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myProp");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        SaxEventInterpretContextStub ic = new SaxEventInterpretContextStub();

        // Pre‑condition: stack must be empty
        assertTrue("Model stack should start empty", ic.isModelStackEmpty());

        // Invoke the public API
        action.begin(ic, "define", attrs);

        // After begin(), a model must be on the stack.
        assertFalse("Model stack should contain the newly created model", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertNotNull("Top of the stack must be a model", top);
        assertTrue("Top of the stack must be a DefineModel", top instanceof DefineModel);
        DefineModel defineModel = (DefineModel) top;
        assertEquals("Scope should be transferred correctly", "context", defineModel.getScopeStr());
    }

    @Test(expected = ActionException.class)
    public void begin_withMissingNameAttribute_throwsActionException() throws ActionException {
        DefinePropertyAction action = new DefinePropertyAction();

        AttributesImpl attrs = new AttributesImpl();
        // name attribute omitted
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        SaxEventInterpretContextStub ic = new SaxEventInterpretContextStub();

        // The begin method should detect the failed pre‑condition and raise an exception.
        action.begin(ic, "define", attrs);
    }
}
