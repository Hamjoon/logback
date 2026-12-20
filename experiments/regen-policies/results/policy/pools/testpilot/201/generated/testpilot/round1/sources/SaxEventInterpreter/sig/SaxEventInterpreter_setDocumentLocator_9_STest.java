package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SaxEventInterpreter#setDocumentLocator(Locator)}.
 */
public class SaxEventInterpreter_setDocumentLocator_9_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: mock a Context (required by SaxEventInterpreter) and a Locator.
        Context mockContext = Mockito.mock(Context.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);

        // Create the interpreter and set the locator.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);
        interpreter.setDocumentLocator(mockLocator);

        // Act: fire a startElement event – the interpreter should capture the line/column
        // numbers from the previously set locator.
        Attributes attrs = new AttributesImpl(); // empty attribute list
        interpreter.startElement("", "testElement", "testElement", attrs);

        // Retrieve the recorded events.
        List<SaxEvent> events = interpreter.getEventList();

        // Assert: exactly one event, it is a StartEvent with the expected line/column numbers.
        assertEquals("Exactly one event should have been recorded", 1, events.size());
        assertTrue("Recorded event should be a StartEvent", events.get(0) instanceof StartEvent);
        StartEvent startEvent = (StartEvent) events.get(0);

        assertThat(startEvent.getLineNumber(), is(42));
        assertThat(startEvent.getColumnNumber(), is(7));
    }
}
