package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() {
        // Arrange: create a dummy element path, a mock Attributes instance and a mock Locator
        ElementPath elementPath = new ElementPath();
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: construct the StartEvent with the required constructor arguments
        // The constructor signature is:
        // StartEvent(ElementPath elementPath,
        //            String elementName,
        //            String namespaceURI,
        //            String localName,
        //            Attributes attributes,
        //            Locator locator)
        StartEvent startEvent = new StartEvent(
                elementPath,
                "dummyElement",   // element name
                "dummyNS",        // namespace URI
                "dummyLocal",     // local name
                mockAttributes,
                mockLocator
        );

        // Assert: getAttributes() should return the exact same instance that was supplied
        assertSame(
                "StartEvent#getAttributes() should return the Attributes instance passed to the constructor",
                mockAttributes,
                startEvent.getAttributes()
        );
    }
}
