package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SiftAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- case 1: zero attributes (should be valid) ----
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);

        boolean okEmpty = action.validPreconditions(ctx, "sift", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", okEmpty);

        // ---- case 2: one attribute present (should be invalid) ----
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        // stub the methods that PreconditionValidator may call on the attribute
        Mockito.when(nonEmptyAttrs.getLocalName(Mockito.anyInt())).thenReturn("dummy");
        Mockito.when(nonEmptyAttrs.getQName(Mockito.anyInt())).thenReturn("dummy");
        Mockito.when(nonEmptyAttrs.getValue(Mockito.anyInt())).thenReturn("value");

        boolean okNonEmpty = action.validPreconditions(ctx, "sift", nonEmptyAttrs);
        assertFalse("validPreconditions should return false when attributes are present", okNonEmpty);
    }
}
