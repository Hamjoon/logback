package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class StatusListenerAction_validPreconditions_1_STest {

    /**
     * Helper subclass that exposes the protected {@code validPreconditions} method as public.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // 1️⃣  Attributes without a "class" attribute – should fail the pre‑condition.
        Attributes attrsMissingClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingClass.getValue("class")).thenReturn(null);
        boolean resultMissing = action.callValidPreconditions(mockContext, "statusListener", attrsMissingClass);
        assertFalse("validPreconditions should return false when the 'class' attribute is missing", resultMissing);

        // 2️⃣  Attributes with a non‑empty "class" attribute – should satisfy the pre‑condition.
        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithClass.getValue("class")).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");
        boolean resultPresent = action.callValidPreconditions(mockContext, "statusListener", attrsWithClass);
        assertTrue("validPreconditions should return true when a non‑empty 'class' attribute is supplied", resultPresent);
    }
}
