package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;

public class Action_toString_2_STest {

    /**
     * A minimal concrete implementation of {@link Action} so that we can
     * instantiate it and invoke {@code toString()}.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext interpretationContext, String elementName,
                          Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext interpretationContext, String elementName)
                throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a concrete instance of Action
        TestAction action = new TestAction();

        // Act: obtain the string representation
        String result = action.toString();

        // Assert: the default implementation should return the concrete class name
        assertNotNull("toString() must not return null", result);
        assertEquals("Unexpected toString() result", TestAction.class.getName(), result);
    }
}
