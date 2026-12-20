package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefAction_validPreconditions_1_STest {

    /**
     * Subclass that makes the protected {@code validPreconditions} method visible for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        boolean callValidPreconditions(InterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // ----- happy path : ref attribute present and parent is an AppenderAttachable -----
        Attributes attrsWithRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithRef.getValue("ref")).thenReturn("myAppender");

        // mock the interpretation context so that peekObject() returns a suitable parent model
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        AppenderAttachable parent = Mockito.mock(AppenderAttachable.class);
        Mockito.when(ic.peekObject()).thenReturn(parent);

        TestableAppenderRefAction action = new TestableAppenderRefAction();
        boolean happyResult = action.callValidPreconditions(ic, "appender-ref", attrsWithRef);
        assertTrue("validPreconditions should return true when 'ref' attribute is present and parent is an AppenderAttachable", happyResult);

        // ----- error path : missing ref attribute -----
        Attributes attrsWithoutRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutRef.getValue("ref")).thenReturn(null); // simulate missing attribute

        // reuse the same context (parent is still acceptable)
        boolean missingRefResult = action.callValidPreconditions(ic, "appender-ref", attrsWithoutRef);
        assertFalse("validPreconditions should return false when 'ref' attribute is missing or empty", missingRefResult);
    }
}
