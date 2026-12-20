package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link GenericXMLConfigurator#populateSaxEventRecorder(InputSource)}.
 */
public class GenericXMLConfigurator_populateSaxEventRecorder_13_STest {

    @Test
    public void testPopulateSaxEventRecorder() throws JoranException {
        // -----------------------------------------------------------------
        // Arrange – a minimal, well‑formed XML configuration and a configurator
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // GenericXMLConfigurator is abstract; use its concrete subclass JoranConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(new ContextBase());
        // SimpleRuleStore now requires a Context argument
        configurator.setRuleStore(new SimpleRuleStore(configurator.getContext()));

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);

        // -----------------------------------------------------------------
        // Assert – the recorder is not null and contains the expected events
        // -----------------------------------------------------------------
        assertNotNull("Recorder should not be null", recorder);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list should not be null", events);
        // At a minimum we expect a start‑document and an end‑document event
        assertThat("There should be at least two SAX events", events, hasSize(greaterThanOrEqualTo(2)));

        // Verify the first and last events are START_DOCUMENT and END_DOCUMENT
        assertEquals("First event must be START_DOCUMENT",
                SaxEvent.EventType.START_DOCUMENT, events.get(0).getEventType());
        assertEquals("Last event must be END_DOCUMENT",
                SaxEvent.EventType.END_DOCUMENT,
                events.get(events.size() - 1).getEventType());
    }
}
