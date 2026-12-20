package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class Action_toString_2_STest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract Action class
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                    throws ActionException {
                // no‑op for this test
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op for this test
            }
        };

        // Set a known name – the Action class provides a protected setter
        action.setName("myTestAction");

        // Build the expected string according to Action#toString implementation
        String expected = action.getClass().getName() + "[myTestAction]";

        // Verify that toString returns the expected representation
        assertEquals("Action#toString() should return class name followed by the action name in brackets",
                expected, action.toString());
    }
}
