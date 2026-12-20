package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SaxEventRecorder#startDocument()}.
 *
 * The test uses reflection because the current Logback version hides the
 * internal state (event list, element path, and the {@code EventType} enum)
 * from public access.
 */
public class SaxEventRecorder_startDocument_3_STest {

    @Test
    public void testStartDocument() throws Exception {
        // ------------------------------------------------------------
        // Arrange: create a recorder with a dummy ContextAware
        // ------------------------------------------------------------
        Context context = new ContextBase();
        // ContextAwareImpl now requires a name argument
        ContextAwareImpl ca = new ContextAwareImpl(context, "test-recorder");
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        // ------------------------------------------------------------
        // Use reflection to obtain the internal event list
        // ------------------------------------------------------------
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) eventListField.get(recorder);

        // Pre‑condition: the event list must be empty
        assertTrue("Event list should be empty before startDocument()", eventList.isEmpty());

        // ------------------------------------------------------------
        // Act: invoke the method under test
        // ------------------------------------------------------------
        recorder.startDocument();

        // ------------------------------------------------------------
        // Assert: a single START_DOCUMENT event has been recorded
        // ------------------------------------------------------------
        assertEquals("Exactly one event should be recorded", 1, eventList.size());

        Object firstEvent = eventList.get(0);
        // The event objects expose a getEventType() method
        Method getEventTypeMethod = firstEvent.getClass().getMethod("getEventType");
        Object eventType = getEventTypeMethod.invoke(firstEvent);
        // The enum constant's name should be "START_DOCUMENT"
        assertEquals("The recorded event must be START_DOCUMENT",
                "START_DOCUMENT", eventType.toString());

        // ------------------------------------------------------------
        // Assert: the element path is reset (depth 0)
        // ------------------------------------------------------------
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath path = (ElementPath) elementPathField.get(recorder);
        assertNotNull("ElementPath should never be null", path);
        assertEquals("ElementPath should be empty after startDocument()", 0, path.size());

        // ------------------------------------------------------------
        // Assert: no error status messages have been added to the context
        // ------------------------------------------------------------
        assertThat("Context should contain no status messages after startDocument()",
                context.getStatusManager().getCopyOfStatusList(),
                Matchers.empty());
    }
}
