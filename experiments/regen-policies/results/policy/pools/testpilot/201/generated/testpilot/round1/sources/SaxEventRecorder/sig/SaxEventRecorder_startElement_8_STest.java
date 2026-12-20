package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#startElement(String, String, String, Attributes)}.
 */
public class SaxEventRecorder_startElement_8_STest {

    @Test
    public void testStartElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder and a mock Attributes instance
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase());

        Attributes atts = Mockito.mock(Attributes.class);
        Mockito.when(atts.getLength()).thenReturn(1);
        Mockito.when(atts.getLocalName(0)).thenReturn("attr");
        Mockito.when(atts.getQName(0)).thenReturn("attr");
        Mockito.when(atts.getValue(0)).thenReturn("value");
        Mockito.when(atts.getURI(0)).thenReturn("");

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        recorder.startElement("", "test", "test", atts);

        // -----------------------------------------------------------------
        // Assert – verify that a StartEvent was recorded correctly
        // -----------------------------------------------------------------
        List<SaxEvent> events = recorder.getEventList();
        assertThat("Exactly one event should be recorded", events, hasSize(1));

        SaxEvent recorded = events.get(0);
        assertTrue("Recorded event must be a StartEvent", recorded instanceof StartEvent);
        StartEvent startEvent = (StartEvent) recorded;

        // element name
        assertEquals("Element name must match the supplied local name", "test", startEvent.getName());

        // attributes – we only check that the same mock instance is stored
        // (the recorder does not copy the Attributes object)
        assertSame("Attributes instance must be the one supplied to startElement", atts, startEvent.getAttributes());

        // -----------------------------------------------------------------
        // Assert – verify that the internal element path was updated
        // -----------------------------------------------------------------
        ElementPath elementPath = recorder.getElementPath();
        assertEquals("Element path depth must be 1 after a single startElement", 1, elementPath.getDepth());

        // The top element on the path should be the one we just started
        assertEquals("Top element on the path must be the started element",
                "test", elementPath.peek().getName());
    }
}
