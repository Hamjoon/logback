package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link NOPAction#end(SaxEventInterpretationContext, String)}.
 * The method is a no‑op, therefore the test verifies that it does not
 * interact with the supplied {@link SaxEventInterpretationContext}.
 */
public class NOPAction_end_2_STest {

    @Test
    public void testEnd() {
        // Arrange: create a mock interpretation context
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        NOPAction action = new NOPAction();

        // Act: invoke the end method
        action.end(ec, "anyElementName");

        // Assert: the mock should have received no interactions
        Mockito.verifyNoInteractions(ec);
    }
}
