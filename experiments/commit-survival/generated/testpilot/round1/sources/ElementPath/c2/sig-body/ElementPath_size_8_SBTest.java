package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_size_8_SBTest {

    @Test
    public void testSize() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the path should be empty
        assertEquals("Initial size should be 0", 0, path.size());

        // Add first element and verify size increments
        path.addElement("root");
        assertEquals("Size after adding one element should be 1", 1, path.size());

        // Add second element and verify size increments again
        path.addElement("child");
        assertEquals("Size after adding second element should be 2", 2, path.size());
    }
}
