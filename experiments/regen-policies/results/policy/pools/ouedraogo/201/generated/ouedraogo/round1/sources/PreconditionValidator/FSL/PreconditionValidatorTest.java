package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /** Helper to create a minimal, functional {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createSEIC(String tag) {
        Context context = new ContextBase();
        // The interpreter argument may be null – the concrete class does not use it for the
        // behaviour we are testing (line‑number extraction only needs the context).
        return new SaxEventInterpretationContext(context, null);
    }

    /** Helper to create a {@link PreconditionValidator} with the given attribute set. */
    private PreconditionValidator validator(String tag, AttributesImpl attrs) {
        ContextAwareBase origin = new ContextAwareBase();
        origin.setContext(new ContextBase());
        SaxEventInterpretationContext seic = createSEIC(tag);
        return new PreconditionValidator(origin, seic, tag, attrs);
    }

    @Test
    public void validateZeroAttributes_nullAttributes_isValid() {
        PreconditionValidator pv = validator("testTag", null);
        pv.validateZeroAttributes();
        assertTrue("Validator should stay valid when attributes are null", pv.isValid());
    }

    @Test
    public void validateZeroAttributes_emptyAttributes_isValid() {
        AttributesImpl attrs = new AttributesImpl(); // length == 0
        PreconditionValidator pv = validator("emptyTag", attrs);
        pv.validateZeroAttributes();
        assertTrue(pv.isValid());
    }

    @Test
    public void validateZeroAttributes_withAttributes_isInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "attr", "CDATA", "value");
        PreconditionValidator pv = validator("badTag", attrs);
        pv.validateZeroAttributes();
        assertFalse("Validator must become invalid when attributes are present", pv.isValid());
    }

    @Test
    public void validateGivenAttribute_missingAttribute_isInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        PreconditionValidator pv = validator("missingTag", attrs);
        pv.validateGivenAttribute("required");
        assertFalse(pv.isValid());
    }

    @Test
    public void validateGivenAttribute_presentNonEmpty_isValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "present", "CDATA", "someValue");
        PreconditionValidator pv = validator("presentTag", attrs);
        pv.validateGivenAttribute("present");
        assertTrue(pv.isValid());
    }

    @Test
    public void validateGivenAttribute_presentEmptyString_isInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "empty", "CDATA", ""); // empty string
        PreconditionValidator pv = validator("emptyTag", attrs);
        pv.validateGivenAttribute("empty");
        assertFalse(pv.isValid());
    }

    @Test
    public void validateGivenAttribute_presentAllSpaces_isInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "spaces", "CDATA", "   "); // only spaces
        PreconditionValidator pv = validator("spacesTag", attrs);
        pv.validateGivenAttribute("spaces");
        assertFalse(pv.isValid());
    }

    @Test
    public void validateClassAttribute_delegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");
        PreconditionValidator pv = validator("classTag", attrs);
        pv.validateClassAttribute();
        assertTrue(pv.isValid());
    }

    @Test
    public void validateClassAttribute_missing_isInvalid() {
        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE
        PreconditionValidator pv = validator("classTag", attrs);
        pv.validateClassAttribute();
        assertFalse(pv.isValid());
    }

    @Test
    public void validateNameAttribute_delegatesCorrectly() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator pv = validator("nameTag", attrs);
        pv.validateNameAttribute();
        assertTrue(pv.isValid());
    }

    @Test
    public void validateValueAttribute_delegatesCorrectly() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.VALUE_ATTR, "CDATA", "42");
        PreconditionValidator pv = validator("valueTag", attrs);
        pv.validateValueAttribute();
        assertTrue(pv.isValid());
    }

    @Test
    public void validateRefAttribute_delegatesCorrectly() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "ref123");
        PreconditionValidator pv = validator("refTag", attrs);
        pv.validateRefAttribute();
        assertTrue(pv.isValid());
    }

    @Test
    public void isInvalidAttribute_variousScenarios() {
        AttributesImpl attrs = new AttributesImpl();
        // attribute with null value (not added) -> getValue returns null
        PreconditionValidator pv = validator("nullTag", attrs);
        assertTrue(pv.isInvalidAttribute("nonExisting"));

        // empty string
        attrs.addAttribute("", "", "empty", "CDATA", "");
        pv = validator("emptyTag", attrs);
        assertTrue(pv.isInvalidAttribute("empty"));

        // all spaces
        attrs = new AttributesImpl();
        attrs.addAttribute("", "", "spaces", "CDATA", "   ");
        pv = validator("spacesTag", attrs);
        assertTrue(pv.isInvalidAttribute("spaces"));

        // proper value
        attrs = new AttributesImpl();
        attrs.addAttribute("", "", "good", "CDATA", "value");
        pv = validator("goodTag", attrs);
        assertFalse(pv.isInvalidAttribute("good"));
    }

    @Test
    public void getLocationSuffix_containsTagAndLineNumber() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator pv = validator("locationTag", attrs);
        String suffix = pv.getLocationSuffix();
        assertNotNull(suffix);
        assertThat(suffix, Matchers.containsString("locationTag"));
        // The line number is provided by Action.getLineNumber; we only assert that the
        // suffix mentions "near line" to ensure the format is correct.
        assertThat(suffix, Matchers.containsString("near line"));
    }

    @Test
    public void genericMethod_isDeprecatedButFunctionsLikeValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "genericAttr", "CDATA", "data");
        PreconditionValidator pv = validator("genericTag", attrs);
        // Call the deprecated generic method
        pv.generic("genericAttr");
        assertTrue(pv.isValid());

        // Missing attribute case
        pv = validator("genericTag", new AttributesImpl());
        pv.generic("missingAttr");
        assertFalse(pv.isValid());
    }

    @Test
    public void isValid_initiallyTrueAndBecomesFalseAfterFailure() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "foo", "CDATA", "bar");
        PreconditionValidator pv = validator("stateTag", attrs);
        assertTrue(pv.isValid()); // initial state
        pv.validateGivenAttribute("nonExisting"); // should set invalid
        assertFalse(pv.isValid());
    }
}
