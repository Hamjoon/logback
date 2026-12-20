package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class StaxEvent_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a StaxEvent with a known name.
        String expectedName = "testEvent";
        // The StaxEvent constructor used in Logback takes (String name, int type, Object location).
        // We can safely pass 0 for the type and null for the location for this test.
        StaxEvent event = new StaxEvent(expectedName, 0, null);

        // Act: retrieve the name via the getter.
        String actualName = event.getName();

        // Assert: the returned name matches the one supplied at construction.
        assertEquals("The getName() method should return the name supplied to the constructor.",
                     expectedName, actualName);
    }
}
