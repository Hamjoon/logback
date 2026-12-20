package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLocator_4_STest {

    @Test
    public void testGetLocator() {
        // SaxEventRecorder does not have a no‑arg constructor.
        // It requires a Context (and optionally an ElementPath). We provide mocks for both.
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // Create a new recorder with the required constructor arguments.
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Verify that the locator is initially null.
        assertNull("Locator should be null before setDocumentLocator is called", recorder.getLocator());

        // Mock a Locator and set it on the recorder.
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);

        // Verify that getLocator returns the same instance that was set.
        assertSame(
                "getLocator should return the Locator that was set via setDocumentLocator",
                mockLocator,
                recorder.getLocator()
        );
    }
}
