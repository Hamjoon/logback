package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Test for {@link SaxEvent#getQName()}.
 */
public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQName() {
        // Arrange: create a mock for the Locator required by SaxEvent
        Locator mockLocator = Mockito.mock(Locator.class);

        // The qualified name we want the event to expose
        final String expectedQName = "myTestElement";

        // Act: instantiate SaxEvent with the expected qualified name.
        // The constructor expects three String arguments (name, qName, localName) and a Locator.
        // We supply dummy values for the name and localName because they are not relevant to this test.
        SaxEvent event = new SaxEvent("dummyName", expectedQName, "dummyLocalName", mockLocator);

        // Assert: getQName should return the same string that was supplied to the constructor.
        assertEquals(
                "The QName returned by getQName() should match the constructor argument",
                expectedQName,
                event.getQName()
        );
    }
}
