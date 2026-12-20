package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange – a mock interpretation context (its behaviour is not relevant for this test)
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        SiftAction action = new SiftAction();

        // -------------------------------------------------
        // Case 1: zero attributes – should be valid
        // -------------------------------------------------
        Attributes attrsZero = mock(Attributes.class);
        when(attrsZero.getLength()).thenReturn(0);

        boolean resultZero = action.validPreconditions(ctx, "sift", attrsZero);
        assertTrue("validPreconditions should return true when no attributes are supplied", resultZero);

        // -------------------------------------------------
        // Case 2: one (or more) attribute – should be invalid
        // -------------------------------------------------
        Attributes attrsNonZero = mock(Attributes.class);
        when(attrsNonZero.getLength()).thenReturn(1);
        // The validator may query the attribute name/value for error reporting;
        // provide harmless stubs to avoid NullPointerExceptions.
        when(attrsNonZero.getQName(0)).thenReturn("unexpected");
        when(attrsNonZero.getValue(0)).thenReturn("value");

        boolean resultNonZero = action.validPreconditions(ctx, "sift", attrsNonZero);
        assertFalse("validPreconditions should return false when attributes are supplied", resultNonZero);
    }
}
