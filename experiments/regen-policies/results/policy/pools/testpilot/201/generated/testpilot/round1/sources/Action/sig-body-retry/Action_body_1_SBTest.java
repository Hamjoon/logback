package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.Assert.*;

public class Action_body_1_SBTest {

    @Test
    public void testBody() throws ActionException {
        // Create a concrete instance of the abstract Action class.
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                    throws ActionException {
                // No‑op implementation for the test.
            }

            @Override
            public void end(SaxEventInterpretationContext context, String name) throws ActionException {
                // No‑op implementation for the test.
            }
        };

        // Mock the interpretation context – the default body() should not touch it.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Invoke the method under test. It should complete without throwing.
        action.body(mockContext, "any body text");

        // Verify that the mock was not interacted with, confirming the NOP nature of body().
        verifyNoInteractions(mockContext);
    }
}
