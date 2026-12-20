package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_recordEvents_1_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // -------------------------------------------------
        // 1) Happy path – a well‑formed XML should be parsed and
        //    events stored in the recorder's internal list.
        // -------------------------------------------------
        String xml = "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "    <layout class=\"ch.qos.logback.classic.PatternLayout\">"
                + "      <pattern>%msg%n</pattern>"
                + "    </layout>"
                + "  </appender>"
                + "</configuration>";
        InputStream goodInput = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // SaxEventRecorder does not have a no‑arg constructor; it requires a Context.
        SaxEventRecorder goodRecorder = new SaxEventRecorder(new ContextBase());
        goodRecorder.recordEvents(goodInput);

        // The internal list of events is private; obtain it via reflection.
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> events = (List<Object>) eventListField.get(goodRecorder);

        assertNotNull("Event list must not be null", events);
        assertFalse("Event list must contain at least one event", events.isEmpty());

        // Basic sanity checks on the first couple of events
        Object first = events.get(0);
        Object second = events.get(1);

        // The concrete SaxEvent class has a getEventType() method returning an enum.
        // Use reflection to avoid a direct dependency on the enum type.
        Method getEventType = first.getClass().getMethod("getEventType");
        Object type0 = getEventType.invoke(first);
        Object type1 = getEventType.invoke(second);

        // The enum constants are named START_DOCUMENT and START_ELEMENT
        assertEquals("First event should be START_DOCUMENT", "START_DOCUMENT", type0.toString());
        assertEquals("Second event should be START_ELEMENT", "START_ELEMENT", type1.toString());

        // -------------------------------------------------
        // 2) Error path – malformed XML must cause a JoranException.
        // -------------------------------------------------
        String badXml = "<configuration><appender>"; // truncated / not well‑formed
        InputStream badInput = new ByteArrayInputStream(badXml.getBytes(StandardCharsets.UTF_8));

        SaxEventRecorder badRecorder = new SaxEventRecorder(new ContextBase());

        try {
            badRecorder.recordEvents(badInput);
            fail("Expected JoranException to be thrown for malformed XML");
        } catch (JoranException je) {
            // Expected path – optionally verify the message contains some hint about parsing.
            assertTrue("Exception message should mention parsing",
                    je.getMessage() != null && je.getMessage().toLowerCase().contains("parse"));
        }
    }
}
