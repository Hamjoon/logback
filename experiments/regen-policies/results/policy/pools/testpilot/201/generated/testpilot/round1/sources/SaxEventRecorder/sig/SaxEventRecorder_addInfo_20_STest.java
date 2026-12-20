package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_20_STest {

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a recorder with a real context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("test cause");

        // Act: invoke the method under test
        recorder.addInfo(testMessage, testException);

        // Obtain the internal list of recorded SaxEvents via the public accessor
        List<?> events = (List<?>) recorder.getClass()
                .getMethod("getSaxEventList")
                .invoke(recorder);

        // Assert: exactly one event has been recorded
        assertEquals("Exactly one SaxEvent should be recorded", 1, events.size());

        Object event = events.get(0);
        Class<?> eventClass = event.getClass();

        // Verify the stored message
        Field msgField = eventClass.getDeclaredField("msg");
        msgField.setAccessible(true);
        Object storedMsg = msgField.get(event);
        assertEquals("The stored message must match the supplied one", testMessage, storedMsg);

        // Verify the stored throwable
        Field throwableField = eventClass.getDeclaredField("throwable");
        throwableField.setAccessible(true);
        Object storedThrowable = throwableField.get(event);
        assertSame("The stored throwable must be the same instance supplied", testException, storedThrowable);

        // Verify the event type corresponds to INFO
        Field typeField = eventClass.getDeclaredField("type");
        typeField.setAccessible(true);
        int storedType = (int) typeField.get(event);

        // The INFO constant is defined in SaxEvent
        int expectedInfoType = (int) SaxEvent.class.getField("INFO").get(null);
        assertEquals("The event type must be INFO", expectedInfoType, storedType);
    }
}
