package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

import org.xml.sax.Attributes;

/**
 * Test class for {@link Action#toString()}.
 */
public class Action_toString_2_SBTest {

    /**
     * A minimal concrete implementation of {@link Action} used for testing.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // No‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // No‑op for test
        }
    }

    @Test
    public void testToString() {
        Action action = new TestAction();
        String expected = TestAction.class.getName();
        String actual = action.toString();
        assertEquals("Action#toString() should return the fully‑qualified class name", expected, actual);
    }
}
