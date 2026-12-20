package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;
import org.xml.sax.Attributes;

public class SaxEvent_getLocator_2_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a mock Attributes instance
        Locator mockLocator = Mockito.mock(Locator.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: construct a SaxEvent with the mock Locator (the constructor expects
        // name, namespaceURI, qName, locator) and then set the attributes.
        SaxEvent event = new SaxEvent("testElement", null, null, mockLocator);
        event.setAttributes(mockAttributes);

        // Assert: getLocator should return the same instance that was supplied
        assertSame("SaxEvent#getLocator() should return the Locator passed to the constructor",
                mockLocator, event.getLocator());
    }
}
