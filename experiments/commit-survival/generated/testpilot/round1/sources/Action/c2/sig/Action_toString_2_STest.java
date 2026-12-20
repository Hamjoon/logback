package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class Action_toString_2_STest {

    // Minimal concrete Action implementation for testing purposes
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testToString() {
        // Test with a non‑null name
        DummyAction actionWithName = new DummyAction();
        actionWithName.setName("dummy");
        String expectedWithName = "ch.qos.logback.core.joran.action.Action_toString_2_STest$DummyAction[dummy]";
        assertEquals(expectedWithName, actionWithName.toString());

        // Test with a null name (the Action implementation should still include the literal "null")
        DummyAction actionWithNull = new DummyAction();
        actionWithNull.setName(null);
        String expectedWithNull = "ch.qos.logback.core.joran.action.Action_toString_2_STest$DummyAction[null]";
        assertEquals(expectedWithNull, actionWithNull.toString());
    }
}
