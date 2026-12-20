package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_size_8_SBTest {

    @Test
    public void testSize() {
        // Create a fresh ElementPath instance.
        ElementPath path = new ElementPath();

        // Initially the path should be empty.
        assertEquals("Initial size should be 0", 0, path.size());

        // Add a first element and verify the size increments.
        path.addElement("configuration");
        assertEquals("Size after adding one element should be 1", 1, path.size());

        // Add a second element and verify the size increments again.
        path.addElement("appender");
        assertEquals("Size after adding two elements should be 2", 2, path.size());

        // Add a third element and verify the size.
        path.addElement("file");
        assertEquals("Size after adding three elements should be 3", 3, path.size());
    }
}
