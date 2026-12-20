package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

public class NOPAction_end_2_STest {

    @Test
    public void testEnd() {
        // Arrange: create a mock interpretation context
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        NOPAction action = new NOPAction();

        // Act: invoke the end method
        action.end(mockEc, "anyElementName");

        // Assert: the NOPAction should not interact with the context at all
        Mockito.verifyNoInteractions(mockEc);
    }
}
