package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PreconditionValidator}.
 *
 * The suite verifies:
 * <ul>
 *   <li>Correct handling of normal inputs for every public method.</li>
 *   <li>Edge‑case handling such as {@code null} attributes, missing attribute values,
 *       zero‑length attribute lists, etc.</li>
 *   <li>Proper state changes (the {@code valid} flag) when validation fails.</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are created through the
 * public constructors supplied by the library.
 */
public class PreconditionValidatorTest {

    /**
     * Helper that creates a minimal {@link ContextAware} origin.
     * The default constructor of {@link ContextAwareBase} gives us a concrete
     * implementation of {@link ContextAware} with a {@code null} context, which
     * is sufficient for the tests.
     */
    private ContextAware createOrigin() {
        return new ContextAwareBase();
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with a
     * {@code null} {@link Context} and a {@code null} {@link SaxEventInterpreter}.
     * The {@code Action.getLineNumber(seic)} call inside {@link PreconditionValidator}
     * tolerates a {@code null} interpreter, so this lightweight construction is safe.
     */
    private SaxEventInterpretationContext createSeic() {
        return new SaxEventInterpretContextStub();
    }

    /**
     * A very small concrete subclass of {@link SaxEventInterpretationContext}
     * that simply forwards the constructor arguments.  It exists solely so that
     * we can instantiate the class without needing real {@link Context}
     * or {@link SaxEventInterpreter} objects.
     */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        SaxEventInterpretContextStub() {
            super(null, null);
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  Public method list (extracted from the source)
     *
     *  - PreconditionValidator(ContextAware origin,
     *                         SaxEventInterpretationContext seic,
     *                         String name,
     *                         Attributes attributes)
     *
     *  - PreconditionValidator validateZeroAttributes()
     *  - PreconditionValidator validateClassAttribute()
     *  - PreconditionValidator validateNameAttribute()
     *  - PreconditionValidator validateValueAttribute()
     *  - PreconditionValidator validateRefAttribute()
     *  - boolean isInvalidAttribute(String attributeName)
     *  - PreconditionValidator validateGivenAttribute(String attributeName)
     *  - PreconditionValidator generic(String attributeName)   // deprecated
     *  - void addMissingAttributeError(String attributeName)
     *  - String getLocationSuffix()
     *  - boolean isValid()
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  2.  Basic functional tests (one per public method)
     * --------------------------------------------------------------------- */

    @Test
    public void testValidateZeroAttributes_withNullAttributes() {
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                null);
        // Should simply return itself and keep the object valid
        validator.validateZeroAttributes();
        assertTrue("Validator must stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_withNoAttributes() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateZeroAttributes();
        assertTrue("Validator must stay valid when there are no attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_withExtraAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator must become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testValidateClassAttribute_whenPresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE,
                "CDATA", "some.FullyQualifiedClass");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateClassAttribute();
        assertTrue("Validator stays valid when class attribute is present", validator.isValid());
    }

    @Test
    public void testValidateClassAttribute_whenMissing() {
        AttributesImpl attrs = new AttributesImpl(); // no class attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateClassAttribute();
        assertFalse("Validator becomes invalid when class attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_whenPresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE,
                "CDATA", "myName");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateNameAttribute();
        assertTrue("Validator stays valid when name attribute is present", validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_whenMissing() {
        AttributesImpl attrs = new AttributesImpl(); // no name attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateNameAttribute();
        assertFalse("Validator becomes invalid when name attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_whenPresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR,
                "CDATA", "someValue");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateValueAttribute();
        assertTrue("Validator stays valid when value attribute is present", validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_whenMissing() {
        AttributesImpl attrs = new AttributesImpl(); // no value attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateValueAttribute();
        assertFalse("Validator becomes invalid when value attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_whenPresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE,
                "CDATA", "ref123");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateRefAttribute();
        assertTrue("Validator stays valid when ref attribute is present", validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_whenMissing() {
        AttributesImpl attrs = new AttributesImpl(); // no ref attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateRefAttribute();
        assertFalse("Validator becomes invalid when ref attribute is missing", validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_nullValue() {
        AttributesImpl attrs = new AttributesImpl(); // attribute not present -> null
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        // Any attribute name we ask for will be missing → null → invalid
        assertTrue("Missing attribute should be reported as invalid",
                validator.isInvalidAttribute("anyAttribute"));
    }

    @Test
    public void testIsInvalidAttribute_emptyString() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", "   "); // all spaces
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        assertTrue("Attribute containing only spaces is invalid",
                validator.isInvalidAttribute("empty"));
    }

    @Test
    public void testValidateGivenAttribute_invalid() {
        AttributesImpl attrs = new AttributesImpl(); // missing attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateGivenAttribute("missingAttr");
        assertFalse("Validator must be invalid after missing attribute", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_valid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "present", "present", "CDATA", "value");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.validateGivenAttribute("present");
        assertTrue("Validator stays valid when attribute is present", validator.isValid());
    }

    @Test
    public void testGeneric_deprecatedMethod_behaviour() {
        AttributesImpl attrs = new AttributesImpl(); // missing attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                attrs);
        validator.generic("missing");
        assertFalse("Deprecated generic() should behave like validateGivenAttribute()", validator.isValid());
    }

    @Test
    public void testAddMissingAttributeError_andLocationSuffix() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "myTag",
                attrs);
        // The method itself does not change the validity flag.
        validator.addMissingAttributeError("someAttr");
        // Verify that the location suffix contains the tag name.
        String suffix = validator.getLocationSuffix();
        assertTrue("Location suffix must contain the tag name",
                suffix.contains("myTag"));
        // The validator should still be in its default valid state.
        assertTrue("Validator should still be valid after just adding an error message", validator.isValid());
    }

    @Test
    public void testIsValid_initialState() {
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "anyTag",
                null);
        assertTrue("A newly created validator must be valid", validator.isValid());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case & exception‑oriented tests
     *
     *  The class does not throw checked exceptions, but we still verify
     *  behaviour when:
     *   • {@code attributes} is {@code null}
     *   • attribute values are {@code null}, empty or whitespace only
     *   • multiple validation calls are chained
     * --------------------------------------------------------------------- */

    @Test
    public void testChainedValidations_allPass() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE,
                "CDATA", "com.example.Foo");
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE,
                "CDATA", "myName");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "chainTag",
                attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()
                 .validateZeroAttributes(); // zero attributes will be false because we have attrs
        // The last call makes the validator invalid (extra attributes)
        assertFalse("Validator should be invalid after zero‑attribute check fails", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_withWhitespaceValue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "whitespace", "whitespace", "CDATA", " \t\n ");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "wsTag",
                attrs);
        validator.validateGivenAttribute("whitespace");
        assertFalse("Whitespace‑only value must be considered invalid", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_withAttributesNull_thenNonNull() {
        // First call with null attributes – should stay valid
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "nullFirst",
                null);
        validator.validateZeroAttributes();
        assertTrue(validator.isValid());

        // Second call with a non‑empty attribute list – should become invalid
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "a", "a", "CDATA", "v");
        validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "nullFirst",
                attrs);
        validator.validateZeroAttributes();
        assertFalse(validator.isValid());
    }

}
