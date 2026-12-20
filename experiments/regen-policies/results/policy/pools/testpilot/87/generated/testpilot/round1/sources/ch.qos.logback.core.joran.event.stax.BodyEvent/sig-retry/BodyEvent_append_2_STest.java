package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BodyEvent_append_2_STest {

    @Test
    public void testAppend() throws Exception {
        // BodyEvent requires a name and a Location; we can safely pass an empty name and a null Location
        BodyEvent event = new BodyEvent("", (Location) null);

        // initial body should be empty
        assertEquals("", getBody(event));

        // simple append
        event.append("Hello");
        assertEquals("Hello", getBody(event));

        // append more text
        event.append(", World");
        assertEquals("Hello, World", getBody(event));

        // appending null must not change the body
        event.append(null);
        assertEquals("Hello, World", getBody(event));

        // appending empty string must not change the body
        event.append("");
        assertEquals("Hello, World", getBody(event));
    }

    /**
     * Uses reflection to read the private {@code StringBuilder body} field of {@link BodyEvent}.
     */
    private String getBody(BodyEvent event) throws Exception {
        Field bodyField = BodyEvent.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        StringBuilder sb = (StringBuilder) bodyField.get(event);
        return sb.toString();
    }
}
