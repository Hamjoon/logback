package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NOPAction#end(SaxEventInterpretationContext, String)}.
 * The method is a no‑op, so the only sensible verification is that it does
 * not interact with the supplied {@link SaxEventInterpretationContext} and
 * does not throw any exception.
 */
public class NOPAction_end_2_SBTest {

    @Test
    public void testEnd() {
        // Arrange: create a mock interpretation context
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        NOPAction action = new NOPAction();

        // Act: invoke the method under test
        action.end(mockEc, "anyElementName");

        // Assert: the mock should have received no interactions
        Mockito.verifyNoInteractions(mockEc);
    }
}
