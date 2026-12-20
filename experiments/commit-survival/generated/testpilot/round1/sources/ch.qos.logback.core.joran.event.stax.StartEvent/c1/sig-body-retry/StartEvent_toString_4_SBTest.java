package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StartEvent#toString()}.
 */
public class StartEvent_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange: mock the collaborators required by the StartEvent constructor
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Location mockLocation = Mockito.mock(Location.class);
        Mockito.when(mockLocation.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocation.getColumnNumber()).thenReturn(20);

        // The element name we will use for the StartEvent
        String elementName = "myElement";

        // Act: create the StartEvent and invoke toString()
        StartEvent startEvent = new StartEvent(
                mockPath,
                elementName,
                Collections.emptyIterator(),
                mockLocation);
        String result = startEvent.toString();

        // Assert: the string must match the expected format
        String expected = "StartEvent(" + elementName + ")  [10,20]";
        assertEquals("StartEvent#toString() did not produce the expected output", expected, result);
    }
}
