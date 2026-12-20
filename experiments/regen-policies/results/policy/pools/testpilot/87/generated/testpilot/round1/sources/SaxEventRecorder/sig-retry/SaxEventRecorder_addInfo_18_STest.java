package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.List;
import java.lang.reflect.Method;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SaxEventRecorder#addInfo(String)}.
 */
public class SaxEventRecorder_addInfo_18_STest {

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a recorder with a minimal Context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Pre‑condition: the event list must be empty
        List<SaxEvent> before = recorder.getEventList();
        assertThat(before, Matchers.hasSize(0));

        // Act: add an info message
        String msg = "test info message";
        recorder.addInfo(msg);

        // Assert: the recorder now contains exactly one event
        List<SaxEvent> after = recorder.getEventList();
        assertThat(after, Matchers.hasSize(1));

        // The event must be an InfoEvent with the same message
        SaxEvent event = after.get(0);
        // Verify the runtime type name is InfoEvent
        assertEquals("InfoEvent", event.getClass().getSimpleName());

        // Use reflection to obtain the stored message
        Method getMessage = event.getClass().getMethod("getMessage");
        String storedMessage = (String) getMessage.invoke(event);
        assertEquals("The stored message should match the supplied one", msg, storedMessage);
    }
}
