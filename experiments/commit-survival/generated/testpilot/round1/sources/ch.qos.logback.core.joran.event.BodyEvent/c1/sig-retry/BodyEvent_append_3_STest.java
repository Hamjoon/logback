package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class BodyEvent_append_3_STest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance with an empty body and a null locator
        BodyEvent event = new BodyEvent("", (Locator) null);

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
