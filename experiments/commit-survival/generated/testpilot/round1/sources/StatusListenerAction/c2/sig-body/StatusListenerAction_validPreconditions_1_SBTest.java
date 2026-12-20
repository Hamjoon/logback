package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerAction_validPreconditions_1_SBTest {

    // expose the protected method for testing
    private static class TestableStatusListenerAction extends StatusListenerAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // ----- scenario 1: missing class attribute -----
        Attributes missingAttrs = mock(Attributes.class);
        when(missingAttrs.getValue("class")).thenReturn(null); // CLASS_ATTRIBUTE is "class"

        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);

        TestableStatusListenerAction actionMissing = spy(new TestableStatusListenerAction());

        boolean resultMissing = actionMissing.callValidPreconditions(ctx, "statusListener", missingAttrs);
        assertFalse("validPreconditions should return false when class attribute is missing", resultMissing);
        verify(actionMissing, times(1)).addError(Mockito.anyString());

        // ----- scenario 2: class attribute present -----
        Attributes presentAttrs = mock(Attributes.class);
        when(presentAttrs.getValue("class")).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        TestableStatusListenerAction actionPresent = spy(new TestableStatusListenerAction());

        boolean resultPresent = actionPresent.callValidPreconditions(ctx, "statusListener", presentAttrs);
        assertTrue("validPreconditions should return true when class attribute is provided", resultPresent);
        verify(actionPresent, never()).addError(Mockito.anyString());
    }
}
