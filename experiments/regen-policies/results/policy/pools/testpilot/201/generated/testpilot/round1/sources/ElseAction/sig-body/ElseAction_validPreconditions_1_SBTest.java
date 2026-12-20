package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link ElseAction}.
 * The method delegates to {@link PreconditionValidator#validateZeroAttributes()}
 * and returns the validator's {@code isValid()} result.
 *
 * <p>We verify both the “no attributes” (valid) and “some attributes” (invalid)
 * paths in a single {@code @Test} method as required.</p>
 */
public class ElseAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ElseAction elseAction = new ElseAction();

        // A mock interpretation context – its behaviour is not exercised by the method.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // ----------- Case 1: zero attributes (should be valid) -------------
        Attributes zeroAttrs = Mockito.mock(Attributes.class);
        Mockito.when(zeroAttrs.getLength()).thenReturn(0);

        boolean resultZero = elseAction.validPreconditions(mockContext, "else", zeroAttrs);
        assertThat("validPreconditions should return true when there are no attributes", resultZero, is(true));

        // ----------- Case 2: one attribute (should be invalid) -------------
        Attributes oneAttr = Mockito.mock(Attributes.class);
        Mockito.when(oneAttr.getLength()).thenReturn(1);
        // The validator may call getQName/getValue; stub them to avoid NPEs.
        Mockito.when(oneAttr.getQName(0)).thenReturn("dummy");
        Mockito.when(oneAttr.getValue(0)).thenReturn("value");

        boolean resultOne = elseAction.validPreconditions(mockContext, "else", oneAttr);
        assertThat("validPreconditions should return false when attributes are present", resultOne, is(false));
    }
}
