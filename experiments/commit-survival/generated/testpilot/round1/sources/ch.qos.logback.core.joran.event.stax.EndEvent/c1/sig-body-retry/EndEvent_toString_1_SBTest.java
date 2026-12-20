package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.LocationInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class EndEvent_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a concrete LocationInfo with known line/column numbers
        LocationInfo location = new LocationInfo(null, 10, 20);

        // Act: create the EndEvent and invoke toString()
        EndEvent event = new EndEvent("myElement", location);
        String result = event.toString();

        // Assert: verify the string format matches the implementation contract
        String expected = "EndEvent(myElement)  [10,20]";
        assertEquals("EndEvent#toString() should format name and location correctly", expected, result);
    }
}
