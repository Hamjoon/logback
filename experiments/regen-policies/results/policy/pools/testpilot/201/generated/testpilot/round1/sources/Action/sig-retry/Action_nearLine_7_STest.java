package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_STest {

    /**
     * Subclass exposing the protected {@code nearLine} method for testing.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                throws ActionException {
            // No‑op for test purposes
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // No‑op for test purposes
        }

        // expose the protected method as public for the test
        public String callNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        TestAction action = new TestAction();

        // ---- scenario 1: null context should yield empty string
        String resultNull = action.callNearLine(null);
        assertThat("Result with null context should be empty", resultNull, isEmptyString());

        // ---- scenario 2: non‑null context should include the line number
        SaxEventInterpretationContext realCtx = new SaxEventInterpretationContext();
        // The SaxEventInterpretationContext class provides a setter for the line number.
        realCtx.setLineNumber(42);

        String result = action.callNearLine(realCtx);
        assertThat("Result should contain the line number", result, equalTo(" near line 42"));
    }
}
