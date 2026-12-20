package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the default {@code body} implementation of {@link Action}.
 * The default method is a no‑op, so the test verifies that it does not
 * interact with the supplied {@link SaxEventInterpretationContext}
 * and does not throw any exception.
 */
public class Action_body_1_SBDTest {

    @Test
    public void testBody() throws Exception {
        // Arrange: create a mock interpretation context.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // Use an anonymous concrete subclass of Action (the class is abstract).
        Action action = new Action() {
            // No overrides – we want to test the default body implementation.
        };

        // Act: invoke the default body method with a non‑null body string.
        action.body(ic, "sample body text");

        // Assert: the default implementation must not interact with the context.
        Mockito.verifyNoInteractions(ic);
    }
}
