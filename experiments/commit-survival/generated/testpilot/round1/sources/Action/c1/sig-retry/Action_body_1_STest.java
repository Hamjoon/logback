package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 *
 * The default implementation is a no‑op and must not interact with the supplied
 * {@link SaxEventInterpretationContext}. This test verifies that behaviour for
 * a normal (non‑null) body string as well as for a {@code null} body.
 */
public class Action_body_1_STest {

    @Test
    public void testBody() {
        // Arrange: create a concrete Action instance that does NOT override body()
        Action action = new Action() {
            // Provide empty implementations for the abstract methods required by Action.
            @Override
            public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                    throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext context, String name) throws ActionException {
                // no‑op
            }
        };

        // Mock the interpretation context – we expect no interaction with it.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Act & Assert: calling body with a non‑null string must not throw and must not touch the context.
        try {
            action.body(mockContext, "some body text");
        } catch (ActionException e) {
            fail("Default Action.body should not throw ActionException for a non‑null body");
        }

        // Verify that the mock was not used at all.
        verifyNoMoreInteractions(mockContext);

        // Act & Assert: calling body with a null body must also be a no‑op and must not throw.
        try {
            action.body(mockContext, null);
        } catch (ActionException e) {
            fail("Default Action.body should not throw ActionException for a null body");
        }

        // Still no interaction should have occurred.
        verifyNoMoreInteractions(mockContext);
    }
}
