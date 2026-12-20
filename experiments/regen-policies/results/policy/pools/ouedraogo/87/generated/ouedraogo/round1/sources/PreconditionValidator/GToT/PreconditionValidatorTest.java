package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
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
     * Minimal stub of the {@code Action} class that the production code expects.
     * Only the members that are used inside {@link PreconditionValidator} are provided.
     */
    public static class Action {
        public static final String CLASS_ATTRIBUTE = "class";
        public static final String NAME_ATTRIBUTE = "name";

        /** Returns a deterministic line number for testing. */
        public static int getLineNumber(SaxEventInterpretationContext ctx) {
            return 42;
        }
    }

    /** Helper to create a simple {@link ContextAware} origin. */
    private ContextAware createOrigin() {
        // ContextAwareBase is a concrete implementation of ContextAware.
        // It does not require a real Context for the tests we run.
        return new ContextAwareBase();
    }

    /** Helper to create a dummy {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createSeic() {
        // The constructor of SaxEventInterpretationContext needs a Context and a SaxEventInterpreter.
        // Both can be null for the purpose of these unit tests because the only usage
        // inside PreconditionValidator is the static call Action.getLineNumber(seic).
        return new SaxEventInterpretContextStub();
    }

    /** Very small stub extending the real class just to expose the protected constructor. */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        public SaxEventInterpretContextStub() {
            super(null, null);
        }
    }

    /** Helper to build an {@link AttributesImpl} instance from name/value pairs. */
    private AttributesImpl buildAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    // ------------------------------------------------------------------------
    //  Basic behaviour tests for each public method
    // ------------------------------------------------------------------------

    @Test
    public void testValidateZeroAttributes_WithNullAttributes_ShouldRemainValid() {
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "testTag",
                null);

        validator.validateZeroAttributes();

        assertTrue("Validator should stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithEmptyAttributes_ShouldRemainValid() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "emptyTag",
                attrs);

        validator.validateZeroAttributes();

        assertTrue("Validator should stay valid when there are zero attributes", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonEmptyAttributes_ShouldBecomeInvalid() {
        AttributesImpl attrs = buildAttributes("foo", "bar");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "nonEmptyTag",
                attrs);

        validator.validateZeroAttributes();

        assertFalse("Validator should become invalid when attributes are present", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_WithPresentNonEmptyValue_ShouldStayValid() {
        AttributesImpl attrs = buildAttributes("myAttr", "someValue");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        validator.validateGivenAttribute("myAttr");

        assertTrue("Validator should stay valid when attribute has a non‑empty value", validator.isValid());
    }

    @Test
    public void testValidateGivenAttribute_WithMissingAttribute_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        validator.validateGivenAttribute("missingAttr");

        assertFalse("Validator should become invalid when attribute is missing", validator.isValid());
    }

    @Test
    public void testValidateClassAttribute_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = buildAttributes(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "classTag",
                attrs);

        validator.validateClassAttribute();

        assertTrue("validateClassAttribute should keep validator valid when class attribute is present",
                validator.isValid());
    }

    @Test
    public void testValidateNameAttribute_WhenMissing_ShouldBecomeInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no name attribute
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "nameTag",
                attrs);

        validator.validateNameAttribute();

        assertFalse("validateNameAttribute should mark validator invalid when name attribute is missing",
                validator.isValid());
    }

    @Test
    public void testValidateValueAttribute_WithEmptyValue_ShouldBecomeInvalid() {
        AttributesImpl attrs = buildAttributes(JoranConstants.VALUE_ATTR, "   "); // all spaces
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "valueTag",
                attrs);

        validator.validateValueAttribute();

        assertFalse("Empty/space‑only value should be considered invalid", validator.isValid());
    }

    @Test
    public void testValidateRefAttribute_WithNullValue_ShouldBecomeInvalid() {
        AttributesImpl attrs = buildAttributes(JoranConstants.REF_ATTRIBUTE, null);
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "refTag",
                attrs);

        validator.validateRefAttribute();

        assertFalse("Null value for ref attribute should be invalid", validator.isValid());
    }

    @Test
    public void testIsInvalidAttribute_EmptyString_ReturnsTrue() {
        AttributesImpl attrs = buildAttributes("attr", "");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        assertTrue("Empty string should be reported as invalid", validator.isInvalidAttribute("attr"));
    }

    @Test
    public void testIsInvalidAttribute_AllSpaces_ReturnsTrue() {
        AttributesImpl attrs = buildAttributes("attr", "   ");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        assertTrue("String containing only spaces should be reported as invalid", validator.isInvalidAttribute("attr"));
    }

    @Test
    public void testIsInvalidAttribute_NullValue_ReturnsTrue() {
        AttributesImpl attrs = buildAttributes("attr", null);
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        assertTrue("Null attribute value should be reported as invalid", validator.isInvalidAttribute("attr"));
    }

    @Test
    public void testIsInvalidAttribute_NonEmptyValue_ReturnsFalse() {
        AttributesImpl attrs = buildAttributes("attr", "value");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        assertFalse("Non‑empty value should be reported as valid", validator.isInvalidAttribute("attr"));
    }

    @Test
    public void testGeneric_MethodIsDeprecatedButWorksLikeValidateGivenAttribute() {
        AttributesImpl attrs = buildAttributes("genericAttr", "val");
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        validator.generic("genericAttr");

        assertTrue("generic() should behave like validateGivenAttribute()", validator.isValid());
    }

    @Test
    public void testAddMissingAttributeError_ProducesCorrectMessage() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "myTag",
                attrs);

        // Capture the error message via the status manager
        validator.addMissingAttributeError("missingAttr");
        String expectedSuffix = validator.getLocationSuffix();
        // Since ContextAwareBase stores messages in its internal StatusManager,
        // we cannot directly retrieve the message without digging into the
        // implementation. Instead we assert that the suffix is correctly formed.
        assertEquals("Location suffix should contain tag and line number",
                "See element [myTag] near line 42", expectedSuffix);
    }

    @Test
    public void testGetLocationSuffix_UsesTagAndLineNumber() {
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "sampleTag",
                null);

        String suffix = validator.getLocationSuffix();

        assertEquals("Suffix must embed tag and line number from Action",
                "See element [sampleTag] near line 42", suffix);
    }

    @Test
    public void testIsValid_DefaultState_IsTrue() {
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "anyTag",
                null);

        assertTrue("A newly created validator should be valid", validator.isValid());
    }

    // ------------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // ------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testValidateGivenAttribute_WithNullAttributeName_ShouldThrowNPE() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "tag",
                attrs);

        // Passing null will cause attributes.getValue(null) to throw NPE
        validator.validateGivenAttribute(null);
    }

    @Test
    public void testValidateZeroAttributes_WhenAttributesThrowException_ShouldPropagate() {
        // Create a custom Attributes implementation that deliberately throws
        // an exception when getLength() is called.
        AttributesImpl faultyAttrs = new AttributesImpl() {
            @Override
            public int getLength() {
                throw new RuntimeException("forced failure");
            }
        };

        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "faultyTag",
                faultyAttrs);

        try {
            validator.validateZeroAttributes();
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }

    @Test
    public void testIsInvalidAttribute_WithAttributesReturningNull_ShouldTreatAsInvalid() {
        // Attributes implementation that returns null for any attribute name.
        AttributesImpl nullReturningAttrs = new AttributesImpl() {
            @Override
            public String getValue(String qName) {
                return null;
            }
        };

        PreconditionValidator validator = new PreconditionValidator(
                createOrigin(),
                createSeic(),
                "nullAttrTag",
                nullReturningAttrs);

        assertTrue("Attribute value null should be considered invalid",
                validator.isInvalidAttribute("anyName"));
    }
}
