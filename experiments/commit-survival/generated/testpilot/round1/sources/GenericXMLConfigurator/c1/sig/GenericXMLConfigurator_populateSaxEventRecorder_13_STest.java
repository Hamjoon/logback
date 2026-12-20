package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_populateSaxEventRecorder_13_STest {

    @Test
    public void testPopulateSaxEventRecorder() throws JoranException {
        // ------------------------------------------------------------
        // 1. Prepare a minimal Logback context and rule store – both are
        //    required by GenericXMLConfigurator before it can parse XML.
        // ------------------------------------------------------------
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();

        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(ruleStore);

        // ------------------------------------------------------------
        // 2. Build a tiny but well‑formed XML configuration.  The content
        //    is deliberately simple – we only need to verify that the
        //    SAX events are recorded, not that the configuration is
        //    semantically valid.
        // ------------------------------------------------------------
        String xml = ""
                + "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "    <encoder>"
                + "      <pattern>%msg%n</pattern>"
                + "    </encoder>"
                + "  </appender>"
                + "</configuration>";

        InputSource source = new InputSource(new StringReader(xml));

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);

        // ------------------------------------------------------------
        // 4. Basic sanity checks – the recorder must not be null and must
        //    contain at least a start‑document, start‑element and end‑element.
        // ------------------------------------------------------------
        assertNotNull("Recorder should not be null", recorder);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertThat("Recorder should contain SAX events", events, is(not(empty())));

        // ------------------------------------------------------------
        // 5. Verify the first element event corresponds to the root
        //    <configuration> element and that it is a start‑event.
        // ------------------------------------------------------------
        SaxEvent firstElement = null;
        for (SaxEvent ev : events) {
            if (ev.isStartEvent()) {
                firstElement = ev;
                break;
            }
        }
        assertNotNull("There should be at least one start element event", firstElement);
        assertThat("First start element should be 'configuration'",
                firstElement.getElementName(), equalTo("configuration"));
        assertTrue("First start element must be a start event", firstElement.isStartEvent());

        // ------------------------------------------------------------
        // 6. Verify that a matching end‑element for <configuration> exists.
        // ------------------------------------------------------------
        SaxEvent matchingEnd = null;
        for (int i = events.size() - 1; i >= 0; i--) {
            SaxEvent ev = events.get(i);
            if (ev.isEndEvent() && "configuration".equals(ev.getElementName())) {
                matchingEnd = ev;
                break;
            }
        }
        assertNotNull("There should be an end element event for 'configuration'", matchingEnd);
        assertTrue("End event must be an end event", matchingEnd.isEndEvent());
    }
}
