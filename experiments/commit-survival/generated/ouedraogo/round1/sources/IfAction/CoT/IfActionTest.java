package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class IfActionTest {

    /** 
     * Helper subclass that makes the protected methods of {@link IfAction}
     * accessible for testing.
     */
    private static class TestableIfAction extends IfAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /** Utility method to create a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Context has a public no‑arg constructor; SaxEventInterpreter can be null for our tests.
        Context context = new Context();
        return new SaxEventInterpretationContext(context, (SaxEventInterpreter) null);
    }

    /** Utility method to build an {@link Attributes} instance with the given condition value. */
    private Attributes createAttributes(String conditionValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (conditionValue != null) {
            // (uri, localName, qName, type, value)
            attrs.addAttribute("", IfAction.CONDITION_ATTRIBUTE,
                    IfAction.CONDITION_ATTRIBUTE, "CDATA", conditionValue);
        }
        return attrs;
    }

    // ----------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // ----------------------------------------------------------------------

    @Test
    public void validPreconditions_shouldReturnTrueWhenConditionAttributeIsPresent() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes attrs = createAttributes("someCondition");

        boolean result = action.callValidPreconditions(ic, "if", attrs);
        assertTrue("Preconditions must be valid when 'condition' attribute is present", result);
    }

    @Test
    public void validPreconditions_shouldReturnFalseWhenConditionAttributeIsMissing() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // No condition attribute at all
        Attributes attrs = new AttributesImpl();

        boolean result = action.callValidPreconditions(ic, "if", attrs);
        assertFalse("Preconditions must be invalid when 'condition' attribute is missing", result);
    }

    @Test
    public void validPreconditions_shouldReturnTrueWhenConditionAttributeIsEmptyString() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // Empty string is still an attribute, therefore generic validation passes.
        Attributes attrs = createAttributes("");

        boolean result = action.callValidPreconditions(ic, "if", attrs);
        assertTrue("Preconditions should be valid when 'condition' attribute is present even if empty", result);
    }

    // ----------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // ----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_shouldCreateIfModelWithProvidedCondition() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        String expectedCondition = "isProduction";
        Attributes attrs = createAttributes(expectedCondition);

        Model model = action.callBuildCurrentModel(ic, "if", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition must be stored unchanged", expectedCondition, ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_shouldCreateIfModelWithNullConditionWhenAttributeMissing() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // No 'condition' attribute at all
        Attributes attrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(ic, "if", attrs);
        assertNotNull("Model must not be null even when condition attribute is missing", model);
        assertTrue("Model must be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_shouldAllowEmptyConditionString() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes attrs = createAttributes(""); // empty string

        Model model = action.callBuildCurrentModel(ic, "if", attrs);
        assertNotNull("Model must not be null for empty condition", model);
        assertTrue("Model must be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be the empty string when attribute value is empty",
                "", ifModel.getCondition());
    }

    // ----------------------------------------------------------------------
    // Integration‑style test: using the public begin(...) method which
    // internally calls the two protected methods.
    // ----------------------------------------------------------------------

    @Test
    public void begin_shouldPushIfModelWhenPreconditionsAreValid() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes attrs = createAttributes("true");

        // The begin method will first validate preconditions (which should succeed)
        // and then build the model and push it onto the context stack.
        action.begin(ic, "if", attrs);

        // After begin, the model stack must contain exactly one model – the IfModel we built.
        assertFalse("Model stack should not be empty after begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertTrue("Top model must be an IfModel", top instanceof IfModel);
        IfModel ifModel = (IfModel) top;
        assertEquals("Condition stored in the model must match the attribute value",
                "true", ifModel.getCondition());
    }

    @Test
    public void begin_shouldNotPushModelWhenPreconditionsAreInvalid() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        // No condition attribute → precondition invalid
        Attributes attrs = new AttributesImpl();

        action.begin(ic, "if", attrs);

        // The model stack must remain empty because the precondition failed.
        assertTrue("Model stack must be empty when preconditions are invalid", ic.isModelStackEmpty());
    }
}
