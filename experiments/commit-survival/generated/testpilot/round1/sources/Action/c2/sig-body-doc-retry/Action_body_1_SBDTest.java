package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests the default {@code body} implementation of {@link Action}.
 * The method is a no‑op, so the test verifies that it does not
 * throw and does not interact with the supplied {@link SaxEventInterpretationContext}.
 */
public class Action_body_1_SBDTest {

    @Test
    public void testBody() throws Exception {
        // Arrange: mock the interpretation context and create a concrete Action.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // no‑op for test
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op for test
            }
        };

        // Act: invoke body with various inputs.
        action.body(ic, null);
        action.body(ic, "");
        action.body(ic, "some body text");

        // Assert: the mock context received no interactions.
        Mockito.verifyNoInteractions(ic);
    }
}
