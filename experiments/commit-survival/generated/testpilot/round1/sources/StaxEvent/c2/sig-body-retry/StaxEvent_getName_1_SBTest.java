package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;

public class StaxEvent_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a StaxEvent with a known name.
        String expectedName = "myTestElement";
        // StaxEvent constructor expects (String name, Location location). 
        // Passing null for the location is acceptable for this test.
        StaxEvent event = new StaxEvent(expectedName, null);

        // Act: retrieve the name via the getter.
        String actualName = event.getName();

        // Assert: the returned name matches the one supplied to the constructor.
        assertEquals("The name returned by getName() should match the constructor argument",
                     expectedName, actualName);
    }
}
