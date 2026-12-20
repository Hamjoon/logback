package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

/**
 * Test for {@link SaxEvent#getQName()}.
 */
public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQName() {
        // Arrange: create mocks for the SAX interfaces required by SaxEvent
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        // The qualified name we want the event to expose
        final String expectedQName = "myTestElement";

        // Act: instantiate SaxEvent with the expected qualified name
        SaxEvent event = new SaxEvent(expectedQName, mockAttributes, mockLocator);

        // Assert: getQName should return the same string that was supplied to the constructor
        assertEquals("The QName returned by getQName() should match the constructor argument",
                     expectedQName, event.getQName());
    }
}
