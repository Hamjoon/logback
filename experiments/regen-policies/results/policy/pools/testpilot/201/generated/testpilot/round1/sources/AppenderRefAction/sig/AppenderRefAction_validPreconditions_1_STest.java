package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.LoggerModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefAction_validPreconditions_1_STest {

    /**
     * Subclass that makes the protected {@code validPreconditions} method visible for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // ----- happy path : ref attribute present and parent is a LoggerModel -----
        // mock the Attributes to return a non‑empty "ref" value
        Attributes attrsWithRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithRef.getValue("ref")).thenReturn("myAppender");

        // mock the interpretation context so that peekObject() returns a suitable parent model
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        LoggerModel loggerParent = Mockito.mock(LoggerModel.class);
        Mockito.when(ic.peekObject()).thenReturn(loggerParent);

        TestableAppenderRefAction action = new TestableAppenderRefAction();
        boolean happyResult = action.callValidPreconditions(ic, "appender-ref", attrsWithRef);
        assertTrue("validPreconditions should return true when 'ref' attribute is present and parent is a LoggerModel", happyResult);

        // ----- error path : missing ref attribute -----
        Attributes attrsWithoutRef = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutRef.getValue("ref")).thenReturn(null); // simulate missing attribute

        // reuse the same context (parent is still acceptable)
        boolean missingRefResult = action.callValidPreconditions(ic, "appender-ref", attrsWithoutRef);
        assertFalse("validPreconditions should return false when 'ref' attribute is missing or empty", missingRefResult);
    }
}
