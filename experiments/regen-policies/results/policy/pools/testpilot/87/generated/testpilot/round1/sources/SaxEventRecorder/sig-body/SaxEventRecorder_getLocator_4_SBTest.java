package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLocator_4_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a recorder and a mock Locator
        SaxEventRecorder recorder = new SaxEventRecorder();
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: feed the mock locator to the recorder via the ContentHandler API
        recorder.setDocumentLocator(mockLocator);

        // Assert: the recorder should return the same locator instance
        assertSame("The locator returned by getLocator() should be the one set via setDocumentLocator()", 
                   mockLocator, recorder.getLocator());
    }
}
