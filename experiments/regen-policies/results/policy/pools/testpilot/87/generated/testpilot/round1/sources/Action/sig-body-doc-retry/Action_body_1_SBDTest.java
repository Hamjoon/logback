package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The method is a no‑op; the test verifies that it does not throw and does not interact
 * with the supplied {@link SaxEventInterpretationContext}.
 */
public class Action_body_1_SBDTest {

    @Test
    public void testBody() {
        // Arrange: a mock interpretation context and a concrete Action instance.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // no‑op implementation for the test
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op implementation for the test
            }
        };

        // Act & Assert: calling body with a non‑null string must not throw.
        try {
            action.body(mockContext, "some body text");
        } catch (ActionException e) {
            fail("Action.body should not throw ActionException for the default implementation");
        }

        // Act & Assert: calling body with a null string must also not throw.
        try {
            action.body(mockContext, null);
        } catch (ActionException e) {
            fail("Action.body should not throw ActionException when body is null");
        }

        // Verify: the default implementation must not interact with the context.
        verifyNoInteractions(mockContext);
    }
}
