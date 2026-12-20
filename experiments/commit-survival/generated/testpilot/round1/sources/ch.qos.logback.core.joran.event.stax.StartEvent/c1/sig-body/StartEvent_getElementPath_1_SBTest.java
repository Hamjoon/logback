package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class StartEvent_getElementPath_1_SBTest {

    @Test
    public void testGetElementPath() {
        // Arrange: create mocks for the dependencies required by StartEvent
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "sampleElement";
        boolean emptyElement = false;

        // Act: instantiate StartEvent with the mocked ElementPath
        StartEvent startEvent = new StartEvent(mockPath, elementName, mockAttributes, emptyElement);
        ElementPath returnedPath = startEvent.getElementPath();

        // Assert: the returned ElementPath must be the same instance that was supplied
        assertSame("StartEvent#getElementPath should return the exact ElementPath instance passed to the constructor",
                mockPath, returnedPath);
    }
}
