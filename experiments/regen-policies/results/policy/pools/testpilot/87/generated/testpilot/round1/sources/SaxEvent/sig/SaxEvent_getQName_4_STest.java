package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQName() {
        // Arrange: create a mock Attributes instance (its behaviour is irrelevant for this test)
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The qualified name we want the SaxEvent to expose
        final String expectedQName = "myTestElement";

        // Act: construct a SaxEvent with the expected qualified name
        SaxEvent event = new SaxEvent(
                expectedQName,          // qName
                "myTestElement",        // localName (can be the same for this test)
                "",                     // namespaceURI
                mockAttributes,         // attributes
                42                      // lineNumber (arbitrary)
        );

        // Assert: getQName() must return the value supplied to the constructor
        assertEquals("The QName returned by getQName() should match the constructor argument",
                expectedQName, event.getQName());
    }
}
