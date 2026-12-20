package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EchoLayout#doLayout(Object)}.
 */
public class EchoLayout_doLayout_1_STest {

    @Test
    public void testDoLayout() {
        // Create the layout instance
        EchoLayout<Object> layout = new EchoLayout<>();

        // 1. When the layout is NOT started it must return the event's toString()
        Object eventBeforeStart = new Object();
        String resultBeforeStart = layout.doLayout(eventBeforeStart);
        assertEquals("Layout should echo the event's toString() even when not started",
                eventBeforeStart.toString(), resultBeforeStart);

        // 2. Start the layout
        layout.start();
        assertTrue("Layout should be started", layout.isStarted());

        // 3. Prepare a mock event whose toString() returns a known value
        Object mockEvent = Mockito.mock(Object.class);
        Mockito.when(mockEvent.toString()).thenReturn("mocked-event");

        // 4. Invoke doLayout and verify the returned string matches the event's toString()
        String resultAfterStart = layout.doLayout(mockEvent);
        assertEquals("Layout should echo the event's toString()", "mocked-event", resultAfterStart);

        // 5. Verify that toString() was indeed called on the mock event
        Mockito.verify(mockEvent, Mockito.times(1)).toString();
    }
}
