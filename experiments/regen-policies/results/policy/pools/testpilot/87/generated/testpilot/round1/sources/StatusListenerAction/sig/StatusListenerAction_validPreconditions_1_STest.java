package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerAction_validPreconditions_1_STest {

    // expose the protected method for testing
    private static class TestableStatusListenerAction extends StatusListenerAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // ---- Scenario 1: valid class attribute that implements StatusListener ----
        Mockito.when(attrs.getValue("class"))
                .thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");
        boolean ok = action.callValidPreconditions(ctx, "myListener", attrs);
        assertTrue("validPreconditions should return true for a proper StatusListener class", ok);

        // ---- Scenario 2: missing class attribute ----
        Mockito.reset(attrs);
        Mockito.when(attrs.getValue("class")).thenReturn(null);
        boolean missingClass = action.callValidPreconditions(ctx, "myListener", attrs);
        assertFalse("validPreconditions should return false when the 'class' attribute is missing", missingClass);

        // ---- Scenario 3: class exists but does NOT implement StatusListener ----
        Mockito.reset(attrs);
        // Use a class that is on the classpath but does not implement StatusListener, e.g., java.lang.String
        Mockito.when(attrs.getValue("class")).thenReturn("java.lang.String");
        boolean wrongType = action.callValidPreconditions(ctx, "myListener", attrs);
        assertFalse("validPreconditions should return false when the class does not implement StatusListener", wrongType);
    }
}
