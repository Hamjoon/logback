package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PreconditionValidator}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public method signatures</li>
 *   <li>Normal behaviour</li>
 *   <li>Edge cases such as null attributes, empty attribute values, missing attributes, etc.</li>
 *   <li>Exception‑free execution – the class never throws checked exceptions, it only records errors.</li>
 * </ul>
 */
public class PreconditionValidatorTest {

    /* -------------------------------------------------------------
     * Helper classes
     * ------------------------------------------------------------- */

    /**
     * Simple {@link ContextAwareBase} implementation that records the
     * last error message passed to {@link #addError(String)}.
     */
    private static class RecordingContextAware extends ContextAwareBase {
        private String lastError;

        @Override
        public void addError(String msg) {
            this.lastError = msg;
            super.addError(msg);
        }

        public String getLastError() {
            return lastError;
        }
    }

    /**
     * Factory method that builds a {@link PreconditionValidator} with the
     * supplied {@link Attributes}.  The {@link SaxEventInterpretationContext}
     * is created with a minimal {@link Context} and a {@code null}
     * {@code SaxEventInterpreter} because the validator never dereferences it.
     */
    private PreconditionValidator createValidator(String tag, Attributes attrs) {
        Context context = new ContextBase();
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(context, null);
        RecordingContextAware origin = new RecordingContextAware();
        origin.setContext(context);
        return new PreconditionValidator(origin, seic, tag, attrs);
    }

    /* -------------------------------------------------------------
     * 1. List of public methods (signatures)
     * ------------------------------------------------------------- */
    // The list is provided as a comment for reference.
    //
    // public PreconditionValidator(ContextAware origin,
    //                               SaxEventInterpretationContext seic,
    //                               String name,
    //                               Attributes attributes)
    // public PreconditionValidator validateZeroAttributes()
    // public PreconditionValidator validateClassAttribute()
    // public PreconditionValidator validateNameAttribute()
    // public PreconditionValidator validateValueAttribute()
    // public PreconditionValidator validateRefAttribute()
    // public boolean isInvalidAttribute(String attributeName)
    // public PreconditionValidator validateGivenAttribute(String attributeName)
    // @Deprecated public PreconditionValidator generic(String attributeName)
    // public void addMissingAttributeError(String attributeName)
    // public String getLocationSuffix()
    // public boolean isValid()

    /* -------------------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testValidateZeroAttributes_NoAttributes_ShouldBeValid() {
        PreconditionValidator validator = createValidator("testTag", null);
        validator.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_EmptyAttributes_ShouldBeValid() {
        Attributes attrs = new AttributesImpl(); // length == 0
        PreconditionValidator validator = createValidator("emptyTag", attrs);
        validator.validateZeroAttributes();
        assertTrue(validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_NonEmptyAttributes_ShouldMarkInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        PreconditionValidator validator = createValidator("nonEmptyTag", attrs);
        validator.validateZeroAttributes();
        assertFalse("Validator must be invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_MissingAttribute_ShouldMarkInvalid() {
        Attributes attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator validator = createValidator("missingAttrTag", attrs);
        validator.validateGivenAttribute("class");
        assertFalse(validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_PresentValidAttribute_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "class", "class", "CDATA", "some.ClassName");
        PreconditionValidator validator = createValidator("validAttrTag", attrs);
        validator.validateGivenAttribute("class");
        assertTrue(validator.isValid());
    }

    @Test
    public void testValidateClassAttribute_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");
        PreconditionValidator validator = createValidator("classTag", attrs);
        validator.validateClassAttribute();
        assertTrue(validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator validator = createValidator("nameTag", attrs);
        validator.validateNameAttribute();
        assertTrue(validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "someValue");
        PreconditionValidator validator = createValidator("valueTag", attrs);
        validator.validateValueAttribute();
        assertTrue(validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "ref123");
        PreconditionValidator validator = createValidator("refTag", attrs);
        validator.validateRefAttribute();
        assertTrue(validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_NullOrEmptyOrAllSpaces() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", "");
        attrs.addAttribute("", "spaces", "spaces", "CDATA", "   ");
        attrs.addAttribute("", "nullVal", "nullVal", "CDATA", null);
        PreconditionValidator validator = createValidator("invalidAttrTag", attrs);

        assertTrue(validator.isInvalidAttribute("empty"));
        assertTrue(validator.isInvalidAttribute("spaces"));
        assertTrue(validator.isInvalidAttribute("nullVal"));
    }

    @Test
    public void testIsInvalidAttribute_NonEmpty() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "good", "good", "CDATA", "value");
        PreconditionValidator validator = createValidator("validAttrTag", attrs);
        assertFalse(validator.isInvalidAttribute("good"));
    }

    @Test
    public void testGenericMethod_IsDeprecatedButWorksLikeValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "someAttr", "someAttr", "CDATA", "val");
        PreconditionValidator validator = createValidator("genericTag", attrs);
        validator.generic("someAttr");
        assertTrue(validator.isValid());

        // Missing attribute case
        PreconditionValidator validator2 = createValidator("genericMissingTag", new AttributesImpl());
        validator2.generic("missing");
        assertFalse(validator2.isValid());
    }

    @Test
    public void testAddMissingAttributeError_MessageContainsLocationSuffix() {
        AttributesImpl attrs = new AttributesImpl();
        RecordingContextAware origin = new RecordingContextAware();
        Context context = new ContextBase();
        origin.setContext(context);
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(context, null);
        PreconditionValidator validator = new PreconditionValidator(origin, seic, "myTag", attrs);

        validator.addMissingAttributeError("myAttr");
        String error = origin.getLastError();

        assertNotNull("Error message should be recorded", error);
        assertThat(error, Matchers.containsString("Missing attribute [myAttr]"));
        assertThat(error, Matchers.containsString("See element [myTag]"));
    }

    @Test
    public void testGetLocationSuffix_FormatIsCorrect() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator("locationTag", attrs);
        String suffix = validator.getLocationSuffix();

        assertNotNull(suffix);
        assertThat(suffix, Matchers.startsWith("See element [locationTag] near line"));
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case tests – combination of validations
     * ------------------------------------------------------------- */

    @Test
    public void testMultipleValidations_AllPass_ShouldRemainValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "c.Class");
        attrs.addAttribute("", Action.NAME_ATTRIBUTE, Action.NAME_ATTRIBUTE, "CDATA", "myName");
        attrs.addAttribute("", JoranConstants.VALUE_ATTR, JoranConstants.VALUE_ATTR, "CDATA", "val");
        attrs.addAttribute("", JoranConstants.REF_ATTRIBUTE, JoranConstants.REF_ATTRIBUTE, "CDATA", "ref");

        PreconditionValidator validator = createValidator("multiTag", attrs);
        validator.validateClassAttribute()
                 .validateNameAttribute()
                 .validateValueAttribute()
                 .validateRefAttribute()
                 .validateZeroAttributes(); // should fail because attributes are present

        // The last call makes it invalid
        assertFalse(validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNullAttributes_ShouldStayValidAndNotThrow() {
        PreconditionValidator validator = createValidator("nullAttrsTag", null);
        // No exception should be thrown
        validator.validateZeroAttributes();
        assertTrue(validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_WithAttributeHavingOnlySpaces_ShouldMarkInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "spaced", "spaced", "CDATA", "   ");
        PreconditionValidator validator = createValidator("spacedTag", attrs);
        validator.validateGivenAttribute("spaced");
        assertFalse(validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_WithAttributeHavingEmptyString_ShouldMarkInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "empty", "empty", "CDATA", "");
        PreconditionValidator validator = createValidator("emptyTag", attrs);
        validator.validateGivenAttribute("empty");
        assertFalse(validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_WithAttributeHavingNullValue_ShouldMarkInvalid() {
        // AttributesImpl treats a null value as the string "null", so we need a custom Attributes
        Attributes attrs = new Attributes() {
            @Override public int getLength() { return 1; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return "nullAttr"; }
            @Override public String getQName(int index) { return "nullAttr"; }
            @Override public String getType(int index) { return "CDATA"; }
            @Override public String getValue(int index) { return null; }
            @Override public int getIndex(String uri, String localName) { return 0; }
            @Override public int getIndex(String qName) { return 0; }
            @Override public String getType(String uri, String localName) { return "CDATA"; }
            @Override public String getType(String qName) { return "CDATA"; }
            @Override public String getValue(String uri, String localName) { return null; }
            @Override public String getValue(String qName) { return null; }
        };
        PreconditionValidator validator = createValidator("nullValueTag", attrs);
        validator.validateGivenAttribute("nullAttr");
        assertFalse(validator.isValid());
    }
}
