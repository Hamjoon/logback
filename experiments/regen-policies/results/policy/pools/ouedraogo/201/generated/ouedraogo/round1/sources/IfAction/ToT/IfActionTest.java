package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class IfActionTest {

    /**
     * Minimal stub for {@link SaxEventInterpreter}. The real interface
     * contains many methods but for the purpose of these tests the
     * implementation can be empty – the {@link IfAction} does not
     * interact with the interpreter.
     */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No‑op implementation – all methods are defaulted.
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} with a dummy
     * {@link SaxEventInterpreter}. The {@code Context} argument is not used
     * by {@code IfAction}, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, new DummySaxEventInterpreter());
    }

    /**
     * Helper to build an {@link AttributesImpl} containing a single
     * attribute {@code name}= {@code value}. If {@code value} is {@code null}
     * the attribute is omitted – this mirrors the behaviour of an XML
     * parser when an attribute is absent.
     */
    private AttributesImpl attributes(String name, String value) {
        AttributesImpl attrs = new AttributesImpl();
        if (value != null) {
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    /* --------------------------------------------------------------------
     * validPreconditions() – positive scenario
     * --------------------------------------------------------------------
     */
    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributePresent() {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes(IfAction.CONDITION_ATTRIBUTE, "someCondition");

        // Act
        boolean result = action.validPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("Preconditions should be valid when the 'condition' attribute is present", result);
    }

    /* --------------------------------------------------------------------
     * validPreconditions() – missing attribute
     * --------------------------------------------------------------------
     */
    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeMissing() {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes("dummy", "value"); // no "condition"

        // Act
        boolean result = action.validPreconditions(ctx, "if", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when the 'condition' attribute is absent", result);
    }

    /* --------------------------------------------------------------------
     * validPreconditions() – empty value (attribute present but empty)
     * --------------------------------------------------------------------
     */
    @Test
    public void validPreconditions_acceptsEmptyConditionValue() {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes(IfAction.CONDITION_ATTRIBUTE, "");

        // Act
        boolean result = action.validPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("Preconditions should be valid when the 'condition' attribute is present even if its value is empty", result);
    }

    /* --------------------------------------------------------------------
     * buildCurrentModel() – normal case
     * --------------------------------------------------------------------
     */
    @Test
    public void buildCurrentModel_createsIfModelWithCorrectCondition() {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String expectedCondition = "env == 'prod'";
        AttributesImpl attrs = attributes(IfAction.CONDITION_ATTRIBUTE, expectedCondition);

        // Act
        Model model = action.buildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition stored in IfModel must match the attribute value",
                expectedCondition, ifModel.getCondition());
    }

    /* --------------------------------------------------------------------
     * buildCurrentModel() – missing condition attribute (should result in null condition)
     * --------------------------------------------------------------------
     */
    @Test
    public void buildCurrentModel_handlesMissingConditionAttributeGracefully() {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes("someOther", "value"); // no "condition"

        // Act
        Model model = action.buildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model must still be created even when condition attribute is missing", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when the attribute is absent", ifModel.getCondition());
    }

    /* --------------------------------------------------------------------
     * buildCurrentModel() – empty condition value
     * --------------------------------------------------------------------
     */
    @Test
    public void buildCurrentModel_preservesEmptyConditionValue() {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes(IfAction.CONDITION_ATTRIBUTE, "");

        // Act
        Model model = action.buildCurrentModel(ctx, "if", attrs);
        IfModel ifModel = (IfModel) model;

        // Assert
        assertEquals("Empty condition attribute should be stored as an empty string", "", ifModel.getCondition());
    }

    /* --------------------------------------------------------------------
     * Integration test – ensure that begin() uses the same validation logic
     * --------------------------------------------------------------------
     *
     * While the assignment focuses on the two protected methods, it is
     * useful to verify that the public entry point `begin` respects the
     * pre‑condition check and pushes the created model onto the context
     * stack when the check succeeds.
     */
    @Test
    public void begin_pushesModelWhenPreconditionsPass() throws Exception {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes(IfAction.CONDITION_ATTRIBUTE, "x > 0");

        // Act
        action.begin(ctx, "if", attrs);

        // Assert
        assertFalse("Model stack must not be empty after a successful begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue("Top of the stack must be an IfModel", top instanceof IfModel);
        assertEquals("Condition must be propagated to the model", "x > 0", ((IfModel) top).getCondition());
    }

    /* --------------------------------------------------------------------
     * Integration test – begin() should not push a model when preconditions fail
     * --------------------------------------------------------------------
     */
    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        // Arrange
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = attributes("irrelevant", "value"); // missing condition

        // Act
        action.begin(ctx, "if", attrs);

        // Assert
        assertTrue("Model stack must remain empty when preconditions are not met", ctx.isModelStackEmpty());
    }
}
