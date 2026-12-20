package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ThenAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class ThenAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ThenAction thenAction = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // 1) No precondition attribute – should be valid (true)
        Attributes emptyAttrs = new AttributesImpl();
        boolean resultNoPre = thenAction.validPreconditions(ctx, "then", emptyAttrs);
        assertTrue("validPreconditions should return true when no precondition attribute is present", resultNoPre);

        // 2) With a precondition attribute – should be invalid (false)
        AttributesImpl attrsWithPre = new AttributesImpl();
        attrsWithPre.addAttribute("", "precondition", "precondition", "CDATA", "true");
        boolean resultWithPre = thenAction.validPreconditions(ctx, "then", attrsWithPre);
        assertFalse("validPreconditions should return false when a precondition attribute is present", resultWithPre);
    }
}
