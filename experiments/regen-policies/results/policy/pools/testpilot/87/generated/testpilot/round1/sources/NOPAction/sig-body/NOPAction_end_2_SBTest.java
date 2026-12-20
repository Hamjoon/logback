package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link NOPAction#end(SaxEventInterpretationContext, String)}.
 *
 * The {@code end} method of {@code NOPAction} is a no‑op. The test verifies that
 * invoking it does not interact with the supplied {@link SaxEventInterpretationContext}
 * and does not throw any exception.
 */
public class NOPAction_end_2_SBTest {

    @Test
    public void testEnd() {
        // Arrange: create a mock interpretation context.
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        NOPAction action = new NOPAction();

        // Act: invoke the method under test.
        action.end(mockEc, "anyElementName");

        // Assert: the mock should have received no interactions.
        Mockito.verifyNoInteractions(mockEc);
    }
}
