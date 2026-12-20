package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Locator that returns known line/column numbers
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(12);
        Mockito.when(locator.getColumnNumber()).thenReturn(34);

        // Act: create the EndEvent and invoke toString()
        EndEvent event = new EndEvent(locator, "testElement");
        String result = event.toString();

        // Assert: verify the string matches the expected format
        assertEquals("  EndEvent(testElement)  [12,34]", result);
    }
}
