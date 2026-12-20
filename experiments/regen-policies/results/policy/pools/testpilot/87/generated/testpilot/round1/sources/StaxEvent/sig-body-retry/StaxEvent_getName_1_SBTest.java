package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class StaxEvent_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a StaxEvent with a known name.
        String expectedName = "testEvent";

        // The StaxEvent constructor expects a name and a Location.
        // Provide a simple Location instance – the actual values are irrelevant for this test.
        Location location = new Location("test.xml", 1, 1);
        StaxEvent event = new StaxEvent(expectedName, location);

        // Act: retrieve the name via the getter.
        String actualName = event.getName();

        // Assert: the returned name matches the one supplied at construction.
        assertEquals("The getName() method should return the name supplied to the constructor.",
                     expectedName, actualName);
    }
}
