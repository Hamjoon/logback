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
        LocationInfo mockLocation = Mockito.mock(LocationInfo.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        // The element name we want to appear in the string representation
        String elementName = "myElement";

        // Create the StartEvent – attributes and elementPath are not needed for toString()
        StartEvent event = new StartEvent(elementName, null, (ElementPath) null, mockLocation);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: verify the format matches the implementation contract
        assertEquals("StartEvent(" + elementName + ")  [10,20]", result);
    }
}
