package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEvent#getQName()}.
 */
public class SaxEvent_getQName_4_SBTest {

    @Test
    public void testGetQName() {
        // Arrange – create a mock Locator (its behaviour is irrelevant for this test)
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act – create a SaxEvent with a non‑null qName and verify the getter returns it
        String expectedQName = "myElement";
        SaxEvent eventWithQName = new SaxEvent(expectedQName, null, null, mockLocator);
        assertEquals("The QName should be returned unchanged", expectedQName, eventWithQName.getQName());

        // Act – create a SaxEvent with a null qName and verify the getter returns null
        SaxEvent eventWithNullQName = new SaxEvent(null, null, null, mockLocator);
        assertNull("The QName should be null when the event is constructed with a null qName",
                eventWithNullQName.getQName());
    }
}
