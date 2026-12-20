package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /** Helper to create a minimal ContextAware origin (no real context needed). */
    private ContextAware createOrigin() {
        return new ContextAwareBase();
    }

    /** Helper to create a validator with the supplied attributes (seic is null on purpose – Action.getLineNumber handles null). */
    private PreconditionValidator createValidator(Attributes attrs) {
        return new PreconditionValidator(createOrigin(), null, "testTag", attrs);
    }

    // ----------------------------------------------------------------------
    //  Public method signatures (extracted from the class)
    // ----------------------------------------------------------------------
    // PreconditionValidator(ContextAware origin, SaxEventInterpretationContext seic,
    //                       String name, Attributes attributes)
    // PreconditionValidator validateZeroAttributes()
    // PreconditionValidator validateClassAttribute()
    // PreconditionValidator validateNameAttribute()
    // PreconditionValidator validateValueAttribute()
    // PreconditionValidator validateRefAttribute()
    // boolean isInvalidAttribute(String attributeName)
    // PreconditionValidator validateGivenAttribute(String attributeName)
    // PreconditionValidator generic(String attributeName)   // deprecated
    // void addMissingAttributeError(String attributeName)
    // String getLocationSuffix()
    // boolean isValid()

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testValidateZeroAttributes_WithNullAttributes() {
        PreconditionValidator validator = createValidator(null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithEmptyAttributes() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator validator = createValidator(attrs);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when there are no attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonEmptyAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator should become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_NullValue() {
        AttributesImpl attrs = new AttributesImpl(); // attribute missing → null value
        PreconditionValidator validator = createValidator(attrs);
        assertTrue("Missing attribute should be considered invalid", validator.isInvalidAttribute("missing"));
    }

    @Test
    public void testIsInvalidAttribute_EmptyString() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", "");
        PreconditionValidator validator = createValidator(attrs);
        assertTrue("Empty string should be considered invalid", validator.isInvalidAttribute("empty"));
    }

    @Test
    public void testIsInvalidAttribute_OnlySpaces() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "spaces", "spaces", "CDATA", "   ");
        PreconditionValidator validator = createValidator(attrs);
        assertTrue("String of only spaces should be considered invalid", validator.isInvalidAttribute("spaces"));
    }

    @Test
    public void testIsInvalidAttribute_ValidValue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "valid", "valid", "CDATA", "something");
        PreconditionValidator validator = createValidator(attrs);
        assertFalse("Non‑empty, non‑space value should be valid", validator.isInvalidAttribute("valid"));
    }

    @Test
    public void testValidateGivenAttribute_Missing() {
        AttributesImpl attrs = new AttributesImpl(); // no attribute
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute("anyName");
        assertFalse("Missing attribute should make validator invalid", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_Present() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "value");
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute("present");
        assertTrue("Present, non‑empty attribute should keep validator valid", validator.isValid());
    }

    @Test
    public void testGenericMethod_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl(); // empty → missing attribute
        PreconditionValidator validator = createValidator(attrs);
        validator.generic("someAttr");
        assertFalse("generic() should delegate and mark validator invalid when attribute missing", validator.isValid());
    }

    @Test
    public void testAddMissingAttributeError_DoesNotThrow() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        // The method only logs an error; we just ensure it does not throw.
        validator.addMissingAttributeError("anyAttr");
        // No state change expected (valid flag unchanged)
        assertTrue("Validator should remain valid after just adding a missing‑attribute error", validator.isValid());
    }

    @Test
    public void testGetLocationSuffix_ContainsTag() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        String suffix = validator.getLocationSuffix();
        assertTrue("Location suffix must contain the tag name", suffix.contains("testTag"));
    }

    // ----------------------------------------------------------------------
    //  Shortcut validation methods – they all delegate to validateGivenAttribute
    // ----------------------------------------------------------------------

    @Test
    public void testValidateClassAttribute_DelegatesAndFailsWhenMissing() {
        PreconditionValidator validator = createValidator(new AttributesImpl()); // empty attributes
        validator.validateClassAttribute();
        assertFalse("validateClassAttribute should mark validator invalid when attribute missing", validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_DelegatesAndFailsWhenMissing() {
        PreconditionValidator validator = createValidator(new AttributesImpl()); // empty attributes
        validator.validateNameAttribute();
        assertFalse("validateNameAttribute should mark validator invalid when attribute missing", validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_DelegatesAndFailsWhenMissing() {
        PreconditionValidator validator = createValidator(new AttributesImpl()); // empty attributes
        validator.validateValueAttribute();
        assertFalse("validateValueAttribute should mark validator invalid when attribute missing", validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_DelegatesAndFailsWhenMissing() {
        PreconditionValidator validator = createValidator(new AttributesImpl()); // empty attributes
        validator.validateRefAttribute();
        assertFalse("validateRefAttribute should mark validator invalid when attribute missing", validator.isValid());
    }

    // ----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testIsInvalidAttribute_NullAttributeNameThrows() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        // Attributes.getValue(null) is specified to throw NPE
        validator.isInvalidAttribute(null);
    }

    @Test(expected = NullPointerException.class)
    public void testValidateGivenAttribute_NullAttributeNameThrows() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(null);
    }

    @Test
    public void testIsValidAfterSuccessfulValidations() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "myName");
        attrs.addAttribute("", "class", "class", "CDATA", "java.lang.String");
        PreconditionValidator validator = createValidator(attrs);
        // chain several validations that should succeed
        validator.validateZeroAttributes()
                 .validateGivenAttribute("name")
                 .validateGivenAttribute("class");
        assertTrue("Validator should stay valid after all successful checks", validator.isValid());
    }
}
