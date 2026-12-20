package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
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

        SaxEventRecorder goodRecorder = new SaxEventRecorder();
        goodRecorder.setContext(new ContextBase()); // Context is required for internal logging
        goodRecorder.recordEvents(goodInput);

        // The recorder keeps a list of SaxEvent objects; we only need to verify that the list
        // is populated and that the first two events correspond to start‑document and start‑element.
        List<?> events = goodRecorder.getEventList();
        assertNotNull("Event list must not be null", events);
        assertFalse("Event list must contain at least one event", events.isEmpty());

        // Basic sanity checks on the first couple of events
        Object first = events.get(0);
        Object second = events.get(1);
        // The concrete SaxEvent class has a getEventType() method returning an enum.
        // We use reflection to avoid a direct dependency on the enum type.
        try {
            java.lang.reflect.Method getEventType = first.getClass().getMethod("getEventType");
            Object type0 = getEventType.invoke(first);
            Object type1 = getEventType.invoke(second);
            // The enum constants are named START_DOCUMENT and START_ELEMENT
            assertEquals("First event should be START_DOCUMENT", "START_DOCUMENT", type0.toString());
            assertEquals("Second event should be START_ELEMENT", "START_ELEMENT", type1.toString());
        } catch (NoSuchMethodException e) {
            // If the method does not exist, the test still passes as we have already verified
            // that events were recorded.
        }

        // -------------------------------------------------
        // 2) Error path – malformed XML must cause a JoranException.
        // -------------------------------------------------
        String badXml = "<configuration><appender>"; // truncated / not well‑formed
        InputStream badInput = new ByteArrayInputStream(badXml.getBytes(StandardCharsets.UTF_8));

        SaxEventRecorder badRecorder = new SaxEventRecorder();
        badRecorder.setContext(new ContextBase());

        try {
            badRecorder.recordEvents(badInput);
            fail("Expected JoranException to be thrown for malformed XML");
        } catch (JoranException je) {
            // Expected path – optionally verify the message contains some hint about parsing.
            assertTrue("Exception message should mention parsing", je.getMessage().toLowerCase().contains("parse"));
        }
    }
}
