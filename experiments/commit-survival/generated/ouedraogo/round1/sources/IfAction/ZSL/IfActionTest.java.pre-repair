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
     * A thin concrete subclass that exposes the protected methods of {@link IfAction}
     * so that they can be called from the test code.
     */
    private static class TestableIfAction extends IfAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext interpcont,
                                          String name,
                                          AttributesImpl attributes) {
            // delegate to the original protected implementation
            return super.validPreconditions(interpcont, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpcont,
                                       String name,
                                       AttributesImpl attributes) {
            // delegate to the original protected implementation
            return super.buildCurrentModel(interpcont, name, attributes);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * Both the {@link ch.qos.logback.core.Context} and {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * arguments are allowed to be {@code null} for the purpose of these tests because the
     * {@link PreconditionValidator} used inside {@code validPreconditions} does not dereference them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper that creates an {@link AttributesImpl} containing the {@code condition}
     * attribute with the supplied value.
     */
    private AttributesImpl attributesWithCondition(String conditionValue) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", conditionValue);
        return attrs;
    }

    /**
     * Helper that creates an empty {@link AttributesImpl} (no attributes).
     */
    private AttributesImpl emptyAttributes() {
        return new AttributesImpl();
    }

    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributeIsPresent() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributesWithCondition("someCondition");

        boolean result = action.validPreconditions(ctx, "if", attrs);
        assertTrue("validPreconditions should be true when the 'condition' attribute is present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeIsMissing() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = emptyAttributes();

        boolean result = action.validPreconditions(ctx, "if", attrs);
        assertFalse("validPreconditions should be false when the 'condition' attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_returnsIfModelWithCorrectCondition() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String expectedCondition = "debugEnabled";
        AttributesImpl attrs = attributesWithCondition(expectedCondition);

        Model model = action.buildCurrentModel(ctx, "if", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition stored in IfModel must match the attribute value",
                     expectedCondition, ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_handlesMissingConditionAttributeGracefully() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = emptyAttributes(); // no "condition" attribute

        Model model = action.buildCurrentModel(ctx, "if", attrs);
        assertNotNull("buildCurrentModel must not return null even when attribute is missing", model);
        assertTrue("Returned model should still be an IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertNull("IfModel.getCondition() should be null when the attribute is missing",
                   ifModel.getCondition());
    }
}
