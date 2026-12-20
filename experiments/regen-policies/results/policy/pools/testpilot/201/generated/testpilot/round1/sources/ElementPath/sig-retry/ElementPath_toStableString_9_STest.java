package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toStableString_9_STest {

    @Test
    public void testToStableString() {
        // Create a fresh ElementPath instance.
        ElementPath path = new ElementPath();

        // A newly created path should be empty.
        assertEquals("Initial stable string should be empty", "", path.toStableString());

        // Push a single element and verify the representation.
        path.push("configuration");
        assertEquals("After pushing one element", "[configuration]", path.toStableString());

        // Push a second element and verify the hierarchical representation.
        path.push("appender");
        assertEquals("After pushing two elements", "[configuration]/[appender]", path.toStableString());

        // Push a third element.
        path.push("layout");
        assertEquals("After pushing three elements", "[configuration]/[appender]/[layout]", path.toStableString());

        // Pop the last element and verify the string contracts correctly.
        path.pop();
        assertEquals("After popping the last element", "[configuration]/[appender]", path.toStableString());

        // Pop again to return to a single element.
        path.pop();
        assertEquals("After popping to a single element", "[configuration]", path.toStableString());

        // Finally, pop the last element to return to an empty path.
        path.pop();
        assertEquals("After popping all elements", "", path.toStableString());
    }
}
