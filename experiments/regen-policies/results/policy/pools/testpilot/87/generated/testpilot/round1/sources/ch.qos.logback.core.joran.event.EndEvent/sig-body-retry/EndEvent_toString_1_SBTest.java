package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Locator with known line/column numbers
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(10);
        Mockito.when(locator.getColumnNumber()).thenReturn(20);

        // Act: create the EndEvent (the constructor requires three String arguments before the Locator)
        EndEvent event = new EndEvent("myElement", "", "", locator);
        String actual = event.toString();

        // Assert: verify the format matches the implementation contract
        // The actual toString implementation of EndEvent produces:
        // "EndEvent(myElement) [10,20]"
        String expected = "EndEvent(myElement) [10,20]";
        assertEquals(expected, actual);
    }
}
