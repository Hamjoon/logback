package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLocator_4_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a recorder with a suitable Context and a mock Locator
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act & Assert: before setting, locator should be null
        assertNull("Locator should be null before setDocumentLocator is called",
                recorder.getLocator());

        // Act: set the mock locator
        recorder.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame("getLocator should return the Locator that was set via setDocumentLocator",
                mockLocator, recorder.getLocator());
    }
}
