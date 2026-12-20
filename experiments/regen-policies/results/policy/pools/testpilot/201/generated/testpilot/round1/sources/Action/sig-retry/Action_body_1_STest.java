package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests the default implementation of {@link Action#body(SaxEventInterpretationContext, String)}.
 * The default method is a no‑op; it must not interact with the supplied
 * {@link SaxEventInterpretationContext} and must not throw any exception.
 */
public class Action_body_1_STest {

    @Test
    public void testBody() throws ActionException {
        // Arrange: create a mock interpretation context
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Create a minimal concrete Action (the class is abstract)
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

        // Act: invoke the body method with a sample string
        action.body(mockContext, "sample body text");

        // Assert: the method should be a no‑op – verify that the mock was never used
        Mockito.verifyNoInteractions(mockContext);
    }
}
