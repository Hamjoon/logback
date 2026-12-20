package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.EndEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Location with known line/column numbers
        Location mockLocation = mock(Location.class);
        when(mockLocation.getLineNumber()).thenReturn(10);
        when(mockLocation.getColumnNumber()).thenReturn(20);

        // Act: create the EndEvent and invoke toString()
        EndEvent event = new EndEvent("myElement", mockLocation);
        String result = event.toString();

        // Assert: verify the string format matches the implementation contract
        String expected = "EndEvent(myElement)  [10,20]";
        assertEquals("EndEvent#toString() should format name and location correctly", expected, result);
    }
}
