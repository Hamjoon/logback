package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link StaxEventRecorder#getLastEvent()}.
 *
 * This version is compatible with different Logback releases where
 * the {@code StaxEventRecorder} constructor and the method used to
 * record events may have changed.
 */
public class StaxEventRecorder_getLastEvent_3_SBTest {

    /**
     * Helper that records an event using reflection. It first tries to
     * invoke {@code recordEvent(StaxEvent)}; if that method does not exist
     * it falls back to {@code record(StaxEvent)} (used in older Logback
     * versions). Any reflection problems are wrapped in a RuntimeException
     * so the test fails with a clear message.
     */
    private void recordEvent(StaxEventRecorder recorder, StaxEvent event) {
        try {
            // try the modern API
            Method m = recorder.getClass().getMethod("recordEvent", StaxEvent.class);
            m.invoke(recorder, event);
        } catch (NoSuchMethodException e) {
            try {
                // fallback to the older API name
                Method m = recorder.getClass().getMethod("record", StaxEvent.class);
                m.invoke(recorder, event);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to record event via reflection", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to record event via reflection", e);
        }
    }

    @Test
    public void testGetLastEvent() {
        // Arrange: create a recorder with the required Context argument
        StaxEventRecorder recorder = new StaxEventRecorder(new ContextBase());

        // Act & Assert: when no events have been recorded the method must return null
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // Create two distinct mock StaxEvent instances
        StaxEvent firstEvent = Mockito.mock(StaxEvent.class);
        StaxEvent secondEvent = Mockito.mock(StaxEvent.class);

        // Record the first event and verify it becomes the last event
        recordEvent(recorder, firstEvent);
        assertSame("The first recorded event should be returned as the last event",
                firstEvent, recorder.getLastEvent());

        // Record a second event and verify the last event is now the second one
        recordEvent(recorder, secondEvent);
        assertSame("After recording a second event, the last event should be the second one",
                secondEvent, recorder.getLastEvent());
    }
}
