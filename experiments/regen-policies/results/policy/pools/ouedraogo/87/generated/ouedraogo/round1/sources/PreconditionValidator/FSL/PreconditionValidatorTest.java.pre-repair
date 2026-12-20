package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /**
     * Helper method to create a validator instance with the given {@link AttributesImpl}.
     */
    private PreconditionValidator createValidator(AttributesImpl attrs) {
        // ContextAwareBase is a concrete implementation of ContextAware.
        ContextAwareBase origin = new ContextAwareBase();
        // SaxEventInterpretationContext can be instantiated with null context and interpreter
        // for the purpose of these tests – line number handling is not exercised directly.
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(null, null);
        return new PreconditionValidator(origin, seic, "testTag", attrs);
    }

    @Test
    public void testValidateZeroAttributes_WithNullAttributes_ShouldRemainValid() {
        PreconditionValidator validator = new PreconditionValidator(
                new ContextAwareBase(),
                new SaxEventInterpretationContext(null, null),
                "testTag",
                null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithEmptyAttributes_ShouldRemainValid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes added
        PreconditionValidator validator = createValidator(attrs);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when there are no attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonZeroAttributes_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "value");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator should become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_VariousScenarios() {
        AttributesImpl attrs = new AttributesImpl();
        // attribute with null value (not present)
        attrs.addAttribute("", "missing", "missing", "CDATA", null);
        // attribute with empty string
        attrs.addAttribute("", "empty", "empty", "CDATA", "");
        // attribute with only spaces
        attrs.addAttribute("", "spaces", "spaces", "CDATA", "   ");
        // attribute with a proper value
        attrs.addAttribute("", "valid", "valid", "CDATA", "someValue");

        PreconditionValidator validator = createValidator(attrs);

        assertTrue("Null value should be considered invalid",
                validator.isInvalidAttribute("missing"));
        assertTrue("Empty string should be considered invalid",
                validator.isInvalidAttribute("empty"));
        assertTrue("All‑spaces string should be considered invalid",
                validator.isInvalidAttribute("spaces"));
        assertFalse("Non‑empty, non‑space value should be valid",
                validator.isInvalidAttribute("valid"));
    }

    @Test
    public void testValidateGivenAttribute_MissingAttribute_ShouldMarkInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute("someAttribute");
        assertFalse("Validator should be invalid after missing required attribute", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_PresentAttribute_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "value");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute("present");
        assertTrue("Validator should stay valid when attribute is present", validator.isValid());
    }

    @Test
    public void testConvenienceMethods_DelegateToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        // Only provide 'class' attribute – other required attributes are missing.
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");
        PreconditionValidator validator = createValidator(attrs);

        // validateClassAttribute should succeed (attribute present)
        validator.validateClassAttribute();
        assertTrue("Class attribute present – validator should stay valid", validator.isValid());

        // validateNameAttribute is missing – should flip validity to false
        validator.validateNameAttribute();
        assertFalse("Missing name attribute – validator should become invalid", validator.isValid());
    }

    @Test
    public void testValidateValueAndRefAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        // Provide both VALUE_ATTR and REF_ATTRIBUTE
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "val");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "ref");

        PreconditionValidator validator = createValidator(attrs);
        validator.validateValueAttribute()
                 .validateRefAttribute();

        assertTrue("Both value and ref attributes are present – validator should be valid", validator.isValid());
    }

    @Test
    public void testAddMissingAttributeError_DoesNotChangeValidity() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        // At this point validator is valid
        assertTrue(validator.isValid());

        // Directly invoke the helper method
        validator.addMissingAttributeError("dummy");
        // Validity flag should remain unchanged
        assertTrue("addMissingAttributeError must not modify validity flag", validator.isValid());
    }

    @Test
    public void testGetLocationSuffix_IncludesTagName() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        String suffix = validator.getLocationSuffix();
        assertNotNull("Location suffix should not be null", suffix);
        assertThat("Location suffix should contain the element tag name",
                suffix, Matchers.containsString("testTag"));
    }

    @Test
    public void testIsValid_DefaultState() {
        PreconditionValidator validator = new PreconditionValidator(
                new ContextAwareBase(),
                new SaxEventInterpretationContext(null, null),
                "anyTag",
                null);
        assertTrue("A freshly created validator should be valid", validator.isValid());
    }
}
