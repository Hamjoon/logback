package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ThenAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Case 1: zero attributes -> should be valid
        Attributes zeroAttrs = new AttributesImpl(); // empty attribute list
        boolean zeroResult = action.validPreconditions(ctx, "then", zeroAttrs);
        assertTrue("validPreconditions should return true when no attributes are supplied", zeroResult);

        // Case 2: one attribute -> should be invalid
        AttributesImpl oneAttr = new AttributesImpl();
        oneAttr.addAttribute("", "attr", "attr", "CDATA", "value");
        boolean oneResult = action.validPreconditions(ctx, "then", oneAttr);
        assertFalse("validPreconditions should return false when attributes are supplied", oneResult);
    }
}
