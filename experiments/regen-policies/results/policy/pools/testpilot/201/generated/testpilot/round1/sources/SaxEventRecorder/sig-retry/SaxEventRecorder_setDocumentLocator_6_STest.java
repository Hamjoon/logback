package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SaxEventRecorder#setDocumentLocator(org.xml.sax.Locator)}.
 *
 * This version of the test has been adapted to the actual Logback API:
 * <ul>
 *   <li>{@link SaxEventRecorder} requires a {@link Context} (or {@link ContextBase}) in its constructor.</li>
 *   <li>{@link SaxEvent} exposes its data via public fields rather than accessor methods in the version
 *       used for the kata.  The test therefore accesses those fields directly.</li>
 * </ul>
 */
public class SaxEventRecorder_setDocumentLocator_6_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock Locator that returns known location data
        // -----------------------------------------------------------------
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);
        Mockito.when(mockLocator.getSystemId()).thenReturn("file.xml");

        // -----------------------------------------------------------------
        // Create the recorder with a minimal Context and inject the mock locator
        // -----------------------------------------------------------------
        Context context = new ContextBase();               // required by SaxEventRecorder
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.setDocumentLocator(mockLocator);

        // -----------------------------------------------------------------
        // Act – fire a startElement event; the recorder should capture the location
        // -----------------------------------------------------------------
        AttributesImpl attrs = new AttributesImpl(); // empty attribute list
        recorder.startElement("", "", "testElement", attrs);

        // -----------------------------------------------------------------
        // Retrieve the recorded events
        // -----------------------------------------------------------------
        List<SaxEvent> events = recorder.getSaxEventList();

        // -----------------------------------------------------------------
        // Find the startElement event we just generated
        // -----------------------------------------------------------------
        SaxEvent startElementEvent = null;
        for (SaxEvent ev : events) {
            // In the Logback version used for this kata, SaxEvent exposes its data via public fields.
            // The constant START_ELEMENT is also a public static field.
            if (ev.type == SaxEvent.START_ELEMENT && "testElement".equals(ev.name)) {
                startElementEvent = ev;
                break;
            }
        }

        // -----------------------------------------------------------------
        // Assert – the event must have been recorded and must carry the locator information
        // -----------------------------------------------------------------
        assertNotNull("StartElement event should be recorded", startElementEvent);
        assertThat(startElementEvent.lineNumber, is(42));
        assertThat(startElementEvent.columnNumber, is(7));
        assertThat(startElementEvent.systemId, is("file.xml"));
    }
}
