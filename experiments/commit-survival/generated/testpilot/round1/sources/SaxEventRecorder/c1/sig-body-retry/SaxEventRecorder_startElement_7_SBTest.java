package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_7_SBTest {

    @Test
    public void testStartElement() throws Exception {
        // --------------------------------------------------------------
        // Arrange – create a recorder with a mock Context (required ctor)
        // --------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // the simplest public constructor takes only a Context
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // mock Attributes instance
        Attributes attrs = Mockito.mock(Attributes.class);

        // --------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------
        recorder.startElement("", "myLocal", "myQName", attrs);

        // --------------------------------------------------------------
        // Verify that the internal elementPath now contains the pushed tag name
        // --------------------------------------------------------------
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath elementPath = (ElementPath) elementPathField.get(recorder);
        // ElementPath's toString returns a '/'‑separated path; we expect a single element
        assertEquals("myLocal", elementPath.toString());

        // --------------------------------------------------------------
        // Verify that a StartEvent has been recorded with the correct data
        // --------------------------------------------------------------
        Field saxEventListField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        saxEventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> saxEventList = (List<Object>) saxEventListField.get(recorder);
        assertEquals(1, saxEventList.size());

        Object startEvent = saxEventList.get(0);
        // The concrete class is SaxEventRecorder.StartEvent (a private static inner class)
        Class<?> startEventClass = startEvent.getClass();

        // Verify the stored elementPath inside the event matches the recorder's path at the moment of recording
        Field eventPathField = startEventClass.getDeclaredField("elementPath");
        eventPathField.setAccessible(true);
        ElementPath eventPath = (ElementPath) eventPathField.get(startEvent);
        assertEquals("myLocal", eventPath.toString());

        // Verify the other fields (namespaceURI, localName, qName, attributes) are stored correctly
        Field nsField = startEventClass.getDeclaredField("namespaceURI");
        nsField.setAccessible(true);
        assertEquals("", nsField.get(startEvent));

        Field localNameField = startEventClass.getDeclaredField("localName");
        localNameField.setAccessible(true);
        assertEquals("myLocal", localNameField.get(startEvent));

        Field qNameField = startEventClass.getDeclaredField("qName");
        qNameField.setAccessible(true);
        assertEquals("myQName", qNameField.get(startEvent));

        Field attsField = startEventClass.getDeclaredField("attributes");
        attsField.setAccessible(true);
        assertSame(attrs, attsField.get(startEvent));
    }
}
