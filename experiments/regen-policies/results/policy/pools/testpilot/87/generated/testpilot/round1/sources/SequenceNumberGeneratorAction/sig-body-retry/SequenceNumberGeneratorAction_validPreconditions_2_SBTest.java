package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_SBTest {

    /**
     * Tests {@link SequenceNumberGeneratorAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     * <p>
     * The method delegates to {@code PreconditionValidator.validateClassAttribute()} and returns the
     * validator's {@code isValid()} result.  The validator checks that a {@code class} attribute is present
     * and that the referenced class can be loaded.  Therefore we verify three scenarios:
     * <ul>
     *   <li>a valid class name – the method should return {@code true}</li>
     *   <li>an invalid (non‑existent) class name – the method should return {@code false}</li>
     *   <li>no {@code class} attribute – the method should return {@code false}</li>
     * </ul>
     */
    @Test
    public void testValidPreconditions() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "sequenceNumberGenerator";

        // 1. Valid class attribute (java.lang.String can always be loaded)
        AttributesImpl validAttrs = new AttributesImpl();
        validAttrs.addAttribute("", "", "class", "CDATA", "java.lang.String");
        boolean validResult = action.validPreconditions(context, elementName, validAttrs);
        assertTrue("validPreconditions should return true for a loadable class", validResult);

        // 2. Invalid class attribute (non‑existent class)
        AttributesImpl invalidAttrs = new AttributesImpl();
        invalidAttrs.addAttribute("", "", "class", "CDATA", "non.existent.FooBar");
        boolean invalidResult = action.validPreconditions(context, elementName, invalidAttrs);
        assertFalse("validPreconditions should return false for an unloadable class", invalidResult);

        // 3. Missing class attribute
        AttributesImpl missingAttrs = new AttributesImpl(); // empty attribute set
        boolean missingResult = action.validPreconditions(context, elementName, missingAttrs);
        assertFalse("validPreconditions should return false when the class attribute is missing", missingResult);
    }
}
