package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link ThenAction}.
 * The method delegates to {@link PreconditionValidator#validateZeroAttributes()}
 * and returns the validator's {@code isValid()} result.
 *
 * This test verifies both the successful (no attributes) and failing (one attribute)
 * paths in a single {@code @Test} method as required.
 */
public class ThenAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ThenAction thenAction = new ThenAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "then";

        // ---- Case 1: zero attributes (should be valid) ----
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);

        boolean resultEmpty = thenAction.validPreconditions(mockContext, elementName, emptyAttrs);
        assertThat("validPreconditions should return true when there are no attributes", resultEmpty, is(true));

        // ---- Case 2: one attribute present (should be invalid) ----
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        // The validator may query the attribute name; provide a dummy value to avoid NPE.
        Mockito.when(nonEmptyAttrs.getQName(0)).thenReturn("dummy");

        boolean resultNonEmpty = thenAction.validPreconditions(mockContext, elementName, nonEmptyAttrs);
        assertThat("validPreconditions should return false when attributes are present", resultNonEmpty, is(false));
    }
}
