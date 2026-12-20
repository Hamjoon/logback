package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The base implementation is a no‑op and must not interact with the supplied
 * {@link SaxEventInterpretationContext} nor throw an {@link ActionException}.
 */
public class Action_body_1_STest {

    @Test
    public void testBody() {
        // Arrange: a mock interpretation context and a minimal concrete Action
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Map<String, String> attributes)
                    throws ActionException {
                // no‑op
            }

            // The abstract signature in the current Logback version includes the element name.
            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op
            }
        };

        // Act & Assert: calling body with a non‑null string must not throw
        try {
            action.body(mockContext, "some body text");
        } catch (ActionException e) {
            fail("ActionException should not be thrown for a non‑null body");
        }

        // Act & Assert: calling body with a null string must also not throw
        try {
            action.body(mockContext, null);
        } catch (ActionException e) {
            fail("ActionException should not be thrown for a null body");
        }

        // Verify: the default implementation must not interact with the context
        Mockito.verifyNoInteractions(mockContext);
    }
}
