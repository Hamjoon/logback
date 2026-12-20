package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class IfActionTest {

    /**
     * A thin subclass that makes the protected methods of {@link IfAction}
     * visible for testing.
     */
    private static class TestableIfAction extends IfAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper to create an {@link Attributes} instance containing the
     * {@code condition} attribute (or not, depending on the supplied value).
     */
    private Attributes createAttributes(String conditionValue) {
        AttributesImpl attrs = new AttributesImpl();
        if (conditionValue != null) {
            attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", conditionValue);
        }
        return attrs;
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because the tests do not rely on any context functionality.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testValidPreconditions_WithConditionAttribute_ShouldReturnTrue() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = createAttributes("someCondition");

        boolean result = action.callValidPreconditions(ctx, "if", attrs);
        assertTrue("Preconditions should be valid when 'condition' attribute is present", result);
    }

    @Test
    public void testValidPreconditions_WithoutConditionAttribute_ShouldReturnFalse() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // No condition attribute
        Attributes attrs = createAttributes(null);

        boolean result = action.callValidPreconditions(ctx, "if", attrs);
        assertFalse("Preconditions should be invalid when 'condition' attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_WithValidCondition_ShouldPopulateIfModel() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String expectedCondition = "env == 'prod'";
        Attributes attrs = createAttributes(expectedCondition);

        Model model = action.callBuildCurrentModel(ctx, "if", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be set on the IfModel", expectedCondition, ifModel.getCondition());
    }

    @Test
    public void testBuildCurrentModel_WithoutConditionAttribute_ShouldSetNullCondition() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = createAttributes(null); // missing attribute

        Model model = action.callBuildCurrentModel(ctx, "if", attrs);
        assertNotNull("Model should not be null even when attribute is missing", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    @Test
    public void testBuildCurrentModel_WithEmptyCondition_ShouldStoreEmptyString() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = createAttributes(""); // empty string

        Model model = action.callBuildCurrentModel(ctx, "if", attrs);
        assertTrue("Model should be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be the empty string", "", ifModel.getCondition());
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ShouldThrowNPE() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null for Attributes is expected to cause NPE inside the method
        action.callValidPreconditions(ctx, "if", null);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes_ShouldThrowNPE() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null for Attributes is expected to cause NPE inside the method
        action.callBuildCurrentModel(ctx, "if", null);
    }

    @Test
    public void testValidPreconditions_WithAdditionalIrrelevantAttributes_ShouldIgnoreThem() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "myCondition");
        attrs.addAttribute("", "", "someOther", "CDATA", "value"); // irrelevant attribute

        boolean result = action.callValidPreconditions(ctx, "if", attrs);
        assertTrue("Preconditions should still be valid when extra attributes are present", result);
    }

    @Test
    public void testBuildCurrentModel_WithAdditionalAttributes_ShouldOnlySetCondition() {
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond");
        attrs.addAttribute("", "", "extra", "CDATA", "extraValue");

        Model model = action.callBuildCurrentModel(ctx, "if", attrs);
        assertTrue(model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("cond", ifModel.getCondition());
        // No other state is modified by the method; we just verify condition.
    }
}
