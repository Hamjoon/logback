package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLocator_4_STest {

    @Test
    public void testGetLocator() {
        // Create the recorder
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Initially the locator should be null
        assertNull("Locator should be null before setDocumentLocator is called", recorder.getLocator());

        // Mock a Locator and set it on the recorder
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);

        // After setting, getLocator should return the same instance
        assertSame("Locator returned by getLocator should be the one set via setDocumentLocator",
                mockLocator, recorder.getLocator());
    }
}
