package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class AppenderRefAction_validPreconditions_1_SBTest {

    // expose the protected method for testing
    private static class TestableAppenderRefAction extends AppenderRefAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // mock the interpretation context – its behaviour is not needed for the return value
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);

        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // 1) ref attribute present and non‑empty → should be valid
        AttributesImpl attrsWithRef = new AttributesImpl();
        attrsWithRef.addAttribute("", "ref", "ref", "CDATA", "myAppender");
        assertTrue("validPreconditions should return true when a non‑empty ref attribute is supplied",
                action.callValidPreconditions(mockCtx, "appender-ref", attrsWithRef));

        // 2) ref attribute missing → should be invalid
        AttributesImpl attrsWithoutRef = new AttributesImpl(); // empty
        assertFalse("validPreconditions should return false when the ref attribute is missing",
                action.callValidPreconditions(mockCtx, "appender-ref", attrsWithoutRef));

        // 3) ref attribute present but empty → should be invalid
        AttributesImpl attrsEmptyRef = new AttributesImpl();
        attrsEmptyRef.addAttribute("", "ref", "ref", "CDATA", "");
        assertFalse("validPreconditions should return false when the ref attribute is empty",
                action.callValidPreconditions(mockCtx, "appender-ref", attrsEmptyRef));
    }
}
