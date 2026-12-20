package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEvent#getQName()}.
 */
public class SaxEvent_getQName_4_SBTest {

    @Test
    public void testGetQName() {
        // Arrange – create a mock Attributes instance (its behaviour is irrelevant for this test)
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act – create a SaxEvent with a non‑null qName and verify the getter returns it
        String expectedQName = "myElement";
        SaxEvent eventWithQName = new SaxEvent(expectedQName, null, null, mockAttributes);
        assertEquals("The QName should be returned unchanged", expectedQName, eventWithQName.getQName());

        // Act – create a SaxEvent with a null qName and verify the getter returns null
        SaxEvent eventWithNullQName = new SaxEvent(null, null, null, mockAttributes);
        assertNull("The QName should be null when the event is constructed with a null qName", eventWithNullQName.getQName());
    }
}
