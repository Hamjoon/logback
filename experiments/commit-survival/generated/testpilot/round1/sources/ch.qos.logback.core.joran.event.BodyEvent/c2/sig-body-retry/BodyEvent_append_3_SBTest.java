package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;

public class BodyEvent_append_3_SBTest {

    @Test
    public void testAppend() {
        // Arrange: create a fresh BodyEvent instance.
        // The BodyEvent constructor requires a String (initial body) and a Locator.
        // We start with an empty body and no locator (null) for the purpose of this test.
        BodyEvent event = new BodyEvent("", (Locator) null);

        // Act & Assert: first append
        event.append("hello");
        assertEquals("After first append the text should be 'hello'",
                "hello", event.getBody());

        // Act & Assert: second append
        event.append(" world");
        assertEquals("After second append the text should be concatenated",
                "hello world", event.getBody());

        // Act & Assert: appending a null string should result in the literal \"null\" being added
        event.append(null);
        assertEquals("Appending null should concatenate the string \"null\"",
                "hello worldnull", event.getBody());
    }
}
