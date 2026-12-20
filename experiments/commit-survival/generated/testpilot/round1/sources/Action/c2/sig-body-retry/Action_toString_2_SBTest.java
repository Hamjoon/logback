package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

public class Action_toString_2_SBTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract Action class.
        // The concrete implementation must override the abstract methods with the
        // exact signatures required by the current version of Logback.
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic,
                              String name,
                              Attributes attributes) throws ActionException {
                // No‑op for test
            }

            // In newer Logback versions the `end` method also receives the element name.
            @Override
            public void end(SaxEventInterpretationContext ic,
                            String name) throws ActionException {
                // No‑op for test
            }
        };

        // The toString implementation should return the fully‑qualified class name.
        String expected = action.getClass().getName();
        String actual = action.toString();

        assertEquals("Action.toString() should return the class name", expected, actual);
    }
}
