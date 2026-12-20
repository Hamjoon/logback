package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_body_1_SBDTest {

    /**
     * Verifies that the default {@code Action#body(...)} implementation is a no‑op:
     * <ul>
     *   <li>it does not throw any {@link ActionException}</li>
     *   <li>it does not interact with the supplied {@link SaxEventInterpretationContext}</li>
     *   <li>it tolerates a {@code null} body argument</li>
     * </ul>
     */
    @Test
    public void testBody() throws Exception {
        // Arrange – a concrete Action subclass with minimal abstract method implementations
        class TestAction extends Action {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ic) throws ActionException {
                // no‑op
            }
        }

        TestAction action = new TestAction();

        // Use a Mockito mock for the interpretation context
        SaxEventInterpretationContext mockIc = mock(SaxEventInterpretationContext.class);

        // Act – invoke body with a non‑null string
        action.body(mockIc, "some body text");

        // Assert – no exception was thrown and the mock was not touched
        verifyZeroInteractions(mockIc);

        // Act – invoke body with a null body (should also be a no‑op)
        action.body(mockIc, null);

        // Assert – still no interactions
        verifyZeroInteractions(mockIc);
    }
}
