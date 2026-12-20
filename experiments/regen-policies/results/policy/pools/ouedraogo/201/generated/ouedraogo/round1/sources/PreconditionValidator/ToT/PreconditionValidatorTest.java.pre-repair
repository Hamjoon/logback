package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /**
     * Helper method to build a {@link PreconditionValidator} with the given
     * {@link Attributes}.  The {@link SaxEventInterpretationContext} is created
     * with {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because the tests only need the object for line‑number look‑ups performed
     * by {@link Action#getLineNumber(SaxEventInterpretationContext)} – the
     * implementation tolerates a {@code null} context.
     */
    private PreconditionValidator validator(String tag, Attributes attrs) {
        ContextAware origin = new ContextAwareBase();               // simple origin
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(null, null);
        return new PreconditionValidator(origin, seic, tag, attrs);
    }

    @Test
    public void validateZeroAttributes_nullAttributes_isValid() {
        PreconditionValidator v = validator("testTag", null);
        v.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", v.isValid());
    }

    @Test
    public void validateZeroAttributes_emptyAttributes_isValid() {
        Attributes empty = new AttributesImpl(); // length == 0
        PreconditionValidator v = validator("emptyTag", empty);
        v.validateZeroAttributes();
        assertTrue("Validator should stay valid when there are no attributes", v.isValid());
    }

    @Test
    public void validateZeroAttributes_nonEmptyAttributes_isInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "id", "CDATA", "123");
        PreconditionValidator v = validator("nonEmptyTag", attrs);
        v.validateZeroAttributes();
        assertFalse("Validator should become invalid when attributes are present", v.isValid());
    }

    @Test
    public void validateGivenAttribute_attributePresent_isValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "myAttr", "CDATA", "value");
        PreconditionValidator v = validator("presentTag", attrs);
        v.validateGivenAttribute("myAttr");
        assertTrue("Validator should stay valid when required attribute is present", v.isValid());
    }

    @Test
    public void validateGivenAttribute_attributeMissing_isInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator v = validator("missingTag", attrs);
        v.validateGivenAttribute("myAttr");
        assertFalse("Validator should become invalid when required attribute is missing", v.isValid());
    }

    @Test
    public void validateClassAttribute_delegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        PreconditionValidator v = validator("classTag", attrs);
        v.validateClassAttribute();
        assertTrue("Validator should stay valid when class attribute is present", v.isValid());
    }

    @Test
    public void validateClassAttribute_missing_isInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no class attribute
        PreconditionValidator v = validator("classTag", attrs);
        v.validateClassAttribute();
        assertFalse("Validator should become invalid when class attribute is missing", v.isValid());
    }

    @Test
    public void validateNameAttribute_present_isValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator v = validator("nameTag", attrs);
        v.validateNameAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void validateValueAttribute_present_isValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.VALUE_ATTR, "CDATA", "someValue");
        PreconditionValidator v = validator("valueTag", attrs);
        v.validateValueAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void validateRefAttribute_present_isValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "ref123");
        PreconditionValidator v = validator("refTag", attrs);
        v.validateRefAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void isInvalidAttribute_nullOrEmptyOrSpaces_cases() {
        AttributesImpl attrs = new AttributesImpl();
        // attribute with null value (SAX does not allow null, so we simulate by not adding it)
        PreconditionValidator v = validator("nullTag", attrs);
        assertTrue("Missing attribute should be considered invalid", v.isInvalidAttribute("any"));

        // attribute with empty string
        attrs.addAttribute("", "", "empty", "CDATA", "");
        PreconditionValidator v2 = validator("emptyTag", attrs);
        assertTrue(v2.isInvalidAttribute("empty"));

        // attribute with only spaces
        attrs = new AttributesImpl();
        attrs.addAttribute("", "", "spaces", "CDATA", "   ");
        PreconditionValidator v3 = validator("spacesTag", attrs);
        assertTrue(v3.isInvalidAttribute("spaces"));
    }

    @Test
    public void getLocationSuffix_containsTagAndLineNumber() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validator("locationTag", attrs);
        String suffix = v.getLocationSuffix();
        assertTrue("Location suffix should contain the element tag",
                suffix.contains("[locationTag]"));
        // The line number is provided by Action.getLineNumber; we only verify that a number appears.
        assertTrue("Location suffix should contain the word 'line'",
                suffix.matches(".*line \\d+.*"));
    }

    @Test
    public void deprecatedGenericMethod_behavesLikeValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "genAttr", "CDATA", "value");
        PreconditionValidator v = validator("genericTag", attrs);
        v.generic("genAttr");
        assertTrue(v.isValid());

        // Missing attribute case
        PreconditionValidator v2 = validator("genericTagMissing", new AttributesImpl());
        v2.generic("genAttr");
        assertFalse(v2.isValid());
    }

    @Test
    public void chainMultipleValidations_preservesValidityWhenAllPass() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Object");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", "", JoranConstants.VALUE_ATTR, "CDATA", "123");
        // zero‑attributes validation should fail because we have attributes, so we test a scenario
        // where we only call the attribute‑specific validators.
        PreconditionValidator v = validator("chainTag", attrs);
        v.validateClassAttribute()
         .validateNameAttribute()
         .validateValueAttribute();
        assertTrue("All required attributes are present, validator must stay valid", v.isValid());
    }

    @Test
    public void chainMultipleValidations_becomesInvalidOnFirstFailure() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Object");
        // NAME attribute is missing
        PreconditionValidator v = validator("chainFailTag", attrs);
        v.validateClassAttribute()
         .validateNameAttribute()   // this will set valid = false
         .validateValueAttribute(); // should keep it false
        assertFalse(v.isValid());
    }
}
