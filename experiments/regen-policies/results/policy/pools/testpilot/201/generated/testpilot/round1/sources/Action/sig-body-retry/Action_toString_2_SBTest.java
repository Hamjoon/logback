package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class Action_toString_2_SBTest {

    @Test
    public void testToString() {
        // Concrete subclass of the abstract Action class
        class TestAction extends Action {
            @Override
            public void begin(SaxEventInterpretationContext context, String name,
                              java.util.Map<String, String> attributes) throws ActionException {
                // No‑op for test
            }

            // The abstract Action class in this version defines end with a second
            // String argument (the element name).  Implement that signature.
            @Override
            public void end(SaxEventInterpretationContext context, String name) throws ActionException {
                // No‑op for test
            }
        }

        Action action = new TestAction();
        String expected = TestAction.class.getName();
        assertEquals("Action#toString() should return the fully‑qualified class name",
                     expected, action.toString());
    }
}
