package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() {
        // Arrange: create a simple element path; we will pass a null Attributes reference
        ElementPath elementPath = new ElementPath();

        // Act: construct the StartEvent with a null Attributes instance
        StartEvent event = new StartEvent(elementPath, null);

        // Assert: the returned Attributes object is the same (null) instance that was supplied
        assertNull("StartEvent#getAttributes should return the same Attributes instance supplied to the constructor (null in this case)",
                event.getAttributes());
    }
}
