package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PreconditionValidatorTest {

    /**
     * Simple {@link ContextAware} implementation that records every call to
     * {@link #addError(String)} so that we can assert on the generated messages.
     */
    private static class RecordingOrigin extends ContextAwareBase {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg); // keep default behaviour (adds a Status)
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /**
     * Minimal {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * implementation – the validator never calls any method on it, so an
     * empty stub is sufficient.
     */
    private static class DummySaxEventInterpreter implements ch.qos.logback.core.joran.spi.SaxEventInterpreter {
        // No methods are required for the tests.
    }

    /**
     * Helper that builds a {@link PreconditionValidator} ready for testing.
     *
     * @param attrs the attribute set to be used by the validator (may be {@code null})
     * @return a fresh validator instance
     */
    private PreconditionValidator createValidator(AttributesImpl attrs) {
        // origin with a null Context (the validator only copies the context)
        RecordingOrigin origin = new RecordingOrigin();

        // SaxEventInterpretationContext needs a Context (we pass null) and an interpreter.
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(null,
                new DummySaxEventInterpreter());

        // tag name used in error messages
        String tag = "testTag";

        return new PreconditionValidator(origin, seic, tag, attrs);
    }

    @Test
    public void testValidateZeroAttributes_WithNullAttributes_ShouldStayValid() {
        PreconditionValidator validator = createValidator(null);
        validator.validateZeroAttributes();
        assertTrue("Validator must stay valid when attributes are null", validator.isValid());
    }

    @Test
    public void testValidateZeroAttributes_WithNonZeroLength_ShouldAddErrorAndBeInvalid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "attr", "CDATA", "value");

        RecordingOrigin origin = new RecordingOrigin();
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(null,
                new DummySaxEventInterpreter());

        PreconditionValidator validator = new PreconditionValidator(origin, seic, "myTag", attrs);
        validator.validateZeroAttributes();

        assertFalse("Validator must be invalid when attributes are present", validator.isValid());
        assertEquals(1, origin.getErrorMessages().size());
        assertTrue("Error message must mention the tag name",
                origin.getErrorMessages().get(0).contains("[myTag]"));
        assertTrue("Error message must mention 'should have no attributes'",
                origin.getErrorMessages().get(0).contains("should have no attributes"));
    }

    @Test
    public void testValidateGivenAttribute_MissingAttribute_ShouldAddMissingError() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(Action.NAME_ATTRIBUTE); // name attribute is missing

        assertFalse("Validator must be invalid when required attribute is missing", validator.isValid());

        // The origin is stored inside the validator (as its declared origin)
        ContextAwareBase origin = (ContextAwareBase) validator.getDeclaredOrigin();
        assertTrue("Origin must have recorded an error", origin instanceof RecordingOrigin);
        RecordingOrigin recOrigin = (RecordingOrigin) origin;
        assertEquals(1, recOrigin.getErrorMessages().size());
        String msg = recOrigin.getErrorMessages().get(0);
        assertTrue("Missing attribute message must contain attribute name",
                msg.contains("Missing attribute [" + Action.NAME_ATTRIBUTE + "]"));
        assertTrue("Message must contain location suffix",
                msg.contains("See element [testTag]"));
    }

    @Test
    public void testValidateGivenAttribute_PresentAttribute_ShouldStayValid() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Foo");

        PreconditionValidator validator = createValidator(attrs);
        validator.validateGivenAttribute(Action.CLASS_ATTRIBUTE);

        assertTrue("Validator must stay valid when attribute is present and non‑empty", validator.isValid());

        // No error should have been recorded
        ContextAwareBase origin = (ContextAwareBase) validator.getDeclaredOrigin();
        RecordingOrigin recOrigin = (RecordingOrigin) origin;
        assertTrue("No error should be recorded", recOrigin.getErrorMessages().isEmpty());
    }

    @Test
    public void testIsInvalidAttribute_VariousEdgeCases() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "nullAttr", "CDATA", null);
        attrs.addAttribute("", "", "emptyAttr", "CDATA", "");
        attrs.addAttribute("", "", "spaceAttr", "CDATA", "   ");

        PreconditionValidator validator = createValidator(attrs);

        assertTrue("null value should be considered invalid",
                validator.isInvalidAttribute("nullAttr"));
        assertTrue("empty string should be considered invalid",
                validator.isInvalidAttribute("emptyAttr"));
        assertTrue("string with only spaces should be considered invalid",
                validator.isInvalidAttribute("spaceAttr"));
    }

    @Test
    public void testConvenienceValidateMethods_CallValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        // only provide VALUE_ATTR, leave others missing
        attrs.addAttribute("", "", JoranConstants.VALUE_ATTR, "CDATA", "someValue");

        PreconditionValidator validator = createValidator(attrs);

        // name attribute missing -> should become invalid
        validator.validateNameAttribute();
        assertFalse("Validator must be invalid after missing name attribute", validator.isValid());

        // reset with fresh validator for next check
        validator = createValidator(attrs);
        validator.validateValueAttribute(); // present
        assertTrue("Validator must stay valid when value attribute is present", validator.isValid());

        // reset again for ref attribute (missing)
        validator = createValidator(attrs);
        validator.validateRefAttribute();
        assertFalse("Validator must be invalid when ref attribute is missing", validator.isValid());
    }

    @Test
    public void testGenericDeprecatedMethod_DelegatesToValidateGivenAttribute() {
        AttributesImpl attrs = new AttributesImpl(); // no attributes

        PreconditionValidator validator = createValidator(attrs);
        validator.generic(Action.NAME_ATTRIBUTE); // deprecated path

        assertFalse("Validator must be invalid after generic call with missing attribute", validator.isValid());

        ContextAwareBase origin = (ContextAwareBase) validator.getDeclaredOrigin();
        RecordingOrigin recOrigin = (RecordingOrigin) origin;
        assertEquals(1, recOrigin.getErrorMessages().size());
        assertTrue(recOrigin.getErrorMessages().get(0).contains("Missing attribute [" + Action.NAME_ATTRIBUTE + "]"));
    }

    @Test
    public void testAddMissingAttributeError_ProducesCorrectMessage() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);

        // Directly invoke the protected method via the public wrapper
        validator.addMissingAttributeError("myAttr");

        ContextAwareBase origin = (ContextAwareBase) validator.getDeclaredOrigin();
        RecordingOrigin recOrigin = (RecordingOrigin) origin;
        assertEquals(1, recOrigin.getErrorMessages().size());

        String expectedSuffix = validator.getLocationSuffix();
        String actualMessage = recOrigin.getErrorMessages().get(0);
        assertTrue("Message must contain the attribute name", actualMessage.contains("[myAttr]"));
        assertTrue("Message must contain the location suffix", actualMessage.endsWith(expectedSuffix));
    }

    @Test
    public void testGetLocationSuffix_FormatsCorrectly() {
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(attrs);
        String suffix = validator.getLocationSuffix();

        assertTrue("Suffix must start with 'See element ['", suffix.startsWith("See element ["));
        assertTrue("Suffix must contain the tag name", suffix.contains("testTag"));
        assertTrue("Suffix must mention 'near line'", suffix.contains("near line"));
    }

    @Test
    public void testIsValid_DefaultAndAfterFailures() {
        // default state – should be valid
        PreconditionValidator validator = createValidator(new AttributesImpl());
        assertTrue("New validator must be valid", validator.isValid());

        // induce a failure via missing attribute
        validator.validateClassAttribute(); // attribute not present
        assertFalse("Validator must become invalid after a failure", validator.isValid());
    }
}
