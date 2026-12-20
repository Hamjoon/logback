package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.LocationInfo;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Action_nearLine_7_SBTest {

    /**
     * Minimal concrete {@link Action} implementation required for the test.
     * The abstract {@code begin} and {@code end} methods are implemented as no‑ops.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op – not needed for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic) throws ActionException {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testNearLine() {
        // Arrange: create a concrete Action instance.
        TestAction action = new TestAction();

        // Create a SaxEventInterpretationContext that reports line 123.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext((InterpretationContext) null) {
            @Override
            public LocationInfo getLocationInfo() {
                // file name, line number, column number
                return new LocationInfo("test.xml", 123, 0);
            }
        };

        // Act: invoke the protected method via the concrete subclass.
        String result = action.nearLine(ctx);

        // Assert: the result must contain the expected line number.
        assertEquals("Near line 123", result);
    }
}
