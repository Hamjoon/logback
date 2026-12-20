package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventRecorder_getLocator_4_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = mock(Context.class);
        ElementPath mockElementPath = mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // also create a mock Locator that will be passed to the recorder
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
