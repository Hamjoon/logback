package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_body_1_STest {

    @Test
    public void testBody() throws ActionException {
        // Create a concrete Action that does NOT override body()
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                    throws ActionException {
                // no‑op
            }

            // The Action class in this version declares two abstract end() methods.
            @Override
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String ignored) throws ActionException {
                // no‑op
            }
        };

        // Mock the interpretation context – the default body implementation must not touch it
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);

        // Invoke the method under test with a non‑null body string
        String body = "sample body text";
        action.body(mockContext, body);

        // Verify that the default implementation performed no interaction with the context
        verifyNoInteractions(mockContext);
    }
}
