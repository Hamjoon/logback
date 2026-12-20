package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_append_3_STest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance
        BodyEvent event = new BodyEvent();

        // Act: append several strings, including an empty string and a whitespace
        event.append("Hello");
        event.append("");
        event.append(" ");
        event.append("World");
        event.append("!");

        // Assert: the internal body should contain the concatenated result
        assertEquals("Hello World!", event.getBody());
    }
}
