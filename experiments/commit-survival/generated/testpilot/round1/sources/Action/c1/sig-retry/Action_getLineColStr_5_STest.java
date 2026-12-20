package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Action#getLineColStr(SaxEventInterpretationContext)}.
 */
public class Action_getLineColStr_5_STest {

    @Test
    public void testGetLineColStr() {
        // Arrange: create a context that returns known line/column numbers
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext() {
            @Override
            public int getLineNumber() {
                return 42;
            }

            @Override
            public int getColumnNumber() {
                return 7;
            }
        };

        // Create a minimal concrete Action (the class is abstract)
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext interpretationContext, String name,
                              Attributes attributes) throws ActionException {
                // no‑op for this test
            }

            @Override
            public void end(SaxEventInterpretationContext interpretationContext, String name)
                    throws ActionException {
                // no‑op for this test
            }
        };

        // Act: invoke the protected method (accessible because test is in the same package)
        String lineColStr = action.getLineColStr(ctx);

        // Assert: the string should contain the line and column numbers in the expected format
        assertEquals("line 42 column 7", lineColStr);
    }
}
