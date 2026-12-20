package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class IfActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link IfAction}
     * visible for testing.
     */
    private static class TestableIfAction extends IfAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Public methods inherited from {@link BaseModelAction}.
     * (Only listed for completeness – they are not the focus of these tests.)
     *
     * public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     * public void body(SaxEventInterpretationContext, String) throws ActionException
     * public void end(SaxEventInterpretationContext, String) throws ActionException
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testValidPreconditionsWithConditionAttribute() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "someCondition");
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        boolean result = action.callValidPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("validPreconditions should return true when 'condition' attribute is present",
                result);
    }

    @Test
    public void testValidPreconditionsWithoutConditionAttribute() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        boolean result = action.callValidPreconditions(ctx, "if", attrs);

        // Assert
        assertFalse("validPreconditions should return false when 'condition' attribute is missing",
                result);
    }

    @Test
    public void testValidPreconditionsWithEmptyConditionValue() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", ""); // empty value
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        boolean result = action.callValidPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("validPreconditions should treat empty string as a present attribute",
                result);
    }

    @Test
    public void testBuildCurrentModelCreatesIfModelWithCondition() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "myCondition");
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Model model = action.callBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition must be set from the attribute value", "myCondition", ifModel.getCondition());
    }

    @Test
    public void testBuildCurrentModelWhenConditionMissing() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        AttributesImpl attrs = new AttributesImpl(); // no condition attribute
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Model model = action.callBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("buildCurrentModel must not return null even if attribute is missing", model);
        assertTrue("Returned model should still be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    // -----------------------------------------------------------------
    // Additional edge‑case tests
    // -----------------------------------------------------------------

    @Test
    public void testValidPreconditionsWithNullAttributes() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act & Assert
        try {
            action.callValidPreconditions(ctx, "if", null);
            fail("Calling validPreconditions with null Attributes should throw a NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }

    @Test
    public void testBuildCurrentModelWithNullAttributes() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act & Assert
        try {
            action.callBuildCurrentModel(ctx, "if", null);
            fail("Calling buildCurrentModel with null Attributes should throw a NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }

    @Test
    public void testBuildCurrentModelReturnsDistinctInstances() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond1");
        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond2");
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Model model1 = action.callBuildCurrentModel(ctx, "if", attrs1);
        Model model2 = action.callBuildCurrentModel(ctx, "if", attrs2);

        // Assert
        assertNotSame("Each call to buildCurrentModel should return a new Model instance", model1, model2);
        assertEquals("First model should contain first condition", "cond1", ((IfModel) model1).getCondition());
        assertEquals("Second model should contain second condition", "cond2", ((IfModel) model2).getCondition());
    }
}
