package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.fail;

/**
 * Tests for {@link Action#body(SaxEventInterpretationContext, String)}.
 */
public class Action_body_1_SDTest {

    @Test
    public void testBody() throws ActionException {
        // Create a concrete instance of the abstract Action class.
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                    throws ActionException {
                // no‑op – we only need a concrete implementation for the test
            }

            @Override
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op – we only need a concrete implementation for the test
            }
        };

        // Mock the interpretation context – the default body implementation must not touch it.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // Normal (non‑null) body text.
        String body = "some text";
        try {
            action.body(ic, body);
        } catch (Exception e) {
            fail("Default body implementation should not throw any exception for non‑null body");
        }

        // Null body text – also must be tolerated.
        try {
            action.body(ic, null);
        } catch (Exception e) {
            fail("Default body implementation should not throw any exception for null body");
        }

        // Verify that the mock was not interacted with at all.
        Mockito.verifyNoInteractions(ic);
    }
}
