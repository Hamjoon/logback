package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class Action_getLineNumber_4_STest {

    @Test
    public void testGetLineNumber() {
        // Arrange: create a mock Locator that returns a known line number
        Locator mockLocator = mock(Locator.class);
        when(mockLocator.getLineNumber()).thenReturn(123);

        // Arrange: create a real SaxEventInterpretationContext and inject the mock Locator
        SaxEventInterpretationContext context = new SaxEventInterpretationContext();
        context.setLocator(mockLocator);   // use the public setter instead of mocking getLocator()

        // Act: invoke the static method under test
        int lineNumber = Action.getLineNumber(context);

        // Assert: the returned line number should match the one supplied by the mock Locator
        assertEquals(123, lineNumber);
    }
}
