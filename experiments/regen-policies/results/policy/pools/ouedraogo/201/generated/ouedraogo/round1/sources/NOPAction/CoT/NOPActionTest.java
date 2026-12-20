package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class NOPActionTest {

    /**
     * Helper method to create a minimal SaxEventInterpretationContext.
     * Both Context and SaxEventInterpreter are passed as {@code null}
     * because NOPAction does not interact with them.
     */
    private SaxEventInterpretationContext createContext() {
        // The constructor accepts null values; they are safe because NOPAction never touches the context.
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void testBeginWithValidParameters() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String elementName = "dummyElement";
        Attributes attrs = new AttributesImpl(); // empty attribute set

        // The method should complete without throwing any exception.
        action.begin(ctx, elementName, attrs);

        // No state change is expected; toString should remain non‑null.
        assertNotNull("toString() should not return null after begin()", action.toString());
    }

    @Test
    public void testBeginWithNullParameters() {
        NOPAction action = new NOPAction();

        // All parameters are null – the method must tolerate this because it does nothing.
        action.begin(null, null, null);

        // Verify that the object is still usable after the call.
        assertNotNull("toString() should not return null after begin(null,…)", action.toString());
    }

    @Test
    public void testEndWithValidParameters() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String elementName = "dummyElement";

        // The method should complete without throwing any exception.
        action.end(ctx, elementName);

        // No side‑effects are expected.
        assertNotNull("toString() should not return null after end()", action.toString());
    }

    @Test
    public void testEndWithNullParameters() {
        NOPAction action = new NOPAction();

        // Both parameters are null – should be safely ignored.
        action.end(null, null);

        // Verify object remains functional.
        assertNotNull("toString() should not return null after end(null,…)", action.toString());
    }

    @Test
    public void testMultipleInvocationsDoNotChangeState() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String name = "element";
        Attributes attrs = new AttributesImpl();

        String before = action.toString();

        // Invoke begin/end several times with various arguments.
        action.begin(ctx, name, attrs);
        action.end(ctx, name);
        action.begin(null, null, null);
        action.end(null, null);
        action.begin(ctx, "", attrs);
        action.end(ctx, "");

        String after = action.toString();

        // Since NOPAction does nothing, its visible state (as reflected by toString) must stay the same.
        assertEquals("toString() should remain unchanged after multiple calls", before, after);
    }
}
