package ch.qos.logback.core.joran.event;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

/**
 * Test that {@link StartEvent#getAttributes()} returns the exact {@link Attributes}
 * instance supplied to the constructor.
 */
public class StartEvent_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // Arrange: create a mock Attributes instance and a simple ElementPath
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        ElementPath elementPath = new ElementPath();

        // The other constructor arguments are not relevant for this test.
        // Provide dummy values for the required String parameters and a null Locator.
        String dummyElementName = "dummyElement";
        String dummyNamespaceURI = "http://example.org/ns";
        String dummyQualifiedName = "ns:dummyElement";

        // Act: instantiate the StartEvent with the mock attributes and dummy values
        StartEvent event = new StartEvent(
                elementPath,
                dummyElementName,
                dummyNamespaceURI,
                dummyQualifiedName,
                mockAttributes,
                null   // Locator can be null for this test
        );

        // Assert: the getter returns the exact same Attributes object supplied to the constructor
        assertSame(
                "StartEvent#getAttributes() should return the same Attributes instance passed to the constructor",
                mockAttributes,
                event.getAttributes()
        );

        // Additional sanity check: the returned value must not be null
        assertNotNull(
                "StartEvent#getAttributes() must not return null",
                event.getAttributes()
        );
    }
}
