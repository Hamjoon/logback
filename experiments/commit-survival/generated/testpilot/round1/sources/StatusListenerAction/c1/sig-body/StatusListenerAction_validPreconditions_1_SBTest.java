package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code StatusListenerAction#validPreconditions} method.
 */
public class StatusListenerAction_validPreconditions_1_SBTest {

    /**
     * Subclass that exposes the protected {@code validPreconditions} method and captures
     * any error messages added via {@code addError}.
     */
    private static class TestStatusListenerAction extends StatusListenerAction {
        String lastErrorMessage = null;

        @Override
        protected void addError(String msg) {
            // capture the error instead of delegating to the real logging infrastructure
            this.lastErrorMessage = msg;
        }

        /** Public wrapper to invoke the protected method under test. */
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestStatusListenerAction action = new TestStatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // --------------------------------------------------------------------
        // Case 1: missing class attribute (null) -> should fail and log error
        // --------------------------------------------------------------------
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn(null);

        boolean resultMissing = action.callValidPreconditions(ctx, "statusListener", attrsMissing);

        assertFalse("validPreconditions should return false when class attribute is missing", resultMissing);
        assertNotNull("An error message should be recorded", action.lastErrorMessage);
        assertThat("Error message should mention missing class name",
                action.lastErrorMessage, containsString("Missing class name for statusListener"));

        // --------------------------------------------------------------------
        // Case 2: class attribute present -> should succeed and not log error
        // --------------------------------------------------------------------
        action.lastErrorMessage = null; // reset
        Attributes attrsPresent = Mockito.mock(Attributes.class);
        Mockito.when(attrsPresent.getValue(StatusListenerAction.CLASS_ATTRIBUTE))
               .thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean resultPresent = action.callValidPreconditions(ctx, "statusListener", attrsPresent);

        assertTrue("validPreconditions should return true when class attribute is present", resultPresent);
        assertNull("No error message should be recorded when preconditions are satisfied", action.lastErrorMessage);
    }
}
