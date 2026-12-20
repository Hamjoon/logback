package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class SaxEvent_getLocator_2_SBTest {

    @Test
    public void testGetLocator() {
        // Create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // Create a SaxEvent instance using the required constructor
        // The first three arguments are dummy values for element name, namespace URI and qualified name.
        SaxEvent event = new SaxEvent("element", "namespace", "qName", mockLocator);

        // Retrieve the locator and verify it is the same instance we set via the constructor
        Locator retrieved = event.getLocator();
        assertSame("Retrieved locator should be the same instance that was set", mockLocator, retrieved);
    }
}
