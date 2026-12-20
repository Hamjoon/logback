package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.mockito.Mockito;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_recordEvents_2_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a tiny but well‑formed XML configuration that Logback can
        //    parse. The content is not important – we only need to verify that
        //    the recorder creates events for the elements that appear.
        // -----------------------------------------------------------------
        String xml = ""
                + "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "    <layout class=\"ch.qos.logback.classic.PatternLayout\">"
                + "      <pattern>%msg%n</pattern>"
                + "    </layout>"
                + "  </appender>"
                + "</configuration>";

        InputSource source = new InputSource(new StringReader(xml));

        // -----------------------------------------------------------------
        // 2. Create a SaxEventRecorder and give it a (mock) Context.
        //    The recorder does not have a no‑arg constructor, so we use the
        //    constructor that accepts a Context.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        recorder.setContext(mockContext); // just in case the implementation expects it

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.  Any JoranException should cause
        //    the test to fail.
        // -----------------------------------------------------------------
        recorder.recordEvents(source);

        // -----------------------------------------------------------------
        // 4. Access the internal list of recorded events via reflection.
        //    The concrete implementation may not expose a public accessor.
        // -----------------------------------------------------------------
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> events = (List<Object>) eventListField.get(recorder);

        assertNotNull("Event list must not be null", events);
        assertThat("At least a few events must have been recorded", events.size(), greaterThan(0));

        // -----------------------------------------------------------------
        // 5. Locate the first START_ELEMENT event and verify its element name.
        // -----------------------------------------------------------------
        Object firstStartElement = null;
        for (Object e : events) {
            Field typeField = e.getClass().getDeclaredField("eventType");
            typeField.setAccessible(true);
            Object type = typeField.get(e);
            // compare with the enum constant START_ELEMENT
            Class<?> enumClass = type.getClass();
            Object startEnum = Enum.valueOf((Class<Enum>) enumClass, "START_ELEMENT");
            if (type.equals(startEnum)) {
                firstStartElement = e;
                break;
            }
        }
        assertNotNull("A START_ELEMENT event should be present", firstStartElement);

        // obtain the ElementPath from the start event
        Field pathField = firstStartElement.getClass().getDeclaredField("elementPath");
        pathField.setAccessible(true);
        Object elementPath = pathField.get(firstStartElement);
        assertNotNull("ElementPath must be present for the start element", elementPath);

        // retrieve the element name
        Method getElementName = elementPath.getClass().getMethod("getElementName");
        String elementName = (String) getElementName.invoke(elementPath);
        assertEquals("Root element name must be 'configuration'", "configuration", elementName);

        // -----------------------------------------------------------------
        // 6. Ensure that an END_ELEMENT for the same element appears later.
        // -----------------------------------------------------------------
        boolean foundEnd = false;
        for (Object e : events) {
            Field typeField = e.getClass().getDeclaredField("eventType");
            typeField.setAccessible(true);
            Object type = typeField.get(e);
            Class<?> enumClass = type.getClass();
            Object endEnum = Enum.valueOf((Class<Enum>) enumClass, "END_ELEMENT");
            if (type.equals(endEnum)) {
                Field pField = e.getClass().getDeclaredField("elementPath");
                pField.setAccessible(true);
                Object p = pField.get(e);
                if (p != null) {
                    Method getName = p.getClass().getMethod("getElementName");
                    String name = (String) getName.invoke(p);
                    if ("configuration".equals(name)) {
                        foundEnd = true;
                        break;
                    }
                }
            }
        }
        assertTrue("END_ELEMENT for 'configuration' must be recorded", foundEnd);
    }
}
