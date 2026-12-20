package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Test for {@link NOPAction#end(SaxEventInterpretationContext, String)}.
 *
 * The {@code NOPAction} is a no‑operation action; its {@code end} method
 * must not interact with the supplied {@link SaxEventInterpretationContext}
 * and must not throw any exception.
 */
public class NOPAction_end_2_STest {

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
