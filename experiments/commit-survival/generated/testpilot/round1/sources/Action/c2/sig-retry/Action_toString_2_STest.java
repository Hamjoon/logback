package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class Action_toString_2_STest {

    // Minimal concrete Action implementation for testing purposes
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        // The version of Action used in this environment defines `end` with a
        // second String argument (the element name). Implement that signature.
        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testToString() {
        // Test with a non‑null name
        DummyAction actionWithName = new DummyAction();
        // `name` is a protected field in Action, accessible from the subclass
        actionWithName.name = "dummy";
        String expectedWithName = "ch.qos.logback.core.joran.action.Action_toString_2_STest$DummyAction[dummy]";
        assertEquals(expectedWithName, actionWithName.toString());

        // Test with a null name (the Action implementation should still include the literal "null")
        DummyAction actionWithNull = new DummyAction();
        actionWithNull.name = null;
        String expectedWithNull = "ch.qos.logback.core.joran.action.Action_toString_2_STest$DummyAction[null]";
        assertEquals(expectedWithNull, actionWithNull.toString());
    }
}
