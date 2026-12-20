package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Test class for {@link SaxEventRecorder#getLocator()}.
 */
public class SaxEventRecorder_getLocator_5_STest {

    @Test
    public void testGetLocator() {
        // Create a new recorder instance.
        SaxEventRecorder recorder = new SaxEventRecorder();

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
