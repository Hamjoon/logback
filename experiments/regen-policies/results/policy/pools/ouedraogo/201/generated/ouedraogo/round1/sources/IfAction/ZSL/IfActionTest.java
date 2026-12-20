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
     * Helper subclass that makes the protected methods of {@link IfAction}
     * public so they can be invoked directly from the test cases.
     */
    private static class TestableIfAction extends IfAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name, AttributesImpl attrs) {
            // delegate to the original protected implementation
            return super.validPreconditions(ic, name, attrs);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name, AttributesImpl attrs) {
            // delegate to the original protected implementation
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The
     * constructor of {@code SaxEventInterpretationContext} accepts a
     * {@code Context} and a {@code SaxEventInterpreter}.  For the purpose
     * of these tests neither is needed, therefore {@code null} is passed.
     *
     * @return a new, empty interpretation context
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributeIsPresent() {
        // arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "someCondition");

        // act
        boolean result = action.validPreconditions(ic, "if", attrs);

        // assert
        assertTrue("validPreconditions should be true when the 'condition' attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeIsMissing() {
        // arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No attributes at all
        AttributesImpl attrs = new AttributesImpl();

        // act
        boolean result = action.validPreconditions(ic, "if", attrs);

        // assert
        assertFalse("validPreconditions should be false when the 'condition' attribute is missing", result);
    }

    @Test
    public void buildCurrentModelCreatesIfModelWithCorrectCondition() {
        // arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        String expectedCondition = "user == 'admin'";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", expectedCondition);

        // act
        Model model = action.buildCurrentModel(ic, "if", attrs);

        // assert
        assertNotNull("buildCurrentModel should never return null", model);
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition stored in IfModel must match the attribute value",
                expectedCondition, ifModel.getCondition());
    }

    @Test
    public void buildCurrentModelHandlesEmptyConditionValue() {
        // arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // condition attribute present but empty
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "");

        // act
        Model model = action.buildCurrentModel(ic, "if", attrs);

        // assert
        assertNotNull("Model should not be null even when condition value is empty", model);
        assertTrue("Model must be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Empty condition string should be stored unchanged",
                "", ifModel.getCondition());
    }

    @Test
    public void validPreconditions_usesPreconditionValidatorInternals() {
        // This test verifies that the PreconditionValidator is actually consulted.
        // By providing an attribute set that lacks the required attribute we expect
        // the validator to mark the action as invalid.

        // arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // attribute set without the required "condition"
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "someOther", "CDATA", "value");

        // act
        boolean isValid = action.validPreconditions(ic, "if", attrs);

        // assert
        assertFalse("Action should be invalid when PreconditionValidator cannot find the required attribute", isValid);
    }
}
