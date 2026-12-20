package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The base {@code Action} class provides a no‑op implementation, so the test verifies that
 * invoking the method does not throw and does not interact with the supplied
 * {@link SaxEventInterpretationContext}.
 */
public class Action_body_1_SDTest {

    @Test
    public void testBody() throws Exception {
        // Create a minimal concrete Action (the class is abstract)
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name,
                              Map<String, String> attributes) throws ActionException {
                // no‑op
            }

            // The current version of Action declares an abstract end method that also
            // receives the element name, so we implement that signature.
            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op
            }
        };

        // Mock the interpretation context – the default body should not touch it
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // Invoke the method under test
        action.body(ic, "sample body text");

        // Verify that the default implementation performed no interaction with the context
        Mockito.verifyNoInteractions(ic);
    }
}
