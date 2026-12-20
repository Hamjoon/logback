package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Tests for {@link SaxEvent#getLocator()}.
 */
public class SaxEvent_getLocator_2_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Locator and a SaxEvent that uses it.
        // The SaxEvent constructor expects four arguments:
        //   (String elementName, String namespaceURI, String qName, Locator locator)
        Locator mockLocator = Mockito.mock(Locator.class);
        SaxEvent eventWithLocator = new SaxEvent("testElement", null, null, mockLocator);

        // Act & Assert: the getter should return the same instance that was supplied.
        assertSame(
                "The locator returned by getLocator() should be the same instance passed to the constructor",
                mockLocator,
                eventWithLocator.getLocator()
        );

        // Also verify the behaviour when the locator is null.
        SaxEvent eventWithNullLocator = new SaxEvent("anotherElement", null, null, null);
        assertNull(
                "When no locator is supplied, getLocator() should return null",
                eventWithNullLocator.getLocator()
        );
    }
}
