package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests the protected {@code append(E)} method of {@link ListAppender}.
 * The test class resides in the same package, therefore it can invoke the
 * protected method directly.
 */
public class ListAppender_append_1_STest {

    @Test
    public void testAppend() {
        // Arrange: create a ListAppender for generic Object events.
        ListAppender<Object> appender = new ListAppender<>();
        // The appender must be started before it can accept events.
        appender.start();

        // Act: append two distinct events.
        Object firstEvent = "first";
        Object secondEvent = new Object();
        appender.append(firstEvent);
        appender.append(secondEvent);

        // Assert: the internal list contains the events in the order they were appended.
        // The ListAppender's internal list field is protected, so we can access it directly
        // because this test resides in the same package.
        List<Object> captured = appender.list;
        assertEquals("Exactly two events should have been captured", 2, captured.size());
        assertSame("First event should be stored first", firstEvent, captured.get(0));
        assertSame("Second event should be stored second", secondEvent, captured.get(1));
    }
}
