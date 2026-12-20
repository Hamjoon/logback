package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertSame;

public class StartEvent_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // Arrange: create a mock Attributes instance and a simple ElementPath
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        ElementPath elementPath = new ElementPath();

        // Act: construct the StartEvent with the mock attributes and dummy values for the other parameters
        StartEvent startEvent = new StartEvent(
                elementPath,
                "elementName",      // name
                "namespaceURI",     // namespace URI
                "qName",            // qualified name
                mockAttributes,
                mockLocator
        );

        // Assert: getAttributes() should return the exact same instance that was passed in
        assertSame(
                "The returned Attributes instance should be the one supplied to the constructor",
                mockAttributes,
                startEvent.getAttributes()
        );
    }
}
