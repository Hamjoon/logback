package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests the default {@code body} implementation of {@link Action}.
 * The method is a no‑op, so the test verifies that it does not
 * throw, does not modify the action's state and does not interact
 * with the supplied {@link SaxEventInterpretationContext}.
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
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op for test
            }
        };
        // Set a known name to ensure the body call does not alter it.
        action.setName("testAction");

        // Act: invoke body with various inputs.
        action.body(ic, null);
        action.body(ic, "");
        action.body(ic, "some body text");

        // Assert: the name is unchanged and the mock context received no interactions.
        assertEquals("testAction", action.getName());
        Mockito.verifyNoInteractions(ic);
    }
}
