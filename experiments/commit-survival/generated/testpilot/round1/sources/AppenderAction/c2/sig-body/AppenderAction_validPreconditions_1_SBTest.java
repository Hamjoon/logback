package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderAction_validPreconditions_1_SBTest {

    // Helper subclass to expose the protected method
    private static class TestableAppenderAction extends AppenderAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mock the interpretation context (its behaviour is not needed for this test)
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);

        // --------- Scenario 1: all required attributes are present and valid ----------
        Attributes validAttrs = mock(Attributes.class);
        // a real Appender implementation that can be loaded by Logback
        when(validAttrs.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");
        when(validAttrs.getValue("name")).thenReturn("consoleAppender");

        TestableAppenderAction action = new TestableAppenderAction();
        boolean validResult = action.callValidPreconditions(ic, "appender", validAttrs);
        assertTrue("validPreconditions should return true when class and name attributes are correct", validResult);

        // --------- Scenario 2: missing required 'class' attribute ----------
        Attributes missingClassAttrs = mock(Attributes.class);
        when(missingClassAttrs.getValue("class")).thenReturn(null); // class attribute absent
        when(missingClassAttrs.getValue("name")).thenReturn("noClassAppender");

        boolean missingClassResult = action.callValidPreconditions(ic, "appender", missingClassAttrs);
        assertFalse("validPreconditions should return false when the 'class' attribute is missing", missingClassResult);
    }
}
