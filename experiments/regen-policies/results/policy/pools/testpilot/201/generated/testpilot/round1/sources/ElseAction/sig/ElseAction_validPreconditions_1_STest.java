package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ElseAction_validPreconditions_1_STest {

    /**
     * A thin wrapper that makes the protected {@code validPreconditions} method
     * visible for the test.
     */
    private static class TestableElseAction extends ElseAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                         String name,
                                         Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- Case 1: empty Attributes (no pre‑conditions) -----------------
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);
        boolean resultEmpty = action.callValidPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", resultEmpty);

        // ---- Case 2: non‑empty Attributes (illegal pre‑conditions) ----------
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        Mockito.when(nonEmptyAttrs.getLocalName(0)).thenReturn("someAttribute");
        Mockito.when(nonEmptyAttrs.getValue(0)).thenReturn("someValue");
        boolean resultNonEmpty = action.callValidPreconditions(ctx, "else", nonEmptyAttrs);
        assertFalse("validPreconditions should return false when attributes are present", resultNonEmpty);
    }
}
