package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_recordEvents_1_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // a tiny, well‑formed Logback configuration
        String xml = ""
                + "<configuration>\n"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">\n"
                + "    <encoder>\n"
                + "      <pattern>%msg%n</pattern>\n"
                + "    </encoder>\n"
                + "  </appender>\n"
                + "  <root level=\"INFO\">\n"
                + "    <appender-ref ref=\"STDOUT\" />\n"
                + "  </root>\n"
                + "</configuration>";

        InputStream is = new ByteArrayInputStream(xml.getBytes());

        // set up the recorder with a fresh context (constructor requires a Context)
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // exercise the method under test
        recorder.recordEvents(is);

        // verify that events have been recorded
        List<SaxEvent> events = recorder.getEventList();
        assertThat("event list should not be empty", events, is(not(empty())));

        // the first event should correspond to the <configuration> start element
        SaxEvent first = events.get(0);
        assertThat(first.toString(), containsString("configuration"));

        // ensure no errors were reported to the context's status manager
        List<Status> statusList = recorder.getContext().getStatusManager().getCopyOfStatusList();
        assertThat("no error status should be present", statusList, is(empty()));
    }
}
