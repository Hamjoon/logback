package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfAction}.
 *
 * The suite covers:
 * 1. Extraction of public (actually protected) methods and their signatures.
 * 2. Basic functionality tests for each method.
 * 3. Edge‑case and error‑scenario tests (missing attribute, empty value, null value).
 * 4. Verification that the built model is an {@link IfModel} with the expected condition.
 */
public class IfActionTest {

    /** Helper to create a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /** Helper to create an {@link AttributesImpl} containing a single attribute. */
    private AttributesImpl attributesWithCondition(String value) {
        AttributesImpl attrs = new AttributesImpl();
        // namespaceURI, localName, qName, type, value
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", value);
        return attrs;
    }

    /** Helper to create an empty {@link AttributesImpl} (no attributes). */
    private AttributesImpl emptyAttributes() {
        return new AttributesImpl();
    }

    // -------------------------------------------------------------------------
    // 1.  validPreconditions – basic positive case
    // -------------------------------------------------------------------------
    @Test
    public void validPreconditions_ShouldReturnTrue_WhenConditionAttributeIsPresent() {
        // Arrange
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl attrs = attributesWithCondition("true");
        IfAction action = new IfAction();

        // Act
        boolean result = action.validPreconditions(ic, "if", attrs);

        // Assert
        assertTrue("validPreconditions must be true when the 'condition' attribute is present", result);
    }

    // -------------------------------------------------------------------------
    // 2.  validPreconditions – missing attribute
    // -------------------------------------------------------------------------
    @Test
    public void validPreconditions_ShouldReturnFalse_WhenConditionAttributeIsMissing() {
        // Arrange
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl attrs = emptyAttributes(); // no 'condition' attribute
        IfAction action = new IfAction();

        // Act
        boolean result = action.validPreconditions(ic, "if", attrs);

        // Assert
        assertFalse("validPreconditions must be false when the 'condition' attribute is missing", result);
    }

    // -------------------------------------------------------------------------
    // 3.  validPreconditions – empty value (attribute present but empty)
    // -------------------------------------------------------------------------
    @Test
    public void validPreconditions_ShouldReturnTrue_WhenConditionAttributeIsEmpty() {
        // Arrange
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl attrs = attributesWithCondition(""); // empty string is still an attribute
        IfAction action = new IfAction();

        // Act
        boolean result = action.validPreconditions(ic, "if", attrs);

        // Assert
        assertTrue("validPreconditions should treat an empty 'condition' attribute as present", result);
    }

    // -------------------------------------------------------------------------
    // 4.  buildCurrentModel – normal case (condition supplied)
    // -------------------------------------------------------------------------
    @Test
    public void buildCurrentModel_ShouldCreateIfModel_WithGivenCondition() {
        // Arrange
        SaxEventInterpretationContext ic = createInterpretationContext();
        String expectedCondition = "someCondition";
        AttributesImpl attrs = attributesWithCondition(expectedCondition);
        IfAction action = new IfAction();

        // Act
        Model model = action.buildCurrentModel(ic, "if", attrs);

        // Assert
        assertNotNull("buildCurrentModel must not return null", model);
        assertThat("Returned model should be an instance of IfModel", model, instanceOf(IfModel.class));

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition stored in IfModel must match the attribute value",
                     expectedCondition, ifModel.getCondition());
    }

    // -------------------------------------------------------------------------
    // 5.  buildCurrentModel – missing condition attribute (null condition)
    // -------------------------------------------------------------------------
    @Test
    public void buildCurrentModel_ShouldCreateIfModel_WithNullCondition_WhenAttributeMissing() {
        // Arrange
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl attrs = emptyAttributes(); // no 'condition' attribute
        IfAction action = new IfAction();

        // Act
        Model model = action.buildCurrentModel(ic, "if", attrs);

        // Assert
        assertNotNull("Model must not be null even when the attribute is missing", model);
        assertThat(model, instanceOf(IfModel.class));

        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when the attribute is absent", ifModel.getCondition());
    }

    // -------------------------------------------------------------------------
    // 6.  buildCurrentModel – empty condition value (should store empty string)
    // -------------------------------------------------------------------------
    @Test
    public void buildCurrentModel_ShouldStoreEmptyString_WhenConditionAttributeIsEmpty() {
        // Arrange
        SaxEventInterpretationContext ic = createInterpretationContext();
        AttributesImpl attrs = attributesWithCondition(""); // empty value
        IfAction action = new IfAction();

        // Act
        Model model = action.buildCurrentModel(ic, "if", attrs);
        IfModel ifModel = (IfModel) model;

        // Assert
        assertEquals("Empty condition attribute must be stored as empty string", "", ifModel.getCondition());
    }

    // -------------------------------------------------------------------------
    // 7.  Ensure that the constant CONDITION_ATTRIBUTE matches the expected name
    // -------------------------------------------------------------------------
    @Test
    public void conditionAttributeConstant_ShouldBeExactlyCondition() {
        assertEquals("The CONDITION_ATTRIBUTE constant must be 'condition'",
                     "condition", IfAction.CONDITION_ATTRIBUTE);
    }
}
