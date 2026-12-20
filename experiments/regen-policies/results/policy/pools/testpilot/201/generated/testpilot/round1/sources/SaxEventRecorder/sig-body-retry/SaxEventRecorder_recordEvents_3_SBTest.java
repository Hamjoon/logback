package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.InputSource;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#recordEvents(InputSource)}.
 *
 * This version of the test adapts to the current {@code SaxEventRecorder}
 * API which requires a {@link Context} in the constructor and does not expose
 * a public {@code getEventList()} method.  The recorded events are obtained
 * via reflection on the private {@code eventList} field.
 */
public class SaxEventRecorder_recordEvents_3_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a tiny but well‑formed Logback configuration XML.
        // -----------------------------------------------------------------
        String xml = ""
                + "<configuration>\n"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">\n"
                + "    <layout class=\"ch.qos.logback.classic.PatternLayout\">\n"
                + "      <pattern>%msg%n</pattern>\n"
                + "    </layout>\n"
                + "  </appender>\n"
                + "</configuration>";

        InputSource source = new InputSource(new StringReader(xml));

        // -----------------------------------------------------------------
        // 2. Create the recorder and inject a mock Context (required for
        //    status handling inside the recorder).
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // SaxEventRecorder does not have a no‑arg constructor; use the one that
        // accepts a Context.
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // -----------------------------------------------------------------
        // 3. Record the SAX events.
        // -----------------------------------------------------------------
        recorder.recordEvents(source);

        // -----------------------------------------------------------------
        // 4. Retrieve the recorded events via reflection (the field is private).
        // -----------------------------------------------------------------
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventListField.get(recorder);

        // -----------------------------------------------------------------
        // 5. Verify that events have been captured.
        // -----------------------------------------------------------------
        assertNotNull("Event list must not be null", events);
        assertThat("At least a few events must have been recorded", events.size(), greaterThan(0));

        // -----------------------------------------------------------------
        // 6. The first start‑element event should correspond to the root
        //    <configuration> element.
        // -----------------------------------------------------------------
        boolean foundConfigurationStart = false;
        for (SaxEvent ev : events) {
            // The concrete event types are inner classes of SaxEventRecorder,
            // e.g. SaxEventRecorder.StartEvent, SaxEventRecorder.EndEvent, etc.
            if (ev.getClass().getSimpleName().equals("StartEvent")) {
                // The StartEvent class provides a getName() method that returns the
                // element's local name.
                try {
                    java.lang.reflect.Method getName = ev.getClass().getMethod("getName");
                    String name = (String) getName.invoke(ev);
                    if ("configuration".equals(name)) {
                        foundConfigurationStart = true;
                        break;
                    }
                } catch (Exception ignore) {
                    // If reflection fails we simply continue – the test will fail
                    // later because the flag stays false.
                }
            }
        }
        assertTrue("The recorded events must contain a start element for <configuration>", foundConfigurationStart);
    }
}
