package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class Action_nearLine_7_SBTest {

    /**
     * Minimal concrete {@link Action} implementation that simply satisfies the
     * abstract contract.  It also exposes the protected {@code nearLine} method
     * via a public wrapper.
     */
    private static class TestAction extends Action {

        // -----------------------------------------------------------------
        // Abstract method implementations – they are not used in this test.
        // -----------------------------------------------------------------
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

        // -----------------------------------------------------------------
        // Helper to call the protected method under test.
        // -----------------------------------------------------------------
        public String callNearLine(SaxEventInterpretationContext ic) {
            return super.nearLine(ic);
        }
    }

    /**
     * A {@link SaxEventInterpretationContext} that returns a deterministic
     * {@link Locator} reporting line number 42.
     */
    private static class DummyContext extends SaxEventInterpretationContext {

        private static final Locator FIXED_LOCATOR = new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return 42; }
            @Override public int getColumnNumber() { return -1; }
        };

        DummyContext() {
            super((JoranInterpreter) null);
        }

        @Override
        public Locator getLocator() {
            return FIXED_LOCATOR;
        }
    }

    @Test
    public void testNearLine() {
        // Arrange
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = new DummyContext();

        // Act
        String result = action.callNearLine(ctx);

        // Assert
        assertEquals("Near line 42", result);
    }
}
