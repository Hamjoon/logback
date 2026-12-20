package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.Location;

/**
 * Test for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a Location with known line/column numbers
        Location mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        String elementName = "testElement";

        // EndEvent constructor: (String name, Location location)
        EndEvent event = new EndEvent(elementName, mockLocation);

        // Act
        String actual = event.toString();

        // Assert
        String expected = "EndEvent(" + elementName + ")  [" + 10 + "," + 20 + "]";
        assertEquals("The toString representation does not match the expected format.", expected, actual);

        // Verify that the location methods were consulted
        Mockito.verify(mockLocation).getLineNumber();
        Mockito.verify(mockLocation).getColumnNumber();
    }
}
