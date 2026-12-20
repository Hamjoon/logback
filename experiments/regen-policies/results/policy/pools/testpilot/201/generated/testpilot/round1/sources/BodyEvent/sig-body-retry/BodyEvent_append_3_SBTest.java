package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.xml.sax.Locator;

/**
 * Tests for {@link BodyEvent#append(String)}.
 */
public class BodyEvent_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Create a fresh BodyEvent instance. The constructor requires a String and a Locator.
        // An empty string and a null locator are sufficient for this test.
        BodyEvent event = new BodyEvent("", (Locator) null);

        // Access the private 'text' field via reflection.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);

        // Helper to extract the current text as a String (the field is a StringBuilder).
        java.util.function.Supplier<String> currentText = () -> {
            try {
                StringBuilder sb = (StringBuilder) textField.get(event);
                return sb == null ? "" : sb.toString();
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        };

        // Initially the text should be the empty string (as per BodyEvent's contract).
        assertEquals("Initial text should be empty", "", currentText.get());

        // Append a first fragment and verify.
        event.append("hello");
        assertEquals("After first append", "hello", currentText.get());

        // Append a second fragment and verify concatenation.
        event.append(" world");
        assertEquals("After second append", "hello world", currentText.get());

        // Append an empty string – the content must stay unchanged.
        event.append("");
        assertEquals("After appending empty string", "hello world", currentText.get());
    }
}
