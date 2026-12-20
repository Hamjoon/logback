package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link BodyEvent#getText()}.
 *
 * <p>The original test failed because {@link BodyEvent} does not have a
 * constructor that accepts a single {@code String} argument. The correct
 * constructor requires a {@code String} and a {@code Locator}.  Supplying
 * {@code null} for both arguments allows the test to focus on the behaviour
 * of {@code getText()} without needing a real {@code Locator} implementation.
 */
public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() throws Exception {
        // 1. When the internal text is null, getText() should return null.
        BodyEvent event = new BodyEvent(null, null);
        assertNull("Expected null when internal text is null", event.getText());

        // 2. When the internal text contains leading/trailing whitespace,
        //    getText() should return the trimmed value.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);
        textField.set(event, "   hello world   ");
        assertEquals("hello world", event.getText());

        // 3. When the internal text is already trimmed, the same value should be returned.
        textField.set(event, "noSpaces");
        assertEquals("noSpaces", event.getText());
    }
}
