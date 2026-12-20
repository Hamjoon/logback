package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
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
        // Arrange: mock the required collaborators.
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);

        // The interpreter keeps the events in a list supplied by the caller.
        List<SaxEvent> eventList = new ArrayList<>();

        // Create the interpreter with the full constructor signature.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, eventList);

        // Set the locator – this should be remembered for the next startElement call.
        interpreter.setDocumentLocator(mockLocator);

        // Act: fire a startElement event. The method is private, so we invoke it via reflection.
        Attributes attrs = new AttributesImpl(); // empty attribute list
        Method startElementMethod = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startElementMethod.setAccessible(true);
        startElementMethod.invoke(interpreter, "", "testElement", "testElement", attrs);

        // Retrieve the recorded events (the list we passed in is already populated).
        List<SaxEvent> events = eventList;

        // Assert: exactly one event, it is a StartEvent with the expected line/column numbers.
        assertEquals("Exactly one event should have been recorded", 1, events.size());
        assertTrue("Recorded event should be a StartEvent", events.get(0) instanceof StartEvent);
        StartEvent startEvent = (StartEvent) events.get(0);

        // The line/column getters are not public in this version, so we read the fields via reflection.
        Field lineField = StartEvent.class.getDeclaredField("lineNumber");
        lineField.setAccessible(true);
        int lineNumber = (int) lineField.get(startEvent);

        Field columnField = StartEvent.class.getDeclaredField("columnNumber");
        columnField.setAccessible(true);
        int columnNumber = (int) columnField.get(startEvent);

        assertThat(lineNumber, is(42));
        assertThat(columnNumber, is(7));
    }
}
