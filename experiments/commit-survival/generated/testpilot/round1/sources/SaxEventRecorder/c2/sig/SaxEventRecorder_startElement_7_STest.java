package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_startElement_7_STest {

    @Test
    public void testStartElement() throws JoranException {
        // Arrange – create a recorder with a context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new Context());

        // Build a simple attribute set
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        atts.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        // Act – invoke the method under test
        recorder.startElement("", "testElement", "testElement", atts);

        // Assert – the recorder should have recorded exactly one event
        List<SaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(1));

        // The recorded event must be a start‑element event
        SaxEvent event = events.get(0);
        assertThat(event, instanceOf(SaxEventRecorder.StartEvent.class));

        // Verify the element name
        assertEquals("testElement", event.getName());

        // Verify that the attributes are preserved
        Attributes recordedAttrs = event.getAttributes();
        assertNotNull(recordedAttrs);
        assertEquals("value1", recordedAttrs.getValue("attr1"));
        assertEquals("value2", recordedAttrs.getValue("attr2"));
        assertEquals(2, recordedAttrs.getLength());

        // Verify that the element path has been updated correctly
        ElementPath path = recorder.getElementPath();
        assertNotNull(path);
        // After a single startElement the path should be "/testElement"
        assertEquals("/testElement", path.toString());
    }
}
