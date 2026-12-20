package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.xml.sax.Locator;

/**
 * Tests for {@link BodyEvent#append(String)}.
 *
 * The test creates a {@code BodyEvent}, appends several strings (including {@code null}),
 * and then uses reflection to verify that the internal {@code text} field contains the
 * expected concatenated value.
 */
public class BodyEvent_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a fresh BodyEvent instance.
        // The constructor requires a name and a Locator; we can safely pass a dummy name and null for the Locator.
        BodyEvent event = new BodyEvent("body", (Locator) null);

        // Act: append a series of strings.
        event.append("Hello");
        event.append(", ");
        event.append("World");
        event.append(null); // the implementation concatenates the literal "null"

        // Use reflection to read the private 'text' field.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);
        String actual = (String) textField.get(event);

        // Assert: the internal text should be the concatenation of all arguments.
        // The null argument is converted to the string "null" by the '+' operator.
        assertEquals("Hello, Worldnull", actual);
    }
}
