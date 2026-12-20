package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLocator_4_STest {

    @Test
    public void testGetLocator() {
        // Create a new recorder and verify that the locator is initially null
        SaxEventRecorder recorder = new SaxEventRecorder();
        assertNull("Locator should be null before setDocumentLocator is called", recorder.getLocator());

        // Mock a Locator and set it on the recorder
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);

        // Verify that getLocator returns the same instance that was set
        assertSame("getLocator should return the Locator that was set via setDocumentLocator",
                mockLocator, recorder.getLocator());
    }
}
