package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /**
     * Helper that creates a {@link PreconditionValidator} with the supplied {@link AttributesImpl}.
     * The {@code origin} is a plain {@link ContextAwareBase} (no context is required for the tests).
     */
    private PreconditionValidator createValidator(AttributesImpl attrs) {
        ContextAware origin = new ContextAwareBase();          // simple origin, context = null
        // The SaxEventInterpretationContext is not used for the logic we test, so we can pass null.
        return new PreconditionValidator(origin, null, "testTag", attrs);
    }

    @Test
    public void testValidateZeroAttributes_WithNullAttributes_ShouldStayValid() {
        PreconditionValidator validator = createValidator(null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithEmptyAttributes_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes
        PreconditionValidator validator = createValidator(attrs);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when there are no attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonZeroAttributes_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator should be invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_PresentAndNonEmpty_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "someValue");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(JoranConstants.VALUE_ATTR);
        assertTrue("Validator should stay valid when attribute is present and non‑empty", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_Missing_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertFalse("Validator should be invalid when required attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_EmptyString_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertFalse("Validator should be invalid when attribute value is empty", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_AllSpaces_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "   ");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertFalse("Validator should be invalid when attribute value consists only of spaces", validator.isValid());
    }

    @Test
    public void testConvenienceMethods_DelegateToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        // provide a non‑empty value for each of the known attributes
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "val");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "ref");

        PreconditionValidator validator = createValidator(attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()
                 .validateValueAttribute()
                 .validateRefAttribute();

        assertTrue("All convenience validations should keep the validator valid", validator.isValid());
    }

    @Test
    public void testGenericMethod_StillWorks() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "custom", "custom", "CDATA", "data");
        PreconditionValidator validator = createValidator(attrs);
        validator.generic("custom"); // deprecated generic method
        assertTrue("Deprecated generic() should behave like validateGivenAttribute", validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_Logic() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "value");
        attrs.addAttribute("", "empty", "empty", "CDATA", "");
        attrs.addAttribute("", "spaces", "spaces", "CDATA", "   ");
        PreconditionValidator validator = createValidator(attrs);

        // present and non‑empty -> false
        assertFalse("Non‑empty attribute should not be reported as invalid",
                validator.isInvalidAttribute("present"));

        // empty string -> true
        assertTrue("Empty attribute should be reported as invalid",
                validator.isInvalidAttribute("empty"));

        // all spaces -> true
        assertTrue("Attribute with only spaces should be reported as invalid",
                validator.isInvalidAttribute("spaces"));

        // completely missing attribute -> true (getValue returns null)
        assertTrue("Missing attribute should be reported as invalid",
                validator.isInvalidAttribute("missing"));
    }

    @Test
    public void testChainingMultipleValidations_MixedResult() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "validName");
        // REF attribute is missing on purpose to cause a failure later
        PreconditionValidator validator = createValidator(attrs);

        validator.validateZeroAttributes()          // passes (no attributes)
                 .validateNameAttribute()          // passes (present)
                 .validateRefAttribute();           // fails (missing)

        assertFalse("Overall validator should be invalid after a failing step", validator.isValid());
    }
}
