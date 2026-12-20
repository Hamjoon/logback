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

    /**
     * A tiny concrete subclass that simply exposes the protected
     * {@code ruleStore} field of {@link GenericXMLConfigurator}.
     */
    private static final class TestConfigurator extends GenericXMLConfigurator {
        TestConfigurator(Context context, RuleStore ruleStore) {
            setContext(context);
            // {@code ruleStore} is protected in the superclass, so we can assign it directly.
            this.ruleStore = ruleStore;
        }
    }

    @Test
    public void testPopulateSaxEventRecorder() throws JoranException {
        // ------------------------------------------------------------
        // 1. Prepare a minimal Logback context and rule store – both are
        //    required by GenericXMLConfigurator before it can parse XML.
        // ------------------------------------------------------------
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore(context);

        // ------------------------------------------------------------
        // 2. Create a concrete configurator instance.
        // ------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator(context, ruleStore);

        // ------------------------------------------------------------
        // 3. Build a tiny but well‑formed XML configuration.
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
        // 4. Invoke the method under test.
        // ------------------------------------------------------------
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);

        // ------------------------------------------------------------
        // 5. Basic sanity checks – the recorder must not be null and must
        //    contain at least a start‑document, start‑element and end‑element.
        // ------------------------------------------------------------
        assertNotNull("Recorder should not be null", recorder);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertThat("Recorder should contain SAX events", events, is(not(empty())));

        // ------------------------------------------------------------
        // 6. Verify that there is at least one start‑element event and one
        //    corresponding end‑element event.
        // ------------------------------------------------------------
        SaxEvent firstStart = null;
        SaxEvent lastEnd = null;

        for (SaxEvent ev : events) {
            if (ev.getEventType() == SaxEvent.START_ELEMENT && firstStart == null) {
                firstStart = ev;
            }
            if (ev.getEventType() == SaxEvent.END_ELEMENT) {
                lastEnd = ev; // keep updating – the last one will be the final end element
            }
        }

        assertNotNull("There should be at least one start‑element event", firstStart);
        assertNotNull("There should be at least one end‑element event", lastEnd);
        // Ensure the start event appears before the end event in the list
        assertTrue("Start‑element must appear before the final end‑element",
                events.indexOf(firstStart) < events.indexOf(lastEnd));
    }
}
