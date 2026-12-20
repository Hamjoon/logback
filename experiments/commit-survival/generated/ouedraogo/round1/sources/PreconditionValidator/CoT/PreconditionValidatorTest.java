package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /** -----------------------------------------------------------------------
     *  Helper methods
     * ----------------------------------------------------------------------- */
    private ContextBase createContext() {
        return new ContextBase();
    }

    private ContextAwareBase createOrigin(Context context) {
        ContextAwareBase origin = new ContextAwareBase();
        origin.setContext(context);
        return origin;
    }

    private SaxEventInterpretationContext createInterpretationContext(Context context) {
        // The second argument (SaxEventInterpreter) can be null for our tests
        return new SaxEventInterpretationContext(context, null);
    }

    private PreconditionValidator createValidator(String tag, Attributes attrs) {
        ContextBase context = createContext();
        ContextAwareBase origin = createOrigin(context);
        SaxEventInterpretationContext intercon = createInterpretationContext(context);
        return new PreconditionValidator(origin, intercon, tag, attrs);
    }

    /** -----------------------------------------------------------------------
     *  Public method signatures extracted from PreconditionValidator
     *
     *  1. PreconditionValidator(ContextAware origin,
     *                         SaxEventInterpretationContext intercon,
     *                         String name,
     *                         Attributes attributes)
     *
     *  2. PreconditionValidator validateZeroAttributes()
     *
     *  3. PreconditionValidator validateClassAttribute()
     *
     *  4. PreconditionValidator validateNameAttribute()
     *
     *  5. PreconditionValidator validateValueAttribute()
     *
     *  6. PreconditionValidator validateRefAttribute()
     *
     *  7. PreconditionValidator generic(String attributeName)
     *
     *  8. boolean isValid()
     * ----------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testValidateZeroAttributes_WithNullAttributes_ShouldStayValid() {
        PreconditionValidator validator = createValidator("testTag", null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithEmptyAttributes_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator validator = createValidator("emptyTag", attrs);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when there are no attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonEmptyAttributes_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        PreconditionValidator validator = createValidator("nonEmptyTag", attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator should become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testGeneric_MissingAttribute_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator validator = createValidator("genericTag", attrs);
        validator.generic("missing");
        assertFalse("Validator should be invalid when the required attribute is missing", validator.isValid());
    }

    @Test
    public void testGeneric_EmptyAttribute_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", ""); // empty string
        PreconditionValidator validator = createValidator("genericTag", attrs);
        validator.generic("empty");
        assertFalse("Validator should be invalid when the attribute value is empty", validator.isValid());
    }

    @Test
    public void testGeneric_PresentNonEmptyAttribute_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "value");
        PreconditionValidator validator = createValidator("genericTag", attrs);
        validator.generic("present");
        assertTrue("Validator should stay valid when the attribute is present and non‑empty", validator.isValid());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case tests for the convenience methods that delegate to generic()
     * ----------------------------------------------------------------------- */

    @Test
    public void testValidateClassAttribute_Missing_ShouldBecomeInvalid() {
        // Action.CLASS_ATTRIBUTE is expected to be "class"
        AttributesImpl attrs = new AttributesImpl(); // no "class" attribute
        PreconditionValidator validator = createValidator("classTag", attrs);
        validator.validateClassAttribute();
        assertFalse("validateClassAttribute should mark validator invalid when attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateClassAttribute_Present_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.String");
        PreconditionValidator validator = createValidator("classTag", attrs);
        validator.validateClassAttribute();
        assertTrue("validateClassAttribute should keep validator valid when attribute is present", validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_Missing_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no "name" attribute
        PreconditionValidator validator = createValidator("nameTag", attrs);
        validator.validateNameAttribute();
        assertFalse("validateNameAttribute should mark validator invalid when attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_Present_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator validator = createValidator("nameTag", attrs);
        validator.validateNameAttribute();
        assertTrue("validateNameAttribute should keep validator valid when attribute is present", validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_Missing_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no "value" attribute
        PreconditionValidator validator = createValidator("valueTag", attrs);
        validator.validateValueAttribute();
        assertFalse("validateValueAttribute should mark validator invalid when attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_Present_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "someValue");
        PreconditionValidator validator = createValidator("valueTag", attrs);
        validator.validateValueAttribute();
        assertTrue("validateValueAttribute should keep validator valid when attribute is present", validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_Missing_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no "ref" attribute
        PreconditionValidator validator = createValidator("refTag", attrs);
        validator.validateRefAttribute();
        assertFalse("validateRefAttribute should mark validator invalid when attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_Present_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "someRef");
        PreconditionValidator validator = createValidator("refTag", attrs);
        validator.validateRefAttribute();
        assertTrue("validateRefAttribute should keep validator valid when attribute is present", validator.isValid());
    }

    /** -----------------------------------------------------------------------
     *  Combination test – multiple validations in a chain
     * ----------------------------------------------------------------------- */
    @Test
    public void testChainedValidations_AllValid_ShouldRemainValid() {
        AttributesImpl attrs = new AttributesImpl();
        // required attributes for the convenience methods
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Integer");
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "42");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "refObj");
        // also ensure zero‑attribute validation passes (length > 0 would fail, so we skip calling it)

        PreconditionValidator validator = createValidator("chainTag", attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()
                 .validateValueAttribute()
                 .validateRefAttribute();

        assertTrue("All chained validations succeed, validator should stay valid", validator.isValid());
    }

    @Test
    public void testChainedValidations_OneFails_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        // only provide class attribute, omit the others
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Integer");

        PreconditionValidator validator = createValidator("chainTag", attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()   // missing -> invalidates
                 .validateValueAttribute(); // still called but validator already false

        assertFalse("Validator should be invalid after a missing required attribute in the chain", validator.isValid());
    }
}
