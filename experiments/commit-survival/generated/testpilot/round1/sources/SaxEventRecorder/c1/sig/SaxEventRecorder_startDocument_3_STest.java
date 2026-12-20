package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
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

/**
 * Test for {@link SaxEventRecorder#startDocument()}.
 */
public class SaxEventRecorder_startDocument_3_STest {

    @Test
    public void testStartDocument() {
        // Arrange: create a recorder with a dummy ContextAware
        Context context = new ContextBase();
        ContextAwareImpl ca = new ContextAwareImpl(context);
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        // Pre‑condition: the event list must be empty
        assertTrue("Event list should be empty before startDocument()", recorder.getEventList().isEmpty());

        // Act: invoke the method under test
        recorder.startDocument();

        // Assert: a single START_DOCUMENT event has been recorded
        assertEquals("Exactly one event should be recorded", 1, recorder.getEventList().size());
        assertEquals("The recorded event must be START_DOCUMENT",
                SaxEventRecorder.EventType.START_DOCUMENT,
                recorder.getEventList().get(0).getEventType());

        // Assert: the element path is reset (depth 0)
        ElementPath path = recorder.getElementPath();
        assertNotNull("ElementPath should never be null", path);
        assertEquals("ElementPath should be empty after startDocument()", 0, path.size());

        // Assert: no error status messages have been added to the context
        assertThat("Context should contain no status messages after startDocument()",
                context.getStatusManager().getCopyOfStatusList(),
                Matchers.empty());
    }
}
