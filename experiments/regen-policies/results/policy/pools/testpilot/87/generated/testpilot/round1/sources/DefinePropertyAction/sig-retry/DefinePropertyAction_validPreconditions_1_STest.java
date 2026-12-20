package ch.qos.logback.core.joran.action;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefinePropertyAction_validPreconditions_1_STest {

    // Subclass to expose the protected method for testing
    private static class TestDefinePropertyAction extends DefinePropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Use a real SaxEventInterpretationContext (with a real LoggerContext) instead of a mock.
        // This avoids null‑pointer side‑effects inside the method under test.
        LoggerContext loggerContext = new LoggerContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(loggerContext);

        // Mock only the Attributes – the method under test only queries attribute values.
        Attributes attrs = mock(Attributes.class);

        TestDefinePropertyAction action = new TestDefinePropertyAction();

        // 1. name is null -> should be false
        assertFalse("Precondition should fail when name is null",
                action.callValidPreconditions(ic, null, attrs));

        // 2. name present but neither 'value' nor 'resource' attribute set -> false
        when(attrs.getValue("value")).thenReturn(null);
        when(attrs.getValue("resource")).thenReturn(null);
        assertFalse("Precondition should fail when both value and resource are missing",
                action.callValidPreconditions(ic, "someName", attrs));

        // 3. name present and 'value' attribute set -> true
        when(attrs.getValue("value")).thenReturn("someValue");
        when(attrs.getValue("resource")).thenReturn(null);
        assertTrue("Precondition should pass when value attribute is provided",
                action.callValidPreconditions(ic, "someName", attrs));

        // 4. name present and 'resource' attribute set -> true
        when(attrs.getValue("value")).thenReturn(null);
        when(attrs.getValue("resource")).thenReturn("someResource");
        assertTrue("Precondition should pass when resource attribute is provided",
                action.callValidPreconditions(ic, "someName", attrs));
    }
}
