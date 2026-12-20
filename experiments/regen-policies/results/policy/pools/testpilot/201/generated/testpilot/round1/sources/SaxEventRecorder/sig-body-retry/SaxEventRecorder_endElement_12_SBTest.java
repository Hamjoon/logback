package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_12_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a recorder with a mocked Context
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // ------------------------------------------------------------
        // Act – record a normal start/end pair and verify pop behaviour
        // ------------------------------------------------------------
        // push an element onto the elementPath
        recorder.startElement("", "", "parent", null);

        // obtain the private ElementPath field via reflection
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath elementPath = (ElementPath) elementPathField.get(recorder);
        assertEquals("elementPath should contain one element after startElement", 1, elementPath.size());

        // call endElement – this should add an EndEvent and pop the elementPath
        recorder.endElement("", "", "parent");

        // verify that the elementPath is now empty (pop succeeded)
        assertEquals("elementPath should be empty after endElement for a non‑ignored tag", 0, elementPath.size());

        // ------------------------------------------------------------
        // Assert – the EndEvent was recorded correctly
        // ------------------------------------------------------------
        // the recorder exposes the list of recorded events via getSaxEventList()
        List<?> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded so far", 1, events.size());

        Object endEvent = events.get(0);
        // the concrete class is SaxEventRecorder$EndEvent
        assertEquals("Recorded event should be an EndEvent",
                SaxEventRecorder.EndEvent.class, endEvent.getClass());

        // use reflection to inspect the private fields of EndEvent
        Field nsField = endEvent.getClass().getDeclaredField("namespaceURI");
        Field localField = endEvent.getClass().getDeclaredField("localName");
        Field qNameField = endEvent.getClass().getDeclaredField("qName");
        nsField.setAccessible(true);
        localField.setAccessible(true);
        qNameField.setAccessible(true);
        assertEquals("Namespace URI should be the one passed to endElement", "", (String) nsField.get(endEvent));
        assertEquals("Local name should be the one passed to endElement", "", (String) localField.get(endEvent));
        assertEquals("qName should be the one passed to endElement", "parent", (String) qNameField.get(endEvent));

        // ------------------------------------------------------------
        // Act – record an element that should be ignored for the elementPath
        // ------------------------------------------------------------
        // start an element whose tag name is the configuration tag (ignored)
        final String configurationTag = "configuration"; // CoreConstants.CONFIGURATION_TAG
        recorder.startElement("", "", configurationTag, null);
        assertEquals("elementPath should contain one element after startElement of ignored tag",
                1, elementPath.size());

        // end the ignored element – elementPath must stay unchanged
        recorder.endElement("", "", configurationTag);
        assertEquals("elementPath must remain unchanged for ignored tag",
                1, elementPath.size());

        // ------------------------------------------------------------
        // Assert – a second EndEvent has been added
        // ------------------------------------------------------------
        assertEquals("Two events should now be recorded", 2, events.size());
        Object secondEndEvent = events.get(1);
        assertEquals("Second recorded event should also be an EndEvent",
                SaxEventRecorder.EndEvent.class, secondEndEvent.getClass());

        // verify its qName as a sanity check
        Field qNameField2 = secondEndEvent.getClass().getDeclaredField("qName");
        qNameField2.setAccessible(true);
        assertEquals("Second EndEvent qName must match the ignored tag",
                configurationTag, (String) qNameField2.get(secondEndEvent));
    }
}
