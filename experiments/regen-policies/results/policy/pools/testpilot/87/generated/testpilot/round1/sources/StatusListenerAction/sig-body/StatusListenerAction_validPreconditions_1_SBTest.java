package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code validPreconditions} method of {@link StatusListenerAction}.
 */
public class StatusListenerAction_validPreconditions_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code validPreconditions}
     * method for testing.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String elementName,
                                       Attributes attrs) {
            return validPreconditions(ctx, elementName, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Scenario 1: missing "class" attribute → should return false and log error
        // --------------------------------------------------------------------
        TestableStatusListenerAction action = Mockito.spy(new TestableStatusListenerAction());

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue(Mockito.eq("class"))).thenReturn(null);

        boolean resultMissing = action.callValidPreconditions(ctx, "statusListener", attrsMissing);
        assertFalse("validPreconditions should return false when class attribute is missing", resultMissing);

        // capture the error message added by the action
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(action, Mockito.times(1)).addError(errorCaptor.capture());
        assertThat("Error message should mention missing class name",
                errorCaptor.getValue(), containsString("Missing class name"));

        // --------------------------------------------------------------------
        // Scenario 2: valid "class" attribute → should return true and not add error
        // --------------------------------------------------------------------
        Attributes attrsPresent = Mockito.mock(Attributes.class);
        Mockito.when(attrsPresent.getValue(Mockito.eq("class")))
               .thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean resultPresent = action.callValidPreconditions(ctx, "statusListener", attrsPresent);
        assertTrue("validPreconditions should return true when class attribute is present", resultPresent);

        // No additional error should have been logged for the successful case
        Mockito.verify(action, Mockito.times(1)).addError(Mockito.anyString());
    }
}
