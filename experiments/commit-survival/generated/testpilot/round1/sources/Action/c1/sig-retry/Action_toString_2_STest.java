package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class Action_toString_2_STest {

    @Test
    public void testToString() {
        // Create a minimal concrete Action implementation
        Action concreteAction = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic,
                              String name,
                              Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic,
                            String name) throws ActionException {
                // no‑op
            }

            @Override
            public void setInterpretationContext(SaxEventInterpretationContext ic) {
                // no‑op
            }

            @Override
            public void setInterpreter(SaxEventInterpreter interpreter) {
                // no‑op
            }
        };

        String result = concreteAction.toString();

        // The toString implementation in Action should never return null
        assertNotNull("Action.toString() returned null", result);

        // It should contain the fully‑qualified class name of the concrete Action
        String expectedClassName = concreteAction.getClass().getName();
        assertTrue("Action.toString() does not contain the class name",
                result.contains(expectedClassName));

        // Optionally, verify that the string is not empty and has a reasonable length
        assertFalse("Action.toString() returned an empty string", result.isEmpty());
        assertTrue("Action.toString() returned an unexpectedly short string",
                result.length() > expectedClassName.length());
    }
}
