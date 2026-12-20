package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_getLocator_4_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a recorder and a mock locator
        SaxEventRecorder recorder = new SaxEventRecorder();
        Locator mockLocator = mock(Locator.class);

        // Act & Assert: before setting, locator should be null
        assertNull("Locator should be null before setDocumentLocator is called", recorder.getLocator());

        // Set the mock locator via the ContentHandler callback
        recorder.setDocumentLocator(mockLocator);

        // Verify that getLocator now returns the same instance
        assertSame("getLocator should return the locator that was set", mockLocator, recorder.getLocator());

        // Additionally, verify that the recorder forwards locator calls (optional sanity check)
        when(mockLocator.getLineNumber()).thenReturn(42);
        assertEquals(42, recorder.getLocator().getLineNumber());
        verify(mockLocator).getLineNumber();
    }
}
