package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class SiftAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);

        // --------- case 1: zero attributes (should be valid) ----------
        Attributes zeroAttrs = Mockito.mock(Attributes.class);
        Mockito.when(zeroAttrs.getLength()).thenReturn(0);

        boolean validResult = action.validPreconditions(context, "sift", zeroAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", validResult);

        // --------- case 2: non‑zero attributes (should be invalid) ----------
        Attributes nonZeroAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonZeroAttrs.getLength()).thenReturn(1);
        // Stub the methods that PreconditionValidator may call for the first attribute
        Mockito.when(nonZeroAttrs.getQName(0)).thenReturn("dummy");
        Mockito.when(nonZeroAttrs.getValue(0)).thenReturn("value");

        boolean invalidResult = action.validPreconditions(context, "sift", nonZeroAttrs);
        assertFalse("validPreconditions should return false when attributes are present", invalidResult);
    }
}
