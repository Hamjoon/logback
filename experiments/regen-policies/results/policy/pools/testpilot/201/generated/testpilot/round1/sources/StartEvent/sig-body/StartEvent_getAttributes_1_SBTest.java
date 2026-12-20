package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() {
        // Arrange: create a dummy element path and a mock Attributes instance
        ElementPath elementPath = new ElementPath();
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: construct the StartEvent with the mock attributes
        StartEvent startEvent = new StartEvent(elementPath, mockAttributes);

        // Assert: getAttributes() should return the exact same instance that was supplied
        assertSame("StartEvent#getAttributes() should return the Attributes instance passed to the constructor",
                mockAttributes, startEvent.getAttributes());
    }
}
