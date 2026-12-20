package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NOPAction#end(SaxEventInterpretationContext, String)}.
 *
 * The {@code end} method of {@code NOPAction} is a no‑op; it should not
 * interact with the supplied {@link SaxEventInterpretationContext} and must
 * complete without throwing any exception.
 */
public class NOPAction_end_2_SBTest {

    @Test
    public void testEnd() {
        // Arrange: create a mock interpretation context and a NOPAction instance.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        NOPAction action = new NOPAction();

        // Act: invoke the method under test.
        try {
            action.end(mockContext, "anyElementName");
        } catch (Exception e) {
            fail("NOPAction.end should not throw any exception, but threw: " + e);
        }

        // Assert: verify that the mock context was not touched.
        // In newer versions of Mockito the method is called verifyNoInteractions.
        Mockito.verifyNoInteractions(mockContext);
    }
}
