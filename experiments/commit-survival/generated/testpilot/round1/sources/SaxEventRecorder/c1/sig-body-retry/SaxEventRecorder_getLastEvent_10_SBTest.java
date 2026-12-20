package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_10_SBTest {

    @Test
    public void testGetLastEvent() {
        // Arrange – create a recorder with a dummy ContextAware
        ContextAwareImpl contextAware = new ContextAwareImpl(new ContextBase(), "test");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // 1. When no events have been recorded, getLastEvent() should return null
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // Mock an Attributes instance for the start‑element events
        Attributes attrs = Mockito.mock(Attributes.class);

        // 2. Record the first start‑element event and verify it is returned as the last event
        recorder.startElement("", "", "firstElement", attrs);
        assertNotNull("Last event should not be null after first recording", recorder.getLastEvent());
        assertTrue("Last event should be a StartEvent", recorder.getLastEvent() instanceof StartEvent);
        assertEquals("firstElement",
                ((StartEvent) recorder.getLastEvent()).getName());

        // 3. Record a second start‑element event and verify the last event is now the second one
        recorder.startElement("", "", "secondElement", attrs);
        assertNotNull("Last event should not be null after second recording", recorder.getLastEvent());
        assertTrue("Last event should be a StartEvent", recorder.getLastEvent() instanceof StartEvent);
        assertEquals("secondElement",
                ((StartEvent) recorder.getLastEvent()).getName());
    }
}
