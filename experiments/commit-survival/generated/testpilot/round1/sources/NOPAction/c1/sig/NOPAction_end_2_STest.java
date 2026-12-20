package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link NOPAction#end(SaxEventInterpretationContext, String)}.
 * The method is a no‑op, so the only observable behaviour is that it does
 * not interact with the provided {@link SaxEventInterpretationContext}.
 */
public class NOPAction_end_2_STest {

    @Test
    public void testEnd() {
        // Arrange: create a mock interpretation context
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        NOPAction action = new NOPAction();

        // Act: invoke the method under test
        action.end(mockEc, "someElementName");

        // Assert: verify that the mock was not touched at all
        Mockito.verifyNoInteractions(mockEc);
    }
}
