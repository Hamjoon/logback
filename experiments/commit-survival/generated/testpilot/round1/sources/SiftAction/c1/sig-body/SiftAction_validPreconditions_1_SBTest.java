package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SiftAction_validPreconditions_1_SBTest {

    /**
     * Subclass that makes the protected {@code validPreconditions} method visible for testing.
     */
    private static class TestableSiftAction extends SiftAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- case 1: no attributes (should be valid) ----
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);
        boolean resultEmpty = action.callValidPreconditions(ctx, "sift", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", resultEmpty);

        // ---- case 2: at least one attribute (should be invalid) ----
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        boolean resultNonEmpty = action.callValidPreconditions(ctx, "sift", nonEmptyAttrs);
        assertFalse("validPreconditions should return false when attributes are present", resultNonEmpty);
    }
}
