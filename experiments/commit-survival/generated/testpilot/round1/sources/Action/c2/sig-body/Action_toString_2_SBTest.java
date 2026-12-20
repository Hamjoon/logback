package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.xml.sax.Attributes;

public class Action_toString_2_SBTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract Action class
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // No‑op for test
            }

            @Override
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // No‑op for test
            }
        };

        // The toString implementation should return the fully‑qualified class name
        String expected = action.getClass().getName();
        String actual = action.toString();

        assertEquals("Action.toString() should return the class name", expected, actual);
    }
}
