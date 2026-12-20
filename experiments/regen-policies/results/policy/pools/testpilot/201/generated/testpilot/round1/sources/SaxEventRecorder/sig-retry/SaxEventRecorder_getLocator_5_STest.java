package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

/**
 * Test class for {@link SaxEventRecorder#getLocator()}.
 */
public class SaxEventRecorder_getLocator_5_STest {

    @Test
    public void testGetLocator() {
        // Create a minimal Context required by SaxEventRecorder.
        Context context = new ContextBase();

        // Create a new recorder instance using the Context‑only constructor.
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Initially the locator should be null.
        assertNull("Locator should be null before being set", recorder.getLocator());

        // Create a mock Locator and set it on the recorder.
        Locator mockLocator = Mockito.mock(Locator.class);
        recorder.setDocumentLocator(mockLocator);

        // After setting, getLocator should return the same instance.
        assertSame("Locator returned by getLocator() should be the one that was set",
                mockLocator, recorder.getLocator());
    }
}
