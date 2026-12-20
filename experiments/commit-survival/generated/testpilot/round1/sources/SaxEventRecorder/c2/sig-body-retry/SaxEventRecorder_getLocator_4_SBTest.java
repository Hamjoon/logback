package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

public class SaxEventRecorder_getLocator_4_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a recorder with a mock Context and a mock Locator
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the mock locator via the ContentHandler callback
        recorder.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame(
                "The locator returned by getLocator() should be the one set via setDocumentLocator()",
                mockLocator,
                recorder.getLocator()
        );
    }
}
