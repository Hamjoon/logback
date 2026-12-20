package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyAction#validPreconditions(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}.
 */
public class PropertyAction_validPreconditions_1_SBTest {

    /**
     * Subclass that records the last warning message passed to {@code addWarn}.
     */
    private static class TestablePropertyAction extends PropertyAction {
        String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {   // changed to public to match the overridden method
            lastWarnMessage = msg;
            super.addWarn(msg);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act & Assert – case 1: deprecated element name triggers a warning
        boolean result1 = action.validPreconditions(ctx, "substitutionProperty", null);
        assertTrue("validPreconditions should always return true", result1);
        assertEquals(
                "[substitutionProperty] element has been deprecated. Please use the [variable] element instead.",
                action.lastWarnMessage
        );

        // Act & Assert – case 2: non‑deprecated element name does not trigger a warning
        action.lastWarnMessage = null; // reset
        boolean result2 = action.validPreconditions(ctx, "variable", null);
        assertTrue("validPreconditions should always return true", result2);
        assertNull("No warning should be recorded for non‑deprecated element", action.lastWarnMessage);
    }
}
