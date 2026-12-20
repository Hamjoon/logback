package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ElseAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- Case 1: no attributes (should be valid) ----
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);

        // Act
        boolean resultEmpty = action.validPreconditions(ctx, "else", emptyAttrs);

        // Assert
        assertTrue("validPreconditions should return true when there are no attributes", resultEmpty);

        // ---- Case 2: some attributes (should be invalid) ----
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        Mockito.when(nonEmptyAttrs.getLocalName(0)).thenReturn("unexpected");
        Mockito.when(nonEmptyAttrs.getValue(0)).thenReturn("value");
        // Provide stubs for methods that PreconditionValidator might call during error reporting
        Mockito.when(nonEmptyAttrs.getQName(0)).thenReturn("unexpected");
        Mockito.when(nonEmptyAttrs.getURI(0)).thenReturn("");

        // Act
        boolean resultNonEmpty = action.validPreconditions(ctx, "else", nonEmptyAttrs);

        // Assert
        assertFalse("validPreconditions should return false when attributes are present", resultNonEmpty);
    }
}
