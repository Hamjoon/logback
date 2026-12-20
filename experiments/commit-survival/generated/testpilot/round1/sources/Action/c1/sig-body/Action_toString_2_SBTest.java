package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Attributes;

public class Action_toString_2_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete Action implementation
        Action dummyAction = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op
            }
        };

        // The toString implementation should return the fully‑qualified class name
        String expected = dummyAction.getClass().getName();
        String actual = dummyAction.toString();

        assertEquals("Action.toString() should return the class name", expected, actual);
    }
}
