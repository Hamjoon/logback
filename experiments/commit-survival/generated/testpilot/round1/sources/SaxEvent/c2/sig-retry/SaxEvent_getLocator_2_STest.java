package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Tests for {@link SaxEvent#getLocator()}.
 */
public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a SaxEvent instance with it.
        Locator mockLocator = Mockito.mock(Locator.class);
        // The other constructor arguments are not relevant for this test,
        // so we can pass arbitrary (non‑null) strings.
        SaxEvent event = new SaxEvent("localName", "namespaceURI", "qName", mockLocator);

        // Act & Assert: the getter should return exactly the same instance that was supplied.
        assertSame("Getter should return the locator that was set via the constructor",
                mockLocator, event.getLocator());
    }
}
