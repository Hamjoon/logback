package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class Action_toString_2_STest {

    /**
     * Concrete subclass of {@link Action} that exposes a public setter for the
     * protected {@code name} field. This allows the test to set a deterministic
     * name without relying on reflection or package‑private access.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op for this test
        }

        /** Expose a public way to set the protected {@code name} field. */
        public void setActionName(String name) {
            this.name = name;   // {@code name} is protected in {@link Action}
        }
    }

    @Test
    public void testToString() {
        // Create a concrete instance of the test subclass
        TestAction action = new TestAction();

        // Set a known name – using the public helper defined above
        action.setActionName("myTestAction");

        // Build the expected string according to Action#toString implementation
        String expected = action.getClass().getName() + "[myTestAction]";

        // Verify that toString returns the expected representation
        assertEquals(
                "Action#toString() should return class name followed by the action name in brackets",
                expected,
                action.toString()
        );
    }
}
