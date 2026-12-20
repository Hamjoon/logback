package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.LocationInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StartEvent_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock a LocationInfo that returns known line/column numbers
        LocationInfo location = Mockito.mock(LocationInfo.class);
        Mockito.when(location.getLineNumber()).thenReturn(10);
        Mockito.when(location.getColumnNumber()).thenReturn(20);

        // ElementPath is not used by toString, but a non‑null instance is required by the constructor
        ElementPath elementPath = new ElementPath();

        // Create the StartEvent with a specific name
        String elementName = "myElement";
        StartEvent event = new StartEvent(elementPath, elementName, location);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: verify the format matches the implementation
        assertEquals("StartEvent(myElement)  [10,20]", result);
    }
}
