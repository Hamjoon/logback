package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class SaxEventRecorder_getLocator_5_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a recorder and a mock Locator
        SaxEventRecorder recorder = new SaxEventRecorder();
        assertNull("Locator should be null before it is set", recorder.getLocator());

        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the mock Locator via the ContentHandler callback
        recorder.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame("getLocator should return the Locator that was set", mockLocator, recorder.getLocator());
    }
}
