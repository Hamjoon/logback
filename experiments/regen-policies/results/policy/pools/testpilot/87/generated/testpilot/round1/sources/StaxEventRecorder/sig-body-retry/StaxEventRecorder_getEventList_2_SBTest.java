package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.StaxEvent;               // correct import
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StaxEventRecorder_getEventList_2_SBTest {

    @Test
    public void testGetEventList() throws JoranException {
        // Arrange: create a minimal Logback context and the required objects
        Context context = new ContextBase();

        // ElementPath does not have a constructor that takes a Context.
        // The simplest way to obtain a usable instance is to start with an empty path.
        ElementPath elementPath = new ElementPath(Collections.emptyList());

        StaxEventRecorder recorder = new StaxEventRecorder(context);

        // Act: record a start‑element and an end‑element event
        recorder.startElement(elementPath, "sampleElement", Collections.emptyMap());
        recorder.endElement(elementPath, "sampleElement");

        // Retrieve the event list
        List<StaxEvent> eventList = recorder.getEventList();

        // Assert: the list is not null and contains exactly two events in the order recorded
        assertThat(eventList, is(notNullValue()));
        assertThat(eventList, hasSize(2));

        // Verify the first event is a START_ELEMENT with the correct name
        StaxEvent first = eventList.get(0);
        assertThat(first.getEventType(), is(StaxEvent.START_ELEMENT));
        assertThat(first.getElementName(), is("sampleElement"));

        // Verify the second event is an END_ELEMENT with the correct name
        StaxEvent second = eventList.get(1);
        assertThat(second.getEventType(), is(StaxEvent.END_ELEMENT));
        assertThat(second.getElementName(), is("sampleElement"));

        // Additionally, ensure that subsequent calls return the same mutable list instance
        List<StaxEvent> secondCall = recorder.getEventList();
        assertThat(secondCall, sameInstance(eventList));

        // Adding a dummy event via the list should be reflected in the recorder's view
        StaxEvent dummy = new StaxEvent(StaxEvent.COMMENT, "dummy", null, null);
        secondCall.add(dummy);
        assertThat(recorder.getEventList(), hasSize(3));
        assertThat(recorder.getEventList().get(2), is(dummy));
    }
}
