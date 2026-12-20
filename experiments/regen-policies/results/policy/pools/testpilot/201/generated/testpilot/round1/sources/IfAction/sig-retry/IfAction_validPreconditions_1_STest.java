package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfAction_validPreconditions_1_STest {

    /**
     * Helper subclass that makes the protected {@code validPreconditions} method
     * publicly accessible for testing.
     */
    private static class TestableIfAction extends IfAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // 1. Happy path – correct element name and a non‑null condition attribute
        Mockito.when(attrs.getValue("condition")).thenReturn("true");
        assertTrue("validPreconditions should return true for a proper <if> element",
                action.callValidPreconditions(ctx, "if", attrs));

        // 2. Missing condition attribute – should be rejected
        Mockito.when(attrs.getValue("condition")).thenReturn(null);
        assertFalse("validPreconditions should return false when the condition attribute is missing",
                action.callValidPreconditions(ctx, "if", attrs));

        // 3. Unexpected element name – the current implementation of IfAction
        //    does not validate the element name, it only checks the presence of
        //    the condition attribute. Therefore the call should still succeed
        //    when the condition attribute is present.
        Mockito.when(attrs.getValue("condition")).thenReturn("true");
        assertTrue("validPreconditions should return true even for an unexpected element name "
                        + "as long as the condition attribute is present",
                action.callValidPreconditions(ctx, "notIf", attrs));
    }
}
