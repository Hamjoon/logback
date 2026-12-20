package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_STest {

    @Test
    public void testToString() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // An empty path should produce an empty string
        assertEquals("Empty path should be empty string", "", path.toString());

        // Add a single element and verify the string representation
        path.addElement("configuration");
        assertEquals("Single element", "configuration", path.toString());

        // Add more elements and verify the hierarchical representation
        path.addElement("appender");
        path.addElement("file");
        assertEquals("Three elements", "configuration/appender/file", path.toString());

        // Remove the last element and verify the updated representation
        path.popElement();
        assertEquals("After pop", "configuration/appender", path.toString());

        // Remove all elements one by one and ensure we end up with an empty string again
        path.popElement(); // removes "appender"
        path.popElement(); // removes "configuration"
        assertEquals("All elements removed", "", path.toString());
    }
}
