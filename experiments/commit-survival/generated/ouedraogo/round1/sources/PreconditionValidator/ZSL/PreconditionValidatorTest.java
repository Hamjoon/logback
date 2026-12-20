package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.junit.Test;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /** Helper to build a validator with a given set of attributes. */
    private PreconditionValidator validatorWithAttributes(Attributes attrs) {
        // Use a plain ContextAwareBase as the origin; its context can be null.
        ContextAware origin = new ContextAwareBase();
        // SaxEventInterpretationContext can be constructed with null arguments – they are not used in validation logic.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        return new PreconditionValidator(origin, ctx, "testTag", attrs);
    }

    @Test
    public void testIsValid_DefaultIsTrue() {
        PreconditionValidator v = validatorWithAttributes(null);
        assertTrue("Validator should be valid by default", v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_NullAttributes() {
        PreconditionValidator v = validatorWithAttributes(null);
        PreconditionValidator returned = v.validateZeroAttributes();
        assertSame("Method should return the same instance", v, returned);
        assertTrue("Validator should stay valid when attributes are null", v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_EmptyAttributes() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateZeroAttributes();
        assertTrue("Validator should be valid when there are no attributes", v.isValid());
    }

    @Test
    public void testValidateZeroAttributes_NonZeroAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateZeroAttributes();
        assertFalse("Validator should be invalid when attributes are present", v.isValid());
    }

    @Test
    public void testValidateClassAttribute_Missing() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateClassAttribute();
        assertFalse("Validator should be invalid when class attribute is missing", v.isValid());
    }

    @Test
    public void testValidateClassAttribute_Present() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "some.class.Name");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateClassAttribute();
        assertTrue("Validator should stay valid when class attribute is present and non‑empty", v.isValid());
    }

    @Test
    public void testValidateNameAttribute_Missing() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateNameAttribute();
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateNameAttribute_Present() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateNameAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateValueAttribute_Missing() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateValueAttribute();
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateValueAttribute_Present() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "someValue");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateValueAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testValidateRefAttribute_Missing() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateRefAttribute();
        assertFalse(v.isValid());
    }

    @Test
    public void testValidateRefAttribute_Present() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "refId");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.validateRefAttribute();
        assertTrue(v.isValid());
    }

    @Test
    public void testGeneric_AttributeMissing() {
        AttributesImpl attrs = new AttributesImpl(); // empty
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.generic("nonexistent");
        assertFalse(v.isValid());
    }

    @Test
    public void testGeneric_AttributeEmpty() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "emptyAttr", "emptyAttr", "CDATA", "");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.generic("emptyAttr");
        assertFalse(v.isValid());
    }

    @Test
    public void testGeneric_AttributePresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "presentAttr", "presentAttr", "CDATA", "value");
        PreconditionValidator v = validatorWithAttributes(attrs);
        v.generic("presentAttr");
        assertTrue(v.isValid());
    }

    @Test
    public void testMethodChaining_AllValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "val");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "ref");
        PreconditionValidator v = validatorWithAttributes(attrs);
        boolean result = v.validateZeroAttributes()
                         .validateClassAttribute()
                         .validateNameAttribute()
                         .validateValueAttribute()
                         .validateRefAttribute()
                         .isValid();
        assertTrue("All validations should succeed and return true", result);
    }

    @Test
    public void testMethodChaining_WithFailure() {
        AttributesImpl attrs = new AttributesImpl();
        // only class attribute is present, name attribute missing
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");
        PreconditionValidator v = validatorWithAttributes(attrs);
        boolean result = v.validateZeroAttributes()
                         .validateClassAttribute()
                         .validateNameAttribute() // this will fail
                         .validateValueAttribute() // still called but validator already invalid
                         .isValid();
        assertFalse("Validator should be invalid after a missing required attribute", result);
    }
}
