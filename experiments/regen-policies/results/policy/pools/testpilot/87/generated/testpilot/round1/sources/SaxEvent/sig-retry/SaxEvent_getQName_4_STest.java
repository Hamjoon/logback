package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQName() {
        // Arrange: create a mock Locator instance (its behaviour is irrelevant for this test)
        Locator mockLocator = Mockito.mock(Locator.class);
        // (optional) define a line number to make the mock more realistic
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);

        // The qualified name we want the SaxEvent to expose
        final String expectedQName = "myTestElement";

        // Act: construct a SaxEvent with the expected qualified name
        SaxEvent event = new SaxEvent(
                expectedQName,          // qName
                "myTestElement",        // localName (can be the same for this test)
                "",                     // namespaceURI
                mockLocator             // locator
        );

        // Assert: getQName() must return the value supplied to the constructor
        assertEquals(
                "The QName returned by getQName() should match the constructor argument",
                expectedQName,
                event.getQName()
        );
    }
}
