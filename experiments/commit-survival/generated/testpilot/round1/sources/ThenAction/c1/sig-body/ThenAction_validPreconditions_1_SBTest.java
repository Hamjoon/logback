package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ThenAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ThenAction thenAction = new ThenAction();

        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);

        // Attributes with zero entries – should be valid
        Attributes zeroAttrs = mock(Attributes.class);
        when(zeroAttrs.getLength()).thenReturn(0);

        // Attributes with one entry – should be invalid
        Attributes oneAttrs = mock(Attributes.class);
        when(oneAttrs.getLength()).thenReturn(1);
        // The validator may query the name/value of the attribute; provide dummy data
        when(oneAttrs.getQName(0)).thenReturn("dummy");
        when(oneAttrs.getValue(0)).thenReturn("value");

        // Act
        boolean resultZero = thenAction.validPreconditions(ctx, "then", zeroAttrs);
        boolean resultOne  = thenAction.validPreconditions(ctx, "then", oneAttrs);

        // Assert
        assertThat("validPreconditions should return true when there are no attributes", resultZero, is(true));
        assertThat("validPreconditions should return false when attributes are present", resultOne, is(false));
    }
}
