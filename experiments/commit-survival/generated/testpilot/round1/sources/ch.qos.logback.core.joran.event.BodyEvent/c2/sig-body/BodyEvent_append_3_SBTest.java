package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_append_3_SBTest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance
        BodyEvent event = new BodyEvent();

        // Act & Assert: first append
        event.append("hello");
        assertEquals("After first append the text should be 'hello'", "hello", event.getText());

        // Act & Assert: second append
        event.append(" world");
        assertEquals("After second append the text should be concatenated", "hello world", event.getText());

        // Act & Assert: appending a null string should result in the literal \"null\" being added
        event.append(null);
        assertEquals("Appending null should concatenate the string \"null\"", "hello worldnull", event.getText());
    }
}
