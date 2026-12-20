package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLocator_4_STest {

    @Test
    public void testGetLocator() {
        // Mock a Context – SaxEventRecorder requires it in its constructor
        Context mockContext = Mockito.mock(Context.class);

        // Create the recorder using the required constructor
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Initially the locator should be null
        assertNull("Locator should be null before setDocumentLocator is called",
                recorder.getLocator());

        // Mock a Locator and set it on the recorder
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);

        // After setting, getLocator should return the same instance
        assertSame(
                "Locator returned by getLocator should be the one set via setDocumentLocator",
                mockLocator,
                recorder.getLocator()
        );
    }
}
