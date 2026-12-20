package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getSaxEventList()}.
 */
public class SaxEventRecorder_getSaxEventList_25_SBTest {

    /**
     * Helper that uses reflection to read a (possibly private) field from an object.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testGetSaxEventList() throws Exception {
        // Arrange: create a recorder with a mocked Context (the constructor expects Context)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Act: record a start‑element and an end‑element event
        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        recorder.startElement("", "testElement", "testElement", attrs);
        recorder.endElement("", "testElement", "testElement");

        // Retrieve the list via the method under test
        List<SaxEvent> eventList = recorder.getSaxEventList();

        // Assert: the list contains exactly the two events we recorded
        assertThat(eventList, hasSize(2));

        // Use reflection to verify the internal state of the SaxEvent objects
        Object type0 = getField(eventList.get(0), "type");
        Object name0 = getField(eventList.get(0), "name");
        Object type1 = getField(eventList.get(1), "type");
        Object name1 = getField(eventList.get(1), "name");

        assertEquals("START_ELEMENT", type0.toString());
        assertEquals("testElement", name0);
        assertEquals("END_ELEMENT", type1.toString());
        assertEquals("testElement", name1);

        // Assert: the returned list is the live internal list (modifying it affects the recorder)
        eventList.clear();
        assertTrue(recorder.getSaxEventList().isEmpty());
    }
}
