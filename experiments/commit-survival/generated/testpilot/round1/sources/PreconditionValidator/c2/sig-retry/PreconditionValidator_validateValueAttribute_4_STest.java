package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidator_validateValueAttribute_4_STest {

    /**
     * Helper that creates a {@link PreconditionValidator} with the supplied
     * {@code value} attribute.  The constructor of {@code PreconditionValidator}
     * requires a {@link ContextAware}, a {@link SaxEventInterpretationContext},
     * the element name and the {@link Attributes} object that contains the XML
     * attributes.
     */
    private PreconditionValidator createValidator(String elementName, String value) {
        // 1. a minimal ContextAware implementation (ContextAwareBase is sufficient)
        ContextAware contextAware = new ContextAwareBase() {};

        // 2. the interpretation context – it only needs a Context instance
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(new ContextBase());

        // 3. build the Attributes object; if {@code value} is null we simply do
        //    not add the attribute (simulating a missing attribute)
        AttributesImpl attrs = new AttributesImpl();
        if (value != null) {
            attrs.addAttribute("", "", "value", "CDATA", value);
        }

        // 4. instantiate the validator with the prepared arguments
        return new PreconditionValidator(contextAware, interpretationContext, elementName, attrs);
    }

    @Test
    public void testValidateValueAttribute() {
        // -----------------------------------------------------------------
        // 1) Happy‑path: a non‑empty value attribute should be accepted and the
        //    same validator instance should be returned.
        // -----------------------------------------------------------------
        PreconditionValidator happyValidator = createValidator("testElement", "someNonEmptyValue");

        // The method under test should return the validator itself (i.e. a
        // non‑null reference) when the value attribute is valid.
        PreconditionValidator happyResult = happyValidator.validateValueAttribute();
        assertNotNull("Validator should return a non‑null instance for a valid value", happyResult);
        assertSame("Returned instance should be the original validator", happyValidator, happyResult);

        // -----------------------------------------------------------------
        // 2) Error‑path: a missing (null) value attribute should be rejected and
        //    the method should return null.
        // -----------------------------------------------------------------
        PreconditionValidator missingValidator = createValidator("testElement", null);
        PreconditionValidator missingResult = missingValidator.validateValueAttribute();
        assertNull("Validator should return null when the value attribute is missing", missingResult);

        // -----------------------------------------------------------------
        // 3) Error‑path: an empty string value attribute should also be rejected.
        // -----------------------------------------------------------------
        PreconditionValidator emptyValidator = createValidator("testElement", "");
        PreconditionValidator emptyResult = emptyValidator.validateValueAttribute();
        assertNull("Validator should return null when the value attribute is empty", emptyResult);
    }
}
