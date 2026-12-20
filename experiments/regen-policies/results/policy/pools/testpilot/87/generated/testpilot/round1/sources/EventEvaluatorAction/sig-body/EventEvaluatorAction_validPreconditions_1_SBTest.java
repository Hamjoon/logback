package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- Positive case: name attribute is present and non‑empty ----
        AttributesImpl attrsValid = new AttributesImpl();
        // add attribute: (uri, localName, qName, type, value)
        attrsValid.addAttribute("", "name", "name", "CDATA", "myEvaluator");

        // Act
        boolean validResult = action.validPreconditions(context, "eventEvaluator", attrsValid);

        // Assert
        assertTrue("validPreconditions should return true when a non‑empty 'name' attribute is supplied",
                validResult);

        // ---- Negative case: name attribute is missing ----
        AttributesImpl attrsMissing = new AttributesImpl(); // no attributes added

        // Act
        boolean missingResult = action.validPreconditions(context, "eventEvaluator", attrsMissing);

        // Assert
        assertFalse("validPreconditions should return false when the 'name' attribute is missing",
                missingResult);
    }
}
