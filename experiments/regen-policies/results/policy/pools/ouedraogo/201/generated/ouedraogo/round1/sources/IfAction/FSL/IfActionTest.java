package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class IfActionTest {

    /**
     * Helper method to create an {@link AttributesImpl} containing the
     * {@code condition} attribute with the supplied value.
     */
    private AttributesImpl attributesWithCondition(String value) {
        AttributesImpl attrs = new AttributesImpl();
        // Parameters: uri, localName, qName, type, value
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", value);
        return attrs;
    }

    /**
     * Helper method to create an {@link AttributesImpl} that does NOT contain
     * the {@code condition} attribute.
     */
    private AttributesImpl attributesWithoutCondition() {
        return new AttributesImpl(); // empty attribute list
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because the tests for {@code IfAction} do not depend on them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributeIsPresent() {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributesWithCondition("someCondition");

        // The method is protected, but we are in the same package, so we can call it directly.
        boolean result = action.validPreconditions(ctx, "if", attrs);

        assertTrue("validPreconditions should be true when the 'condition' attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeIsMissing() {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributesWithoutCondition();

        boolean result = action.validPreconditions(ctx, "if", attrs);

        assertFalse("validPreconditions should be false when the 'condition' attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_createsIfModelWithProvidedCondition() {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String expectedCondition = "environment == 'prod'";
        AttributesImpl attrs = attributesWithCondition(expectedCondition);

        Model model = action.buildCurrentModel(ctx, "if", attrs);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The returned model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("The condition stored in the IfModel must match the attribute value",
                expectedCondition, ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_createsIfModelWithNullConditionWhenAttributeMissing() {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributesWithoutCondition();

        Model model = action.buildCurrentModel(ctx, "if", attrs);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The returned model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertNull("When the 'condition' attribute is missing, the condition in IfModel must be null",
                ifModel.getCondition());
    }

    @Test
    public void integration_beginCallsValidPreconditionsAndPushesModel() throws Exception {
        // This test exercises the public {@code begin} method inherited from BaseModelAction.
        // It verifies that when preconditions are satisfied, the created model is pushed onto
        // the interpretation context's model stack.

        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributesWithCondition("true");

        // Ensure the model stack is initially empty
        assertTrue("Model stack should be empty before begin()", ctx.isModelStackEmpty());

        // Call the public begin method (throws ActionException in the signature)
        action.begin(ctx, "if", attrs);

        // After a successful begin, the stack must contain exactly one model, which is an IfModel
        assertFalse("Model stack should contain a model after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue("Top of the stack must be an IfModel", top instanceof IfModel);
        assertEquals("Condition should be stored in the model", "true", ((IfModel) top).getCondition());
    }

    @Test
    public void integration_beginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributesWithoutCondition(); // missing required attribute

        // Precondition failure must prevent model creation/push
        action.begin(ctx, "if", attrs);

        assertTrue("Model stack must remain empty when preconditions are not met", ctx.isModelStackEmpty());
    }
}
