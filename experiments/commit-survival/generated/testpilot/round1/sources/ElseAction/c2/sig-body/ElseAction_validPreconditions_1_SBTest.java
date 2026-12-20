package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ElseAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ElseAction elseAction = new ElseAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "else";

        // ---- Case 1: No attributes (should be valid) ----
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes
        boolean resultEmpty = elseAction.validPreconditions(context, elementName, emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", resultEmpty);

        // ---- Case 2: One attribute present (should be invalid) ----
        AttributesImpl attrsWithOne = new AttributesImpl();
        attrsWithOne.addAttribute("", "attr", "attr", "CDATA", "value");
        boolean resultWithAttr = elseAction.validPreconditions(context, elementName, attrsWithOne);
        assertFalse("validPreconditions should return false when attributes are present", resultWithAttr);
    }
}
