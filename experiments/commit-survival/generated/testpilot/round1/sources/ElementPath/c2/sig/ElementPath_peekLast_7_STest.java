package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_STest {

    @Test
    public void testPeekLast() {
        ElementPath path = new ElementPath();

        // Empty path should return null
        assertNull("peekLast on an empty ElementPath must return null", path.peekLast());

        // Add first element and verify
        path.addElement("root");
        assertEquals("peekLast should return the only element after add", "root", path.peekLast());

        // Add second element and verify the last one is returned
        path.addElement("child");
        assertEquals("peekLast should return the most recently added element", "child", path.peekLast());

        // Remove last element and verify the previous one becomes last
        path.removeLastElement();
        assertEquals("After removing the last element, peekLast should return the previous one", "root", path.peekLast());

        // Remove the final element and verify the path is empty again
        path.removeLastElement();
        assertNull("After removing all elements, peekLast must return null", path.peekLast());
    }
}
