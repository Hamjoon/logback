package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Action_atLine_6_STest {

    /**
     * Concrete {@link Action} implementation that simply exposes the protected
     * {@code atLine} method for testing.
     */
    private static class TestAction extends Action {

        /** expose the protected method */
        String exposeAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }

        /* -----------------------------------------------------------------
         *  The {@code Action} class is abstract – we have to implement its
         *  abstract lifecycle methods.  For the purpose of this test they
         *  can remain empty.
         * ----------------------------------------------------------------- */
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes) {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext context) {
            // no‑op for test
        }

        // Some older Logback versions declare a second {@code end} method
        // with a {@code String} argument.  Providing it makes the test compile
        // against all supported versions.
        @Override
        public void end(SaxEventInterpretationContext context, String name) {
            // no‑op for test
        }
    }

    /**
     * Minimal {@link SaxEventInterpreter} implementation that returns a
     * configurable line number and file name.  All other {@link Locator}
     * methods return default values.
     */
    private static class DummyInterpreter extends SaxEventInterpreter {
        private final int lineNumber;
        private final String fileName;

        DummyInterpreter(int lineNumber, String fileName) {
            this.lineNumber = lineNumber;
            this.fileName = fileName;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public String getFileName() {
            return fileName;
        }

        // Locator methods – not used by {@code atLine}, but must be present.
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getColumnNumber() { return -1; }
    }

    @Test
    public void testAtLine() {
        TestAction action = new TestAction();

        // 1. Null context should yield an empty string.
        assertEquals("Null context must return empty string", "", action.exposeAtLine(null));

        // 2. Context with a stub interpreter should produce a descriptive string.
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        DummyInterpreter dummyInterpreter = new DummyInterpreter(42, "test.xml");
        Mockito.when(mockCtx.getSaxEventInterpreter()).thenReturn(dummyInterpreter);

        String result = action.exposeAtLine(mockCtx);

        // Verify that the result contains the expected line number and file name.
        assertThat(result, allOf(
                containsString("42"),
                containsString("test.xml")
        ));

        // The format should start with a space followed by "at line".
        assertThat(result, startsWith(" at line"));
    }
}
