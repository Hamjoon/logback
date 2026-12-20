package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The method is expected to be a no‑op that does not throw and does not interact with the
 * provided {@link SaxEventInterpretationContext}.
 */
public class Action_body_1_SDTest {

    @Test
    public void testBody() {
        // Arrange: create a concrete Action instance (the class is abstract) with empty begin/end.
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Map<String, String> attributes)
                    throws ActionException {
                // no‑op
            }

            // The current version of Action declares an abstract end method that also receives the element name.
            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op
            }
        };

        // Mock the interpretation context – we expect no interaction with it.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Act & Assert: calling body must not throw and must not touch the context.
        try {
            action.body(mockContext, "sample body text");
        } catch (ActionException e) {
            fail("Action.body should not throw ActionException for the default implementation");
        }

        // Verify that the mock context was not used at all.
        verifyNoInteractions(mockContext);
    }
}
