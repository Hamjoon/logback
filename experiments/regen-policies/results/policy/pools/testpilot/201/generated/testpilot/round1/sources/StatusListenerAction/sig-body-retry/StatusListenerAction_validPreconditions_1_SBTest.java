package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class StatusListenerAction_validPreconditions_1_SBTest {

    /**
     * Tests {@link StatusListenerAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     * The test covers both the failure case (missing/empty class attribute) and the success case
     * (valid class attribute). It also verifies that an error message is recorded when the
     * class attribute is missing.
     */
    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Setup common mocks
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        // No need to stub getLineNumber() – the implementation will use the default value.

        // --------------------------------------------------------------------
        // 1) Failure scenario – missing class attribute
        // --------------------------------------------------------------------
        Attributes missingAttr = mock(Attributes.class);
        when(missingAttr.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn(null);

        TestableStatusListenerAction action = new TestableStatusListenerAction();

        boolean resultMissing = action.validPreconditions(ctx, "statusListener", missingAttr);
        assertFalse("validPreconditions should return false when class attribute is missing", resultMissing);
        assertNotNull("An error message should have been recorded", action.lastErrorMessage);
        assertThat(action.lastErrorMessage, containsString("Missing class name"));
        // The exact line number may vary; we only check that the message mentions a line.
        assertThat(action.lastErrorMessage, containsString("line"));

        // --------------------------------------------------------------------
        // 2) Success scenario – valid class attribute
        // --------------------------------------------------------------------
        Attributes presentAttr = mock(Attributes.class);
        when(presentAttr.getValue(StatusListenerAction.CLASS_ATTRIBUTE))
                .thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        // reset the captured error
        action.lastErrorMessage = null;

        boolean resultPresent = action.validPreconditions(ctx, "statusListener", presentAttr);
        assertTrue("validPreconditions should return true when class attribute is present", resultPresent);
        assertNull("No error should be recorded for a valid class attribute", action.lastErrorMessage);
    }

    /**
     * A thin subclass that exposes the protected {@code validPreconditions} method
     * and captures calls to {@code addError}.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            // capture the message instead of delegating to the real implementation
            this.lastErrorMessage = msg;
        }
    }
}
